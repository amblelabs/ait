package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.item.component.AbstractTardisPart;
import dev.amble.ait.core.item.link.AbstractLinkItem;

import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record UnattachPartPayload(ItemStack machine, AbstractLinkItem.Type link) implements CustomPayload {

    public static final CustomPayload.Id<UnattachPartPayload> ID = new CustomPayload.Id<>(AITMod.id("link_unattach"));
    public static final PacketCodec<RegistryByteBuf, UnattachPartPayload> CODEC = PacketCodec.tuple(ItemStack.OPTIONAL_PACKET_CODEC, UnattachPartPayload::machine, PacketCodecs.indexed(i -> AbstractLinkItem.Type.values()[i], AbstractLinkItem.Type::ordinal), UnattachPartPayload::link, UnattachPartPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}