package dev.amble.ait.networking.payloads.gun;

import dev.amble.ait.AITMod;
import dev.amble.ait.module.gun.core.item.BaseGunItem;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record ShootGunPayload(boolean shoot, boolean ads) implements CustomPayload {
    public static final CustomPayload.Id<ShootGunPayload> ID = new CustomPayload.Id<>(AITMod.id("shoot_gun"));
    public static final PacketCodec<RegistryByteBuf, ShootGunPayload> CODEC = PacketCodec.tuple(PacketCodecs.BOOL, ShootGunPayload::shoot, PacketCodecs.BOOL, ShootGunPayload::ads, ShootGunPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}