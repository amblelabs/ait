package dev.amble.ait.core.item;

import java.util.List;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.AITItems;
import dev.amble.ait.core.tardis.handler.distress.DistressCall;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.tooltip.TooltipType;
import org.jetbrains.annotations.Nullable;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class HypercubeItem extends Item {

    private static final String DISTRESS_CALL_KEY = "DistressCall";

    public HypercubeItem(Settings settings) {
        super(settings.maxDamage(100));
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if (!AITMod.CONFIG.hypercubesEnabled) {
            user.sendMessage(Text.translatable("message.ait.hypercubes.disabled").formatted(Formatting.RED), true);
            return TypedActionResult.fail(new ItemStack(this));
        }
        if (hand != Hand.MAIN_HAND) return TypedActionResult.fail(user.getStackInHand(hand));

        ItemStack held = user.getMainHandStack();

        if (!(world instanceof ServerWorld serverWorld)) {
            MinecraftClient.getInstance().gameRenderer.showFloatingItem(held);

            return TypedActionResult.success(user.getStackInHand(hand));
        }

        DistressCall call = getCall(held, serverWorld.getServer().getTicks());
        if (call == null) {
            call = DistressCall.create(user, held.contains(DataComponentTypes.CUSTOM_NAME) ? held.getName().getString() : "SOS", true);
            setCall(held, call);
        }

        boolean success = call.send(user.getUuid(), held);

        user.getItemCooldownManager().set(this, 15 * 20);

        return success ? TypedActionResult.success(held) : TypedActionResult.fail(held);
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, world, entity, slot, selected);

        if (!(world instanceof ServerWorld serverWorld)) return;

        DistressCall call = getCall(stack, serverWorld.getServer().getTicks());
        if (call == null) return;
        if (call.isSourceCall()) return;

        stack.setDamage((int) ((1f - (((float) call.getTimeLeft() / (call.lifetime())))) * stack.getMaxDamage()));

        if (call.isValid()) return;

        stack.setCount(0);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);

        DistressCall call = getCall(stack, 0);
        if (call == null) return;

        if (call.isSourceCall()) {
            tooltip.add(Text.translatable("tooltip.ait.distresscall.source").formatted(Formatting.BOLD, Formatting.GOLD));
        }
        tooltip.add(Text.literal(call.message()).formatted(Formatting.ITALIC, Formatting.RED));
        tooltip.add(call.sender().getTooltip());
    }

    @Nullable public static DistressCall getCall(ItemStack stack, int ticks) {
        NbtCompound data = stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt();
        if (!data.contains(DISTRESS_CALL_KEY, NbtElement.COMPOUND_TYPE)) return null;
        return DistressCall.fromNbt(data.getCompound(DISTRESS_CALL_KEY), ticks);
    }

    public static void setCall(ItemStack stack, DistressCall call) {
        NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, nbt -> nbt.put(DISTRESS_CALL_KEY, call.toNbt()));
        stack.remove(DataComponentTypes.CUSTOM_NAME);
    }

    public static ItemStack create(DistressCall call) {
        ItemStack stack = new ItemStack(AITItems.HYPERCUBE);
        setCall(stack, call);
        return stack;
    }
}
