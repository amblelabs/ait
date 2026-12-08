package dev.amble.ait.compat.ledger;

import java.lang.reflect.Method;

import com.github.quiltservertools.ledger.callbacks.ItemInsertCallback;
import com.github.quiltservertools.ledger.callbacks.ItemRemoveCallback;
import com.github.quiltservertools.ledger.utility.Sources;
import dev.amble.ait.AITMod;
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

    private static final class Hooks {
        private static final Method INSERT = find(ItemInsertCallback.class, "insert");
        private static final Method REMOVE = find(ItemRemoveCallback.class, "remove");

        private static void insert(ServerWorld world, ServerPlayerEntity player, BlockPos pos, ItemStack stack) {
            call(INSERT, ItemInsertCallback.EVENT.invoker(), world, player, pos, stack);
        }

        private static void remove(ServerWorld world, ServerPlayerEntity player, BlockPos pos, ItemStack stack) {
            call(REMOVE, ItemRemoveCallback.EVENT.invoker(), world, player, pos, stack);
        }

        private static Method find(Class<?> type, String name) {
            for (Method method : type.getMethods()) {
                Class<?>[] params = method.getParameterTypes();
                if (method.getName().equals(name) && params.length == 5
                        && params[4].isAssignableFrom(ServerPlayerEntity.class))
                    return method;
            }

            AITMod.LOGGER.warn("Unsupported Ledger version: no compatible {}#{}", type.getSimpleName(), name);
            return null;
        }

        private static void call(Method method, Object invoker, ServerWorld world, ServerPlayerEntity player,
                BlockPos pos, ItemStack stack) {
            if (method == null) return;

            try {
                method.invoke(invoker, stack, pos, world, Sources.PLAYER, player);
            } catch (ReflectiveOperationException | RuntimeException e) {
                AITMod.LOGGER.error("Failed to log item transfer to Ledger", e);
            }
        }
    }
}
