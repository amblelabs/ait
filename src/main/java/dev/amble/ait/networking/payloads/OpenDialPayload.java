package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.blockentities.RotaryPhoneBlockEntity;
import dev.amble.ait.core.tardis.comms.RotaryPhones;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.math.BlockPos;

import java.util.List;

public record OpenDialPayload(BlockPos pos, String number, int cooldown, List<RotaryPhoneBlockEntity.Recent> recents) implements CustomPayload {
    public static final Id<OpenDialPayload> ID = new Id<>(AITMod.id("rotary_phone_open"));
    public static final PacketCodec<PacketByteBuf, OpenDialPayload> CODEC = PacketCodec.of((p, buf) -> {buf.writeBlockPos(p.pos);buf.writeString(p.number);buf.writeVarInt(p.cooldown);buf.writeCollection(p.recents, (b, r) -> {b.writeString(r.number());b.writeString(r.label());b.writeBoolean(r.outgoing());});},
            buf -> new OpenDialPayload(buf.readBlockPos(), buf.readString(), buf.readVarInt(), buf.readList(b -> new RotaryPhoneBlockEntity.Recent(b.readString(), b.readString(), b.readBoolean()))));

    public Id<OpenDialPayload> getId() {
        return ID;
    }
}