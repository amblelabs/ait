package dev.amble.ait.networking.payloads;

import java.util.UUID;

import dev.amble.ait.AITMod;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

public record SetHumPayload(UUID tardis, Identifier id) implements TardisPayload {

    public static final CustomPayload.Id<SetHumPayload> ID = new CustomPayload.Id<>(AITMod.id("receive_hum"));
    public static final PacketCodec<RegistryByteBuf, SetHumPayload> CODEC = PacketCodec.tuple(Uuids.PACKET_CODEC, SetHumPayload::tardis, Identifier.PACKET_CODEC, SetHumPayload::id, SetHumPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}