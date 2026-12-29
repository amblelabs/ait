package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.tardis.comms.RotaryPhones;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record CopyNumberPayload(String number) implements CustomPayload {

    public static final Id<CopyNumberPayload> ID = new Id<>(AITMod.id("rotary_phone_copy"));
    public static final PacketCodec<PacketByteBuf, CopyNumberPayload> CODEC = PacketCodec.of((p, b) -> b.writeString(p.number), b -> new CopyNumberPayload(b.readString()));

    public CustomPayload.Id<CopyNumberPayload> getId() {
        return ID;
    }
}