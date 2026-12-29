package dev.amble.ait.mixin;

import dev.amble.ait.api.ConsumableBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.block.BlockState;
import net.minecraft.block.HopperBlock;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

@Mixin(HopperBlockEntity.class)
public abstract class HopperBlockEntityMixin {

    @Inject(method = "insert(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/entity/HopperBlockEntity;)Z", at = @At("HEAD"), cancellable = true)
    private static void ait$insertIntoConsumableBlock(World world, BlockPos pos, HopperBlockEntity hopper, CallbackInfoReturnable<Boolean> cir) {
        Direction direction = hopper.getCachedState().get(HopperBlock.FACING);
        BlockPos targetPos = pos.offset(direction);
        BlockState targetState = world.getBlockState(targetPos);

        if (!(targetState.getBlock() instanceof ConsumableBlock block)) return;

        for (int slot = 0; slot < hopper.size(); slot++) {
            ItemStack stack = hopper.getStack(slot);
            if (stack.isEmpty()) continue;

            if (!block.canAcceptItem(world, targetPos, stack, direction.getOpposite())) continue;

            ItemStack attempt = stack.copyWithCount(1);
            ItemStack leftover = block.insertItem(world, targetPos, attempt, direction.getOpposite(), false);

            if (leftover.isEmpty()) {
                stack.decrement(1);
                hopper.markDirty();
                cir.setReturnValue(true);
                return;
            }
        }
    }
}
