package dev.amble.ait.datagen.datagen_providers;

import java.util.concurrent.CompletableFuture;

import dev.amble.ait.core.AITTags;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;

import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.world.event.GameEvent;

public class AITGameEventTagProvider extends FabricTagProvider<GameEvent> {
    public AITGameEventTagProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> completableFuture) {
        super(output, RegistryKeys.GAME_EVENT, completableFuture);
    }

    @Override
    protected void configure(RegistryWrapper.WrapperLookup arg) {
        this.getOrCreateTagBuilder(AITTags.GameEvents.MATRIX_CAN_LISTEN)
                .add(GameEvent.SHRIEK.registryKey());
    }
}