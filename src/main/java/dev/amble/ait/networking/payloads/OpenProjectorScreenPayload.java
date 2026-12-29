package dev.amble.ait.networking.payloads;

import java.util.List;

import dev.amble.ait.AITMod;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public record OpenProjectorScreenPayload(int screen, BlockPos pos, List<Identifier> worlds) implements CustomPayload {

    public static final Id<OpenProjectorScreenPayload> ID = new Id<>(AITMod.id("open_screen_projector"));
    public static final PacketCodec<RegistryByteBuf, OpenProjectorScreenPayload> CODEC = PacketCodec.tuple(PacketCodecs.INTEGER, OpenProjectorScreenPayload::screen, BlockPos.PACKET_CODEC, OpenProjectorScreenPayload::pos, Identifier.PACKET_CODEC.collect(PacketCodecs.toList()), OpenProjectorScreenPayload::worlds, OpenProjectorScreenPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
