package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.blockentities.ExteriorBlockEntity;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

public class BOTIChunkRequestC2SPacket implements CustomPayload {
    public static final CustomPayload.Id<BOTIChunkRequestC2SPacket> ID = new CustomPayload.Id<>(AITMod.id("request_chunk_data"));
    public static final PacketCodec<PacketByteBuf, BOTIChunkRequestC2SPacket> CODEC = PacketCodec.of(BOTIChunkRequestC2SPacket::write, BOTIChunkRequestC2SPacket::new);

    private final BlockPos botiPos;
    private final RegistryKey<World> targetWorld;
    private final BlockPos targetPos;

    public BOTIChunkRequestC2SPacket(BlockPos botiPos, RegistryKey<World> targetWorld, BlockPos targetPos) {
        this.botiPos = botiPos;
        this.targetWorld = targetWorld;
        this.targetPos = targetPos;
    }

    public BOTIChunkRequestC2SPacket(PacketByteBuf buf) {
        this.botiPos = buf.readBlockPos();
        this.targetWorld = buf.readRegistryKey(RegistryKeys.WORLD);
        this.targetPos = buf.readBlockPos();
    }

    public void write(PacketByteBuf buf) {
        buf.writeBlockPos(this.botiPos);
        buf.writeRegistryKey(this.targetWorld);
        buf.writeBlockPos(this.targetPos);
    }

    @Override
    public CustomPayload.Id<BOTIChunkRequestC2SPacket> getId() {
        return ID;
    }

    public boolean handle(ServerPlayerEntity source, PacketSender response) {
        if (source == null || source.getServer() == null) return false;

        // only answer for a linked exterior close to the player
        if (!source.getBlockPos().isWithinDistance(this.botiPos, 64)
                || !(source.getServerWorld().getBlockEntity(this.botiPos) instanceof ExteriorBlockEntity exterior)
                || !exterior.isLinked())
            return false;

        ServerWorld world = source.getServer().getWorld(this.targetWorld);

        if (world == null) return false;

        ChunkPos chunkPos = new ChunkPos(this.targetPos);
        WorldChunk chunk = world.getChunk(chunkPos.x, chunkPos.z);
        ServerPlayNetworking.send(source, new BOTIDataS2CPacket(this.botiPos, chunk, this.targetPos));
        return true;
    }
}