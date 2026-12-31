package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.math.BlockPos;

public record ProjectorAnglesPayload(BlockPos pos, float yaw, float pitch) implements CustomPayload {

    public static final Id<ProjectorAnglesPayload> ID = new Id<>(AITMod.id("projector_angles"));
    public static final PacketCodec<RegistryByteBuf, ProjectorAnglesPayload> CODEC = PacketCodec.tuple(BlockPos.PACKET_CODEC, ProjectorAnglesPayload::pos, PacketCodecs.FLOAT, ProjectorAnglesPayload::yaw, PacketCodecs.FLOAT, ProjectorAnglesPayload::pitch, ProjectorAnglesPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
