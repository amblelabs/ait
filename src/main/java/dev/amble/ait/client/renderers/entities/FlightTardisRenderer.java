package dev.amble.ait.client.renderers.entities;

import dev.amble.ait.api.tardis.TardisComponent;
import dev.amble.ait.client.models.exteriors.ExteriorModel;
import dev.amble.ait.client.models.machines.ShieldsModel;
import dev.amble.ait.client.renderers.AITRenderLayers;
import dev.amble.ait.client.renderers.VortexRender;
import dev.amble.ait.client.renderers.exteriors.ExteriorRenderer;
import dev.amble.ait.client.util.ColorUtil;
import dev.amble.ait.core.AITDimensions;
import dev.amble.ait.core.entities.FlightTardisEntity;
import dev.amble.ait.core.tardis.Tardis;
import dev.amble.ait.core.tardis.handler.BiomeHandler;
import dev.amble.ait.data.datapack.DatapackConsole;
import dev.amble.ait.data.schema.exterior.ClientExteriorVariantSchema;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

public class FlightTardisRenderer extends EntityRenderer<FlightTardisEntity> {

    private static final float DAMAGED_PIVOT = 1.25f;

    private ExteriorModel model;
    private ClientExteriorVariantSchema variant;

    public FlightTardisRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public void render(FlightTardisEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light) {
        if (!entity.isLinked())
            return;

        Tardis tardis = entity.tardis().get();

        if (tardis == null) return;

        float phaseAlpha = entity.isPhasing() ? 0.5f : 1f;

        this.updateModel(tardis);

        double deltaX = 0;
        double deltaY = 0;
        double deltaZ = 0;

        if (entity.getControllingPassenger() instanceof AbstractClientPlayerEntity player && player.getVehicle() == entity) {
            deltaX = player.getX() - player.prevX;
            deltaY = player.getY() - player.prevY;
            deltaZ = player.getZ() - player.prevZ;
        }

        matrices.push();
        if (tardis.door().isClosed() && !entity.isCollidingOnGround())
            matrices.translate(0, 0.25f * -deltaY, 0);

        if (tardis.travel().position().getDimension() == AITDimensions.TIME_VORTEX_WORLD) {
            VortexRender vortexRender = tardis.stats().getVortexEffects().toRender();
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float) entity.age / 100 * 360f));
            matrices.translate(0, 0, 500);
            vortexRender.render(matrices);
            matrices.pop();
        }

        if (!entity.isCollidingOnGround()) {
            matrices.translate(0, 2f, 0);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float)(9.0d * -deltaX * 2.0d)));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees((float)(9.0d * deltaZ * 2.0d)));
            matrices.translate(0, -2f, 0);
        }

        if (tardis.crash().getRepairTicks() > 0) {
            float time = entity.age + tickDelta + entity.getId() * 7f;

            matrices.translate(0, Math.abs(MathHelper.sin(time * 0.6f)) * 0.4f + DAMAGED_PIVOT, 0);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(time * 25f));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.sin(time * 0.9f) * 20f));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(MathHelper.cos(time * 0.7f) * 20f));
            matrices.translate(0, -DAMAGED_PIVOT, 0);
        }

        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(entity.getVisualYaw(tickDelta)));

        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180f));

        this.model.renderEntity(entity, this.model.getPart(), matrices, vertexConsumers.getBuffer(AITRenderLayers.getEntityTranslucentCull(getTexture(entity))), light, OverlayTexture.DEFAULT_UV, ColorUtil.packColor(1, 1, 1, phaseAlpha));

        if (variant.emission() != null && !variant.emission().equals(DatapackConsole.EMPTY)
                && (tardis.fuel().hasPower() || tardis.alarm().isEnabled())) {
            float[] color = ExteriorRenderer.emissionColor(tardis, 1f);

            model.renderEntity(entity, this.model.getPart(), matrices, vertexConsumers.getBuffer(AITRenderLayers.tardisEmissiveCullZOffset(variant.emission())), 0xf000f0, OverlayTexture.DEFAULT_UV, ColorUtil.packColor(color[0], color[1], color[2], phaseAlpha));
        }

        BiomeHandler biome = tardis.handler(TardisComponent.Id.BIOME);
        Identifier biomeTexture = biome.getBiomeKey().get(variant.overrides());

        if (biomeTexture != null && !this.getTexture(entity).equals(biomeTexture))
            model.renderEntity(entity, this.model.getPart(), matrices, vertexConsumers.getBuffer(AITRenderLayers.getEntityTranslucentCull(biomeTexture)), light, OverlayTexture.DEFAULT_UV, ColorUtil.packColor(1, 1, 1, phaseAlpha));

        int maxLight = 0xF000F0;

        matrices.pop();
        if (tardis.areVisualShieldsActive()) {
            matrices.push();

            float delta = ((tickDelta + entity.age) * 0.03f);
            ShieldsModel shieldsModel = new ShieldsModel(ShieldsModel.getTexturedModelData().createModel());
            VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderLayer.getEnergySwirl(Identifier.of("textures/misc/forcefield.png"), delta % 1.0F, (delta * 0.1F) % 1.0F));
            shieldsModel.render(matrices, vertexConsumer, maxLight, OverlayTexture.DEFAULT_UV, ColorUtil.packColor(0f, 0.25f, 0.5f, 1f));
            matrices.pop();
        }
    }

    private ExteriorModel getModel(Tardis tardis) {
        if (model == null)
            model = tardis.getExterior().getVariant().getClient().getCachedModel();

        return model;
    }

    @Override
    public Identifier getTexture(FlightTardisEntity entity) {
        if (!entity.isLinked())
            return SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE; // random texture just so i dont crash

        return entity.tardis().get().getExterior().getVariant().getClient().texture();
    }

    private void updateModel(Tardis tardis) {
        if (tardis.getExterior() == null) // FIXME: dirty fix for data races
            return;
        ClientExteriorVariantSchema variant = tardis.getExterior().getVariant().getClient();

        if (this.variant != variant) {
            this.variant = variant;
            this.model = variant.getCachedModel();
        }
    }
}