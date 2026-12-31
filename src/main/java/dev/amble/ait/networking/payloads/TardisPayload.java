package dev.amble.ait.networking.payloads;

import java.util.UUID;

import net.minecraft.network.packet.CustomPayload;

public interface TardisPayload extends CustomPayload {
    UUID tardis();
}