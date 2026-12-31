package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record ProfileClientPayload() implements CustomPayload {
    public static final ProfileClientPayload INSTANCE = new ProfileClientPayload();
    public static final CustomPayload.Id<ProfileClientPayload> ID = new CustomPayload.Id<>(AITMod.id("profile_client"));
    public static final PacketCodec<RegistryByteBuf, ProfileClientPayload> CODEC = PacketCodec.unit(INSTANCE);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}