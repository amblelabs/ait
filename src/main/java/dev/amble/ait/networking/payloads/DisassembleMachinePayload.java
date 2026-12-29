package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.item.part.MachineItem;

import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record DisassembleMachinePayload(ItemStack stack) implements CustomPayload {

    public static final Id<DisassembleMachinePayload> ID = new Id<>(AITMod.id("machine_disassemble"));
    public static final PacketCodec<RegistryByteBuf, DisassembleMachinePayload> CODEC = PacketCodec.tuple(ItemStack.OPTIONAL_PACKET_CODEC, DisassembleMachinePayload::stack, DisassembleMachinePayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
