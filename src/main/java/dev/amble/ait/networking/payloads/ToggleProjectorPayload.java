package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.math.BlockPos;

public record ToggleProjectorPayload(BlockPos pos, boolean enabled) implements CustomPayload {

    public static final Id<ToggleProjectorPayload> ID = new Id<>(AITMod.id("toggle_projector"));
    public static final PacketCodec<RegistryByteBuf, ToggleProjectorPayload> CODEC = PacketCodec.tuple(BlockPos.PACKET_CODEC, ToggleProjectorPayload::pos, PacketCodecs.BOOL, ToggleProjectorPayload::enabled, ToggleProjectorPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
