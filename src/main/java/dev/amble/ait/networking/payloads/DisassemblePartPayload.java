package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.item.component.AbstractTardisPart;

import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record DisassemblePartPayload(ItemStack stack) implements CustomPayload {

    public static final Id<DisassemblePartPayload> ID = new Id<>(AITMod.id("part_disassemble"));
    public static final PacketCodec<RegistryByteBuf, DisassemblePartPayload> CODEC = PacketCodec.tuple(ItemStack.OPTIONAL_PACKET_CODEC, DisassemblePartPayload::stack, DisassemblePartPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
