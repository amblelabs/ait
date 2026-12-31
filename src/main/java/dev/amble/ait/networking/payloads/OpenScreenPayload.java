package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record OpenScreenPayload(int screen) implements CustomPayload {

    public static final Id<OpenScreenPayload> ID = new Id<>(AITMod.id("open_screen"));
    public static final PacketCodec<RegistryByteBuf, OpenScreenPayload> CODEC = PacketCodec.tuple(PacketCodecs.INTEGER, OpenScreenPayload::screen, OpenScreenPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}