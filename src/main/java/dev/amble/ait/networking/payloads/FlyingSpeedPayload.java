package dev.amble.ait.networking.payloads;

import java.util.UUID;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.tardis.util.TardisUtil;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Uuids;

public record FlyingSpeedPayload(UUID tardis, String direction) implements CustomPayload {

    public static final CustomPayload.Id<FlyingSpeedPayload> ID = new CustomPayload.Id<>(AITMod.id("flying_speed"));
    public static final PacketCodec<RegistryByteBuf, FlyingSpeedPayload> CODEC = PacketCodec.tuple(Uuids.PACKET_CODEC, FlyingSpeedPayload::tardis, PacketCodecs.STRING, FlyingSpeedPayload::direction, FlyingSpeedPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
