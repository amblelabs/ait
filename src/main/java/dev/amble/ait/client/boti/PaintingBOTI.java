package dev.amble.ait.client.boti;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.amble.ait.client.AITModClient;
import dev.amble.ait.client.models.decoration.PaintingFrameModel;
import dev.amble.ait.client.renderers.AITRenderLayers;
import dev.amble.ait.client.renderers.exteriors.ExteriorRenderer;
import org.lwjgl.opengl.GL11;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class PaintingBOTI extends BOTI {
    public static void renderBOTIPainting(MatrixStack stack, PaintingFrameModel frame,
                                          int light, SinglePartEntityModel paintingContents, Identifier frameTexture, Identifier paintingContentsTexture) {
        if (!AITModClient.CONFIG.enableTardisBOTI)
            return;

        if (client.world == null
                || client.player == null) return;

        PaintingFrameModel model = new PaintingFrameModel(PaintingFrameModel.getTexturedModelData().createModel());

        stack.push();

        client.getFramebuffer().endWrite();

        BOTI_HANDLER.setupFramebuffer();

        BOTI.copyFramebuffer(client.getFramebuffer(), BOTI_HANDLER.afbo);

        VertexConsumerProvider.Immediate botiProvider = AIT_BUF_BUILDER_STORAGE.getBotiVertexConsumer();

        model.render(stack, botiProvider.getBuffer(AITRenderLayers.getEntityCutout(frameTexture)), light, OverlayTexture.DEFAULT_UV, ExteriorRenderer.packColor(1, 1, 1, 1));
        botiProvider.draw();

        stack.translate(0, 0, -0.125);

        boolean stencil = GL11.glIsEnabled(GL11.GL_STENCIL_TEST);
        int func = GL11.glGetInteger(GL11.GL_STENCIL_FUNC);
        int ref = GL11.glGetInteger(GL11.GL_STENCIL_REF);
        int valueMask = GL11.glGetInteger(GL11.GL_STENCIL_VALUE_MASK);
        int writeMask = GL11.glGetInteger(GL11.GL_STENCIL_WRITEMASK);
        int fail = GL11.glGetInteger(GL11.GL_STENCIL_FAIL);
        int zFail = GL11.glGetInteger(GL11.GL_STENCIL_PASS_DEPTH_FAIL);
        int zPass = GL11.glGetInteger(GL11.GL_STENCIL_PASS_DEPTH_PASS);

        // Enable stencil testing and clear the stencil buffer
        GL11.glEnable(GL11.GL_STENCIL_TEST);
        GL11.glStencilMask(0xFF);
        GL11.glClear(GL11.GL_STENCIL_BUFFER_BIT);
        GL11.glStencilFunc(GL11.GL_ALWAYS, 1, 0xFF);
        GL11.glStencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_REPLACE);

        // Render the mask overtop the interior of the interior stuff

        RenderSystem.depthMask(true);
        stack.push();
        frame.renderWithFbo(stack, botiProvider, 0xf000f0, OverlayTexture.DEFAULT_UV, ExteriorRenderer.packColor(0, 0, 0, 1), frameTexture);
        botiProvider.draw();
        BOTI.copyDepth(BOTI_HANDLER.afbo, client.getFramebuffer());

        BOTI_HANDLER.afbo.beginWrite(false);
        GL11.glClear(GL11.GL_DEPTH_BUFFER_BIT);
        stack.pop();

        GL11.glStencilMask(0x00);
        GL11.glStencilFunc(GL11.GL_EQUAL, 1, 0xFF);

        stack.push();
        stack.translate(0, 0, -4f);
        RenderSystem.enableCull();
        paintingContents.render(stack, botiProvider.getBuffer(AITRenderLayers.getBotiInterior(paintingContentsTexture)), 0xf000f0, OverlayTexture.DEFAULT_UV, ExteriorRenderer.packColor(1, 1, 1, 1));
        RenderSystem.disableCull();
        botiProvider.draw();
        stack.pop();

        client.getFramebuffer().beginWrite(true);

        BOTI.copyColor(BOTI_HANDLER.afbo, client.getFramebuffer());

        GL11.glStencilFunc(func, ref, valueMask);
        GL11.glStencilOp(fail, zFail, zPass);
        GL11.glStencilMask(writeMask);

        if (!stencil)
            GL11.glDisable(GL11.GL_STENCIL_TEST);

        RenderSystem.depthMask(true);

        stack.pop();
    }
}
