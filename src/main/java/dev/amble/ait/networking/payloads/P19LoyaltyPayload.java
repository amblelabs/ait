package dev.amble.ait.networking.payloads;

import java.util.UUID;

import dev.amble.ait.AITMod;
import dev.amble.ait.data.Loyalty;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Uuids;

public record P19LoyaltyPayload(UUID tardis, Loyalty.Type type) implements TardisPayload {

    public static final Id<P19LoyaltyPayload> ID = new Id<>(AITMod.id("p19_loyalty"));
    public static final PacketCodec<RegistryByteBuf, P19LoyaltyPayload> CODEC = PacketCodec.tuple(Uuids.PACKET_CODEC, P19LoyaltyPayload::tardis, PacketCodecs.indexed(i -> Loyalty.Type.values()[i], Loyalty.Type::ordinal), P19LoyaltyPayload::type, P19LoyaltyPayload::new);

    @Override public Id<? extends CustomPayload> getId() {
        return ID;
    }
}