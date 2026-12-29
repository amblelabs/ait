package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.UUID;

public record ChangeDesktopPayload(UUID tardis, Identifier variant) implements TardisPayload {

    public static final Id<ChangeDesktopPayload> ID = new Id<>(AITMod.id("change_desktop"));
    public static final PacketCodec<RegistryByteBuf, ChangeDesktopPayload> CODEC = PacketCodec.tuple(Uuids.PACKET_CODEC, ChangeDesktopPayload::tardis, Identifier.PACKET_CODEC, ChangeDesktopPayload::variant, ChangeDesktopPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}