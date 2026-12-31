package dev.amble.ait.networking.payloads;

import java.util.UUID;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.tardis.comms.TardisComms;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Uuids;

public record CommsRequestPayload(UUID tardis) implements TardisPayload {

    public static final Id<CommsRequestPayload> ID = new Id<>(AITMod.id("comms_request"));

    public static final PacketCodec<RegistryByteBuf, CommsRequestPayload> CODEC = PacketCodec.tuple(
            Uuids.PACKET_CODEC, CommsRequestPayload::tardis,
            CommsRequestPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
