package dev.amble.ait.networking.payloads;

import java.util.List;
import java.util.UUID;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.tardis.TardisManager;
import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Uuids;

public record SendComponentPayload(UUID tardisId, List<Entry> components) implements CustomPayload {

    public record Entry(String id, String json) {
        public static final PacketCodec<ByteBuf, Entry> CODEC = PacketCodec.tuple(PacketCodecs.STRING, Entry::id, PacketCodecs.STRING, Entry::json, Entry::new);
    }

    public static final CustomPayload.Id<SendComponentPayload> ID = new CustomPayload.Id<>(AITMod.id("tardis/send_component"));
    public static final PacketCodec<ByteBuf, SendComponentPayload> CODEC = PacketCodec.tuple(Uuids.PACKET_CODEC, SendComponentPayload::tardisId, Entry.CODEC.collect(PacketCodecs.toList()), SendComponentPayload::components, SendComponentPayload::new);

    @Override
    public CustomPayload.Id<SendComponentPayload> getId() { return ID; }
}