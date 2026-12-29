package dev.amble.ait.client.boti;

import java.util.LinkedHashMap;
import java.util.SequencedMap;

import dev.amble.ait.client.renderers.AITRenderLayers;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import net.minecraft.client.render.BufferBuilderStorage;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.Util;

@Environment(EnvType.CLIENT)
public class AITBufferBuilderStorage extends BufferBuilderStorage {
    private final SequencedMap<RenderLayer, BufferAllocator> botiBuilder = Util.make(new LinkedHashMap<>(), map -> {
                AITBufferBuilderStorage.assignBufferAllocator(map, AITRenderLayers.getBoti());
            });

    private final VertexConsumerProvider.Immediate botiVertexConsumer = VertexConsumerProvider.immediate(this.botiBuilder, new BufferAllocator(256));

    public AITBufferBuilderStorage(int maxBlockBuildersPoolSize) {
        super(maxBlockBuildersPoolSize);
    }

    private static void assignBufferAllocator(SequencedMap<RenderLayer, BufferAllocator> allocatorStorage, RenderLayer layer) {
        allocatorStorage.put(layer, new BufferAllocator(layer.getExpectedBufferSize()));
    }

    public VertexConsumerProvider.Immediate getBotiVertexConsumer() {
        return this.botiVertexConsumer;
    }
}