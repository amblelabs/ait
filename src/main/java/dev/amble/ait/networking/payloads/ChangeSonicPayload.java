package dev.amble.ait.networking.payloads;

import java.util.UUID;

import dev.amble.ait.AITMod;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;
import net.minecraft.util.math.BlockPos;

public record ChangeSonicPayload(UUID tardis, Identifier id, BlockPos pos) implements TardisPayload {

    public static final CustomPayload.Id<ChangeSonicPayload> ID = new CustomPayload.Id<>(AITMod.id("change_sonic"));
    public static final PacketCodec<RegistryByteBuf, ChangeSonicPayload> CODEC = PacketCodec.tuple(Uuids.PACKET_CODEC, ChangeSonicPayload::tardis, Identifier.PACKET_CODEC, ChangeSonicPayload::id, BlockPos.PACKET_CODEC, ChangeSonicPayload::pos, ChangeSonicPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}