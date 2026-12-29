package dev.amble.ait.networking.payloads;

import java.util.UUID;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.tardis.TardisManager;
import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Uuids;

public record RemoveTardisPayload(UUID tardisId) implements CustomPayload {

    public static final CustomPayload.Id<RemoveTardisPayload> ID = new CustomPayload.Id<>(AITMod.id("tardis/remove"));
    public static final PacketCodec<ByteBuf, RemoveTardisPayload> CODEC = Uuids.PACKET_CODEC.xmap(RemoveTardisPayload::new, RemoveTardisPayload::tardisId);

    @Override
    public CustomPayload.Id<RemoveTardisPayload> getId() { return ID; }
}