package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.tardis.handler.travel.TravelHandler;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Uuids;

import java.util.UUID;

public record CancelDematSoundPayload(UUID tardis) implements CustomPayload {

    public static final Id<CancelDematSoundPayload> ID = new Id<>(AITMod.id("cancel_demat_sound"));
    public static final PacketCodec<RegistryByteBuf, CancelDematSoundPayload> CODEC = PacketCodec.tuple(Uuids.PACKET_CODEC, CancelDematSoundPayload::tardis, CancelDematSoundPayload::new);

    @Override public Id<? extends CustomPayload> getId() { return ID; }
}