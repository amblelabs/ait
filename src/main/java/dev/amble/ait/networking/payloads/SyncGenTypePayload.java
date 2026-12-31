package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.blockentities.ConsoleGeneratorBlockEntity;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public record SyncGenTypePayload(Identifier type, BlockPos pos) implements CustomPayload {

    public static final Id<SyncGenTypePayload> ID = new Id<>(AITMod.id("sync_gen_type"));
    public static final PacketCodec<RegistryByteBuf, SyncGenTypePayload> CODEC = PacketCodec.tuple(Identifier.PACKET_CODEC, SyncGenTypePayload::type, BlockPos.PACKET_CODEC, SyncGenTypePayload::pos, SyncGenTypePayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}