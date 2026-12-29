package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.tardis.handler.travel.TravelHandler;
import dev.amble.ait.core.tardis.handler.travel.TravelHandlerBase;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.UUID;

public record SetAnimationPayload(UUID tardis, TravelHandlerBase.State state, Identifier animation) implements TardisPayload {

    public static final Id<SetAnimationPayload> ID = new Id<>(AITMod.id("animation_packet"));
    public static final PacketCodec<RegistryByteBuf, SetAnimationPayload> CODEC = PacketCodec.tuple(Uuids.PACKET_CODEC, SetAnimationPayload::tardis, PacketCodecs.indexed(i -> TravelHandlerBase.State.values()[i], TravelHandlerBase.State::ordinal), SetAnimationPayload::state, Identifier.PACKET_CODEC, SetAnimationPayload::animation, SetAnimationPayload::new);

    @Override public Id<? extends CustomPayload> getId() {
        return ID;
    }
}