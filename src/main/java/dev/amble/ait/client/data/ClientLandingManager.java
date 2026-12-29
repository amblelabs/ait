package dev.amble.ait.client.data;

import java.util.HashMap;
import java.util.Map;

import dev.amble.ait.core.tardis.util.NetworkUtil;
import dev.amble.ait.core.world.LandingPadManager;
import dev.amble.ait.data.landing.LandingPadRegion;
import dev.amble.ait.networking.payloads.RequestLandingPadPayload;
import dev.amble.ait.networking.payloads.SyncLandingPadPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import org.jetbrains.annotations.Nullable;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

public class ClientLandingManager {

    private static ClientLandingManager instance;

    public static void init() {
        ClientPlayConnectionEvents.DISCONNECT.register(((handler, client)
                -> ClientLandingManager.getInstance().invalidate()));

        ClientChunkEvents.CHUNK_LOAD.register((world, chunk)
                -> ClientLandingManager.getInstance().request(world, chunk));

        ClientChunkEvents.CHUNK_UNLOAD.register((world, chunk)
                -> ClientLandingManager.getInstance().remove(chunk.getPos()));

        ClientPlayNetworking.registerGlobalReceiver(SyncLandingPadPayload.ID,
                (payload, context) -> ClientLandingManager.getInstance().receive(payload));

        instance = new ClientLandingManager();
    }

    public static ClientLandingManager getInstance() {
        return instance;
    }

    private final Map<ChunkPos, LandingPadRegion> regions = new HashMap<>();

    public @Nullable LandingPadRegion getRegion(ChunkPos pos) {
        return this.regions.get(pos);
    }

    public void receive(SyncLandingPadPayload payload) {
        switch (payload.action()) {
            case CLEAR -> this.invalidate();
            case ADD -> this.regions.put(payload.pos(), payload.region());
            default -> this.regions.remove(payload.pos());
        }
    }

    private void request(ClientWorld world, WorldChunk chunk) {
        if (!NetworkUtil.canClientSendPackets())
            return;

        ClientPlayNetworking.send(new RequestLandingPadPayload(world.getRegistryKey(), chunk.getPos().toLong()));
    }

    private void invalidate() {
        this.regions.clear();
    }

    private void remove(ChunkPos pos) {
        this.regions.remove(pos);
    }
}
