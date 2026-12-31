package dev.amble.ait.client.overlays;

import java.awt.*;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.amble.ait.core.blockentities.UntemperedSchismBlockEntity;
import dev.amble.ait.core.blocks.UntemperedSchismBlock;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

public class UntemperedSchismOverlay implements HudRenderCallback {

    @Override
    public void onHudRender(DrawContext drawContext, RenderTickCounter delta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        MatrixStack stack = drawContext.getMatrices();

        if (mc.player == null || mc.world == null)
            return;

        if (!mc.options.getPerspective().isFirstPerson())
            return;

        if (mc.crosshairTarget == null || mc.crosshairTarget.getType() != HitResult.Type.BLOCK)
            return;

        Block block = mc.player.getWorld()
                .getBlockState(((BlockHitResult) mc.crosshairTarget).getBlockPos())
                .getBlock();
        if (!(block instanceof UntemperedSchismBlock)) return;
        UntemperedSchismBlockEntity schism = (UntemperedSchismBlockEntity) mc.player.getWorld().getBlockEntity(((BlockHitResult) mc.crosshairTarget).getBlockPos());

        if (schism == null)
            return;

        Text text = Text.translatable("overlay.ait.untempered_schism.au", (int) schism.getCurrentFuel(), (int) schism.getMaxFuel());

        stack.push();
        stack.translate((float) drawContext.getScaledWindowWidth() / 2 - (mc.textRenderer.getWidth(text)/2),
                (float) drawContext.getScaledWindowHeight() / 2 - 12,
                -10);
        drawContext.drawText(mc.textRenderer,  text, 0, 0, Color.WHITE.getRGB(), false);
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        stack.pop();
    }
}