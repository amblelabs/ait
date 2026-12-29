package dev.amble.ait.networking.payloads;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.world.LandingPadManager;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.world.World;

public record RequestLandingPadPayload(RegistryKey<World> world, long chunk) implements CustomPayload {
    public static final CustomPayload.Id<RequestLandingPadPayload> ID = new CustomPayload.Id<>(AITMod.id("landingpad_request"));
    public static final PacketCodec<PacketByteBuf, RequestLandingPadPayload> CODEC = PacketCodec.of(
            (payload, buf) -> {
                buf.writeRegistryKey(payload.world);
                buf.writeLong(payload.chunk);
            }, buf -> new RequestLandingPadPayload(buf.readRegistryKey(RegistryKeys.WORLD), buf.readLong()));

    @Override
    public CustomPayload.Id<RequestLandingPadPayload> getId() { return ID; }
}