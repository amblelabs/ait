package dev.amble.ait.core.world;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.tardis.util.NetworkUtil;
import dev.amble.ait.data.landing.LandingPadRegion;
import dev.amble.ait.networking.payloads.RequestLandingPadPayload;
import dev.amble.ait.networking.payloads.SyncLandingPadPayload;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.networking.v1.*;
import org.jetbrains.annotations.Nullable;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.WorldChunk;

import java.util.Optional;

@SuppressWarnings("UnstableApiUsage")
public class LandingPadManager {

    private static final AttachmentType<LandingPadRegion> PERSISTENT = AttachmentRegistry.createPersistent(
            AITMod.id("landing_pads"), LandingPadRegion.CODEC
    );

    public static void init() {
        Network.init();
    }

    private final ServerWorld world;

    public LandingPadManager(ServerWorld world) {
        this.world = world;
    }

    @Nullable public LandingPadRegion getRegion(ChunkPos pos) {
        Chunk chunk = this.world.getChunk(pos.x, pos.z, ChunkStatus.FULL, true);

        if (chunk == null)
            return null;

        return chunk.getAttached(PERSISTENT);
    }

    @Nullable public LandingPadRegion getRegion(long pos) {
        return this.getRegion(new ChunkPos(pos));
    }

    @Nullable public LandingPadRegion getRegionAt(BlockPos pos) {
        return this.getRegion(new ChunkPos(pos));
    }

    private LandingPadRegion claim(ChunkPos pos, int y) {
        WorldChunk chunk = this.world.getChunk(pos.x, pos.z);

        if (chunk.hasAttached(PERSISTENT))
            throw new IllegalStateException("Region already occupied");

        LandingPadRegion created = new LandingPadRegion(pos, y, "");
        chunk.setAttached(PERSISTENT, created);

        Network.syncTracked(Network.Action.ADD, this.world, pos);
        return created;
    }

    public LandingPadRegion claim(BlockPos pos) {
        return this.claim(new ChunkPos(pos), world.getChunk(ChunkSectionPos.getSectionCoord(pos.getX()), ChunkSectionPos.getSectionCoord(pos.getZ()))
                .sampleHeightmap(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, pos.getX() & 15, pos.getZ() & 15));
    }

    private @Nullable LandingPadRegion release(ChunkPos pos) {
        LandingPadRegion result = this.world.getChunk(pos.x, pos.z).removeAttached(PERSISTENT);

        Network.syncTracked(Network.Action.REMOVE, this.world, pos);
        return result;
    }

    public @Nullable LandingPadRegion releaseAt(BlockPos pos) {
        return this.release(new ChunkPos(pos));
    }

    public static LandingPadManager getInstance(ServerWorld world) {
        return new LandingPadManager(world);
    }

    public static class Network {

        public static void syncForPlayer(Action action, ServerPlayerEntity player) {
            syncForPlayer(action, player, player.getChunkPos());
        }

        public static void syncForPlayer(Action action, ServerPlayerEntity player, ChunkPos pos) {
            LandingPadRegion region = null;

            if (action == Action.ADD) {
                region = LandingPadManager.getInstance(player.getServerWorld()).getRegion(pos);

                if (region == null)
                    return;
            }

            NetworkUtil.send(player, createPayload(action, pos, region));
        }

        public static void syncTracked(Action action, ServerWorld world, ChunkPos pos) {
            LandingPadRegion region = null;

            if (action == Action.ADD) {
                region = LandingPadManager.getInstance(world).getRegion(pos);

                if (region == null)
                    return;

                world.getChunk(pos.x, pos.z).setAttached(PERSISTENT, region);
            }

            SyncLandingPadPayload payload = createPayload(action, pos, region);

            for (ServerPlayerEntity player : PlayerLookup.tracking(world, pos)) {
                NetworkUtil.send(player, payload);
            }
        }

        private static SyncLandingPadPayload createPayload(Action action, ChunkPos pos, @Nullable LandingPadRegion region) {
            return new SyncLandingPadPayload(action, action == Action.CLEAR ? null : pos, region);
        }

        private static void init() {
            ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
                syncForPlayer(Action.ADD, handler.getPlayer());
            });

            ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> {
                syncForPlayer(Action.CLEAR, player);
                syncForPlayer(Action.ADD, player);
            });

            ServerPlayNetworking.registerGlobalReceiver(RequestLandingPadPayload.ID, (payload, context) -> {
                ServerPlayerEntity player = context.player();
                ServerWorld world = player.getServerWorld();
                ChunkPos pos = new ChunkPos(payload.chunk());

                if (world.isChunkLoaded(pos.x, pos.z) && PlayerLookup.tracking(world, pos).contains(player))
                    syncForPlayer(Action.ADD, player, pos);
            });
        }

        public enum Action {
            ADD,
            REMOVE,
            CLEAR
        }
    }
}
