package dev.amble.ait.core.item;

import java.util.List;

import dev.amble.ait.core.AITItems;
import dev.amble.ait.core.tardis.handler.StatsHandler;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class TardisMatrixItem extends Item {
    public TardisMatrixItem(Settings settings) {
        super(settings);
    }

    public static ItemStack randomize() {
        ItemStack stack = new ItemStack(AITItems.TARDIS_MATRIX);
        NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, nbt -> {
            nbt.putInt("r", (int) (Math.random() * 256));
            nbt.putInt("g", (int) (Math.random() * 256));
            nbt.putInt("b", (int) (Math.random() * 256));
            nbt.putString("name", StatsHandler.getRandomName());
        });
        return stack;
    }

    public int getColor(ItemStack stack) {
        NbtCompound nbt = getData(stack);

        if (!nbt.contains("r") && !nbt.contains("g") && !nbt.contains("b"))
            return 0xFFFFFFFF;

        int r = nbt.getInt("r") & 0xFF;
        int g = nbt.getInt("g") & 0xFF;
        int b = nbt.getInt("b") & 0xFF;

        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    public static int colorToInt(int r, int g, int b) {
        return r << 16 | g << 8 | b;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);

        int color = getColor(stack);

        tooltip.add(Text.translatable("tooltip.ait.tardis_matrix.name", getData(stack).getString("name"))
                .formatted(Formatting.BLUE));
        tooltip.add(Text.literal(String.format("#%06X", color))
                .formatted(Formatting.GRAY));
    }

    private static NbtCompound getData(ItemStack stack) {
        return stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt();
    }
}