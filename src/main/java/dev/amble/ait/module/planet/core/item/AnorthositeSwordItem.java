package dev.amble.ait.module.planet.core.item;

import dev.amble.ait.core.AITStatusEffects;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;

public class AnorthositeSwordItem extends SwordItem {
    public AnorthositeSwordItem(ToolMaterial material, Settings settings) {
        super(material, settings);
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        target.addStatusEffect(new StatusEffectInstance(AITStatusEffects.LUNAR_SICKNESS, 200, 1));
        return super.postHit(stack, target, attacker);
    }
}