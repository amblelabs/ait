package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.entities.FallingTardisEntity;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record TardisImpactPayload(float strength, int ticks) implements CustomPayload {

    public static final CustomPayload.Id<TardisImpactPayload> ID = new CustomPayload.Id<>(AITMod.id("tardis_impact"));
    public static final PacketCodec<RegistryByteBuf, TardisImpactPayload> CODEC = PacketCodec.tuple(PacketCodecs.FLOAT, TardisImpactPayload::strength, PacketCodecs.VAR_INT, TardisImpactPayload::ticks, TardisImpactPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}