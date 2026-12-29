package dev.amble.ait.client.boti;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.amble.ait.api.tardis.TardisComponent;
import dev.amble.ait.client.AITModClient;
import dev.amble.ait.client.models.exteriors.ExteriorModel;
import dev.amble.ait.client.renderers.AITRenderLayers;
import dev.amble.ait.client.renderers.exteriors.ExteriorRenderer;
import dev.amble.ait.client.tardis.ClientTardis;
import dev.amble.ait.core.blockentities.ExteriorBlockEntity;
import dev.amble.ait.core.tardis.handler.BiomeHandler;
import dev.amble.ait.core.tardis.handler.StatsHandler;
import dev.amble.ait.data.datapack.DatapackConsole;
import dev.amble.ait.data.schema.exterior.ClientExteriorVariantSchema;
import dev.amble.ait.data.schema.exterior.ExteriorVariantSchema;
import dev.amble.ait.registry.impl.exterior.ClientExteriorVariantRegistry;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.item.Items;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.profiler.Profiler;

public class TardisExteriorBOTI extends BOTI {
    public static void renderExteriorBoti(ExteriorBlockEntity exterior, ClientExteriorVariantSchema variant, MatrixStack stack, VertexConsumerProvider consumers, ExteriorModel frame, ModelPart mask, int light) {
        if (client.world == null
                || client.player == null) return;

        if (!exterior.isLinked())
            return;

        ClientTardis tardis = exterior.tardis().get().asClient();

        stack.push();
        BOTIFog.apply();

        // Split into framebuffer work and geometry work. A single zone around the whole portal cannot
        // tell "the blits are expensive" from "drawing the interior is expensive", which is the only
        // thing worth knowing here.
        Profiler profiler = client.getProfiler();
        profiler.push("ait:boti_ext_fbo_setup");
        profiler.visit("ait_boti_ext_portals");

        client.getFramebuffer().endWrite();

        BOTI_HANDLER.setupFramebuffer();

        Vec3d skyColor = client.world.getSkyColor(client.player.getPos(), client.getRenderTickCounter().getTickDelta(false));
        if (AITModClient.CONFIG.greenScreenBOTI)
            BOTI.setFramebufferColor(BOTI_HANDLER.afbo, 0, 1, 0, 1);
        else
            BOTI.setFramebufferColor(BOTI_HANDLER.afbo, (float) skyColor.x, (float) skyColor.y, (float) skyColor.z, 1);

        BOTI.copyFramebuffer(client.getFramebuffer(), BOTI_HANDLER.afbo);
        profiler.visit("ait_boti_blit");

        profiler.swap("ait:boti_ext_mask");

        VertexConsumerProvider.Immediate botiProvider = AIT_BUF_BUILDER_STORAGE.getBotiVertexConsumer();

        BOTI.saveStencil();
        GL11.glEnable(GL11.GL_STENCIL_TEST);
        GL11.glStencilMask(0xFF);
        GL11.glClear(GL11.GL_STENCIL_BUFFER_BIT);
        GL11.glStencilFunc(GL11.GL_ALWAYS, 1, 0xFF);
        GL11.glStencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_REPLACE);

        RenderSystem.depthMask(true);
        stack.push();
        StatsHandler stats = tardis.stats();
        String name = stats.getName();
        stack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180));
        Vector3f scale = tardis.travel().getScale();
        if (name.equalsIgnoreCase("grumm") || name.equalsIgnoreCase("dinnerbone")) {
            stack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90f));
            stack.translate(0, scale.y() + 0.25f, scale.z() - 1.7f);
        }
        ExteriorVariantSchema parent = variant.parent();
        Vec3d vec = parent.getPortalPosition();
        if (vec == null) vec = Vec3d.ZERO;

        stack.translate(vec.x, -vec.y - parent.portalHeight() / 2f, vec.z);
        stack.scale((float) parent.portalWidth() * scale.x(),
                (float) parent.portalHeight() * scale.y(), scale.z());

        if (client.getEntityRenderDispatcher().shouldRenderHitboxes()) {
            stack.push();
            stack.translate(0, 0, 0.8);
            client.getItemRenderer().renderItem(Items.BLUE_STAINED_GLASS_PANE.getDefaultStack(), ModelTransformationMode.FIXED, LightmapTextureManager.MAX_LIGHT_COORDINATE, 0, stack, consumers, client.world, 0);
            stack.pop();
        }

        RenderLayer whichOne = AITModClient.CONFIG.greenScreenBOTI ?
                RenderLayer.getDebugFilledBox() : RenderLayer.getEndGateway();
        float[] colorsForGreenScreen = AITModClient.CONFIG.greenScreenBOTI ? new float[]{0, 1, 0, 1} : new float[] {(float) skyColor.x, (float) skyColor.y, (float) skyColor.z};
        mask.render(stack, botiProvider.getBuffer(whichOne), light, OverlayTexture.DEFAULT_UV, ExteriorRenderer.packColor(colorsForGreenScreen[0], colorsForGreenScreen[1], colorsForGreenScreen[2], 1));
        botiProvider.draw();

        if (!AITModClient.CONFIG.greenScreenBOTI)
            BOTIFog.fogVoid(stack, botiProvider, mask, exterior.getPos().toCenterPos().add(0, 0.5, 0)
                    .subtract(client.gameRenderer.getCamera().getPos()));

        profiler.visit("ait_boti_draw_flush");
        stack.pop();

        profiler.swap("ait:boti_ext_fbo_depth");

        copyDepth(BOTI_HANDLER.afbo, client.getFramebuffer());
        profiler.visit("ait_boti_blit");

        BOTI_HANDLER.afbo.beginWrite(false);
        GL11.glClear(GL11.GL_DEPTH_BUFFER_BIT);

        profiler.swap("ait:boti_ext_doors");

        GL11.glStencilMask(0x00);
        GL11.glStencilFunc(GL11.GL_EQUAL, 1, 0xFF);

        stack.push();
        stack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180));
        if (name.equalsIgnoreCase("grumm") || name.equalsIgnoreCase("dinnerbone")) {
            stack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90f));
            stack.translate(0, scale.y + 0.25f, scale.z -1.7f);
        }
        stack.scale(scale.x(), scale.y(), scale.z());

        frame.renderDoors(tardis, exterior, frame.getPart(), stack, botiProvider.getBuffer(AITRenderLayers.getBotiInterior(variant.texture())), light, OverlayTexture.DEFAULT_UV, ExteriorRenderer.packColor(1, 1F, 1.0F, 1.0F), true);
        botiProvider.draw();
        profiler.visit("ait_boti_draw_flush");
        stack.pop();

        profiler.swap("ait:boti_ext_biome");

        stack.push();
        stack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180));
        if (name.equalsIgnoreCase("grumm") || name.equalsIgnoreCase("dinnerbone")) {
            stack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90f));
            stack.translate(0, scale.y() + 0.25f, scale.z() -1.7f);
        }
        stack.scale(scale.x(), scale.y(), scale.z());

        if (variant != ClientExteriorVariantRegistry.CORAL_GROWTH) {
            BiomeHandler handler = tardis.handler(TardisComponent.Id.BIOME);
            Identifier biomeTexture = handler.getBiomeKey().get(variant.overrides());
            if (biomeTexture != null)
                frame.renderDoors(tardis, exterior, frame.getPart(), stack,
                        botiProvider.getBuffer(AITRenderLayers.getEntityTranslucentCull(biomeTexture)),
                        light, OverlayTexture.DEFAULT_UV, ExteriorRenderer.packColor(1, 1F, 1.0F, 1.0F), true);
        }
        botiProvider.draw();
        profiler.visit("ait_boti_draw_flush");
        stack.pop();

        profiler.swap("ait:boti_ext_emission");

        stack.push();
        stack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180));
        if (name.equalsIgnoreCase("grumm") || name.equalsIgnoreCase("dinnerbone")) {
            stack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90f));
            stack.translate(0, scale.y + 0.25f, scale.z -1.7f);
        }
        stack.scale(scale.x(), scale.y(), scale.z());
        if (variant.emission() != null && !variant.emission().equals(DatapackConsole.EMPTY)) {
            float u = 1;
            float t = 1;
            float s = 1;

            if ((stats.getName() != null && "partytardis".equalsIgnoreCase(stats.getName()) || !tardis.extra().getInsertedDisc().isEmpty())) {
                int m = 25;
                int n = client.player.age / m + client.player.getId();
                int o = DyeColor.values().length;
                int p = n % o;
                int q = (n + 1) % o;
                float r = ((float) (client.player.age % m)) / m;
                int fs = SheepEntity.getRgbColor(DyeColor.byId(p));
                int gs = SheepEntity.getRgbColor(DyeColor.byId(q));
                s = MathHelper.lerp(r, ColorHelper.Argb.getRed(fs), ColorHelper.Argb.getRed(gs)) / 255f;
                t = MathHelper.lerp(r, ColorHelper.Argb.getGreen(fs), ColorHelper.Argb.getGreen(gs)) / 255f;
                u = MathHelper.lerp(r, ColorHelper.Argb.getBlue(fs), ColorHelper.Argb.getBlue(gs)) / 255f;
            }

            boolean power = tardis.fuel().hasPower();
            boolean alarms = tardis.alarm().isEnabled();

            float red = power ? s : alarms ? 0.3f : 0;
            float green = power ? alarms ? 0.3f : t : 0;
            float blue = power ? alarms ? 0.3f : u : 0;

            frame.renderDoors(tardis, exterior, frame.getPart(), stack, botiProvider.getBuffer(AITRenderLayers.tardisEmissiveCullZOffset(variant.emission())), LightmapTextureManager.MAX_LIGHT_COORDINATE,
                    OverlayTexture.DEFAULT_UV, ExteriorRenderer.packColor(red, green, blue, 1.0F), true);
            botiProvider.draw();
            profiler.visit("ait_boti_draw_flush");
        }
        stack.pop();

        profiler.swap("ait:boti_ext_fbo_resolve");

        client.getFramebuffer().beginWrite(true);

        BOTI.copyColor(BOTI_HANDLER.afbo, client.getFramebuffer());
        profiler.visit("ait_boti_blit");

        BOTI.restoreStencil();

        profiler.pop();

        stack.pop();
        BOTIFog.restore();
    }
}
