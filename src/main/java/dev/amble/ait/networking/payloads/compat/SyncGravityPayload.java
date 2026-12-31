package dev.amble.ait.networking.payloads.compat;

import java.util.UUID;

import dev.amble.ait.AITMod;
import dev.amble.ait.networking.payloads.TardisPayload;
import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Uuids;
import net.minecraft.util.math.Direction;

public record SyncGravityPayload(UUID tardis, Direction direction) implements TardisPayload {

    public static final CustomPayload.Id<SyncGravityPayload> ID = new CustomPayload.Id<>(AITMod.id("sync_gravity"));
    public static final PacketCodec<ByteBuf, SyncGravityPayload> CODEC = PacketCodec.tuple(Uuids.PACKET_CODEC, SyncGravityPayload::tardis, Direction.PACKET_CODEC, SyncGravityPayload::direction, SyncGravityPayload::new);

    @Override
    public CustomPayload.Id<SyncGravityPayload> getId() { return ID; }
}