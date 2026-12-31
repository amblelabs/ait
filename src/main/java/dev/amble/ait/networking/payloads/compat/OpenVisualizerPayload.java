package dev.amble.ait.networking.payloads.compat;

import dev.amble.ait.AITMod;
import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public record OpenVisualizerPayload(RegistryKey<World> world, BlockPos pos) implements CustomPayload {

    public static final CustomPayload.Id<OpenVisualizerPayload> ID = new CustomPayload.Id<>(AITMod.id("ip/visualizer/open"));
    public static final PacketCodec<ByteBuf, OpenVisualizerPayload> CODEC = PacketCodec.tuple(RegistryKey.createPacketCodec(RegistryKeys.WORLD), OpenVisualizerPayload::world, BlockPos.PACKET_CODEC, OpenVisualizerPayload::pos, OpenVisualizerPayload::new);

    @Override
    public CustomPayload.Id<OpenVisualizerPayload> getId() { return ID; }
}