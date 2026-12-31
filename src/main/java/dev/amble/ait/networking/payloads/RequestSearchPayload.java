package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;
import dev.amble.ait.client.screens.AstralMapScreen;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public record RequestSearchPayload(Identifier target, AstralMapScreen.Category category, BlockPos pos) implements CustomPayload {

    public static final CustomPayload.Id<RequestSearchPayload> ID = new CustomPayload.Id<>(AITMod.id("c2s/request_search"));
    public static final PacketCodec<PacketByteBuf, RequestSearchPayload> CODEC = PacketCodec.of((payload, buf) -> {
        buf.writeIdentifier(payload.target);
        buf.writeEnumConstant(payload.category);
        buf.writeBlockPos(payload.pos);
        }, buf -> new RequestSearchPayload(buf.readIdentifier(), buf.readEnumConstant(AstralMapScreen.Category.class), buf.readBlockPos()));

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}