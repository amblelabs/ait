package dev.amble.ait.networking.payloads;

import java.util.UUID;

import dev.amble.ait.AITMod;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

public record VortexPayload(UUID tardis, Identifier id) implements TardisPayload {

    public static final CustomPayload.Id<VortexPayload> ID = new CustomPayload.Id<>(AITMod.id("set_vortex"));
    public static final PacketCodec<RegistryByteBuf, VortexPayload> CODEC = PacketCodec.tuple(Uuids.PACKET_CODEC, VortexPayload::tardis, Identifier.PACKET_CODEC, VortexPayload::id, VortexPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}