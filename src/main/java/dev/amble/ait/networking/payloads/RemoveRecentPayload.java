package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.tardis.comms.RotaryPhones;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.math.BlockPos;

public record RemoveRecentPayload(BlockPos pos, String number) implements CustomPayload {

    public static final Id<RemoveRecentPayload> ID = new Id<>(AITMod.id("rotary_phone_remove_recent"));
    public static final PacketCodec<PacketByteBuf, RemoveRecentPayload> CODEC = PacketCodec.of((p, b) -> { b.writeBlockPos(p.pos); b.writeString(p.number); }, b -> new RemoveRecentPayload(b.readBlockPos(), b.readString()));

    public Id<RemoveRecentPayload> getId() {
        return ID;
    }
}