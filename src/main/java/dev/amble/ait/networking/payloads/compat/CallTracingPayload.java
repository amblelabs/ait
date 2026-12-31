package dev.amble.ait.networking.payloads.compat;

import java.util.UUID;

import dev.amble.ait.AITMod;
import dev.amble.ait.networking.payloads.TardisPayload;
import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Uuids;

public record CallTracingPayload(UUID tardis, boolean traceable) implements TardisPayload {

    public static final CustomPayload.Id<CallTracingPayload> ID = new CustomPayload.Id<>(AITMod.id("call_tracing"));
    public static final PacketCodec<ByteBuf, CallTracingPayload> CODEC = PacketCodec.tuple(Uuids.PACKET_CODEC, CallTracingPayload::tardis, PacketCodecs.BOOL, CallTracingPayload::traceable, CallTracingPayload::new);

    @Override
    public CustomPayload.Id<CallTracingPayload> getId() { return ID; }
}