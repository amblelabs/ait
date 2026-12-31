package dev.amble.ait.core;

import dev.amble.lib.datagen.util.NoEnglish;

import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public class AITFoodComponents  {
    @NoEnglish
    public static final FoodComponent FOOD_CUBE = new FoodComponent.Builder().nutrition(3).saturationModifier(0.3f).snack()
            .build();

    @NoEnglish
    public static final FoodComponent OVERCHARGED_FOOD_CUBE = new FoodComponent.Builder().nutrition(4).saturationModifier(0.5f).snack()
            .alwaysEdible()
            .statusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 50, 1), 1.0f)
            .statusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 1200, 3), 1.0f)
            .statusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 1500, 0), 1.0f)
            .statusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 1500, 0), 1.0f)
            .build();

    @NoEnglish
    public static final FoodComponent ZEITON_DUST_FOOD = new FoodComponent.Builder().nutrition(4).saturationModifier(0.3f)
            .statusEffect(new StatusEffectInstance(StatusEffects.SPEED, 1000, 3), 1.0F)
            .statusEffect(new StatusEffectInstance(AITStatusEffects.ZEITON_HIGH, 500, 1), 1.0F)
            .statusEffect(new StatusEffectInstance(StatusEffects.WITHER, 500, 1), 0.5F)
            .statusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 25, 1), 0.1F)
            .statusEffect(new StatusEffectInstance(StatusEffects.HUNGER, 45, 1), 0.7F)
            .statusEffect(new StatusEffectInstance(StatusEffects.MINING_FATIGUE, 65, 1), 0.3F)
            .build();
}
