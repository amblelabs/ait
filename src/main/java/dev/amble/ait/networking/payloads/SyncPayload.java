package dev.amble.ait.networking.payloads;

import java.util.List;

import dev.amble.ait.AITMod;
import dev.amble.ait.data.datapack.DatapackConsole;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record SyncPayload(List<DatapackConsole.SimpleType> types) implements CustomPayload {

    public static final CustomPayload.Id<SyncPayload> ID = new CustomPayload.Id<>(AITMod.id("sync_console_type"));
    public static final PacketCodec<RegistryByteBuf, SyncPayload> CODEC = PacketCodecs.registryCodec(DatapackConsole.SimpleType.CODEC).collect(PacketCodecs.toList()).xmap(SyncPayload::new, SyncPayload::types);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}