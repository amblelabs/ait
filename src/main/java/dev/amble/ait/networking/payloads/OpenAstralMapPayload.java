package dev.amble.ait.networking.payloads;

import java.util.List;

import dev.amble.ait.AITMod;
import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public record OpenAstralMapPayload(BlockPos pos, List<Identifier> structures) implements CustomPayload {

    public static final CustomPayload.Id<OpenAstralMapPayload> ID = new CustomPayload.Id<>(AITMod.id("s2c/open_astral_map"));
    public static final PacketCodec<ByteBuf, OpenAstralMapPayload> CODEC = PacketCodec.tuple(BlockPos.PACKET_CODEC, OpenAstralMapPayload::pos, Identifier.PACKET_CODEC.collect(PacketCodecs.toList()), OpenAstralMapPayload::structures, OpenAstralMapPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}