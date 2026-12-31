package dev.amble.ait.networking.payloads;

import java.util.UUID;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.tardis.manager.ServerTardisManager;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

public record ChangeExteriorPayload(UUID tardis, boolean variantChange, Identifier variant) implements TardisPayload {

    public static final CustomPayload.Id<ChangeExteriorPayload> ID = new CustomPayload.Id<>(AITMod.id("change_exterior"));
    public static final PacketCodec<RegistryByteBuf, ChangeExteriorPayload> CODEC = PacketCodec.tuple(Uuids.PACKET_CODEC, ChangeExteriorPayload::tardis, PacketCodecs.BOOL, ChangeExteriorPayload::variantChange, Identifier.PACKET_CODEC, ChangeExteriorPayload::variant, ChangeExteriorPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}