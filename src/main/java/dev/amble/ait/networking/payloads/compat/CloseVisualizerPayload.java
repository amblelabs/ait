package dev.amble.ait.networking.payloads.compat;

import dev.amble.ait.AITMod;
import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record CloseVisualizerPayload() implements CustomPayload {

    public static final CustomPayload.Id<CloseVisualizerPayload> ID = new CustomPayload.Id<>(AITMod.id("ip/visualizer/close"));
    public static final PacketCodec<ByteBuf, CloseVisualizerPayload> CODEC = PacketCodec.unit(new CloseVisualizerPayload());

    @Override
    public CustomPayload.Id<CloseVisualizerPayload> getId() { return ID; }
}