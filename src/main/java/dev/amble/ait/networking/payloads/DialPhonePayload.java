package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.tardis.comms.RotaryPhones;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.math.BlockPos;

public record DialPhonePayload(BlockPos pos, String number) implements CustomPayload {

    public static final Id<DialPhonePayload> ID = new Id<>(AITMod.id("rotary_phone_dial"));
    public static final PacketCodec<PacketByteBuf, DialPhonePayload> CODEC = PacketCodec.of((p, b) -> {
        b.writeBlockPos(p.pos);
        b.writeString(p.number);
        }, b -> new DialPhonePayload(b.readBlockPos(), b.readString()));

    public CustomPayload.Id<DialPhonePayload> getId() {
        return ID;
    }
}