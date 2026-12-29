package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.tardis.handler.travel.TravelHandlerBase;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Uuids;

import java.util.UUID;

public record LeaveBehindPayload(UUID tardis, boolean leaveBehind) implements TardisPayload {

    public static final Id<LeaveBehindPayload> ID = new Id<>(AITMod.id("leave_behind"));

    public static final PacketCodec<RegistryByteBuf, LeaveBehindPayload> CODEC =
            PacketCodec.tuple(
                    Uuids.PACKET_CODEC, LeaveBehindPayload::tardis,
                    PacketCodecs.BOOL, LeaveBehindPayload::leaveBehind,
                    LeaveBehindPayload::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}