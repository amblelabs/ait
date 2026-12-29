package dev.amble.ait.networking.payloads;

import java.util.UUID;

import dev.amble.ait.AITMod;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Uuids;
import net.minecraft.util.math.BlockPos;

public record OpenConsoleScreenPayload(int screen, UUID tardis, BlockPos console) implements CustomPayload {

    public static final Id<OpenConsoleScreenPayload> ID = new Id<>(AITMod.id("open_screen_console"));
    public static final PacketCodec<RegistryByteBuf, OpenConsoleScreenPayload> CODEC = PacketCodec.tuple(PacketCodecs.INTEGER, OpenConsoleScreenPayload::screen, Uuids.PACKET_CODEC, OpenConsoleScreenPayload::tardis, BlockPos.PACKET_CODEC, OpenConsoleScreenPayload::console, OpenConsoleScreenPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
