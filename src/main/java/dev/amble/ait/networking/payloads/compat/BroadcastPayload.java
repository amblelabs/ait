package dev.amble.ait.networking.payloads.compat;

import java.util.UUID;

import dev.amble.ait.AITMod;
import dev.amble.ait.networking.payloads.TardisPayload;
import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Uuids;

public record BroadcastPayload(UUID tardis) implements TardisPayload {

    public static final CustomPayload.Id<BroadcastPayload> ID = new CustomPayload.Id<>(AITMod.id("tardis_broadcast"));
    public static final PacketCodec<ByteBuf, BroadcastPayload> CODEC = Uuids.PACKET_CODEC.xmap(BroadcastPayload::new, BroadcastPayload::tardis);

    @Override
    public CustomPayload.Id<BroadcastPayload> getId() { return ID; }
}