package dev.amble.ait.client.util;

import dev.amble.ait.core.tardis.util.TardisUtil;
import dev.amble.ait.networking.payloads.DoorTransitionPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class SeamlessDoorTransition {

    private static final long TIMEOUT_MS = 3000;

    private static boolean pending;
    private static long startedAt;

    private static Vec3d velocity = Vec3d.ZERO;

    private SeamlessDoorTransition() {
    }

    public static void init() {
        ClientPlayNetworking.registerGlobalReceiver(DoorTransitionPayload.ID, (payload, context) -> {
            float turn = payload.yaw();

            context.client().execute(() -> begin(context.client(), turn));
        });
    }

    private static void begin(MinecraftClient client, float turn) {
        ClientPlayerEntity player = client.player;

        if (player == null)
            return;

        pending = true;
        startedAt = System.currentTimeMillis();

        velocity = player.getVelocity().rotateY(-turn * MathHelper.RADIANS_PER_DEGREE);
    }

    public static boolean isActive() {
        if (pending && System.currentTimeMillis() - startedAt > TIMEOUT_MS)
            pending = false;

        return pending;
    }

    public static void onPositioned(ClientPlayerEntity player) {
        if (!isActive())
            return;

        pending = false;

        float yaw = player.getYaw();
        float pitch = player.getPitch();

        player.prevYaw = yaw;
        player.prevPitch = pitch;
        player.renderYaw = yaw;
        player.lastRenderYaw = yaw;
        player.renderPitch = pitch;
        player.lastRenderPitch = pitch;

        player.setHeadYaw(yaw);
        player.prevHeadYaw = yaw;
        player.setBodyYaw(yaw);
        player.prevBodyYaw = yaw;

        player.setVelocity(velocity);
    }
}
