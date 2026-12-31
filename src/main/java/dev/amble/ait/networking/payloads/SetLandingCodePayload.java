package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.tardis.handler.LandingPadHandler;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Uuids;

import java.util.UUID;

public record SetLandingCodePayload(UUID tardis, String code) implements TardisPayload {

    public static final Id<SetLandingCodePayload> ID = new Id<>(AITMod.id("landing_code"));
    public static final PacketCodec<RegistryByteBuf, SetLandingCodePayload> CODEC = PacketCodec.tuple(Uuids.PACKET_CODEC, SetLandingCodePayload::tardis, PacketCodecs.STRING, SetLandingCodePayload::code, SetLandingCodePayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}