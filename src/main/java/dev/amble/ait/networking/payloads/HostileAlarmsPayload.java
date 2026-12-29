package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.tardis.handler.ServerAlarmHandler;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Uuids;

import java.util.UUID;

public record HostileAlarmsPayload(UUID tardis, boolean value) implements TardisPayload {

    public static final Id<HostileAlarmsPayload> ID = new Id<>(AITMod.id("toggle_hostile_alarms"));
    public static final PacketCodec<RegistryByteBuf, HostileAlarmsPayload> CODEC = PacketCodec.tuple(Uuids.PACKET_CODEC, HostileAlarmsPayload::tardis, PacketCodecs.BOOL, HostileAlarmsPayload::value, HostileAlarmsPayload::new);

    @Override public Id<? extends CustomPayload> getId() {
        return ID;
    }
}