package dev.amble.ait.networking.payloads;

import java.util.List;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.tardis.TardisManager;
import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record SendBulkTardisPayload(List<SendTardisPayload> entries) implements CustomPayload {

    public static final CustomPayload.Id<SendBulkTardisPayload> ID = new CustomPayload.Id<>(AITMod.id("tardis/send_bulk"));
    public static final PacketCodec<ByteBuf, SendBulkTardisPayload> CODEC = SendTardisPayload.CODEC.collect(PacketCodecs.toList()).xmap(SendBulkTardisPayload::new, SendBulkTardisPayload::entries);

    @Override
    public CustomPayload.Id<SendBulkTardisPayload> getId() { return ID; }
}