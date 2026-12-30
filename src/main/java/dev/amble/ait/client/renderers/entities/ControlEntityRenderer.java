package dev.amble.ait.client.renderers.entities;

import dev.amble.ait.AITMod;
import dev.amble.ait.client.AITModClient;
import dev.amble.ait.client.models.consoles.ControlModel;
import dev.amble.ait.client.renderers.SonicRendering;
import dev.amble.ait.client.renderers.exteriors.ExteriorRenderer;
import dev.amble.ait.client.util.ColorUtil;
import dev.amble.ait.core.blockentities.ConsoleBlockEntity;
import dev.amble.ait.core.entities.ConsoleControlEntity;
import dev.amble.ait.core.item.RepairToolItem;
import dev.amble.ait.core.tardis.Tardis;
import dev.amble.ait.core.tardis.control.Control;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityAttachmentType;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.RotationAxis;

@Environment(value = EnvType.CLIENT)
public class ControlEntityRenderer extends EntityRenderer<ConsoleControlEntity> {

    private static final Identifier TEXTURE = AITMod.id("textures/entity/control/sequenced.png");

    ControlModel model = new ControlModel(ControlModel.getTexturedModelData().createModel());

    public ControlEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public void render(ConsoleControlEntity entity, float yaw, float tickDelta, MatrixStack matrixStack,
            VertexConsumerProvider vertexConsumerProvider, int light) {
        super.render(entity, yaw, tickDelta, matrixStack, vertexConsumerProvider, light);

        if (SonicRendering.isPlayerHoldingScanningSonic() && AITModClient.CONFIG.showControlHitboxes) {
            renderOutline(entity, matrixStack, vertexConsumerProvider);
        }
    }

    @Override
    protected void renderLabelIfPresent(ConsoleControlEntity entity, Text text, MatrixStack matrices,
                                        VertexConsumerProvider vertexConsumers, int light, float tickDelta) {
        double d = this.dispatcher.getSquaredDistanceToCamera(entity);

        if (d > 4096.0)
            return;

        Text name = entity.getCustomName();

        if (name == null)
            return;

        if (!entity.isLinked())
            return;

        Tardis tardis = entity.tardis().get();

        if (tardis == null)
            return;

        Control control = entity.getControl();
        Text label = control != null ? control.getName(tardis) : name;

        TextRenderer textRenderer = this.getTextRenderer();
        float h = (float) -textRenderer.getWidth(label) / 2;
        Vec3d labelPos = entity.getAttachments().getPointNullable(EntityAttachmentType.NAME_TAG, 0, entity.getYaw(tickDelta));
        float f = labelPos == null ? entity.getHeight() : (float) labelPos.y + 0.2f;

        matrices.push();
        matrices.translate(0.0f, f, 0.0f);
        matrices.multiply(this.dispatcher.getRotation());
        matrices.scale(-0.0075f, -0.0075f, 0.0075f);

        Matrix4f matrix4f = matrices.peek().getPositionMatrix();
        HitResult hitresult = MinecraftClient.getInstance().crosshairTarget;

        if (hitresult != null) {
            boolean isPlayerLookingWithSonic = isPlayerLookingAtControlWithSonic(hitresult, entity);
            OrderedText nameOrdered = label.asOrderedText();

            if (isPlayerLookingWithSonic) {
                textRenderer.drawWithOutline(nameOrdered, h, -10f, 0xF0F0F0, 0x000000,
                        matrix4f, vertexConsumers, 0xFF);

                Text health = healthText(entity.getDurability());
                float hx = (float) -textRenderer.getWidth(health) / 2;
                textRenderer.drawWithOutline(health.asOrderedText(), hx, 0f, 0xFFFFFF, 0x000000,
                        matrix4f, vertexConsumers, 0xFF);
            }
        }

        matrices.pop();

        if (hitresult == null)
            return;

        boolean sonicInConsole = isScanningSonicInConsole(entity);
        boolean handlesInConsole = isHandlesInConsole(entity);

        if (!entity.isPartOfSequence() || (!sonicInConsole && !handlesInConsole)) return;

        matrices.push();
        matrices.scale(0.4f, 0.4f, 0.4f);
        matrices.multiply(RotationAxis.NEGATIVE_X.rotationDegrees(180f));
        matrices.translate(0, (-2 - entity.getControlHeight() / 2) + entity.getWorld().random.nextFloat() * 0.02, 0);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(false) % 180));

        float alpha = entity.getWorld().random.nextInt(32) != 6 ? 0.4f : 0.05f;
        float red = entity.wasSequenced() ? 0.0f : 1.0f;
        float green = (entity.wasSequenced()) ? 1.0f : 1 - (entity.getSequencePercentage());

        this.model.render(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(TEXTURE)), light,
                OverlayTexture.DEFAULT_UV,
                ColorUtil.packColor(red, green, 0, alpha));

        this.model.render(matrices, vertexConsumers.getBuffer(RenderLayer.getEyes(TEXTURE)), 0xFF00F0,
                OverlayTexture.DEFAULT_UV,
                ColorUtil.packColor(red, green, 0, alpha));

        matrices.pop();
    }

    private static void renderOutline(Entity entity, MatrixStack matrices,
            VertexConsumerProvider vertexConsumers) {
        VertexConsumer vertices = vertexConsumers.getBuffer(RenderLayer.LINES);

        Box box = entity.getBoundingBox().offset(-entity.getX(), -entity.getY(), -entity.getZ());
        WorldRenderer.drawBox(matrices, vertices, box, 0.0f, 0.8f, 1.0f, 1.0f);
    }

    private static boolean isPlayerLookingAtControlWithSonic(HitResult hitResult, ConsoleControlEntity entity) {
        PlayerEntity player = MinecraftClient.getInstance().player;

        if (player == null || !(hitResult instanceof EntityHitResult entityHit))
            return false;

        Entity hitEntity = entityHit.getEntity();

        if (hitEntity == null)
            return false;

        if (!hitEntity.equals(entity))
            return false;

        if (player.getMainHandStack().getItem() instanceof RepairToolItem
                || player.getOffHandStack().getItem() instanceof RepairToolItem)
            return true;

        ItemStack sonic = SonicRendering.getSonicStack(player);

        return sonic != null && SonicRendering.isScanningSonic(sonic);
    }

    private static Text healthText(float durability) {
        float normalized = ConsoleControlEntity.DurabilityStates.normalize(durability);
        int percent = Math.round(normalized * 100);
        int color;

        if (normalized >= 0.75f)
            color = 0x55FF55;
        else if (normalized >= 0.5f)
            color = 0xFFFF55;
        else if (normalized >= 0.25f)
            color = 0xFFA500;
        else
            color = 0xFF5555;

        Text value = Text.literal(percent + "%").styled(style -> style.withColor(color));
        return Text.translatable("text.ait.control.health", value).styled(style -> style.withColor(0xFFFFFF));
    }

    private static boolean isScanningSonicInConsole(ConsoleControlEntity entity) {
        if (entity.getConsole() == null) return false;

        ConsoleBlockEntity console = entity.getConsole();

        if (console.getSonicScrewdriver() == null || console.getSonicScrewdriver().isEmpty()) return false;

        ItemStack sonic = console.getSonicScrewdriver();

        if (sonic == null) {
            return false;
        }

        return SonicRendering.isScanningSonic(sonic);
    }

    private static boolean isHandlesInConsole(ConsoleControlEntity entity) {
        ConsoleBlockEntity console = entity.getConsole();
        if (console  == null) return false;

        if (!console.isLinked()) return false;

        Tardis tardis = console.tardis().get();
        return (tardis != null && tardis.butler().getHandles() != null);
    }

    @Override
    public Identifier getTexture(ConsoleControlEntity controlEntity) {
        return TEXTURE;
    }
}
