package dev.amble.ait.core.tardis.manager;

import java.util.*;

import dev.amble.ait.AITMod;
import dev.amble.ait.api.tardis.TardisComponent;
import dev.amble.ait.api.tardis.TardisEvents;
import dev.amble.ait.api.tardis.WorldWithTardis;
import dev.amble.ait.api.tardis.link.v2.Linkable;
import dev.amble.ait.core.tardis.ServerTardis;
import dev.amble.ait.core.tardis.Tardis;
import dev.amble.ait.core.tardis.manager.old.DeprecatedServerTardisManager;
import dev.amble.ait.core.tardis.util.NetworkUtil;
import dev.amble.ait.data.properties.Value;
import dev.amble.ait.networking.payloads.SendBulkTardisPayload;
import dev.amble.ait.networking.payloads.SendComponentPayload;
import dev.amble.ait.networking.payloads.SendTardisPayload;
import dev.amble.ait.registry.impl.TardisComponentRegistry;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.ChunkPos;

public class ServerTardisManager extends DeprecatedServerTardisManager {

    private static ServerTardisManager instance;

    private final Set<ServerTardis> delta = new HashSet<>();
    private final Set<UUID> ids = new HashSet<>();

    public static void init() {
        instance = new ServerTardisManager();
    }

    private ServerTardisManager() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> this.ids.addAll(this.fileManager.getTardisList(server)));

        TardisEvents.SYNC_TARDIS.register(WorldWithTardis.forSync((player, tardisSet) -> {
            if (this.fileManager.isLocked())
                return;

            if (AITMod.CONFIG.sendBulk && tardisSet.size() >= 8) {
                this.sendTardisBulk(player, tardisSet);
                return;
            }

            this.sendTardisAll(player, tardisSet);
        }));

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server)
                -> this.sendTardisAll(handler.getPlayer(), NetworkUtil.findLinkedItems(handler.getPlayer())));

        EntityTrackingEvents.START_TRACKING.register((trackedEntity, player) -> {
            if (this.fileManager.isLocked())
                return;

            if (!(trackedEntity instanceof Linkable linkable) || !linkable.isLinked())
                return;

            Tardis tardis = linkable.tardis().get();

            if (tardis instanceof ServerTardis serverTardis && !isInvalid(serverTardis))
                this.sendTardisAll(player, Set.of(serverTardis));
        });

        if (DEMENTIA) {
            TardisEvents.UNLOAD_TARDIS.register(WorldWithTardis.forDesync((player, tardisSet) -> {
                for (ServerTardis tardis : tardisSet) {
                    if (isInvalid(tardis))
                        continue;

                    this.sendTardisRemoval(player, tardis);
                }
            }));
        }

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (this.fileManager.isLocked()) return;

            for (ServerTardis tardis : this.delta) {
                if (isInvalid(tardis) || !tardis.hasDelta())
                    continue;

                List<SendComponentPayload.Entry> components = new ArrayList<>();
                tardis.consumeDelta(component -> components.add(new SendComponentPayload.Entry(
                        TardisComponentRegistry.getInstance().get(component),
                        this.networkGson.toJson(component))));

                SendComponentPayload payload = new SendComponentPayload(tardis.getUuid(), components);
                NetworkUtil.getSubscribedPlayers(tardis).forEach(watching -> ServerPlayNetworking.send(watching, payload));
            }

            this.delta.clear();
        });
    }

    @Override
    public ServerTardis create(TardisBuilder builder) {
        if (this.isFull()) return null;

        ServerTardis result = super.create(builder);
        this.ids.add(result.getUuid());
        this.sendTardisAll(Set.of(result));

        return result;
    }

    private SendTardisPayload prepareSend(ServerTardis tardis) {
        return new SendTardisPayload(tardis.getUuid(), this.networkGson.toJson(tardis, ServerTardis.class));
    }

    protected void sendTardisBulk(ServerPlayerEntity player, Set<ServerTardis> set) {
        List<SendTardisPayload> payloads = set.stream().filter(tardis -> !isInvalid(tardis)).map(this::prepareSend).toList();
        ServerPlayNetworking.send(player, new SendBulkTardisPayload(payloads));
    }

    protected void sendTardisAll(ServerPlayerEntity player, Set<ServerTardis> set) {
        for (ServerTardis tardis : set) {
            if (isInvalid(tardis))
                continue;

            TardisEvents.SEND_TARDIS.invoker().send(tardis, player);
            ServerPlayNetworking.send(player, this.prepareSend(tardis));
        }
    }

    protected void sendTardisAll(Set<ServerTardis> set) {
        for (ServerTardis tardis : set) {
            if (isInvalid(tardis))
                continue;

            SendTardisPayload payload = this.prepareSend(tardis);

            NetworkUtil.getSubscribedPlayers(tardis).forEach(watching -> {
                TardisEvents.SEND_TARDIS.invoker().send(tardis, watching);
                ServerPlayNetworking.send(watching, payload);
            });
        }
    }

    public void mark(ServerWorld world, ServerTardis tardis, ChunkPos chunk) {
        ((WorldWithTardis) world).ait$lookup().put(chunk, tardis);

        NetworkUtil.getSubscribedPlayers(tardis).forEach(player ->
                TardisEvents.SYNC_TARDIS.invoker().sync(player, chunk));
    }

    public void unmark(ServerWorld world, ServerTardis tardis, ChunkPos chunk) {
        ((WorldWithTardis) world).ait$withLookup(lookup -> lookup.remove(chunk, tardis));
    }

    @Override
    public void markComponentDirty(TardisComponent component) {
        if (this.fileManager.isLocked())
            return;

        if (!(component.tardis() instanceof ServerTardis tardis))
            return;

        if (isInvalid(tardis))
            return;

        tardis.markDirty(component);
        this.delta.add(tardis);
    }

    @Override
    public void markPropertyDirty(ServerTardis tardis, Value<?> value) {
        this.markComponentDirty(value.getHolder());
    }

    @Override
    public void remove(MinecraftServer server, ServerTardis tardis) {
        super.remove(server, tardis);
        this.ids.remove(tardis.getUuid());
    }

    @Override
    public void reset() {
        this.delta.clear();
        this.ids.clear();
        super.reset();
    }

    public boolean isFull() {
        int max = AITMod.CONFIG.maxTardises;
        return max > 0 && this.ids.size() >= max;
    }

    private static boolean isInvalid(ServerTardis tardis) {
        return tardis == null || tardis.isRemoved();
    }

    public static ServerTardisManager getInstance() {
        return instance;
    }
}