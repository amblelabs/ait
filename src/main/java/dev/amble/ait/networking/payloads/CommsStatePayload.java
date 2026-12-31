package dev.amble.ait.networking.payloads;

import java.util.List;
import java.util.UUID;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.tardis.comms.TardisComms;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Uuids;

public record CommsStatePayload(TardisComms.Status status, String other, boolean handset, String number, List<Contact> contacts, List<Message> messages) implements CustomPayload {

    public static final Id<CommsStatePayload> ID = new Id<>(AITMod.id("comms_state"));

    public record Contact(UUID id, String name) {
        public static final PacketCodec<RegistryByteBuf, Contact> CODEC = PacketCodec.tuple(
                Uuids.PACKET_CODEC, Contact::id,
                PacketCodecs.STRING, Contact::name,
                Contact::new);
    }

    public record Message(UUID id, String from, long time, int seconds) {
        public static final PacketCodec<RegistryByteBuf, Message> CODEC = PacketCodec.tuple(
                Uuids.PACKET_CODEC, Message::id,
                PacketCodecs.STRING, Message::from,
                PacketCodecs.VAR_LONG, Message::time,
                PacketCodecs.VAR_INT, Message::seconds,
                Message::new);
    }

    public static final PacketCodec<RegistryByteBuf, CommsStatePayload> CODEC = PacketCodec.tuple(
            PacketCodecs.indexed(i -> TardisComms.Status.values()[i], TardisComms.Status::ordinal), CommsStatePayload::status,
            PacketCodecs.STRING, CommsStatePayload::other,
            PacketCodecs.BOOL, CommsStatePayload::handset,
            PacketCodecs.STRING, CommsStatePayload::number,
            Contact.CODEC.collect(PacketCodecs.toList()), CommsStatePayload::contacts,
            Message.CODEC.collect(PacketCodecs.toList()), CommsStatePayload::messages,
            CommsStatePayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
