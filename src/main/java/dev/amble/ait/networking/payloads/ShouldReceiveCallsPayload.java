package dev.amble.ait.networking.payloads;

import java.util.UUID;

import dev.amble.ait.AITMod;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Uuids;

public record ShouldReceiveCallsPayload(UUID tardis, boolean value) implements TardisPayload {

    public static final CustomPayload.Id<ShouldReceiveCallsPayload> ID = new CustomPayload.Id<>(AITMod.id("should_receive_calls"));
    public static final PacketCodec<RegistryByteBuf, ShouldReceiveCallsPayload> CODEC = PacketCodec.tuple(Uuids.PACKET_CODEC, ShouldReceiveCallsPayload::tardis, PacketCodecs.BOOL, ShouldReceiveCallsPayload::value, ShouldReceiveCallsPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}