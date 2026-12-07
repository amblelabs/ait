package dev.amble.ait.client.renderers.machines;

import dev.amble.ait.AITMod;
import dev.amble.ait.client.models.machines.UntemperedSchismGateModel;
import dev.amble.ait.client.models.machines.UntemperedSchismModel;
import dev.amble.ait.core.blockentities.ExteriorBlockEntity;
import dev.amble.ait.core.blockentities.UntemperedSchismBlockEntity;
import dev.amble.ait.core.blocks.UntemperedSchismBlock;

import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

public class UntemperedSchismRenderer<T extends UntemperedSchismBlockEntity> implements BlockEntityRenderer<T> {

    public static final Identifier UNTEMPERED_SCHISM_TEXTURE = new Identifier(AITMod.MOD_ID,
            ("textures/blockentities/machines/untempered_schism.png"));

    public static final Identifier UNTEMPERED_SCHISM_GATE_TEXTURE = new Identifier(AITMod.MOD_ID,
            ("textures/blockentities/machines/stargate.png"));

    public static final Identifier UNTEMPERED_SCHISM_GATE_EMISSION = new Identifier(AITMod.MOD_ID,
            ("textures/blockentities/machines/stargate_emission.png"));

    private final UntemperedSchismModel untemperedSchismModel;
    private final UntemperedSchismGateModel untemperedSchismGateModel;

    public UntemperedSchismRenderer(BlockEntityRendererFactory.Context ctx) {
        this.untemperedSchismModel = new UntemperedSchismModel(UntemperedSchismModel.getTexturedModelData().createModel());
        this.untemperedSchismGateModel = new UntemperedSchismGateModel(UntemperedSchismGateModel.getTexturedModelData().createModel());
    }

    @Override
    public void render(UntemperedSchismBlockEntity entity, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light, int overlay) {

        BlockState blockState = entity.getCachedState();

        float f = blockState.get(HorizontalFacingBlock.FACING).asRotation();

        matrices.push();
        matrices.translate(0.5f, 1.5f, 0.5f);

        matrices.multiply(RotationAxis.NEGATIVE_Y.rotationDegrees(f));

        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180));

        if (blockState.get(UntemperedSchismBlock.EASTER_EGG)) {
            this.untemperedSchismGateModel.render(matrices,
                    vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(UNTEMPERED_SCHISM_GATE_TEXTURE)), light, overlay, 1.0F,
                    1.0F, 1.0F, 1.0F);
            this.untemperedSchismGateModel.render(matrices,
                    vertexConsumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(UNTEMPERED_SCHISM_GATE_EMISSION)),
                    0xF000F00, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
        } else {
            this.untemperedSchismModel.render(matrices,
                    vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(UNTEMPERED_SCHISM_TEXTURE)), light, overlay, 1.0F,
                    1.0F, 1.0F, 1.0F);
        }

        matrices.pop();
    }

    @Override
    public boolean isInRenderDistance(T blockEntity, Vec3d vec3d) {
        return Vec3d.ofCenter(blockEntity.getPos()).multiply(1.0, 0.0, 1.0).isInRange(vec3d.multiply(1.0, 0.0, 1.0), this.getRenderDistance());
    }
}