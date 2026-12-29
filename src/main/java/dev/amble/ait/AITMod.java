package dev.amble.ait;

import static dev.amble.ait.module.planet.core.space.planet.Crater.CRATER_ID;

import java.util.*;

import dev.amble.ait.api.AITModInitializer;
import dev.amble.ait.config.AITServerConfig;
import dev.amble.ait.core.*;
import dev.amble.ait.core.advancement.TardisCriterions;
import dev.amble.ait.core.blockentities.EnvironmentProjectorBlockEntity;
import dev.amble.ait.core.blockentities.PottedSonicScrewdriverBlockEntity;
import dev.amble.ait.core.blocks.EnvironmentProjectorBlock;
import dev.amble.ait.core.commands.*;
import dev.amble.ait.core.drinks.DrinkRegistry;
import dev.amble.ait.core.engine.registry.SubSystemRegistry;
import dev.amble.ait.core.entities.FlightTardisEntity;
import dev.amble.ait.core.entities.RiftEntity;
import dev.amble.ait.core.item.SonicItem;
import dev.amble.ait.core.item.blueprint.BlueprintRegistry;
import dev.amble.ait.core.item.component.AbstractTardisPart;
import dev.amble.ait.core.item.part.MachineItem;
import dev.amble.ait.core.likes.ItemOpinionRegistry;
import dev.amble.ait.core.lock.LockedDimensionRegistry;
import dev.amble.ait.core.loot.SetBlueprintLootFunction;
import dev.amble.ait.core.sounds.flight.FlightSoundRegistry;
import dev.amble.ait.core.sounds.landing.LandingNotificationRegistry;
import dev.amble.ait.core.tardis.Tardis;
import dev.amble.ait.core.tardis.animation.v2.blockbench.BlockbenchParser;
import dev.amble.ait.core.tardis.animation.v2.datapack.TardisAnimationRegistry;
import dev.amble.ait.core.tardis.control.sound.ControlSoundRegistry;
import dev.amble.ait.core.tardis.handler.RealFlightHandler;
import dev.amble.ait.core.tardis.handler.distress.DistressCall;
import dev.amble.ait.core.tardis.manager.ServerTardisManager;
import dev.amble.ait.core.tardis.util.AsyncLocatorUtil;
import dev.amble.ait.core.tardis.util.TardisUtil;
import dev.amble.ait.core.tardis.vortex.reference.VortexReferenceRegistry;
import dev.amble.ait.core.util.CustomTrades;
import dev.amble.ait.core.util.StackUtil;
import dev.amble.ait.core.util.WorldUtil;
import dev.amble.ait.core.world.LandingPadManager;
import dev.amble.ait.core.world.RiftChunkManager;
import dev.amble.ait.data.landing.LandingPadRegion;
import dev.amble.ait.data.schema.MachineRecipeSchema;
import dev.amble.ait.module.Module;
import dev.amble.ait.module.ModuleRegistry;
import dev.amble.ait.module.planet.core.space.planet.Crater;
import dev.amble.ait.module.planet.core.world.CraterField;
import dev.amble.ait.networking.AITPayloads;
import dev.amble.ait.networking.payloads.*;
import dev.amble.ait.registry.impl.*;
import dev.amble.ait.registry.impl.console.ConsoleRegistry;
import dev.amble.ait.registry.impl.console.variant.ConsoleVariantRegistry;
import dev.amble.ait.registry.impl.door.DoorRegistry;
import dev.amble.ait.registry.impl.exterior.ExteriorVariantRegistry;
import dev.amble.lib.container.RegistryContainer;
import dev.amble.lib.register.AmbleRegistries;
import dev.amble.lib.util.ServerLifecycleHooks;
import dev.drtheo.multidim.MultiDim;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleFactory;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleRegistry;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.loot.LootTable;
import net.minecraft.particle.SimpleParticleType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTables;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.function.LootFunctionType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.ProbabilityConfig;
import net.minecraft.world.gen.feature.PlacedFeature;

public class AITMod implements ModInitializer {

    public static final String MOD_ID = "ait";
    public static final Logger LOGGER = LoggerFactory.getLogger("ait");
    public static final Random RANDOM = new Random();

    public static AITServerConfig CONFIG;
    public static final GameRules.Key<GameRules.BooleanRule> STASER_GRIEFING = GameRuleRegistry.register("staserGriefing", GameRules.Category.MISC, GameRuleFactory.createBooleanRule(true));
    public static final GameRules.Key<GameRules.BooleanRule> TARDIS_GRIEFING = GameRuleRegistry.register("tardisGriefing", GameRules.Category.MISC, GameRuleFactory.createBooleanRule(true));
    public static final GameRules.Key<GameRules.BooleanRule> TARDIS_FIRE_GRIEFING = GameRuleRegistry.register("tardisFireGriefing", GameRules.Category.MISC, GameRuleFactory.createBooleanRule(false));


    public static final RegistryKey<PlacedFeature> CUSTOM_GEODE_PLACED_KEY = RegistryKey.of(RegistryKeys.PLACED_FEATURE, Identifier.of(MOD_ID, "zeiton_geode"));

    public static final SimpleParticleType CORAL_PARTICLE = FabricParticleTypes.simple();

    // This is the Crater feature that generates in the world. It's made with AI so it sucks lol
    public static final Crater CRATER = new Crater(ProbabilityConfig.CODEC);

    public void registerParticles() {
        Registry.register(Registries.PARTICLE_TYPE, id("coral_particle"), CORAL_PARTICLE);
    }

    @Override
    public void onInitialize() {
        AITServerConfig.INSTANCE.load();
        CONFIG = AITServerConfig.INSTANCE.instance();

        AITPayloads.register();

        ServerLifecycleHooks.init();
        AsyncLocatorUtil.init();
        MultiDim.init();

        CreakRegistry.init();
        SequenceRegistry.init();
        MoodEventPoolRegistry.init();
        LandingPadManager.init();
        ControlRegistry.init();
        RiftChunkManager.init();

        AmbleRegistries.getInstance().registerAll(
                ConsoleRegistry.getInstance(),
                SonicRegistry.getInstance(),
                DesktopRegistry.getInstance(),
                ConsoleVariantRegistry.getInstance(),
                MachineRecipeRegistry.getInstance(),
                FlightSoundRegistry.getInstance(),
                LandingNotificationRegistry.getInstance(),
                VortexReferenceRegistry.getInstance(),
                BlueprintRegistry.getInstance(),
                ExteriorVariantRegistry.getInstance(),
                CategoryRegistry.getInstance(),
                TardisComponentRegistry.getInstance(),
                LockedDimensionRegistry.getInstance(),
                HumRegistry.getInstance(),
                SubSystemRegistry.getInstance(),
                ItemOpinionRegistry.getInstance(),
                DrinkRegistry.getInstance(),
                TardisAnimationRegistry.getInstance(),
                DoorRegistry.getInstance()
        );
        ControlSoundRegistry.init();
        BlockbenchParser.init();
        registerParticles();

        // For all the addon devs
        FabricLoader.getInstance().invokeEntrypoints("ait-main", AITModInitializer.class,
                AITModInitializer::onInitializeAIT);

        HandlesResponseRegistry.init();

        AITStatusEffects.init();
        AITVillagers.init();
        AITArgumentTypes.register();
        AITSounds.init();
        AITDimensions.init();

        CustomTrades.register();

        RegistryContainer.register(AITItemGroups.class, MOD_ID);
        RegistryContainer.register(AITItems.class, MOD_ID);
        RegistryContainer.register(AITBlocks.class, MOD_ID);
        RegistryContainer.register(AITBlockEntityTypes.class, MOD_ID);
        RegistryContainer.register(AITEntityTypes.class, MOD_ID);
        //RegistryContainer.register(AITPaintings.class, MOD_ID);
        ModuleRegistry.instance().onCommonInit();
        ModuleRegistry.instance().iterator().forEachRemaining(Module::registerItemGroup);

        BlueprintRegistry.BLUEPRINT_TYPE = Registry.register(Registries.LOOT_FUNCTION_TYPE,
                AITMod.id("set_blueprint"),
                new LootFunctionType<>(SetBlueprintLootFunction.CODEC));

        WorldUtil.init();
        TardisUtil.init();

        ServerTardisManager.init();
        RealFlightHandler.init();
        DistressCall.init();
        TardisCriterions.init();

        entityAttributeRegister();

        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Feature.UNDERGROUND_ORES,
                CUSTOM_GEODE_PLACED_KEY);

        Registry.register(net.minecraft.registry.Registries.FEATURE, CRATER_ID, CRATER);
        CraterField.register();

        CommandRegistrationCallback.EVENT.register(((dispatcher, registryAccess, environment) -> {
            TeleportInteriorCommand.register(dispatcher);
            SummonTardisCommand.register(dispatcher);
            SetLockedCommand.register(dispatcher);
            ThisTardisCommand.register(dispatcher);
            FuelCommand.register(dispatcher);
            SetRepairTicksCommand.register(dispatcher);
            RiftChunkCommand.register(dispatcher);
            ScaleCommand.register(dispatcher);
            TriggerMoodRollCommand.register(dispatcher);
            SetNameCommand.register(dispatcher);
            GetNameCommand.register(dispatcher);
            GetCreatorCommand.register(dispatcher);
            HomeCommand.register(dispatcher);
            SetMaxSpeedCommand.register(dispatcher);
            SetSiegeCommand.register(dispatcher);
            LinkCommand.register(dispatcher);
            UnLinkCommand.register(dispatcher);
            RemoveCommand.register(dispatcher);
            PermissionCommand.register(dispatcher);
            LoyaltyCommand.register(dispatcher);
            UnlockCommand.register(dispatcher);
            DataCommand.register(dispatcher);
            TravelDebugCommand.register(dispatcher);
            VersionCommand.register(dispatcher);
            SafePosCommand.register(dispatcher);
            ListCommand.register(dispatcher);
            LoadCommand.register(dispatcher);
            DebugCommand.register(dispatcher);

            if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
                ProfileClientCommand.register(dispatcher);
                PerfScenarioCommand.register(dispatcher);
            }

            EraseChunksCommand.register(dispatcher);
            FlightCommand.register(dispatcher);
            SetDoorParticleCommand.register(dispatcher, registryAccess);
        }));

        ServerPlayNetworking.registerGlobalReceiver(LandingCodePayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            BlockPos pos = payload.pos();
            if (!isInReach(player, pos)) return;

            LandingPadRegion region = LandingPadManager.getInstance(player.getServerWorld()).getRegionAt(pos);
            if (region == null) return;

            region.setLandingCode(payload.code());
            LandingPadManager.Network.syncTracked(LandingPadManager.Network.Action.ADD,
                    player.getServerWorld(), new ChunkPos(pos));
        });

        ServerPlayNetworking.registerGlobalReceiver(DisassembleMachinePayload.ID, (payload, context) ->
                MachineRecipeRegistry.getInstance().findMatching(payload.stack()).ifPresent(schema -> {
                    MachineItem.disassemble(context.player(), payload.stack(), schema);
                    StackUtil.playBreak(context.player());
                }));

        ServerPlayNetworking.registerGlobalReceiver(DisassemblePartPayload.ID, (payload, context) ->
                MachineRecipeRegistry.getInstance().findMatching(payload.stack()).ifPresent(schema -> {
                    AbstractTardisPart.disassemble(context.player(), payload.stack(), schema);
                    StackUtil.playBreak(context.player());
                }));

        ServerPlayNetworking.registerGlobalReceiver(ToggleProjectorPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            ServerWorld world = player.getServerWorld();
            BlockPos pos = payload.pos();

            if (!isInReach(player, pos) || !(world.getBlockEntity(pos) instanceof EnvironmentProjectorBlockEntity projector))
                return;

            Tardis tardis = projector.tardis().get();
            world.setBlockState(pos, world.getBlockState(pos).with(EnvironmentProjectorBlock.ENABLED, payload.enabled()), Block.NOTIFY_ALL);
            EnvironmentProjectorBlock.toggle(tardis, null, world, pos, world.getBlockState(pos), payload.enabled());
        });

        ServerPlayNetworking.registerGlobalReceiver(ProjectorSelectionPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            BlockPos pos = payload.pos();

            if (!isInReach(player, pos) || !(player.getServerWorld().getBlockEntity(pos) instanceof EnvironmentProjectorBlockEntity projector))
                return;

            RegistryKey<World> key = RegistryKey.of(RegistryKeys.WORLD, payload.world());

            if (WorldUtil.getProjectorWorlds().contains(player.getServer().getWorld(key)))
                projector.setCurrentFromClient(key, player);
        });

        ServerPlayNetworking.registerGlobalReceiver(ProjectorAnglesPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            BlockPos pos = payload.pos();

            if (isInReach(player, pos) && player.getServerWorld().getBlockEntity(pos) instanceof EnvironmentProjectorBlockEntity projector)
                projector.setAnglesFromClient(payload.yaw(), payload.pitch(), player);
        });

        Set<RegistryKey<LootTable>> blueprintTables = Set.of(
                LootTables.NETHER_BRIDGE_CHEST, LootTables.DESERT_PYRAMID_CHEST, LootTables.VILLAGE_ARMORER_CHEST,
                LootTables.RUINED_PORTAL_CHEST, LootTables.END_CITY_TREASURE_CHEST, LootTables.SHIPWRECK_MAP_CHEST,
                LootTables.ABANDONED_MINESHAFT_CHEST, LootTables.VILLAGE_CARTOGRAPHER_CHEST,
                LootTables.VILLAGE_TOOLSMITH_CHEST, LootTables.SHIPWRECK_TREASURE_CHEST, LootTables.ANCIENT_CITY_CHEST,
                LootTables.ANCIENT_CITY_ICE_BOX_CHEST, LootTables.BURIED_TREASURE_CHEST,
                LootTables.DESERT_PYRAMID_ARCHAEOLOGY, LootTables.DESERT_WELL_ARCHAEOLOGY,
                LootTables.OCEAN_RUIN_COLD_ARCHAEOLOGY, LootTables.OCEAN_RUIN_WARM_ARCHAEOLOGY,
                LootTables.TRAIL_RUINS_RARE_ARCHAEOLOGY, LootTables.FISHING_TREASURE_GAMEPLAY,
                LootTables.SIMPLE_DUNGEON_CHEST, LootTables.STRONGHOLD_LIBRARY_CHEST);

        LootTableEvents.MODIFY.register((key, tableBuilder, source, registry) -> {
            if (source.isBuiltin() && blueprintTables.contains(key)) {
                tableBuilder.pool(LootPool.builder().with(ItemEntry.builder(AITItems.BLUEPRINT)
                        .apply(SetBlueprintLootFunction.random()).weight(10)));
            }
        });

        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            ItemStack stack = player.getStackInHand(hand);
            if (!(stack.getItem() instanceof SonicItem)) return ActionResult.PASS;

            BlockPos pos = hit.getBlockPos();
            BlockState state = world.getBlockState(pos);

            if (state.isOf(Blocks.FLOWER_POT)) {
                if (!world.isClient) {
                    world.setBlockState(pos, AITBlocks.POTTED_SONIC_SCREWDRIVER.getDefaultState(), Block.NOTIFY_ALL);
                    if (world.getBlockEntity(pos) instanceof PottedSonicScrewdriverBlockEntity pot)
                        pot.addSonic(stack);
                    world.emitGameEvent(player, GameEvent.BLOCK_CHANGE, pos);
                    if (!player.getAbilities().creativeMode) stack.decrement(1);
                }
                return ActionResult.success(world.isClient);
            }

            if (state.isOf(AITBlocks.POTTED_SONIC_SCREWDRIVER)
                    && world.getBlockEntity(pos) instanceof PottedSonicScrewdriverBlockEntity pot && !pot.isFull()) {
                if (!world.isClient) {
                    pot.addSonic(stack);
                    world.emitGameEvent(player, GameEvent.BLOCK_CHANGE, pos);
                    if (!player.getAbilities().creativeMode) stack.decrement(1);
                }
                return ActionResult.success(world.isClient);
            }

            return ActionResult.PASS;
        });
    }

    public void entityAttributeRegister() {
        FabricDefaultAttributeRegistry.register(AITEntityTypes.RIFT_ENTITY, RiftEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(AITEntityTypes.FLIGHT_TARDIS_TYPE, FlightTardisEntity.createDummyAttributes());
    }

    private static boolean isInReach(ServerPlayerEntity player, BlockPos pos) {
        return player.getEyePos().squaredDistanceTo(pos.toCenterPos()) <= 36.0;
    }

    public static void openScreen(ServerPlayerEntity player, int id, UUID tardis) {
        ServerPlayNetworking.send(player, new OpenTardisScreenPayload(id, tardis));
    }

    public static void openScreen(ServerPlayerEntity player, int id, UUID tardis, BlockPos console) {
        ServerPlayNetworking.send(player, new OpenConsoleScreenPayload(id, tardis, console));
    }

    public static void openScreen(ServerPlayerEntity player, int id, BlockPos console) {
        List<Identifier> worlds = WorldUtil.getProjectorWorlds().stream()
                .map(world -> world.getRegistryKey().getValue()).toList();
        ServerPlayNetworking.send(player, new OpenProjectorScreenPayload(id, console, worlds));
    }

    public static void sendProjectorToggle(BlockPos pos, boolean enabled) {
        ClientPlayNetworking.send(new ToggleProjectorPayload(pos, enabled));
    }

    public static void sendProjectorSelection(BlockPos pos, Identifier worldId) {
        ClientPlayNetworking.send(new ProjectorSelectionPayload(pos, worldId));
    }

    public static void sendProjectorAngles(BlockPos pos, float yaw, float pitch) {
        ClientPlayNetworking.send(new ProjectorAnglesPayload(pos, yaw, pitch));
    }

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }
}
