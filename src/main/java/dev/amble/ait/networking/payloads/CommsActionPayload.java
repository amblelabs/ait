package dev.amble.ait.networking.payloads;

import java.util.Optional;
import java.util.UUID;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.tardis.comms.TardisComms;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Uuids;

public record CommsActionPayload(UUID tardis, TardisComms.Action action, Optional<UUID> argument) implements TardisPayload {

    public static final Id<CommsActionPayload> ID = new Id<>(AITMod.id("comms_action"));

    public static final PacketCodec<RegistryByteBuf, CommsActionPayload> CODEC = PacketCodec.tuple(
            Uuids.PACKET_CODEC, CommsActionPayload::tardis,
            PacketCodecs.indexed(i -> TardisComms.Action.values()[i], TardisComms.Action::ordinal), CommsActionPayload::action,
            PacketCodecs.optional(Uuids.PACKET_CODEC), CommsActionPayload::argument,
            CommsActionPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
