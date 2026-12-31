package dev.amble.ait.networking.payloads;

import java.util.UUID;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.tardis.animation.v2.AnimationHolder;
import dev.amble.ait.core.tardis.handler.travel.TravelHandlerBase;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

public record AnimationProgressPayload(UUID tardis, TravelHandlerBase.State state, Identifier animation, int elapsed) implements CustomPayload {

    public static final CustomPayload.Id<AnimationProgressPayload> ID = new CustomPayload.Id<>(AITMod.id("sync/ext_anim_progress"));
    public static final PacketCodec<RegistryByteBuf, AnimationProgressPayload> CODEC = PacketCodec.tuple(Uuids.PACKET_CODEC, AnimationProgressPayload::tardis, PacketCodecs.indexed(i -> TravelHandlerBase.State.values()[i], TravelHandlerBase.State::ordinal), AnimationProgressPayload::state, Identifier.PACKET_CODEC, AnimationProgressPayload::animation, PacketCodecs.VAR_INT, AnimationProgressPayload::elapsed, AnimationProgressPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}