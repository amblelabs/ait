package dev.amble.ait.core.item.sonic;

import dev.amble.ait.core.AITTags;
import dev.amble.ait.data.schema.sonic.SonicSchema;

import net.minecraft.block.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;

public class InteractionSonicMode extends SonicMode {

    protected InteractionSonicMode(int index) {
        super(index);
    }

    @Override
    public Text text() {
        return Text.translatable("sonic.ait.mode.interaction").formatted(Formatting.GREEN, Formatting.BOLD);
    }

    @Override
    public void tick(ItemStack stack, World world, LivingEntity user, int ticks, int ticksLeft) {
        if (!(world instanceof ServerWorld serverWorld) || ticks % 10 != 0)
            return;

        this.process(serverWorld, user, ticks);
    }

    private void process(ServerWorld world, LivingEntity user, int ticks) {
        HitResult hitResult = SonicMode.getHitResult(user);

        SonicMode.checkSonicWoodAdvancementConditions(world, user, hitResult);

        if (hitResult instanceof EntityHitResult entity && entity.getEntity() instanceof SheepEntity sheep) {
            this.shearSheep(sheep, world, user);
        } else if (hitResult instanceof BlockHitResult blockHit) {
            this.interactBlock(blockHit.getBlockPos(), world, user, ticks, blockHit);
        }
    }

    private void interactBlock(BlockPos pos, ServerWorld world, LivingEntity user, int ticks, BlockHitResult blockHit) {
        BlockState state = world.getBlockState(pos);
        Block block = state.getBlock();

        if (!state.isIn(AITTags.Blocks.SONIC_INTERACTABLE)) return;
        if (!(user instanceof PlayerEntity player) || !world.canPlayerModifyAt(player, pos)) return;
        if (!player.canModifyBlocks() && !(block instanceof ButtonBlock)) return;

        if (block == Blocks.IRON_DOOR && state.contains(Properties.OPEN)) {
            boolean isOpen = state.get(Properties.OPEN);
            world.setBlockState(pos, state.with(Properties.OPEN, !isOpen), 3);
            world.emitGameEvent(user, GameEvent.BLOCK_ACTIVATE, pos);
            return;
        }

        if (block == Blocks.IRON_TRAPDOOR && state.contains(Properties.OPEN)) {
            boolean isOpen = state.get(Properties.OPEN);
            world.setBlockState(pos, state.with(Properties.OPEN, !isOpen), 3);
            world.emitGameEvent(user, GameEvent.BLOCK_ACTIVATE, pos);
            return;
        }

        if (block instanceof RepeaterBlock && state.contains(Properties.DELAY)) {
            world.setBlockState(pos, state.cycle(Properties.DELAY), 3);
            world.emitGameEvent(user, GameEvent.BLOCK_CHANGE, pos);
            return;
        }

        if (block instanceof ComparatorBlock && state.contains(Properties.COMPARATOR_MODE)) {
            world.setBlockState(pos, state.cycle(Properties.COMPARATOR_MODE), 3);
            world.emitGameEvent(user, GameEvent.BLOCK_CHANGE, pos);
            return;
        }

        if (block instanceof DaylightDetectorBlock && state.contains(Properties.INVERTED)) {
            world.setBlockState(pos, state.cycle(Properties.INVERTED), 3);
            world.emitGameEvent(user, GameEvent.BLOCK_CHANGE, pos);
            return;
        }

        if (block instanceof ButtonBlock button) {
            //TODO: unprotect onUse, but to be honest does anyone actually  use this?
            //button.onUse(state, world, pos, player, player.getActiveHand(), blockHit);
            return;
        }
    }

    private void shearSheep(SheepEntity sheep, ServerWorld world, LivingEntity user) {
        if (!sheep.isShearable()) return;

        sheep.sheared(SoundCategory.PLAYERS);
        world.emitGameEvent(user, GameEvent.SHEAR, sheep.getBlockPos());
    }

    @Override
    public int maxTime() {
        return 5 * 60 * 20; // 5 minutes
    }

    @Override
    public Identifier model(SonicSchema.Models models) {
        return models.interaction();
    }
}
