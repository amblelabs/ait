package dev.amble.ait.compat.ledger;

import com.github.quiltservertools.ledger.callbacks.ItemInsertCallback;
import com.github.quiltservertools.ledger.callbacks.ItemRemoveCallback;
import com.github.quiltservertools.ledger.utility.Sources;
import dev.amble.ait.compat.DependencyChecker;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class LedgerCompat {

    private LedgerCompat() {}

    public static void logItemInsert(World world, PlayerEntity player, BlockPos pos, ItemStack stack) {
        if (!DependencyChecker.hasLedger()) return;
        if (world instanceof ServerWorld serverWorld && player instanceof ServerPlayerEntity serverPlayer) {
            Hooks.insert(serverWorld, serverPlayer, pos, stack.copy());
        }
    }

    public static void logItemRemove(World world, PlayerEntity player, BlockPos pos, ItemStack stack) {
        if (!DependencyChecker.hasLedger()) return;
        if (world instanceof ServerWorld serverWorld && player instanceof ServerPlayerEntity serverPlayer) {
            Hooks.remove(serverWorld, serverPlayer, pos, stack.copy());
        }
    }

    // Inner class isolates Ledger types so LedgerCompat loads safely when Ledger is absent
    private static final class Hooks {
        private static void insert(ServerWorld world, ServerPlayerEntity player, BlockPos pos, ItemStack stack) {
            ItemInsertCallback.EVENT.invoker().insert(stack, pos, world, Sources.PLAYER, player);
        }

        private static void remove(ServerWorld world, ServerPlayerEntity player, BlockPos pos, ItemStack stack) {
            ItemRemoveCallback.EVENT.invoker().remove(stack, pos, world, Sources.PLAYER, player);
        }
    }
}