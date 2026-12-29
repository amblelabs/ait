package dev.amble.ait.networking.payloads;

import java.util.UUID;

import dev.amble.ait.AITMod;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

public record FlightSoundPayload(UUID tardis, Identifier id) implements TardisPayload {

    public static final CustomPayload.Id<FlightSoundPayload> ID = new CustomPayload.Id<>(AITMod.id("set_flight_sound"));
    public static final PacketCodec<RegistryByteBuf, FlightSoundPayload> CODEC = PacketCodec.tuple(Uuids.PACKET_CODEC, FlightSoundPayload::tardis, Identifier.PACKET_CODEC, FlightSoundPayload::id, FlightSoundPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}