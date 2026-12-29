package dev.amble.ait.networking.payloads;

import dev.amble.ait.core.tardis.handler.ServerHumHandler;
import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record SendHumPayload(Identifier soundId) implements CustomPayload {

    public static final CustomPayload.Id<SendHumPayload> ID = new CustomPayload.Id<>(ServerHumHandler.SEND);
    public static final PacketCodec<ByteBuf, SendHumPayload> CODEC = Identifier.PACKET_CODEC.xmap(SendHumPayload::new, SendHumPayload::soundId);

    @Override
    public CustomPayload.Id<SendHumPayload> getId() { return ID; }
}