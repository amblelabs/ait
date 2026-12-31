package dev.amble.ait.module.gun.core.item;

import java.util.List;

import dev.amble.ait.api.ArtronHolderItem;
import dev.amble.ait.core.item.ZeitonShardItem;
import dev.amble.ait.module.gun.core.entity.GunEntityTypes;
import dev.amble.ait.module.gun.core.entity.StaserBoltEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.util.ClickType;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

public class StaserBoltMagazine extends Item implements ArtronHolderItem {
    public StaserBoltMagazine(Settings settings) {
        super(settings);
    }

    public static final double MAX_FUEL = 64;

    public PersistentProjectileEntity createStaserbolt(World world, ItemStack stack, LivingEntity shooter) {
        StaserBoltEntity staserBoltEntity = new StaserBoltEntity(GunEntityTypes.STASER_BOLT_ENTITY_TYPE, world);
        return staserBoltEntity.createFromConstructor(world, shooter);
    }

    @Override
    public ItemStack getDefaultStack() {
        ItemStack stack = new ItemStack(this);
        NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, nbt -> nbt.putDouble(FUEL_KEY, MAX_FUEL));
        return stack;
    }

    @Override
    public boolean onClicked(ItemStack stack, ItemStack otherStack, Slot slot, ClickType clickType, PlayerEntity player, StackReference cursorStackReference) {
        if (otherStack.getItem() instanceof ZeitonShardItem) {
            int shardCount = otherStack.getCount();
            if (stack.getItem() instanceof StaserBoltMagazine mag) {
                double ammo = mag.getCurrentFuel(stack);
                if (clickType == ClickType.RIGHT && mag.getCurrentFuel(stack) < mag.getMaxFuel(stack)) {
                    int residual = (int) Math.min(shardCount, Math.ceil(MAX_FUEL - ammo));
                    mag.setCurrentFuel(Math.min(MAX_FUEL, ammo + shardCount), stack);
                    otherStack.decrement(residual);
                    return true;
                }
            }
        }
        return super.onClicked(stack, otherStack, slot, clickType, player, cursorStackReference);
    }

    @Override
    public void onCraftByPlayer(ItemStack stack, World world, PlayerEntity player) {
        super.onCraftByPlayer(stack, world, player);
        NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, nbt -> nbt.putDouble(FUEL_KEY, 0));
    }

    @Override
    public double getMaxFuel(ItemStack stack) {
        return MAX_FUEL;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        int currentFuel = (int) Math.round(this.getCurrentFuel(stack));
        Formatting fuelColor = currentFuel > (MAX_FUEL / 4) ? Formatting.GREEN : Formatting.RED;

        tooltip.add(Text.translatable("message.ait.artron_units", currentFuel)
                .formatted(fuelColor)
                .append(Text.literal(" / ").formatted(Formatting.GRAY))
                .append(Text.literal(String.valueOf(MAX_FUEL)).formatted(Formatting.GRAY)));

        super.appendTooltip(stack, context, tooltip, type);
    }
}
