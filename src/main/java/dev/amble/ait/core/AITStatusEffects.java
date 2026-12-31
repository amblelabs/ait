package dev.amble.ait.core;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.effects.OxygenatedEffect;
import dev.amble.ait.core.effects.ZeitonHighEffect;
import dev.amble.ait.module.planet.core.effect.LunarRegolithEffect;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;

public class AITStatusEffects {
    public static final RegistryEntry<StatusEffect> ZEITON_HIGH = register(new ZeitonHighEffect(), "zeiton_high");

    public static final RegistryEntry<StatusEffect> OXYGENATED = register(new OxygenatedEffect(), "oxygenated");
    public static final RegistryEntry<StatusEffect> LUNAR_SICKNESS = register(new LunarRegolithEffect(), "lunar_sickness");

    public static void init() {
    }

    private static RegistryEntry<StatusEffect> register(StatusEffect effect, String name) {
        return Registry.registerReference(Registries.STATUS_EFFECT, AITMod.id(name), effect);
    }
}