package dev.amble.ait.api;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

public interface ArtronHolderItem {
    String FUEL_KEY = "fuel";

    default double getCurrentFuel(ItemStack stack) {
        NbtCompound nbt = stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt();
        return nbt.getDouble(this.getFuelKey());
    }

    default void setCurrentFuel(double var, ItemStack stack) {
        NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack,
                nbt -> nbt.putDouble(this.getFuelKey(), Math.max(0, var)));
    }

    default double addFuel(double val, ItemStack stack) {
        double total = this.getCurrentFuel(stack) + val;
        double max = this.getMaxFuel(stack);

        this.setCurrentFuel(Math.min(total, max), stack);
        return Math.max(0, total - max);
    }

    default void removeFuel(double var, ItemStack stack) {
        this.setCurrentFuel(this.getCurrentFuel(stack) - var, stack);
    }

    double getMaxFuel(ItemStack stack);

    default boolean isOutOfFuel(ItemStack stack) {
        return this.getCurrentFuel(stack) <= 0;
    }

    default boolean hasMaxFuel(ItemStack stack) {
        return this.getCurrentFuel(stack) >= this.getMaxFuel(stack);
    }

    default String getFuelKey() {
        return FUEL_KEY;
    }
}