package dev.amble.ait.networking.payloads;

import java.util.UUID;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.tardis.util.TardisUtil;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Uuids;

public record PhasePayload(UUID tardis) implements CustomPayload {

    public static final CustomPayload.Id<PhasePayload> ID = new CustomPayload.Id<>(AITMod.id("phase"));
    public static final PacketCodec<RegistryByteBuf, PhasePayload> CODEC = PacketCodec.tuple(Uuids.PACKET_CODEC, PhasePayload::tardis, PhasePayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
