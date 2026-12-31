package dev.amble.ait.module.planet.client.renderers;

import static dev.amble.ait.client.util.SkyboxUtil.LOOKUP;

import com.mojang.blaze3d.systems.RenderSystem;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class SpaceSkyRenderer {
    private static final int FACES_COUNT = 6;
    private final Identifier[] faces = new Identifier[FACES_COUNT];

    public SpaceSkyRenderer(Identifier faces) {
        for (int i = 0; i < FACES_COUNT; ++i) {
            this.faces[i] = faces.withPath(faces.getPath() + "_" + i + ".png");
        }
    }

    public void draw(Tessellator tessellator, MatrixStack matrixStack) {
        RenderSystem.enableBlend();
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();

        for (int k = 0; k < FACES_COUNT; ++k) {
            matrixStack.push();
            Quaternionf rot = LOOKUP[k];

            if (rot != null) {
                matrixStack.multiply(rot);
            }

            Matrix4f matrix4f = matrixStack.peek().getPositionMatrix();

            RenderSystem.setShaderTexture(0, this.faces[k]);
            BufferBuilder bufferBuilder = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            bufferBuilder.vertex(matrix4f, -100, -100, -100).texture(0, 0).color(255, 255, 255, 255);
            bufferBuilder.vertex(matrix4f, -100, -100, 100).texture(0, 1).color(255, 255, 255, 255);
            bufferBuilder.vertex(matrix4f, 100, -100, 100).texture(1, 1).color(255, 255, 255, 255);
            bufferBuilder.vertex(matrix4f, 100, -100, -100).texture(1, 0).color(255, 255, 255, 255);
            BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
            matrixStack.pop();
        }

        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }
}