package dev.amble.ait.core.item;

import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.item.ItemStack;

public class WaypointItem extends AbstractCoordinateModifierItem {

    public static final int DEFAULT_COLOR = 0xFFFFFFFF;

    public WaypointItem(Settings settings) {
        super(settings);
    }

    public int getColor(ItemStack stack) {
        return DyedColorComponent.getColor(stack, DEFAULT_COLOR);
    }
}