package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.tardis.util.TardisUtil;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record DoorTransitionPayload(float yaw) implements CustomPayload {

    public static final CustomPayload.Id<DoorTransitionPayload> ID = new CustomPayload.Id<>(AITMod.id("door_transition"));
    public static final PacketCodec<RegistryByteBuf, DoorTransitionPayload> CODEC = PacketCodec.tuple(PacketCodecs.FLOAT, DoorTransitionPayload::yaw, DoorTransitionPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
