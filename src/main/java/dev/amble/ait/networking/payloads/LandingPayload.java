package dev.amble.ait.networking.payloads;

import java.util.UUID;

import dev.amble.ait.AITMod;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

public record LandingPayload(UUID tardis, Identifier id) implements TardisPayload {

    public static final CustomPayload.Id<LandingPayload> ID = new CustomPayload.Id<>(AITMod.id("set_landing_sound"));
    public static final PacketCodec<RegistryByteBuf, LandingPayload> CODEC = PacketCodec.tuple(Uuids.PACKET_CODEC, LandingPayload::tardis, Identifier.PACKET_CODEC, LandingPayload::id, LandingPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}