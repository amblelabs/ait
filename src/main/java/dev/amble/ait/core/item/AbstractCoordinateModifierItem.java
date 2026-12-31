package dev.amble.ait.core.item;

import static dev.amble.ait.client.util.TooltipUtil.addShiftHiddenTooltip;

import java.util.List;

import dev.amble.ait.core.AITItems;
import dev.amble.ait.core.tardis.control.impl.DirectionControl;
import dev.amble.ait.core.util.WorldUtil;
import dev.amble.ait.core.world.TardisServerWorld;
import dev.amble.ait.data.Waypoint;
import dev.amble.lib.data.CachedDirectedGlobalPos;
import dev.amble.lib.data.DirectedGlobalPos;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKey;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

// Abstract out the WaypointItem code so if we make anything in future needing coordinate modification we can reuse it - Loqor
public abstract class AbstractCoordinateModifierItem extends Item {

    public static final String POS_KEY = "pos";

    public AbstractCoordinateModifierItem(Settings settings) {
        super(settings);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);

        addShiftHiddenTooltip(stack, tooltip, tooltips -> {
            NbtCompound main = getData(stack);

            if (!main.contains(POS_KEY))
                return;

            DirectedGlobalPos globalPos = DirectedGlobalPos.fromNbt(main.getCompound(POS_KEY));

            BlockPos pos = globalPos.getPos();
            String dir = DirectionControl.rotationToDirection(globalPos.getRotation());
            RegistryKey<World> dimension = globalPos.getDimension();

            tooltips.add(Text.translatable("waypoint.position.tooltip")
                    .append(Text.literal(" > " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ()))
                    .formatted(Formatting.BLUE));

            tooltips.add(Text.translatable("waypoint.direction.tooltip")
                    .append(Text.literal(" > " + dir.toUpperCase()))
                    .formatted(Formatting.BLUE));

            tooltips.add(Text.translatable("waypoint.dimension.tooltip")
                    .append(Text.literal(" > ").append(WorldUtil.worldText(dimension, false)))
                    .formatted(Formatting.BLUE));
        });
    }

    public static ItemStack create(Waypoint pos) {
        ItemStack stack = new ItemStack(AITItems.WAYPOINT_CARTRIDGE);
        if (pos == null) return stack;

        setPos(stack, pos.getPos());

        if (pos.hasName())
            stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal(pos.name()));

        return stack;
    }

    public static CachedDirectedGlobalPos getPos(ItemStack stack) {
        NbtCompound nbt = getData(stack);

        if (!nbt.contains(POS_KEY))
            return null;

        CachedDirectedGlobalPos cached = CachedDirectedGlobalPos.fromNbt(nbt.getCompound(POS_KEY));

        if (cached.getWorld() instanceof TardisServerWorld)
            cached = CachedDirectedGlobalPos.create(TardisServerWorld.OVERWORLD, cached.getPos(), cached.getRotation());

        return cached;
    }

    public static void setPos(ItemStack stack, DirectedGlobalPos pos) {
        if (pos == null) return;
        CachedDirectedGlobalPos cached = CachedDirectedGlobalPos.create(pos.getDimension(), pos.getPos(), pos.getRotation());
        if (cached.getWorld() instanceof TardisServerWorld) cached = CachedDirectedGlobalPos.create(TardisServerWorld.OVERWORLD, cached.getPos(), cached.getRotation());

        NbtCompound posNbt = cached.toNbt();
        NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, nbt -> nbt.put(POS_KEY, posNbt));
    }

    private static NbtCompound getData(ItemStack stack) {
        return stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt();
    }
}