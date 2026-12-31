package dev.amble.ait.core.drinks;

import java.util.*;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import dev.amble.ait.AITMod;
import dev.amble.ait.core.item.TardisMatrixItem;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ColorHelper;

public class DrinkUtil {

    public static final String CUSTOM_DRINK_EFFECTS_KEY = "CustomDrinkEffects";
    public static final String CUSTOM_DRINK_COLOR_KEY = "CustomDrinkColor";
    public static final String DRINK_KEY = "Drink";
    private static final int DEFAULT_COLOR = TardisMatrixItem.colorToInt(210, 227, 252);
    private static final Text NONE_TEXT = Text.translatable("effect.none").formatted(Formatting.GRAY);
    public static final Drink EMPTY = DrinkRegistry.EMPTY_MUG;

    public static List<StatusEffectInstance> getDrinkEffects(ItemStack stack) {
        return DrinkUtil.getDrinkEffects(getData(stack));
    }

    public static List<StatusEffectInstance> getDrinkEffects(Drink drink, Collection<StatusEffectInstance> custom) {
        ArrayList<StatusEffectInstance> list = Lists.newArrayList();
        list.addAll(drink.getEffects());
        list.addAll(custom);
        return list;
    }

    public static List<StatusEffectInstance> getDrinkEffects(NbtCompound nbt) {
        ArrayList<StatusEffectInstance> list = Lists.newArrayList();
        Drink drink = DrinkUtil.getDrink(nbt);

        if (drink == null) return list;

        list.addAll(drink.getEffects());
        DrinkUtil.getCustomDrinkEffects(nbt, list);
        return list;
    }

    public static List<StatusEffectInstance> getCustomDrinkEffects(ItemStack stack) {
        return DrinkUtil.getCustomDrinkEffects(getData(stack));
    }

    public static List<StatusEffectInstance> getCustomDrinkEffects(@Nullable NbtCompound nbt) {
        ArrayList<StatusEffectInstance> list = Lists.newArrayList();
        DrinkUtil.getCustomDrinkEffects(nbt, list);
        return list;
    }

    public static void getCustomDrinkEffects(@Nullable NbtCompound nbt, List<StatusEffectInstance> list) {
        if (nbt != null && nbt.contains(CUSTOM_DRINK_EFFECTS_KEY, NbtElement.LIST_TYPE)) {
            NbtList nbtList = nbt.getList(CUSTOM_DRINK_EFFECTS_KEY, NbtElement.COMPOUND_TYPE);
            for (int i = 0; i < nbtList.size(); ++i) {
                NbtCompound nbtCompound = nbtList.getCompound(i);
                StatusEffectInstance statusEffectInstance = StatusEffectInstance.fromNbt(nbtCompound);
                if (statusEffectInstance == null) continue;
                list.add(statusEffectInstance);
            }
        }
    }

    public static int getColor(ItemStack stack) {
        NbtCompound nbtCompound = getData(stack);
        if (nbtCompound.contains(CUSTOM_DRINK_COLOR_KEY, NbtElement.NUMBER_TYPE)) {
            return ColorHelper.Argb.fullAlpha(nbtCompound.getInt(CUSTOM_DRINK_COLOR_KEY));
        }
        Drink drink = DrinkUtil.getDrink(stack);
        return ColorHelper.Argb.fullAlpha(drink == null || Objects.equals(drink, EMPTY) ? DEFAULT_COLOR : DrinkUtil.getColor(drink, DrinkUtil.getDrinkEffects(stack)));
    }

    public static int getColor(Drink drink, Collection<StatusEffectInstance> effects) {
        if (drink.getHasColor()) {
            // TODO: use hex or normal int rgb values instead of this shit
            Vector3f vector = drink.getColor();
            return TardisMatrixItem.colorToInt((int) (vector.x() * 255), (int) (vector.y() * 255), (int) (vector.z() * 255));
        }
        if (effects.isEmpty()) {
            return DEFAULT_COLOR;
        }
        float f = 0.0f;
        float g = 0.0f;
        float h = 0.0f;
        int j = 0;
        for (StatusEffectInstance statusEffectInstance : effects) {
            if (!statusEffectInstance.shouldShowParticles()) continue;
            int k = statusEffectInstance.getEffectType().value().getColor();
            int l = statusEffectInstance.getAmplifier() + 1;
            f += (float)(l * (k >> 16 & 0xFF)) / 255.0f;
            g += (float)(l * (k >> 8 & 0xFF)) / 255.0f;
            h += (float)(l * (k & 0xFF)) / 255.0f;
            j += l;
        }
        if (j == 0) {
            return 0;
        }
        f = f / (float)j * 255.0f;
        g = g / (float)j * 255.0f;
        h = h / (float)j * 255.0f;
        return (int)f << 16 | (int) g << 8 | (int)h;
    }

    public static void applyEffects(ItemStack drinkStack, LivingEntity user) {
        if (isMilk(getDrink(drinkStack))) {
            user.clearStatusEffects();
            return;
        }

        List<StatusEffectInstance> list = DrinkUtil.getDrinkEffects(drinkStack);
        for (StatusEffectInstance statusEffectInstance : list) {
            StatusEffect statusEffect = statusEffectInstance.getEffectType().value();
            if (statusEffect.isInstant()) {
                statusEffect.applyInstantEffect(null, null, user, statusEffectInstance.getAmplifier(), 1.0);
                continue;
            }
            user.addStatusEffect(new StatusEffectInstance(statusEffectInstance));
        }
    }

    private static boolean isMilk(Drink drink) {
        return DrinkRegistry.getInstance().getOrFallback(AITMod.id("milk")).equals(drink);
    }

    public static Drink getDrink(ItemStack stack) {
        return DrinkUtil.getDrink(getData(stack));
    }

    public static Drink getDrink(@Nullable NbtCompound compound) {
        if (compound == null || !compound.contains(DRINK_KEY)) {
            return EMPTY;
        }
        return DrinkRegistry.getInstance().get(Identifier.tryParse(compound.getString(DRINK_KEY)));
    }

    public static ItemStack setDrink(ItemStack stack, Drink drink) {
        if (drink == null || drink == EMPTY) {
            NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, nbt -> nbt.remove(DRINK_KEY));
        } else {
            NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, nbt -> nbt.putString(DRINK_KEY, drink.id().toString()));
        }
        return stack;
    }

    public static ItemStack setCustomDrinkEffects(ItemStack stack, Collection<StatusEffectInstance> effects) {
        if (effects.isEmpty()) {
            return stack;
        }
        NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, nbtCompound -> {
            NbtList nbtList = nbtCompound.getList(CUSTOM_DRINK_EFFECTS_KEY, NbtElement.COMPOUND_TYPE);
            for (StatusEffectInstance statusEffectInstance : effects) {
                nbtList.add(statusEffectInstance.writeNbt());
            }
            nbtCompound.put(CUSTOM_DRINK_EFFECTS_KEY, nbtList);
        });
        return stack;
    }

    public static void buildTooltip(ItemStack stack, List<Text> list, float durationMultiplier) {
        DrinkUtil.buildTooltip(DrinkUtil.getDrinkEffects(stack), list, durationMultiplier);
    }

    public static void buildTooltip(List<StatusEffectInstance> statusEffects, List<Text> list, float durationMultiplier) {
        ArrayList<Pair<RegistryEntry<EntityAttribute>, EntityAttributeModifier>> list2 = Lists.newArrayList();
        if (statusEffects.isEmpty()) {
            list.add(NONE_TEXT);
        } else {
            for (StatusEffectInstance statusEffectInstance : statusEffects) {
                MutableText mutableText = Text.translatable(statusEffectInstance.getTranslationKey());
                StatusEffect statusEffect = statusEffectInstance.getEffectType().value();
                statusEffect.forEachAttributeModifier(statusEffectInstance.getAmplifier(),
                        (attribute, modifier) -> list2.add(new Pair<>(attribute, modifier)));
                if (statusEffectInstance.getAmplifier() > 0) {
                    mutableText = Text.translatable("potion.withAmplifier", mutableText, Text.translatable("potion.potency." + statusEffectInstance.getAmplifier()));
                }
                if (!statusEffectInstance.isDurationBelow(20)) {
                    mutableText = Text.translatable("potion.withDuration", mutableText, StatusEffectUtil.getDurationText(statusEffectInstance, durationMultiplier, 20.0f));
                }
                list.add(mutableText.formatted(statusEffect.getCategory().getFormatting()));
            }
        }
        if (!list2.isEmpty()) {
            list.add(ScreenTexts.EMPTY);
            list.add(Text.translatable("potion.whenDrank").formatted(Formatting.DARK_PURPLE));
            for (Pair<RegistryEntry<EntityAttribute>, EntityAttributeModifier> pair : list2) {
                EntityAttributeModifier modifier = pair.getSecond();
                double d = modifier.value();
                double e = modifier.operation() == EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE || modifier.operation() == EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL ? d * 100.0 : d;
                Text name = Text.translatable(pair.getFirst().value().getTranslationKey());
                if (d > 0.0) {
                    list.add(Text.translatable("attribute.modifier.plus." + modifier.operation().getId(), AttributeModifiersComponent.DECIMAL_FORMAT.format(e), name).formatted(Formatting.BLUE));
                    continue;
                }
                if (!(d < 0.0)) continue;
                list.add(Text.translatable("attribute.modifier.take." + modifier.operation().getId(), AttributeModifiersComponent.DECIMAL_FORMAT.format(-e), name).formatted(Formatting.RED));
            }
        }
    }

    private static NbtCompound getData(ItemStack stack) {
        return stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt();
    }
}