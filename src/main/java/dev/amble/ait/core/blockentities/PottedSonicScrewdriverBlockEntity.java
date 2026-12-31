package dev.amble.ait.core.blockentities;

import java.util.ArrayList;
import java.util.List;

import dev.amble.ait.core.AITBlockEntityTypes;
import dev.amble.ait.core.blocks.PottedSonicScrewdriverBlock;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;

public class PottedSonicScrewdriverBlockEntity extends BlockEntity {

    private final List<ItemStack> sonics = new ArrayList<>();

    public PottedSonicScrewdriverBlockEntity(BlockPos pos, BlockState state) {
        super(AITBlockEntityTypes.POTTED_SONIC_SCREWDRIVER_BLOCK_ENTITY_TYPE, pos, state);
    }

    public List<ItemStack> getSonics() {
        return this.sonics;
    }

    public int count() {
        return this.sonics.size();
    }

    public boolean isFull() {
        return this.sonics.size() >= PottedSonicScrewdriverBlock.MAX_SONICS;
    }

    public void addSonic(ItemStack stack) {
        if (this.isFull())
            return;

        this.sonics.add(stack.copyWithCount(1));
        this.sync();
    }

    public ItemStack removeLast() {
        if (this.sonics.isEmpty())
            return ItemStack.EMPTY;

        ItemStack removed = this.sonics.remove(this.sonics.size() - 1);
        this.sync();
        return removed;
    }

    private void sync() {
        this.markDirty();
        if (this.world != null && !this.world.isClient)
            this.world.updateListeners(this.pos, this.getCachedState(), this.getCachedState(), net.minecraft.block.Block.NOTIFY_ALL);
    }

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        super.writeNbt(nbt, registries);

        NbtList list = new NbtList();
        for (ItemStack stack : this.sonics)
            list.add(stack.encode(registries));

        nbt.put("Sonics", list);
    }

    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        super.readNbt(nbt, registries);

        this.sonics.clear();
        NbtList list = nbt.getList("Sonics", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < list.size() && this.sonics.size() < PottedSonicScrewdriverBlock.MAX_SONICS; i++) {
            ItemStack.fromNbt(registries, list.getCompound(i))
                    .ifPresent(stack -> this.sonics.add(stack.copyWithCount(1)));
        }
    }

    @Override
    public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup registries) {
        return this.createNbt(registries);
    }


    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }
}
