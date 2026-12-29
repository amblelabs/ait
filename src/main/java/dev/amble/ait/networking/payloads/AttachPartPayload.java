package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.item.component.AbstractTardisPart;

import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record AttachPartPayload(ItemStack machine, Identifier link) implements CustomPayload {

    public static final CustomPayload.Id<AttachPartPayload> ID = new CustomPayload.Id<>(AITMod.id("link_attach"));
    public static final PacketCodec<RegistryByteBuf, AttachPartPayload> CODEC = PacketCodec.tuple(ItemStack.OPTIONAL_PACKET_CODEC, AttachPartPayload::machine, Identifier.PACKET_CODEC, AttachPartPayload::link, AttachPartPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}