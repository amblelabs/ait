package dev.amble.ait.registry.impl.console;

import java.util.ArrayList;
import java.util.List;

import dev.amble.ait.data.datapack.DatapackConsole;
import dev.amble.ait.data.schema.console.ConsoleTypeSchema;
import dev.amble.ait.data.schema.console.type.*;
import dev.amble.ait.networking.payloads.SyncPayload;
import dev.amble.lib.register.datapack.DatapackRegistry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.server.network.ServerPlayerEntity;

public class ConsoleRegistry extends DatapackRegistry<ConsoleTypeSchema> {
    private static final ConsoleRegistry INSTANCE = new ConsoleRegistry();

    public static ConsoleRegistry getInstance() {
        return INSTANCE;
    }

    @Override
    public ConsoleTypeSchema fallback() {
        return HARTNELL;
    }

    @Override
    public void syncToClient(ServerPlayerEntity player) {
        List<DatapackConsole.SimpleType> types = new ArrayList<>();

        for (ConsoleTypeSchema schema : this.toList()) {
            if (schema instanceof DatapackConsole.SimpleType type) types.add(type);
        }

        ServerPlayNetworking.send(player, new SyncPayload(types));
    }

    @Override
    public void readFromServer(List<ConsoleTypeSchema> types) {
        this.REGISTRY.values().removeIf(schema -> schema instanceof DatapackConsole.SimpleType);
        types.forEach(this::register);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void onClientInit() {
        ClientPlayNetworking.registerGlobalReceiver(SyncPayload.ID, (payload, context) -> this.readFromServer(new ArrayList<>(payload.types())));
    }

    @Override
    public void onServerInit() {
        super.onServerInit();
    }

    @Override
    public void register() {
        super.register();
    }

    public static ConsoleTypeSchema CORAL;
    public static ConsoleTypeSchema HARTNELL;
    public static ConsoleTypeSchema COPPER;
    public static ConsoleTypeSchema TOYOTA;
    public static ConsoleTypeSchema ALNICO;
    public static ConsoleTypeSchema STEAM;
    public static ConsoleTypeSchema HUDOLIN;
    public static ConsoleTypeSchema CRYSTALLINE;
    public static ConsoleTypeSchema RENAISSANCE;
    public static ConsoleTypeSchema HOURGLASS;

    @Override
    public void onCommonInit() {
        ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) -> this.syncToClient(player));

        HARTNELL = register(new HartnellType());
        CORAL = register(new CoralType());
        COPPER = register(new CopperType());
        TOYOTA = register(new ToyotaType());
        ALNICO = register(new AlnicoType());
        STEAM = register(new SteamType());
        HUDOLIN = register(new HudolinType());
        CRYSTALLINE = register(new CrystallineType());
        RENAISSANCE = register(new RenaissanceType());
    }
}
