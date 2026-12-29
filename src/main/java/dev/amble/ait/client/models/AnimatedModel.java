package dev.amble.ait.client.models;

import dev.amble.ait.client.tardis.ClientTardis;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;

public interface AnimatedModel<T extends BlockEntity> {
    void renderWithAnimations(ClientTardis tardis, T linkableBlockEntity, ModelPart root, MatrixStack matrices,
                              VertexConsumer vertices, int light, int overlay, int color, float tickDelta);

    default void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        getPart().render(matrices, vertices, light, overlay, color);
    }

    /**
     * @return the root model part
     */
    ModelPart getPart();
}
