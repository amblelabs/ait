package dev.amble.ait.core.item;

import static dev.amble.ait.core.tardis.handler.travel.TravelHandlerBase.State.LANDED;

import java.util.List;

import dev.amble.ait.api.tardis.link.LinkableItem;
import dev.amble.ait.core.AITSounds;
import dev.amble.ait.core.tardis.Tardis;
import dev.amble.ait.core.tardis.control.impl.DirectionControl;
import dev.amble.ait.core.tardis.handler.travel.TravelHandlerBase;
import dev.amble.ait.core.tardis.handler.travel.TravelUtil;
import dev.amble.ait.core.world.TardisServerWorld;
import dev.amble.lib.data.CachedDirectedGlobalPos;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.tooltip.TooltipType;
import org.jetbrains.annotations.Nullable;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RotationPropertyHelper;
import net.minecraft.world.World;

public class RemoteItem extends LinkableItem {

    public RemoteItem(Settings settings) {
        super(settings, true);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        BlockPos pos = context.getBlockPos();
        PlayerEntity player = context.getPlayer();
        ItemStack itemStack = context.getStack();

        if (player == null)
            return ActionResult.PASS;

        if (!(world instanceof ServerWorld serverWorld))
            return ActionResult.PASS;

        Tardis tardis = RemoteItem.getTardisStatic(world, itemStack);

        if (tardis == null)
            return ActionResult.FAIL;

        if (player.isSneaking()) {
            if (!tardis.travel().inFlight()) {
                if (!tardis.fuel().hasPower()) {
                    tardis.fuel().enablePower();
                    player.sendMessage(Text.translatable("message.ait.remoteitem.powering_up"), true);
                    tardis.getExterior().playSound(AITSounds.POWERUP, SoundCategory.BLOCKS);
                    world.playSound(null, pos, AITSounds.REMOTE, SoundCategory.BLOCKS);
                } else {
                    tardis.fuel().disablePower();
                    player.sendMessage(Text.translatable("message.ait.remoteitem.powering_down"), true);
                    tardis.getExterior().playSound(AITSounds.SHUTDOWN, SoundCategory.BLOCKS);
                    world.playSound(null, pos, AITSounds.REMOTE, SoundCategory.BLOCKS);
                }
            } else if (tardis.travel().inFlight() || !tardis.travel().isLanded()) {
                player.sendMessage(Text.translatable("message.ait.remoteitem.power_switch_disabled"), true);
            }
            return ActionResult.PASS;
        }

        if (tardis.getFuel() <= 0)
            player.sendMessage(Text.translatable("message.ait.remoteitem.warning1"));

        if (tardis.isRefueling())
            player.sendMessage(Text.translatable("message.ait.remoteitem.cancel.refuel"));

        //It was dematting before anyway so as a lazy fix its a feature now!!
        //player.sendMessage(Text.translatable("message.ait.remoteitem.warning2"));

        // Check if the Tardis is already present at this location before moving
        // it there

        CachedDirectedGlobalPos currentPosition = tardis.travel().position();

        if (currentPosition.getPos().equals(pos))
            return ActionResult.FAIL;

        if (!TardisServerWorld.isTardisDimension((ServerWorld) world)) {
            world.playSound(null, pos, AITSounds.REMOTE, SoundCategory.BLOCKS);

            BlockPos temp = pos.up();

            if (world.getBlockState(pos).isReplaceable())
                temp = pos;
                if (tardis.fuel().hasPower()) {
                    tardis.travel().speed(tardis.travel().maxSpeed().get());

                    TravelUtil.travelTo(tardis, CachedDirectedGlobalPos.create(serverWorld, temp, DirectionControl
                            .getGeneralizedRotation(RotationPropertyHelper.fromYaw(player.getBodyYaw()))));
                } else {
                    player.sendMessage(Text.translatable("message.ait.remoteitem.takeoff_failed_powered_off"), true);
                }
            } else {
            world.playSound(null, pos, SoundEvents.BLOCK_NOTE_BLOCK_BIT.value(), SoundCategory.BLOCKS, 1F,
                    0.2F);
            player.sendMessage(Text.translatable("message.ait.remoteitem.warning3"), true);
        }

        return ActionResult.PASS;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);

        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT)
            RemoteTooltip.append(stack, tooltip);
    }

    @Environment(EnvType.CLIENT)
    public static final class RemoteTooltip {
        public static void append(ItemStack stack, List<Text> tooltip) {
            Tardis tardis = RemoteItem.getTardisStatic(MinecraftClient.getInstance().world, stack);

            if (tardis == null)
                return;

            if (tardis.travel().getState() != TravelHandlerBase.State.LANDED)
                tooltip.add(Text.literal("→ " + tardis.travel().getDurationAsPercentage() + "%").formatted(Formatting.GOLD));
        }
    }
}
