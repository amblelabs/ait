package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BOTISyncS2CPacket implements CustomPayload {
    public static final CustomPayload.Id<BOTISyncS2CPacket> ID = new CustomPayload.Id<>(AITMod.id("boti_sync"));
    public static final PacketCodec<PacketByteBuf, BOTISyncS2CPacket> CODEC =
            PacketCodec.of(BOTISyncS2CPacket::write, BOTISyncS2CPacket::new);

    private final BlockPos pos;
    private final RegistryKey<World> targetWorld;
    private final BlockPos targetPos;

    public BOTISyncS2CPacket(BlockPos pos, RegistryKey<World> targetWorld, BlockPos targetPos) {
        this.pos = pos;
        this.targetWorld = targetWorld;
        this.targetPos = targetPos;
    }

    public BOTISyncS2CPacket(PacketByteBuf buf) {
        this.pos = buf.readBlockPos();
        this.targetWorld = buf.readRegistryKey(RegistryKeys.WORLD);
        this.targetPos = buf.readBlockPos();
    }

    public void write(PacketByteBuf buf) {
        buf.writeBlockPos(this.pos);
        buf.writeRegistryKey(this.targetWorld);
        buf.writeBlockPos(this.targetPos);
    }

    @Override
    public CustomPayload.Id<BOTISyncS2CPacket> getId() {
        return ID;
    }
}