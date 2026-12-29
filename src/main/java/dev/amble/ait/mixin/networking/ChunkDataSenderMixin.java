package dev.amble.ait.mixin.networking;

import dev.amble.ait.api.tardis.TardisEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.server.network.ChunkDataSender;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;

@Mixin(value = ChunkDataSender.class, priority = 1001)
public class ChunkDataSenderMixin {

    @Inject(method = "unload", at = @At("TAIL"))
    private void ait$unload(ServerPlayerEntity player, ChunkPos pos, CallbackInfo ci) {
        if (player.isAlive())
            TardisEvents.UNLOAD_TARDIS.invoker().unload(player, pos);
    }

    @Inject(method = "sendChunkData", at = @At("RETURN"))
    private static void ait$sendChunkData(ServerPlayNetworkHandler handler, ServerWorld world, WorldChunk chunk, CallbackInfo ci) {
        TardisEvents.SYNC_TARDIS.invoker().sync(handler.player, chunk.getPos());
    }
}