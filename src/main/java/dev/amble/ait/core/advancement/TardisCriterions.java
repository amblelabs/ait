package dev.amble.ait.core.advancement;

import dev.amble.ait.AITMod;
import dev.amble.ait.api.tardis.TardisEvents;
import dev.amble.ait.core.AITSounds;
import dev.amble.ait.core.effects.ZeitonHighEffect;
import dev.amble.ait.core.engine.impl.EngineSystem;
import dev.amble.ait.core.world.TardisServerWorld;
import dev.drtheo.scheduler.api.TimeUnit;
import dev.drtheo.scheduler.api.common.Scheduler;
import dev.drtheo.scheduler.api.common.TaskStage;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementEntry;
import net.minecraft.advancement.criterion.AbstractCriterion;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.advancement.AdvancementCriterion;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;

public class TardisCriterions {
    public static SimpleCriterion ROOT = SimpleCriterion.create("root").register();
    public static SimpleCriterion TAKEOFF = SimpleCriterion.create("takeoff").register();
    public static SimpleCriterion CRASH = SimpleCriterion.create("crash").register();
    public static SimpleCriterion VEGETATION = SimpleCriterion.create("break_vegetation").register();
    public static SimpleCriterion PLACE_CORAL = SimpleCriterion.create("place_coral").register();
    public static final SimpleCriterion PLACE_ENERGIZER = SimpleCriterion.create("place_energizer").register();
    public static SimpleCriterion FEED_POWER_CONVERTER = SimpleCriterion.create("feed_power_converter").register();
    public static SimpleCriterion ENTER_TARDIS = SimpleCriterion.create("enter_tardis").register();
    public static SimpleCriterion REDECORATE = SimpleCriterion.create("redecorate").register();
    public static SimpleCriterion FORCED_ENTRY = SimpleCriterion.create("forced_entry").register();
    public static SimpleCriterion SONIC_WOOD = SimpleCriterion.create("sonic_wood").register();
    public static SimpleCriterion PILOT_HIGH = SimpleCriterion.create("pilot_high").register();
    public static SimpleCriterion REACH_PILOT = SimpleCriterion.create("reach_pilot").register();
    public static SimpleCriterion REACH_OWNER = SimpleCriterion.create("reach_owner").register();
    public static SimpleCriterion ENABLE_SUBSYSTEM = SimpleCriterion.create("enable_subsystem").register();
    public static SimpleCriterion REPAIR_SUBSYSTEM = SimpleCriterion.create("repair_subsystem").register();
    public static SimpleCriterion ENGINES_PHASE = SimpleCriterion.create("engines_phase").register();
    public static SimpleCriterion BRAND_NEW = SimpleCriterion.create("brand_new").register();
    public static SimpleCriterion ATTACK_EYEBROWS = SimpleCriterion.create("attack_eyebrows").register();
    public static SimpleCriterion FIRST_RIFT = SimpleCriterion.create("first_rift").register();

    public static void init() {
        AITMod.LOGGER.info("Initializing Tardis Criterions");

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> ROOT.trigger(handler.getPlayer()));

        TardisEvents.CRASH.register(tardis -> {
            if (tardis.asServer().hasWorld())
                tardis.asServer().world().getPlayers()
                    .forEach(player -> TardisCriterions.CRASH.trigger(player));
        });

        TardisEvents.ENTER_FLIGHT.register(tardis -> {
            if (!tardis.asServer().hasWorld()) return;
            tardis.asServer().world().getPlayers().forEach(player -> {
                TardisCriterions.TAKEOFF.trigger(player);

                if (ZeitonHighEffect.isHigh(player))
                    TardisCriterions.PILOT_HIGH.trigger(player);
            });
        });

        TardisEvents.ENTER_TARDIS.register((tardis, entity) -> {
            if (!(entity instanceof ServerPlayerEntity player))
                return TardisEvents.Interaction.PASS;

            AdvancementEntry advancement = player.getServer().getAdvancementLoader().get(Identifier.of("ait/enter_tardis"));

            Scheduler.get().runTaskLater(() -> {
                    if (advancement == null) {
                    AITMod.LOGGER.warn("Failed to get the enter_tardis advancement");
                    } else if (TardisServerWorld.isTardisDimension(player.getServerWorld()) && !player.getAdvancementTracker().getProgress(advancement).isDone()) {
                        player.playSound(AITSounds.ENTER_TARDIS, 1f,1.0f);
                    }

                TardisCriterions.ENTER_TARDIS.trigger(player);
                }, TaskStage.END_SERVER_TICK, TimeUnit.SECONDS, 2);

            return TardisEvents.Interaction.PASS;
        });

        TardisEvents.FORCED_ENTRY.register((tardis, entity) -> {
            if (!(entity instanceof ServerPlayerEntity player))
                return;

            TardisCriterions.FORCED_ENTRY.trigger(player);
        });

        TardisEvents.SUBSYSTEM_ENABLE.register(system -> {
            if (system.isClient() || system instanceof EngineSystem || !system.tardis().asServer().hasWorld())
                return;

            system.tardis().asServer().world().getPlayers().forEach(player ->
                    TardisCriterions.ENABLE_SUBSYSTEM.trigger(player));
        });
        TardisEvents.SUBSYSTEM_REPAIR.register(system -> {
            if (system.isClient() || !system.tardis().asServer().hasWorld())
                return;

            system.tardis().asServer().world().getPlayers().forEach(player ->
                    TardisCriterions.REPAIR_SUBSYSTEM.trigger(player));
        });
    }
}
