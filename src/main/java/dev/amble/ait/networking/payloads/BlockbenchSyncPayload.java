package dev.amble.ait.networking.payloads;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dev.amble.ait.AITMod;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record BlockbenchSyncPayload(Map<String, List<String>> files) implements CustomPayload {

    public static final CustomPayload.Id<BlockbenchSyncPayload> ID = new CustomPayload.Id<>(AITMod.id("blockbench_sync"));
    public static final PacketCodec<RegistryByteBuf, BlockbenchSyncPayload> CODEC = PacketCodec.tuple(PacketCodecs.map(HashMap::new, PacketCodecs.STRING, PacketCodecs.STRING.collect(PacketCodecs.toList())), BlockbenchSyncPayload::files, BlockbenchSyncPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}