package dev.amble.ait.client.boti;

import java.util.HashMap;
import java.util.Map;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.amble.ait.mixin.client.rendering.VertexBufferWrapper;

import net.minecraft.client.gl.VertexBuffer;
import net.minecraft.client.render.*;
import net.minecraft.client.util.BufferAllocator;

public class BOTIVBO {
    public final Map<RenderLayer, BufferBuilder> bufferBuilders = new HashMap<>();
    public final Map<RenderLayer, BufferAllocator> allocators = new HashMap<>();
    public final Map<RenderLayer, VertexBuffer> vbo = new HashMap<>();

    public BOTIVBO() {
        this.init();
    }

    public VertexBuffer get(RenderLayer layer) {
        return this.vbo.get(layer);
    }

    public VertexBuffer getVBO(RenderLayer layer) {
        return this.vbo.getOrDefault(layer, this.vbo.get(RenderLayer.getSolid()));
    }

    public BufferBuilder getBufferBuilder(RenderLayer layer) {
        return this.bufferBuilders.get(layer);
    }

    public void init() {
        for (RenderLayer layer : RenderLayer.getBlockLayers()) {
            BufferAllocator allocator = new BufferAllocator(layer.getExpectedBufferSize());

            this.allocators.put(layer, allocator);
            this.bufferBuilders.put(layer, new BufferBuilder(
                    allocator,
                    layer.getDrawMode(),
                    layer.getVertexFormat()
            ));

            this.vbo.put(layer, new VertexBuffer(VertexBuffer.Usage.STATIC));
        }
    }

    public void begin(RenderLayer layer) {
        this.getVBO(layer).bind();
    }

    public void reset(RenderLayer layer) {
        BufferAllocator oldAllocator = this.allocators.get(layer);
        if (oldAllocator != null) {
            oldAllocator.close();
        }

        BufferAllocator allocator = new BufferAllocator(layer.getExpectedBufferSize());

        this.allocators.put(layer, allocator);
        this.bufferBuilders.put(layer, new BufferBuilder(
                allocator,
                layer.getDrawMode(),
                layer.getVertexFormat()
        ));
    }

    public void upload(RenderLayer layer) {
        BufferBuilder bufferBuilder = this.getBufferBuilder(layer);
        BuiltBuffer builtBuffer = bufferBuilder.endNullable();

        if (builtBuffer == null) {
            return;
        }

        VertexBuffer vertexBuffer = this.getVBO(layer);
        vertexBuffer.bind();
        vertexBuffer.upload(builtBuffer);

        VertexBuffer.unbind();
    }

    public void unbind(RenderLayer layer) {
        VertexBuffer.unbind();
        this.reset(layer);
    }

    public void draw() {
        this.vbo.forEach((layer, vertexBuffer) -> {
            this.begin(layer);
            layer.startDrawing();

            RenderSystem.setShader(GameRenderer::getPositionColorTexLightmapProgram);
            vertexBuffer.draw();

            layer.endDrawing();
            VertexBuffer.unbind();
        });
    }
}