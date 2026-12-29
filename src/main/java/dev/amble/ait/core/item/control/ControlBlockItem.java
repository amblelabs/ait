package dev.amble.ait.core.item.control;

import java.util.List;
import java.util.Optional;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.tooltip.TooltipType;
import org.jetbrains.annotations.Nullable;

import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public abstract class ControlBlockItem extends BlockItem {
    public static final String CONTROL_ID_KEY = "controlId";
    public static final String CONSOLE_TYPE_ID_KEY = "consoleTypeId";

    protected ControlBlockItem(Block block, Settings settings) {
        super(block, settings);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        findControlId(stack).ifPresent(s -> tooltip.add(Text.translatable(s.toTranslationKey("control")).formatted(Formatting.AQUA)));
        super.appendTooltip(stack, context, tooltip, type);
    }

    public static Optional<Identifier> findControlId(ItemStack stack) {
        NbtCompound nbt = stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt();

        if (!nbt.contains(CONTROL_ID_KEY))
            return Optional.empty();

        return Optional.of(Identifier.of(nbt.getString(CONTROL_ID_KEY)));
    }

    public static Optional<Identifier> findConsoleTypeId(ItemStack stack) {
        NbtCompound nbt = stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt();

        if (!nbt.contains(CONSOLE_TYPE_ID_KEY))
            return Optional.empty();

        return Optional.of(Identifier.of(nbt.getString(CONSOLE_TYPE_ID_KEY)));
    }
}
