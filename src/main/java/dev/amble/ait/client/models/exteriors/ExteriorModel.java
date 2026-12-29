package dev.amble.ait.client.models.exteriors;

import dev.amble.ait.api.tardis.link.v2.Linkable;
import dev.amble.ait.client.models.AnimatedModel;
import dev.amble.ait.client.models.doors.DoorModel;
import dev.amble.ait.client.tardis.ClientTardis;
import dev.amble.ait.core.blockentities.ExteriorBlockEntity;
import dev.amble.ait.core.tardis.handler.DoorHandler;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;

public interface ExteriorModel extends AnimatedModel<ExteriorBlockEntity> {
    <T extends Entity & Linkable> void renderEntity(T falling, ModelPart root, MatrixStack matrices, VertexConsumer vertexConsumer, int light, int overlay, int color);
    void renderDoors(ClientTardis tardis, ExteriorBlockEntity exterior, ModelPart root, MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color, boolean isBOTI);

    default float leftRot(DoorHandler door) {
        return DoorModel.leftRot(door, MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(false));
    }

    default float rightRot(DoorHandler door) {
        return DoorModel.rightRot(door, MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(false));
    }
}
