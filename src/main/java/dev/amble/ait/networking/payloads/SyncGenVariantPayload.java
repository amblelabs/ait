package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.blockentities.ConsoleGeneratorBlockEntity;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public record SyncGenVariantPayload(Identifier variant, BlockPos pos) implements CustomPayload {

    public static final Id<SyncGenVariantPayload> ID = new Id<>(AITMod.id("sync_gen_variant"));
    public static final PacketCodec<RegistryByteBuf, SyncGenVariantPayload> CODEC = PacketCodec.tuple(Identifier.PACKET_CODEC, SyncGenVariantPayload::variant, BlockPos.PACKET_CODEC, SyncGenVariantPayload::pos, SyncGenVariantPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}