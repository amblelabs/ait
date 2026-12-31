package dev.amble.ait.networking.payloads;

import java.util.UUID;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.tardis.handler.travel.TravelHandlerBase;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record AnimationUpdatePayload(TravelHandlerBase.State state, Identifier animation, UUID tardisId) implements CustomPayload {

    public static final Id<AnimationUpdatePayload> ID = new Id<>(AITMod.id("sync/ext_anim"));
    public static final PacketCodec<PacketByteBuf, AnimationUpdatePayload> CODEC = PacketCodec.of(
            (p, b) -> {
                b.writeEnumConstant(p.state);
                b.writeIdentifier(p.animation);
                b.writeUuid(p.tardisId); },
            b -> new AnimationUpdatePayload(b.readEnumConstant(TravelHandlerBase.State.class), b.readIdentifier(), b.readUuid()));

    public CustomPayload.Id<AnimationUpdatePayload> getId() {
        return ID;
    }
}