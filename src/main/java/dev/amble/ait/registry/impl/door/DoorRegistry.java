package dev.amble.ait.registry.impl.door;


import dev.amble.ait.AITMod;
import dev.amble.ait.data.schema.door.DatapackDoor;
import dev.amble.ait.data.schema.door.DoorSchema;
import dev.amble.ait.data.schema.door.impl.*;
import dev.amble.ait.data.schema.door.impl.exclusive.BlueBoxDoorVariant;
import dev.amble.ait.data.schema.door.impl.exclusive.DoomDoorVariant;
import dev.amble.lib.register.datapack.SimpleDatapackRegistry;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.List;

public class DoorRegistry extends SimpleDatapackRegistry<DoorSchema> {
    private static DoorRegistry INSTANCE;

    private DoorRegistry() {
        super(DatapackDoor::fromInputStream, DatapackDoor.CODEC.xmap(door -> (DoorSchema) door, schema -> (DatapackDoor) schema), "door", true, AITMod.MOD_ID);
    }

    public static DoorRegistry getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new DoorRegistry();
        }
        return INSTANCE;
    }

    @Override
    public void onCommonInit() {
        super.onCommonInit();
        this.defaults();
    }

    public static DoorSchema TARDIM;
    public static DoorSchema CLASSIC;
    public static DoorSchema CLASSIC_HUDOLIN;
    public static DoorSchema BOOTH;
    public static DoorSchema CAPSULE;
    public static DoorSchema BOX;
    public static DoorSchema BOX_CORAL;
    public static DoorSchema BOX_RENAISSANCE;
    public static DoorSchema HEAD;
    public static DoorSchema GROWTH;
    public static DoorSchema PLINTH;
    public static DoorSchema RENEGADE;
    public static DoorSchema BOOKSHELF;
    public static DoorSchema GEOMETRIC;
    public static DoorSchema STALLION;
    public static DoorSchema ADAPTIVE;
    public static DoorSchema DALEK_MOD;
    public static DoorSchema PRESENT;
    public static DoorSchema PIPE;

    public static DoorSchema DOOM;
    public static DoorSchema BLUE_BOX;

    @Override
    public DoorSchema fallback() {
        return CAPSULE;
    }

    @Override
    public void syncToClient(ServerPlayerEntity player) {
        List<DoorSchema> datapacks = this.toList().stream()
                .filter(schema -> schema instanceof DatapackDoor)
                .toList();

        ServerPlayNetworking.send(player,
                new SimpleDatapackRegistry.SyncPayload<>(new CustomPayload.Id<>(this.packet), datapacks));
    }

    @Override
    public void readFromServer(List<DoorSchema> values) {
        this.REGISTRY.values().removeIf(schema -> schema instanceof DatapackDoor);
        values.forEach(this::register);

        ClientDoorRegistry.syncDatapacks();
    }

    @Override
    public void readFromServer(PacketByteBuf buf) {
    }

    @Override
    protected void defaults() {
        TARDIM = register(new TardimDoorVariant());
        CLASSIC = register(new ClassicDoorVariant());
        CLASSIC_HUDOLIN = register(new ClassicHudolinDoorVariant());
        BOOTH = register(new BoothDoorVariant());
        CAPSULE = register(new CapsuleDoorVariant());
        BOX = register(new PoliceBoxDoorVariant());
        BOX_CORAL = register(new PoliceBoxCoralDoorVariant());
        BOX_RENAISSANCE = register(new PoliceBoxRenaissanceDoorVariant());
        HEAD = register(new EasterHeadDoorVariant());
        GROWTH = register(new CoralGrowthDoorVariant());
        PLINTH = register(new PlinthDoorVariant());
        RENEGADE = register(new RenegadeDoorVariant());
        BOOKSHELF = register(new BookshelfDoorVariant());
        GEOMETRIC = register(new GeometricDoorVariant());
        STALLION = register(new StallionDoorVariant());
        ADAPTIVE = register(new AdaptiveDoorVariant());
        DALEK_MOD = register(new DalekModDoorVariant());
        PRESENT = register(new PresentDoorVariant());
        PIPE = register(new PipeDoorVariant());

        // Exclusives
        DOOM = register(new DoomDoorVariant());
        BLUE_BOX = register(new BlueBoxDoorVariant());
    }
}
