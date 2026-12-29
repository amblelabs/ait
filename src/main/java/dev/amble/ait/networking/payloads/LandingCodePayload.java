package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.tardis.util.TardisUtil;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.math.BlockPos;

public record LandingCodePayload(BlockPos pos, String code) implements CustomPayload {

    public static final Id<LandingCodePayload> ID = new Id<>(AITMod.id("region_landing_code"));
    public static final PacketCodec<RegistryByteBuf, LandingCodePayload> CODEC = PacketCodec.tuple(BlockPos.PACKET_CODEC, LandingCodePayload::pos, PacketCodecs.STRING, LandingCodePayload::code, LandingCodePayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
