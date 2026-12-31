package dev.amble.ait.networking.payloads;

import java.util.UUID;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.tardis.comms.TardisComms;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Uuids;

public record CommsDialPayload(UUID tardis, String number) implements TardisPayload {

    public static final Id<CommsDialPayload> ID = new Id<>(AITMod.id("comms_dial"));

    public static final PacketCodec<RegistryByteBuf, CommsDialPayload> CODEC = PacketCodec.tuple(
            Uuids.PACKET_CODEC, CommsDialPayload::tardis,
            PacketCodecs.string(32), CommsDialPayload::number,
            CommsDialPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
