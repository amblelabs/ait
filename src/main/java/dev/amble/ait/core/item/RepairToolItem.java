package dev.amble.ait.core.item;

import static dev.amble.ait.client.util.TooltipUtil.addMultilineTooltip;

import java.util.List;

import dev.amble.ait.core.AITItems;
import dev.amble.ait.core.engine.DurableSubSystem;
import dev.amble.ait.core.engine.block.SubSystemBlockEntity;
import dev.amble.ait.core.entities.ConsoleControlEntity;
import net.minecraft.item.tooltip.TooltipType;
import org.jetbrains.annotations.Nullable;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.*;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class RepairToolItem extends Item {
    public RepairToolItem(Settings settings) {
        super(settings);
    }

    @Override
    public boolean canRepair(ItemStack stack, ItemStack ingredient) {
        return ingredient.isOf(AITItems.CHARGED_ZEITON_CRYSTAL) || super.canRepair(stack, ingredient);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);

        addMultilineTooltip(tooltip, Text.translatable("tooltip.ait.repair_tool")
                .formatted(Formatting.DARK_GRAY, Formatting.ITALIC));
    }

    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) {
        return 72000;
    }

    @Override
    public UseAction getUseAction(ItemStack stack) {
        return UseAction.BOW;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack itemStack = user.getStackInHand(hand);
        user.setCurrentHand(hand);
        return TypedActionResult.consume(itemStack);
    }

    @Override
    public void onStoppedUsing(ItemStack stack, World world, LivingEntity user, int remainingUseTicks) {
        float f;
        if (!(user instanceof PlayerEntity playerEntity)) {
            return;
        }
        if ((double)(f = RepairToolItem.getPullProgress(this.getMaxUseTime(stack, user) - remainingUseTicks)) < 0.1) {
            return;
        }

        if (world.isClient())
            return;

        HitResult hitResult = raycast(playerEntity, 16);
        if (hitResult instanceof BlockHitResult blockHitResult) {
            BlockPos pos = blockHitResult.getBlockPos();
            BlockEntity blockEntity = world.getBlockEntity(pos);

            if (blockEntity instanceof SubSystemBlockEntity subSystem) {
                if (subSystem.system() instanceof DurableSubSystem durable) {
                    playerEntity.sendMessage(Text.literal(Math.round(durable.durability()) + "/" + DurableSubSystem.MAX_DURABILITY).setStyle(Style.EMPTY.withColor(Formatting.GOLD).withBold(true)), true);
                    world.playSound(null, pos, SoundEvents.BLOCK_ANCIENT_DEBRIS_HIT, SoundCategory.BLOCKS, 0.5f, 0.8f);
                    if (durable.durability() < DurableSubSystem.MAX_DURABILITY) {
                        float val = world.getRandom().nextBetween(2, 10) * DurableSubSystem.MAX_DURABILITY / 100f;
                        durable.addDurability(val);
                        stack.damage(1, playerEntity, LivingEntity.getSlotForHand(playerEntity.getActiveHand()));

                        world.playSound(null, pos, SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, SoundCategory.BLOCKS, 0.5f, 1.5f);

                        ((ServerWorld) world).spawnParticles(ParticleTypes.ENCHANT, pos.getX() + 0.5, pos.getY() + 1,
                                pos.getZ() + 0.5, Math.max(1, (int) (val / 2)), 0, 0, 0, 0.1f);
                        return;
                    }
                }
            }
        } else if (hitResult instanceof EntityHitResult result) {
            if (result.getEntity() instanceof ConsoleControlEntity consoleControl) {
                playerEntity.sendMessage(Text.literal(Math.round(consoleControl.getDurability() / ConsoleControlEntity.MAX_DURABILITY * 100) + "%").setStyle(Style.EMPTY.withColor(Formatting.GOLD).withBold(true)), true);
                world.playSound(null, consoleControl.getBlockPos(), SoundEvents.BLOCK_ANCIENT_DEBRIS_HIT, SoundCategory.BLOCKS, 0.5f, 0.8f);
                if (consoleControl.getDurability() < ConsoleControlEntity.MAX_DURABILITY) {
                    consoleControl.addDurability(world.getRandom().nextFloat());
                    stack.damage(1, playerEntity, LivingEntity.getSlotForHand(playerEntity.getActiveHand()));

                    world.playSound(null, consoleControl.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, SoundCategory.BLOCKS, 0.5f, 1.5f);

                    ((ServerWorld) world).spawnParticles(ParticleTypes.ENCHANT, consoleControl.getX(),
                            consoleControl.getY() + 0.25, consoleControl.getZ(), world.getRandom().nextBetween(2, 5), 0.1, 0.1, 0.1, 0.1f);
                    return;
                }
            }
        }

        world.playSound(null, playerEntity.getX(), playerEntity.getY(), playerEntity.getZ(), SoundEvents.BLOCK_CHAIN_HIT, SoundCategory.PLAYERS, 1.0f, 1.0f / (world.getRandom().nextFloat() * 0.4f + 1.2f) + f * 0.5f);
        playerEntity.incrementStat(Stats.USED.getOrCreateStat(this));
    }

    private static HitResult raycast(PlayerEntity player, double reach) {
        HitResult blockHit = player.raycast(reach, 0.0f, false);
        Vec3d start = player.getCameraPosVec(1.0f);
        Vec3d end = start.add(player.getRotationVec(1.0f).multiply(reach));
        double maxDistance = blockHit.getType() == HitResult.Type.MISS
                ? reach * reach
                : start.squaredDistanceTo(blockHit.getPos());
        Box box = player.getBoundingBox().stretch(player.getRotationVec(1.0f).multiply(reach)).expand(1.0);

        EntityHitResult entityHit = ProjectileUtil.raycast(player, start, end, box,
                entity -> entity instanceof ConsoleControlEntity && !entity.isRemoved(), maxDistance);

        return entityHit != null ? entityHit : blockHit;
    }

    public static float getPullProgress(int useTicks) {
        float f = (float)useTicks / 20.0f;
        if ((f = (f * f + f * 2.0f) / 3.0f) > 1.0f) {
            f = 1.0f;
        }
        return f;
    }
}
