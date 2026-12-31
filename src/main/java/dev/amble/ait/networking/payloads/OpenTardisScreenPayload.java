package dev.amble.ait.networking.payloads;

import java.util.UUID;

import dev.amble.ait.AITMod;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Uuids;

public record OpenTardisScreenPayload(int screen, UUID tardis) implements CustomPayload {

    public static final Id<OpenTardisScreenPayload> ID = new Id<>(AITMod.id("open_screen_tardis"));
    public static final PacketCodec<RegistryByteBuf, OpenTardisScreenPayload> CODEC = PacketCodec.tuple(PacketCodecs.INTEGER, OpenTardisScreenPayload::screen, Uuids.PACKET_CODEC, OpenTardisScreenPayload::tardis, OpenTardisScreenPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
