package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.tardis.comms.TardisComms;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record CommsClosePayload() implements CustomPayload {

    public static final Id<CommsClosePayload> ID = new Id<>(AITMod.id("comms_close"));

    public static final PacketCodec<RegistryByteBuf, CommsClosePayload> CODEC = PacketCodec.unit(new CommsClosePayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
