package dev.amble.ait.module.planet.core.item;

import java.util.function.Supplier;

import dev.amble.ait.module.planet.core.PlanetBlocks;

import net.minecraft.block.Block;
import net.minecraft.item.ToolMaterial;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;

public enum PlanetToolMaterial implements ToolMaterial {
    MARTIAN_STONE(1, 131, 4.0f, 1.0f, 5,
            () -> Ingredient.ofItems(PlanetBlocks.MARTIAN_COBBLESTONE, PlanetBlocks.MOSSY_MARTIAN_COBBLESTONE,
                    PlanetBlocks.MARTIAN_STONE)),
    ANORTHOSITE(1, 131, 4.0f, 1.0f, 5,
            () -> Ingredient.ofItems(PlanetBlocks.ANORTHOSITE, PlanetBlocks.POLISHED_ANORTHOSITE,
                    PlanetBlocks.SMOOTH_ANORTHOSITE));

    private final int miningLevel;
    private final int itemDurability;
    private final float miningSpeed;
    private final float attackDamage;
    private final int enchantability;
    private final Supplier<Ingredient> repairIngredient;

    PlanetToolMaterial(int miningLevel, int itemDurability, float miningSpeed, float attckDamage, int enchantability, Supplier<Ingredient> repairIngredient) {
        this.miningLevel = miningLevel;
        this.itemDurability = itemDurability;
        this.miningSpeed = miningSpeed;
        this.attackDamage = attckDamage;
        this.enchantability = enchantability;
        this.repairIngredient = repairIngredient;
    }

    @Override
    public int getDurability() {
        return this.itemDurability;
    }

    @Override
    public float getMiningSpeedMultiplier() {
        return this.miningSpeed;
    }

    @Override
    public float getAttackDamage() {
        return this.attackDamage;
    }

    @Override
    public int getEnchantability() {
        return this.enchantability;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return this.repairIngredient.get();
    }

    @Override
    public TagKey<Block> getInverseTag() {
        return BlockTags.INCORRECT_FOR_IRON_TOOL;
    }
}
