package dev.amble.ait.core.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Position;
import net.minecraft.world.World;

public class StackUtil {

    public static final Identifier AIR_ID = Registries.ITEM.getId(Items.AIR);
    public static final String AIR_STR_ID = AIR_ID.toString();

    public static boolean equals(Collection<ItemStack> as, Collection<ItemStack> bs) {
        if (as.size() != bs.size())
            return false;

        for (ItemStack a : as) {
            boolean found = false;

            for (ItemStack b : bs) {
                if (ItemStack.areItemsEqual(a, b)) {
                    found = true;
                    break;
                }
            }

            if (!found)
                return false;
        }

        return true;
    }

    public static <T extends Collection<ItemStack>> T copy(T t, Supplier<T> supplier) {
        T copy = supplier.get();

        for (ItemStack stack : t) {
            copy.add(stack.copy());
        }

        return copy;
    }

    public static void spawn(World world, Position pos, ItemStack stack) {
        world.spawnEntity(new ItemEntity(world, pos.getX(), pos.getY(), pos.getZ(), stack));
    }

    public static void spawn(World world, BlockPos pos, ItemStack stack) {
        spawn(world, pos.toCenterPos(), stack);
    }

    public static void playBreak(PlayerEntity player) {
        player.playSound(SoundEvents.ENTITY_ITEM_BREAK, 0.8F, 0.8F + player.getWorld().getRandom().nextFloat() * 0.4F);
    }

    public static void scatter(World world, Position pos, Collection<ItemStack> stacks) {
        for (ItemStack stack : stacks) {
            ItemScatterer.spawn(world, pos.getX(), pos.getY(), pos.getZ(), stack);
        }
    }

    public static void scatter(World world, BlockPos pos, Collection<ItemStack> stacks) {
        scatter(world, pos.toCenterPos(), stacks);
    }

    public static NbtCompound writeUnordered(NbtCompound nbt, Collection<ItemStack> stacks, RegistryWrapper.WrapperLookup lookup) {
        NbtList nbtList = new NbtList();

        for (ItemStack stack : stacks) {
            if (stack == null || stack.isEmpty())
                continue;

            nbtList.add(stack.encode(lookup));
        }

        if (!nbtList.isEmpty())
            nbt.put("Items", nbtList);

        return nbt;
    }

    public static NbtCompound write(NbtCompound nbt, List<ItemStack> stacks, RegistryWrapper.WrapperLookup lookup) {
        NbtList nbtList = new NbtList();

        for (int i = 0; i < stacks.size(); i++) {
            ItemStack stack = stacks.get(i);

            if (stack == null || stack.isEmpty())
                continue;

            NbtCompound slot = new NbtCompound();
            slot.putByte("Slot", (byte) i);
            nbtList.add(stack.encode(lookup, slot));
        }

        if (!nbtList.isEmpty())
            nbt.put("Items", nbtList);

        return nbt;
    }

    public static NbtCompound write(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup, ItemStack... stacks) {
        return write(nbt, Arrays.asList(stacks), lookup);
    }

    public static void read(NbtCompound nbt, List<ItemStack> stacks, RegistryWrapper.WrapperLookup lookup) {
        NbtList nbtList = nbt.getList("Items", 10);

        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound compound = nbtList.getCompound(i);
            int slot = compound.getByte("Slot") & 255;

            if (slot < stacks.size())
                stacks.set(slot, ItemStack.fromNbtOrEmpty(lookup, compound));
        }
    }

    public static ItemStack[] read(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        NbtList nbtList = nbt.getList("Items", 10);
        ItemStack[] stacks = new ItemStack[nbtList.size()];

        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound compound = nbtList.getCompound(i);
            int slot = compound.getByte("Slot") & 255;

            if (slot < stacks.length)
                stacks[slot] = ItemStack.fromNbtOrEmpty(lookup, compound);
        }

        return stacks;
    }

    public static void readUnordered(NbtCompound nbt, Collection<ItemStack> stacks, RegistryWrapper.WrapperLookup lookup) {
        NbtList nbtList = nbt.getList("Items", 10);

        for (int i = 0; i < nbtList.size(); i++) {
            ItemStack.fromNbt(lookup, nbtList.getCompound(i)).ifPresent(stacks::add);
        }
    }

    public static void write(NbtCompound nbt, String key, Item item) {
        Identifier identifier = item != null ? Registries.ITEM.getId(item) : null;
        nbt.putString(key, identifier == null ? AIR_STR_ID : identifier.toString());
    }

    public static Item readItem(NbtCompound nbt, String key) {
        String raw = nbt.getString(key);

        if (raw.isEmpty())
            return null;

        return Registries.ITEM.get(Identifier.of(raw));
    }

    public static Item readItemNonNull(NbtCompound nbt, String key) {
        Item result = readItem(nbt, key);
        return result != null ? result : Items.AIR;
    }

    public static ItemStack take(ItemStack other, int amount) {
        ItemStack result = other.copyWithCount(amount);
        other.decrement(amount);

        return result;
    }

    public static ItemStack take(ItemStack other) {
        return take(other, 1);
    }

    public static ItemStack air() {
        return new ItemStack(Items.AIR);
    }

    public static void writeItem(PacketByteBuf buf, Item item) {
        buf.writeIdentifier(Registries.ITEM.getId(item));
    }

    public static Item readItem(PacketByteBuf buf) {
        return Registries.ITEM.get(buf.readIdentifier());
    }


    public static ItemStack orAir(ItemStack stack) {
        return stack == null ? air() : stack;
    }

    public static Item orAir(Item item) {
        return item == null ? Items.AIR : item;
    }

    public static List<ItemStack> cloneList(List<ItemStack> list) {
        List<ItemStack> clone = new ArrayList<>(list.size());
        for (ItemStack item : list) clone.add(item.copy());
        return clone;
    }
}
