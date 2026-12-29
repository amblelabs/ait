package dev.amble.ait.mixin.client.rendering;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.amble.ait.api.tardis.TardisClientEvents;
import dev.amble.ait.client.AITModClient;
import dev.amble.ait.client.util.ClientTardisUtil;
import dev.amble.ait.client.util.SkyboxUtil;
import dev.amble.ait.core.AITDimensions;
import dev.amble.ait.core.tardis.Tardis;
import dev.amble.ait.core.world.TardisServerWorld;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.VertexBuffer;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

@Mixin(WorldRenderer.class)
public abstract class SkyboxMixin {

    @Shadow @Final private MinecraftClient client;
    @Shadow private @Nullable ClientWorld world;
    @Shadow private @Nullable VertexBuffer lightSkyBuffer;
    @Shadow private @Nullable VertexBuffer darkSkyBuffer;
    @Shadow private @Nullable VertexBuffer starsBuffer;
    @Shadow @Final private static Identifier SUN;
    @Shadow @Final private static Identifier MOON_PHASES;

    @Shadow protected abstract void renderEndSky(MatrixStack matrices);

    @Unique private static WorldRenderContext context;
    @Unique private boolean needsSkyboxReinit = false;

    static {
        TardisClientEvents.ENTER_CLIENT_TARDIS.register(tardis -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.worldRenderer != null) {
                SkyboxMixin mixin = (SkyboxMixin) (Object) mc.worldRenderer;
                mixin.needsSkyboxReinit = true;
            }
        });
    }

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void init(CallbackInfo ci) {
        WorldRenderEvents.AFTER_SETUP.register(ctx -> context = ctx);
    }

    @Unique private static void ait$applySkyboxRotation(MatrixStack matrices, float yaw, float pitch) {
        if (yaw != 0f) matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yaw));
        if (pitch != 0f) matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(pitch));
    }

    @Inject(method = "renderSky(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;FLnet/minecraft/client/render/Camera;ZLjava/lang/Runnable;)V", at = @At("HEAD"), cancellable = true)
    private void ait$renderSky(Matrix4f positionMatrix, Matrix4f projectionMatrix, float tickDelta, Camera camera,
                               boolean thickFog, Runnable fogCallback, CallbackInfo ci) {
        if (this.world == null)
            return;

        if (this.needsSkyboxReinit && ClientTardisUtil.getCurrentTardis() != null)
            this.needsSkyboxReinit = false;

        MatrixStack matrices = new MatrixStack();
        matrices.multiplyPositionMatrix(positionMatrix);

        if (TardisServerWorld.isTardisDimension(this.world)) {
            this.renderSkyDynamically(matrices, projectionMatrix, tickDelta, camera, fogCallback, ci);
            this.world.getProfiler().swap("projector");
        }

        if (this.world.getRegistryKey() == AITDimensions.TIME_VORTEX_WORLD) {
            SkyboxUtil.renderVortexSky(matrices);
            ci.cancel();
        }

        if (this.world.getRegistryKey() == AITDimensions.MOON) {
            SkyboxUtil.renderMoonSky(matrices, fogCallback, this.starsBuffer, world, tickDelta, projectionMatrix);
            ci.cancel();
        }

        if (this.world.getRegistryKey() == AITDimensions.MARS) {
            SkyboxUtil.renderMarsSky(matrices, fogCallback, this.starsBuffer, world, tickDelta, projectionMatrix, ci);
        }

        if (this.world.getRegistryKey() == AITDimensions.SPACE) {
            SkyboxUtil.renderSpaceSky(false, matrices, fogCallback, this.starsBuffer, world, tickDelta, projectionMatrix);
            ci.cancel();
        }
    }

    @Unique private void renderSkyDynamically(MatrixStack matrices, Matrix4f projectionMatrix, float tickDelta, Camera camera,
                                              Runnable fogCallback, CallbackInfo ci) {
        if (!AITModClient.CONFIG.environmentProjector || context == null) {
            SkyboxUtil.renderTardisSky(matrices);
            ci.cancel();
            return;
        }

        Tardis tardis = ClientTardisUtil.getCurrentTardis();

        if (tardis == null || tardis.stats() == null || tardis.stats().skybox() == null)
            return;

        RegistryKey<World> skyboxWorld = tardis.stats().skybox().get();
        float skyboxYaw = tardis.stats().skyboxYaw().get();
        float skyboxPitch = tardis.stats().skyboxPitch().get();

        if (skyboxWorld == World.NETHER) {
            // TODO: nether sky
            SkyboxUtil.renderTardisSky(matrices);
            ci.cancel();
            return;
        }

        matrices.push();
        ait$applySkyboxRotation(matrices, skyboxYaw, skyboxPitch);

        if (skyboxWorld == World.OVERWORLD) {
            this.renderOverworldSky(matrices, projectionMatrix, tickDelta, camera, fogCallback);
            ci.cancel();
        } else if (skyboxWorld == World.END) {
            this.renderEndSky(matrices);
            ci.cancel();
        } else if (skyboxWorld == AITDimensions.SPACE) {
            SkyboxUtil.renderSpaceSky(true, matrices, fogCallback, this.starsBuffer, world, tickDelta, projectionMatrix);
            ci.cancel();
        } else if (skyboxWorld == AITDimensions.MOON) {
            SkyboxUtil.renderMoonSky(0f, matrices, fogCallback, this.starsBuffer, world, tickDelta, projectionMatrix);
            ci.cancel();
        } else if (skyboxWorld == AITDimensions.MARS) {
            SkyboxUtil.renderMarsSky(matrices, fogCallback, this.starsBuffer, world, tickDelta, projectionMatrix, ci);
        } else if (skyboxWorld == AITDimensions.TIME_VORTEX_WORLD) {
            SkyboxUtil.renderVortexSky(matrices, tardis);
            ci.cancel();
        } else {
            DimensionRenderingRegistry.SkyRenderer renderer = DimensionRenderingRegistry.getSkyRenderer(skyboxWorld);

            if (renderer != null) {
                renderer.render(context);
                ci.cancel();
            }
        }

        matrices.pop();
    }

    @Unique private void renderOverworldSky(MatrixStack matrices, Matrix4f projectionMatrix, float tickDelta, Camera camera,
                                            Runnable fogCallback) {
        Vec3d sky = world.getSkyColor(camera.getPos(), tickDelta);
        Tessellator tessellator = Tessellator.getInstance();

        BackgroundRenderer.applyFogColor();
        RenderSystem.depthMask(false);
        RenderSystem.setShaderColor((float) sky.x, (float) sky.y, (float) sky.z, 1.0f);

        ShaderProgram shader = RenderSystem.getShader();

        this.lightSkyBuffer.bind();
        this.lightSkyBuffer.draw(matrices.peek().getPositionMatrix(), projectionMatrix, shader);
        VertexBuffer.unbind();
        RenderSystem.enableBlend();

        float[] fog = world.getDimensionEffects().getFogColorOverride(world.getSkyAngle(tickDelta), tickDelta);

        if (fog != null) {
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);

            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0f));
            float flip = MathHelper.sin(world.getSkyAngleRadians(tickDelta)) < 0.0f ? 180.0f : 0.0f;
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(flip));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(90.0f));

            Matrix4f matrix = matrices.peek().getPositionMatrix();
            BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);
            buffer.vertex(matrix, 0.0f, 100.0f, 0.0f).color(fog[0], fog[1], fog[2], fog[3]);

            for (int n = 0; n <= 16; n++) {
                float angle = n * ((float) Math.PI * 2) / 16.0f;
                float sin = MathHelper.sin(angle);
                float cos = MathHelper.cos(angle);

                buffer.vertex(matrix, sin * 120.0f, cos * 120.0f, -cos * 40.0f * fog[3])
                        .color(fog[0], fog[1], fog[2], 0.0f);
            }

            BufferRenderer.drawWithGlobalProgram(buffer.end());
            matrices.pop();
        }

        RenderSystem.blendFuncSeparate(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE,
                GlStateManager.SrcFactor.ONE, GlStateManager.DstFactor.ZERO);

        matrices.push();
        float clear = 1.0f - world.getRainGradient(tickDelta);

        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, clear);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-90.0f));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(world.getSkyAngle(tickDelta) * 360.0f));

        Matrix4f celestial = matrices.peek().getPositionMatrix();

        float size = 30.0f;
        RenderSystem.setShader(GameRenderer::getPositionTexProgram);
        RenderSystem.setShaderTexture(0, SUN);

        BufferBuilder sun = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
        sun.vertex(celestial, -size, 100.0f, -size).texture(0.0f, 0.0f);
        sun.vertex(celestial, size, 100.0f, -size).texture(1.0f, 0.0f);
        sun.vertex(celestial, size, 100.0f, size).texture(1.0f, 1.0f);
        sun.vertex(celestial, -size, 100.0f, size).texture(0.0f, 1.0f);
        BufferRenderer.drawWithGlobalProgram(sun.end());

        size = 20.0f;
        RenderSystem.setShaderTexture(0, MOON_PHASES);

        int phase = world.getMoonPhase();
        int column = phase % 4;
        int row = phase / 4 % 2;
        float u0 = column / 4.0f;
        float v0 = row / 2.0f;
        float u1 = (column + 1) / 4.0f;
        float v1 = (row + 1) / 2.0f;

        BufferBuilder moon = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
        moon.vertex(celestial, -size, -100.0f, size).texture(u1, v1);
        moon.vertex(celestial, size, -100.0f, size).texture(u0, v1);
        moon.vertex(celestial, size, -100.0f, -size).texture(u0, v0);
        moon.vertex(celestial, -size, -100.0f, -size).texture(u1, v0);
        BufferRenderer.drawWithGlobalProgram(moon.end());

        float stars = world.getStarBrightness(tickDelta) * clear;

        if (stars > 0.0f) {
            RenderSystem.setShaderColor(stars, stars, stars, stars);
            BackgroundRenderer.clearFog();

            this.starsBuffer.bind();
            this.starsBuffer.draw(matrices.peek().getPositionMatrix(), projectionMatrix,
                    GameRenderer.getPositionProgram());
            VertexBuffer.unbind();
            fogCallback.run();
        }

        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        matrices.pop();

        RenderSystem.setShaderColor(0.0f, 0.0f, 0.0f, 1.0f);
        double depth = this.client.player.getCameraPosVec(tickDelta).y
                - this.world.getLevelProperties().getSkyDarknessHeight(this.world);

        if (depth < 0.0) {
            matrices.push();
            matrices.translate(0.0f, 12.0f, 0.0f);

            this.darkSkyBuffer.bind();
            this.darkSkyBuffer.draw(matrices.peek().getPositionMatrix(), projectionMatrix, shader);
            VertexBuffer.unbind();
            matrices.pop();
        }

        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.depthMask(true);
    }
}