package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public record ProjectorSelectionPayload(BlockPos pos, Identifier world) implements CustomPayload {

    public static final Id<ProjectorSelectionPayload> ID = new Id<>(AITMod.id("projector_selection"));
    public static final PacketCodec<RegistryByteBuf, ProjectorSelectionPayload> CODEC = PacketCodec.tuple(BlockPos.PACKET_CODEC, ProjectorSelectionPayload::pos, Identifier.PACKET_CODEC, ProjectorSelectionPayload::world, ProjectorSelectionPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
