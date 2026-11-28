package dev.amble.ait.client.tardis.manager;

import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.google.gson.GsonBuilder;
import dev.amble.ait.AITMod;
import dev.amble.ait.api.tardis.TardisComponent;
import dev.amble.ait.client.sounds.ClientSoundManager;
import dev.amble.ait.client.tardis.ClientTardis;
import dev.amble.ait.core.tardis.Tardis;
import dev.amble.ait.core.tardis.TardisManager;
import dev.amble.ait.data.Exclude;
import dev.amble.ait.data.TardisMap;
import dev.amble.ait.registry.impl.TardisComponentRegistry;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientLoginConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import org.jetbrains.annotations.Nullable;

import net.minecraft.client.MinecraftClient;
import net.minecraft.network.PacketByteBuf;

public class ClientTardisManager extends TardisManager<ClientTardis, MinecraftClient> {

    private static ClientTardisManager instance;

    private final TardisMap.Direct<ClientTardis> lookup = new TardisMap.Direct<>();
    public final Multimap<UUID, Consumer<ClientTardis>> subscribers = ArrayListMultimap.create();

    public static void init() {
        if (FabricLoader.getInstance().getEnvironmentType() != EnvType.CLIENT)
            throw new UnsupportedOperationException("Tried to initialize ClientTardisManager on the server!");

        instance = new ClientTardisManager();
    }

    private ClientTardisManager() {
        ClientPlayNetworking.registerGlobalReceiver(SEND, (client, handler, buf, responseSender) -> this.syncTardis(buf));

        ClientPlayNetworking.registerGlobalReceiver(SEND_BULK,
                (client, handler, buf, responseSender) -> this.syncBulk(buf));

        ClientPlayNetworking.registerGlobalReceiver(REMOVE, (client, handler, buf, responseSender) -> this.remove(buf));

        ClientPlayNetworking.registerGlobalReceiver(SEND_COMPONENT, (client, handler, buf, responseSender) -> this.syncDelta(buf));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null)
                return;

            for (ClientTardis tardis : this.lookup.values()) {
                tardis.tick(client);
            }

            ClientSoundManager.tick(client);
        });

        ServerLifecycleEvents.SERVER_STOPPING.register(server -> this.reset());
        ClientLoginConnectionEvents.DISCONNECT.register((client, reason) -> this.reset());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> this.reset());
    }

    private void remove(PacketByteBuf buf) {
        UUID uuid = buf.readUuid();
        MinecraftClient.getInstance().execute(() -> this.lookup.remove(uuid));
    }

    @Override
    protected TardisMap.Direct<ClientTardis> lookup() {
        return lookup;
    }

    @Override
    @Deprecated
    public @Nullable ClientTardis demandTardis(MinecraftClient client, UUID uuid) {
        Objects.requireNonNull(uuid);
        return this.lookup.get(uuid);
    }

    @Deprecated
    public @Nullable ClientTardis demandTardis(UUID uuid) {
        return this.demandTardis(MinecraftClient.getInstance(), uuid);
    }

    public void getTardis(UUID uuid, Consumer<ClientTardis> consumer) {
        this.getTardis(MinecraftClient.getInstance(), uuid, consumer);
    }

    private void syncTardis(UUID uuid, String json) {
        try {
            ClientTardis tardis = this.networkGson.fromJson(json, ClientTardis.class);
            Tardis.init(tardis, TardisComponent.InitContext.deserialize());

            ClientTardis old = this.lookup.put(tardis);

            if (old != null)
                old.age();

            for (Consumer<ClientTardis> consumer : this.subscribers.removeAll(uuid)) {
                consumer.accept(tardis);
            }
        } catch (Throwable t) {
            AITMod.LOGGER.error("Received malformed JSON file {}", json);
            AITMod.LOGGER.error("Failed to deserialize TARDIS data: ", t);
        }
    }

    private void syncTardis(PacketByteBuf buf) {
        UUID uuid = buf.readUuid();
        String json = buf.readString();

        MinecraftClient.getInstance().execute(() -> this.syncTardis(uuid, json));
    }

    private void syncBulk(PacketByteBuf buf) {
        int count = buf.readInt();
        UUID[] uuids = new UUID[count];
        String[] jsons = new String[count];

        for (int i = 0; i < count; i++) {
            uuids[i] = buf.readUuid();
            jsons[i] = buf.readString();
        }

        MinecraftClient.getInstance().execute(() -> {
            for (int i = 0; i < count; i++) {
                this.syncTardis(uuids[i], jsons[i]);
            }
        });
    }

    private void syncDelta(PacketByteBuf buf) {
        UUID id = buf.readUuid();
        int count = buf.readShort();

        String[] rawIds = new String[count];
        String[] jsons = new String[count];

        for (int i = 0; i < count; i++) {
            rawIds[i] = buf.readString();
            jsons[i] = buf.readString();
        }

        MinecraftClient.getInstance().execute(() -> {
            ClientTardis tardis = this.demandTardis(id);

            if (tardis == null)
                return;

            for (int i = 0; i < count; i++) {
                TardisComponent.IdLike idLike = TardisComponentRegistry.getInstance().get(rawIds[i]);
                TardisComponent component = this.networkGson.fromJson(jsons[i], idLike.clazz());

                if (component == null) {
                    AITMod.LOGGER.error("Received null component for id {} in TARDIS {}", rawIds[i], tardis.getUuid());
                    continue;
                }

                TardisComponent.init(component, tardis, TardisComponent.InitContext.deserialize());
                idLike.set(tardis, component);
            }
        });
    }

    @Override
    protected GsonBuilder createGsonBuilder(Exclude.Strategy strategy) {
        return super.createGsonBuilder(strategy)
                .registerTypeAdapter(ClientTardis.class, ClientTardis.creator());
    }

    @Override
    public void getTardis(MinecraftClient client, UUID uuid, Consumer<ClientTardis> consumer) {
        if (uuid == null)
            return; // ugh

        ClientTardis result = this.lookup().get(uuid);

        if (result == null)
            return;

        consumer.accept(result);
    }

    @Override
    public void reset() {
        this.subscribers.clear();

        this.forEach(ClientTardis::dispose);
        super.reset();
    }

    @Override
    public void forEach(Consumer<ClientTardis> consumer) {
        this.lookup.forEach((uuid, tardis) -> consumer.accept(tardis));
    }

    public static ClientTardisManager getInstance() {
        return instance;
    }
}
