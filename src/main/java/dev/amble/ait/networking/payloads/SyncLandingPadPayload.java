package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.world.LandingPadManager;
import dev.amble.ait.data.landing.LandingPadRegion;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.Nullable;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.math.ChunkPos;

public record SyncLandingPadPayload(LandingPadManager.Network.Action action, @Nullable ChunkPos pos, @Nullable LandingPadRegion region) implements CustomPayload {
    public static final CustomPayload.Id<SyncLandingPadPayload> ID = new CustomPayload.Id<>(AITMod.id("landingpad_sync"));
    public static final PacketCodec<PacketByteBuf, SyncLandingPadPayload> CODEC = PacketCodec.of(SyncLandingPadPayload::write, SyncLandingPadPayload::read);
    private static final PacketCodec<ByteBuf, LandingPadRegion> REGION_CODEC = PacketCodecs.codec(LandingPadRegion.CODEC);

    private void write(PacketByteBuf buf) {
        buf.writeEnumConstant(this.action);

        if (this.action == LandingPadManager.Network.Action.CLEAR) return;
        buf.writeChunkPos(this.pos);
        if (this.action == LandingPadManager.Network.Action.ADD) REGION_CODEC.encode(buf, this.region);
    }

    private static SyncLandingPadPayload read(PacketByteBuf buf) {
        LandingPadManager.Network.Action action = buf.readEnumConstant(LandingPadManager.Network.Action.class);

        if (action == LandingPadManager.Network.Action.CLEAR)
            return new SyncLandingPadPayload(action, null, null);

        ChunkPos pos = buf.readChunkPos();
        LandingPadRegion region = action == LandingPadManager.Network.Action.ADD ? REGION_CODEC.decode(buf) : null;

        return new SyncLandingPadPayload(action, pos, region);
    }

    @Override
    public CustomPayload.Id<SyncLandingPadPayload> getId() { return ID; }
}