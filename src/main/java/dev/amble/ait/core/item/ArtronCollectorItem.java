package dev.amble.ait.core.item;

import java.util.List;
import java.util.UUID;

import dev.amble.ait.core.blockentities.ConsoleBlockEntity;
import dev.amble.ait.core.blockentities.ExteriorBlockEntity;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ArtronCollectorItem extends Item {
    public static final String AU_LEVEL = "au_level";
    public static final String UUID_KEY = "uuid";
    public static final Integer COLLECTOR_MAX_FUEL = 1500;

    public ArtronCollectorItem(Settings settings) {
        super(settings);
    }

    @Override
    public ItemStack getDefaultStack() {
        ItemStack stack = new ItemStack(this);
        NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, nbt -> nbt.putDouble(AU_LEVEL, 0));
        return super.getDefaultStack();
    }

    public static UUID getUuid(ItemStack stack) {
        NbtCompound nbt = stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt();

        if (nbt.contains(UUID_KEY))
            return nbt.getUuid(UUID_KEY);
        UUID uuid = UUID.randomUUID();
        NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, data -> data.putUuid(UUID_KEY, uuid));
        return uuid;
    }

    public static double getFuel(ItemStack stack) {
        NbtCompound nbt = stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt();

        if (nbt.contains(AU_LEVEL))
            return nbt.getDouble(AU_LEVEL);
        setFuel(stack, 0);
        return 0d;
    }

    private static void setFuel(ItemStack stack, double fuel) {
        NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, nbt -> nbt.putDouble(AU_LEVEL, fuel));
    }

    public static double addFuel(ItemStack stack, double fuel) {
        double currentFuel = getFuel(stack);
        setFuel(stack, getFuel(stack) <= COLLECTOR_MAX_FUEL ? getFuel(stack) + fuel : COLLECTOR_MAX_FUEL);
        if (getFuel(stack) > COLLECTOR_MAX_FUEL)
            setFuel(stack, COLLECTOR_MAX_FUEL);
        if (getFuel(stack) == COLLECTOR_MAX_FUEL)
            return fuel - (COLLECTOR_MAX_FUEL - currentFuel);
        return 0;
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        PlayerEntity player = context.getPlayer();
        World world = context.getWorld();
        BlockPos clickedPos = context.getBlockPos();
        ItemStack cellItemStack = context.getStack();

        if (world.isClient())
            return ActionResult.SUCCESS;

        if (player.isSneaking()) {
            if (world.getBlockEntity(clickedPos) instanceof ExteriorBlockEntity exterior) {
                if (exterior.tardis().isEmpty())
                    return ActionResult.FAIL;

                double residual = exterior.tardis().get().addFuel(getFuel(cellItemStack));
                setFuel(cellItemStack, residual);
                return ActionResult.CONSUME;
            } else if (world.getBlockEntity(clickedPos) instanceof ConsoleBlockEntity console) {
                if (console.tardis().isEmpty())
                    return ActionResult.FAIL;

                double residual = console.tardis().get().addFuel(getFuel(cellItemStack));
                setFuel(cellItemStack, residual);
                return ActionResult.CONSUME;
            }
            return ActionResult.FAIL;
        }

        return ActionResult.FAIL;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        NbtCompound tag = stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt();
        String text = tag.contains(AU_LEVEL) ? "" + tag.getDouble(AU_LEVEL) : "0.0";
        tooltip.add(Text.literal(text + " / " + COLLECTOR_MAX_FUEL + ".0").formatted(Formatting.BLUE));
    }
}
