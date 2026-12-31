package dev.amble.ait.networking.payloads;

import java.util.UUID;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.tardis.TardisDesktop;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Uuids;
import net.minecraft.util.math.BlockPos;

public record CacheConsolePayload(UUID tardis, BlockPos console) implements TardisPayload {

    public static final CustomPayload.Id<CacheConsolePayload> ID = new CustomPayload.Id<>(AITMod.id("cache_console"));
    public static final PacketCodec<RegistryByteBuf, CacheConsolePayload> CODEC = PacketCodec.tuple(Uuids.PACKET_CODEC, CacheConsolePayload::tardis, BlockPos.PACKET_CODEC, CacheConsolePayload::console, CacheConsolePayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}