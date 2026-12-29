package dev.amble.ait.networking.payloads;

import java.util.UUID;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.tardis.TardisManager;
import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Uuids;

public record SendTardisPayload(UUID tardisId, String json) implements CustomPayload {

    public static final CustomPayload.Id<SendTardisPayload> ID = new CustomPayload.Id<>(AITMod.id("tardis/send"));
    public static final PacketCodec<ByteBuf, SendTardisPayload> CODEC = PacketCodec.tuple(Uuids.PACKET_CODEC, SendTardisPayload::tardisId, PacketCodecs.STRING, SendTardisPayload::json, SendTardisPayload::new);

    @Override
    public CustomPayload.Id<SendTardisPayload> getId() { return ID; }
}