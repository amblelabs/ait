package dev.amble.ait.module.planet.core.item;

import java.util.List;

import dev.amble.ait.core.item.RenderableArmorItem;
import dev.amble.ait.core.world.TardisServerWorld;
import dev.amble.ait.module.planet.core.space.planet.Planet;
import dev.amble.ait.module.planet.core.space.planet.PlanetRegistry;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.Entity;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

public class SpacesuitItem extends RenderableArmorItem {
    public static final String OXYGEN_KEY = "oxygen";
    public static final double MAX_OXYGEN = 5.2D;

    public SpacesuitItem(RegistryEntry<ArmorMaterial> material, Type type, Settings settings, boolean hasCustomRendering) {
        super(material, type, settings, hasCustomRendering);
    }

    private static double getOxygen(ItemStack stack) {
        return stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt().getDouble(OXYGEN_KEY);
    }

    private static void setOxygen(ItemStack stack, double amount) {
        NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, nbt -> nbt.putDouble(OXYGEN_KEY, amount));
    }

    @Override
    public ItemStack getDefaultStack() {
        ItemStack stack = super.getDefaultStack();
        if (this.type == Type.CHESTPLATE) setOxygen(stack, MAX_OXYGEN);
        return stack;
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (this.type != Type.CHESTPLATE || world.getServer() == null) return;
        if (world.getServer().getTicks() % 20 != 0) return;

        Planet planet = PlanetRegistry.getInstance().get(world);
        double oxygen = getOxygen(stack);

        if (TardisServerWorld.isTardisDimension(world) || (planet != null && planet.hasOxygen())) {
            setOxygen(stack, Math.min(MAX_OXYGEN, oxygen + 0.2D));
        } else if (oxygen > 0.0D) {
            setOxygen(stack, Math.max(0.0D, oxygen - 0.0035D));
        }
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);
        if (this.type != Type.CHESTPLATE) return;

        String oxygen = String.format("%.1f", getOxygen(stack)) + "L / " + MAX_OXYGEN + "L";
        tooltip.add(Text.translatable("message.ait.oxygen", oxygen).formatted(Formatting.BOLD, Formatting.BLUE));
    }
}