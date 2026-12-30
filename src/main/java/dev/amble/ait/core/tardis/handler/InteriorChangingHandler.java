package dev.amble.ait.core.tardis.handler;

import java.util.ArrayList;
import java.util.List;

import dev.amble.ait.AITMod;
import dev.amble.ait.api.tardis.KeyedTardisComponent;
import dev.amble.ait.api.tardis.TardisEvents;
import dev.amble.ait.api.tardis.TardisTickable;
import dev.amble.ait.config.AITServerConfig;
import dev.amble.ait.core.AITDamageTypes;
import dev.amble.ait.core.AITItems;
import dev.amble.ait.core.AITSounds;
import dev.amble.ait.core.advancement.TardisCriterions;
import dev.amble.ait.core.blockentities.ConsoleBlockEntity;
import dev.amble.ait.core.engine.SubSystem;
import dev.amble.ait.core.lock.LockedDimension;
import dev.amble.ait.core.lock.LockedDimensionRegistry;
import dev.amble.ait.core.tardis.ServerTardis;
import dev.amble.ait.core.tardis.control.impl.SecurityControl;
import dev.amble.ait.core.tardis.handler.travel.TravelHandler;
import dev.amble.ait.core.tardis.manager.ServerTardisManager;
import dev.amble.ait.core.tardis.manager.old.DeprecatedServerTardisManager;
import dev.amble.ait.core.tardis.util.TardisUtil;
import dev.amble.ait.data.Exclude;
import dev.amble.ait.data.properties.Property;
import dev.amble.ait.data.properties.Value;
import dev.amble.ait.data.properties.bool.BoolProperty;
import dev.amble.ait.data.properties.bool.BoolValue;
import dev.amble.ait.data.properties.integer.IntProperty;
import dev.amble.ait.data.properties.integer.IntValue;
import dev.amble.ait.data.schema.desktop.TardisDesktopSchema;
import dev.amble.ait.networking.payloads.ChangeDesktopPayload;
import dev.amble.ait.registry.impl.CategoryRegistry;
import dev.amble.ait.registry.impl.DesktopRegistry;
import dev.amble.ait.registry.impl.exterior.ExteriorVariantRegistry;
import dev.amble.lib.data.CachedDirectedGlobalPos;
import dev.amble.lib.data.DirectedGlobalPos;
import dev.drtheo.scheduler.api.TimeUnit;
import dev.drtheo.scheduler.api.common.Scheduler;
import dev.drtheo.scheduler.api.common.TaskStage;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.block.Blocks;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public class InteriorChangingHandler extends KeyedTardisComponent implements TardisTickable {
    public static final Identifier CHANGE_DESKTOP = AITMod.id("change_desktop");
    private static final Property<Identifier> QUEUED_INTERIOR_PROPERTY = new Property<>(Property.IDENTIFIER, "queued_interior", Identifier.of(""));
    private static final BoolProperty QUEUED = new BoolProperty("queued");
    private static final BoolProperty REGENERATING = new BoolProperty("regenerating");
    private static final int MIN_FUEL_COST = 5000;
    private static final int CANCEL_FUEL_COST = 500;

    public static final int MAX_PLASMIC_MATERIAL_AMOUNT = 8;
    private static final Text HINT_TEXT = Text.translatable("tardis.message.growth.hint").formatted(Formatting.DARK_GRAY, Formatting.ITALIC);

    private final Value<Identifier> queuedInterior = QUEUED_INTERIOR_PROPERTY.create(this);
    private static final IntProperty PLASMIC_MATERIAL_AMOUNT = new IntProperty("plasmic_material_amount");
    private final IntValue plasmicMaterialAmount = PLASMIC_MATERIAL_AMOUNT.create(this);
    private static final BoolProperty HAS_CAGE = new BoolProperty("has_cage");
    private final BoolValue hasCage = HAS_CAGE.create(this);
    private final BoolValue queued = QUEUED.create(this);
    private final BoolValue regenerating = REGENERATING.create(this);

    @Exclude
    private List<ItemStack> restorationChestContents;

    @Exclude
    private boolean keepingPlayers;

    public InteriorChangingHandler() {
        super(Id.INTERIOR);
    }

    @Override
    public void onLoaded() {
        plasmicMaterialAmount.of(this, PLASMIC_MATERIAL_AMOUNT);
        hasCage.of(this, HAS_CAGE);
        queuedInterior.of(this, QUEUED_INTERIOR_PROPERTY);
        queued.of(this, QUEUED);
        regenerating.of(this, REGENERATING);

        if (!this.isServer() || !this.regenerating.get())
            return;

        this.regenerating.set(false);

        TardisDesktopSchema queuedSchema = this.getQueuedInterior();

        if (queuedSchema == null)
            return;

        tardis.interiorChangingHandler().queueInteriorChange(queuedSchema);
    }

    static {
        TardisEvents.DEMAT.register(tardis -> {
            if (tardis.isGrowth()
                    || (tardis.interiorChangingHandler().queued().get() && tardis.alarm().isEnabled()))
                return TardisEvents.Interaction.FAIL;

            return TardisEvents.Interaction.PASS;
        });

        TardisEvents.MAT.register(tardis -> {
            if (!tardis.isGrowth())
                return TardisEvents.Interaction.PASS;

            tardis.travel().autopilot(false);
            tardis.getExterior().setType(CategoryRegistry.CAPSULE);
            tardis.getExterior().setVariant(ExteriorVariantRegistry.CAPSULE_DEFAULT);
            return TardisEvents.Interaction.SUCCESS;
        });

        TardisEvents.LOSE_POWER.register(tardis -> tardis.interiorChangingHandler().queued.set(false));

        ServerPlayNetworking.registerGlobalReceiver(ChangeDesktopPayload.ID, ServerTardisManager.receiveTardis(SecurityControl.withLoyaltyCheck((tardis, player, payload) -> {
            TardisDesktopSchema desktop = DesktopRegistry.getInstance().get(payload.variant());

            if (tardis == null || desktop == null || !tardis.isUnlocked(desktop))
                return;

            if (tardis.travel().getState() != TravelHandler.State.LANDED)
                return;

            TardisCriterions.REDECORATE.trigger(player);
            tardis.interiorChangingHandler().queueInteriorChange(desktop);
            tardis.alarm().enable();
        })));
    }

    public BoolValue queued() {
        return queued;
    }

    public int plasmicMaterialAmount() {
        return plasmicMaterialAmount.get();
    }

    public boolean hasCage() {
        return hasCage.get();
    }

    public void setHasCage(boolean value) {
        hasCage.set(value);
    }

    public void setPlasmicMaterialAmount(int amount) {
        plasmicMaterialAmount.set(amount);
    }

    public void addPlasmicMaterial(int amount) {
        plasmicMaterialAmount.set(Math.min(plasmicMaterialAmount() + amount, MAX_PLASMIC_MATERIAL_AMOUNT));
    }

    public BoolValue regenerating() {
        return regenerating;
    }

    public TardisDesktopSchema getQueuedInterior() {
        return DesktopRegistry.getInstance().get(queuedInterior.get());
    }

    public void queueInteriorChange(TardisDesktopSchema schema) {
        if (!this.canQueue())
            return;

        ServerTardis tardis = this.tardis.asServer();

        if (tardis.fuel().getCurrentFuel() < (MIN_FUEL_COST * tardis.travel().instability())) {
            if (tardis.hasWorld())
                tardis.world().getPlayers().forEach(player -> player.sendMessage(
                        Text.translatable("tardis.message.interiorchange.not_enough_fuel").formatted(Formatting.RED),
                        true));

            return;
        }

        if (tardis.subsystems().isEnabled() && tardis.hasWorld()) {
            tardis.world().getPlayers().forEach(player -> {
                int count = 0;

                for (SubSystem subSystem : tardis.subsystems()) {
                    if (subSystem.isEnabled())
                        count++;
                }

                player.sendMessage(
                        Text.translatable("tardis.message.interiorchange.subsystems_enabled", count)
                                .formatted(Formatting.RED), false);
            });
        }

        AITMod.LOGGER.info("Queueing interior change for {} to {}", tardis, schema);

        this.queuedInterior.set(schema.id());
        this.queued.set(true);

        TravelHandler travel = this.tardis.travel();

        if (travel.getState() == TravelHandler.State.FLIGHT && !travel.isCrashing() && !tardis.isGrowth())
            travel.crash();
    }

    public boolean cancelQueue() {
        if (!this.queued.get() || this.regenerating.get())
            return false;

        this.queued.set(false);
        tardis.alarm().disable();
        tardis.removeFuel(CANCEL_FUEL_COST * tardis.travel().instability());

        TardisUtil.sendMessageToLinked(tardis.asServer(), Text.translatable("tardis.message.interiorchange.cancelled", tardis.stats().getName()));
        return true;
    }

    private void changeInterior() {
        restorationChestContents = new ArrayList<>();

        tardis.getDesktop().changeInterior(this.getQueuedInterior(), true, true)
                .thenRun(() -> {
                    this.queued.set(false);
                    this.regenerating.set(false);

                    if (tardis.hasGrowthExterior()) {
                        TravelHandler travel = tardis.travel();

                        travel.autopilot(true);

                        LockedDimension worldID = LockedDimensionRegistry.getInstance().get(travel.position().getWorld());
                        if (worldID != null) {
                            tardis.stats().unlock(worldID);
                        }

                        travel.forceDemat();
                        this.replaceAllConsolesWithGrowth();
                    } else {
                        tardis.removeFuel(MIN_FUEL_COST * tardis.travel().instability());
                    }

                    TardisUtil.sendMessageToLinked(tardis.asServer(), Text.translatable("tardis.message.interiorchange.success", tardis.stats().getName(), tardis.getDesktop().getSchema().name()));

                    this.restoreSubsystemsToConsole();
                    this.playReconfigureCompleteSound();

                    ParticleEffect particle = ParticleTypes.CLOUD;
                    tardis.door().setDoorParticles(particle);
                    tardis.door().setLocked(false);
                    Scheduler.get().runTaskLater(() -> tardis.door().setDoorParticles(null), TaskStage.END_SERVER_TICK, TimeUnit.SECONDS, 3);

                    if (this.keepingPlayers)
                        Scheduler.get().runTaskLater(this::teleportPlayersToDoor,
                                TaskStage.END_SERVER_TICK, TimeUnit.SECONDS, 1);
                }).execute();
    }

    private void playReconfigureCompleteSound() {
        CachedDirectedGlobalPos position = tardis.travel().position();
        ServerWorld world = position.getWorld();
        BlockPos pos = position.getPos();

        world.playSound(null, pos, AITSounds.TARDIS_BLING, SoundCategory.BLOCKS, 10.0F, 1.0F);
    }

    public boolean addRestorationStack(ItemStack stack) {
        if (restorationChestContents == null || !tardis.getDesktop().isChanging())
            return false;

        restorationChestContents.add(stack);
        return true;
    }

    private void restoreSubsystemsToConsole() {
        if (restorationChestContents == null || restorationChestContents.isEmpty()) {
            AITMod.LOGGER.debug("No contents to save in recovery inventory in console for {}", this.tardis);
            return;
        }

        this.tardis.getDesktop().getConsolePos().stream().findFirst().ifPresent(blockPos -> {
            if (!(this.tardis.asServer().world().getBlockEntity(blockPos) instanceof ConsoleBlockEntity consoleBlockEntity))
                return;

            for (int i = 0; i < restorationChestContents.size() && i < consoleBlockEntity.getInventory().size(); i++) {
                consoleBlockEntity.getInventory().set(i, restorationChestContents.get(i));
            }
        });
    }

    private void replaceConsoleWithGrowth(BlockPos cPos) {
        ServerWorld world = tardis.asServer().world();

        if (!(world.getBlockEntity(cPos) instanceof ConsoleBlockEntity console))
            return;

        world.setBlockState(cPos, Blocks.AIR.getDefaultState());
        world.setBlockState(cPos.down(), Blocks.SOUL_SAND.getDefaultState());

        console.onBroken();
    }

    private void replaceAllConsolesWithGrowth() {
        for (BlockPos cPos : tardis.getDesktop().getConsolePos()) {
            replaceConsoleWithGrowth(cPos);
        }
    }

    @Override
    public void tick(MinecraftServer server) {
        this.tickGrowth(server);

        if (!this.queued.get())
            return;

        if (!this.canQueue() || this.getQueuedInterior() == null) {
            this.queued.set(false);
            this.regenerating.set(false);
            tardis.alarm().disable();
            return;
        }

        boolean keep = this.regenerating.get() ? this.keepingPlayers : this.canKeepPlayers();

        if (keep) {
            if (this.regenerating.get())
                this.protectPlayers();
        } else if (!TardisUtil.isInteriorEmpty(tardis.asServer())) {
            if (this.regenerating.get()) {
                PlayerEntity target = TardisUtil.getAnyPlayerInsideInterior(tardis.asServer().world());

                if (this.tardis().subsystems().lifeSupport().isEnabled()) {
                    TardisUtil.teleportOutside(tardis.asServer(), target);
                } else {
                    target.damage(AITDamageTypes.of(target.getWorld(), AITDamageTypes.INTERIOR_CHANGE), Float.MAX_VALUE);
                }
            }

            TardisUtil.sendMessageToInterior(tardis.asServer(),
                    Text.translatable("tardis.message.interiorchange.warning").formatted(Formatting.RED));
            return;
        }

        if (!this.regenerating.get()) {
            this.keepingPlayers = keep;
            tardis.getDesktop().startQueue(true);
            Scheduler.get().runTaskLater(this::changeInterior, TaskStage.END_SERVER_TICK, TimeUnit.SECONDS, 5);
            this.regenerating.set(true);
        }
    }

    private void tickGrowth(MinecraftServer server) {
        if (server.getTicks() % 10 != 0 || !this.tardis.isGrowth())
            return;

        this.generateInteriorWithItem();

        if (this.queued.get())
            return;

        if (server.getTicks() % 200 == 0 && this.hasEnoughPlasmicMaterial())
            this.tardis.asServer().world().getPlayers().forEach(player -> player.sendMessage(HINT_TEXT, true));

        if (this.tardis.door().isClosed()) {
            this.tardis.door().openDoors();
        } else {
            this.tardis.door().setLocked(false);
        }
    }

    public boolean hasEnoughPlasmicMaterial() {
        return this.plasmicMaterialAmount() == MAX_PLASMIC_MATERIAL_AMOUNT;
    }

    protected void generateInteriorWithItem() {
        if (!hasEnoughPlasmicMaterial()) {
            TardisUtil.sendMessageToInterior(tardis.asServer(), Text.translatable("tardis.message.interiorchange.not_enough_plasmic_material", this.plasmicMaterialAmount()).formatted(Formatting.GRAY));
            return;
        }

        TardisUtil.getEntitiesInInterior(this.tardis, 50).stream()
                .filter(entity -> entity instanceof ItemEntity item
                        && (item.getStack().getItem() == AITItems.TARDIS_MATRIX)
                        && entity.isTouchingWater())
                .forEach(entity -> {
                    ItemEntity item = (ItemEntity) entity;
                    ItemStack stack = item.getStack();
                    DirectedGlobalPos position = this.tardis.travel().position();

                    if (position == null)
                        return;

                    this.tardis.setFuelCount(8000);

                    entity.getWorld().playSound(null, entity.getBlockPos(), SoundEvents.BLOCK_BEACON_POWER_SELECT,
                            SoundCategory.BLOCKS, 10.0F, 0.75F);
                    entity.getWorld().playSound(null, position.getPos(), SoundEvents.BLOCK_BEACON_POWER_SELECT,
                            SoundCategory.BLOCKS, 10.0F, 0.75F);

                    this.queueInteriorChange(DesktopRegistry.getInstance().get(AITMod.id("cave")));

                    if (stack.isOf(AITItems.TARDIS_MATRIX)) {
                        NbtCompound nbt = stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt();
                        if (nbt.contains("name")) {
                            this.tardis.stats().setName(nbt.getString("name"));
                        }
                    }

                    if (this.queued.get())
                        entity.discard();
                });
    }

    private boolean canQueue() {
        return tardis.isGrowth() || tardis.fuel().hasPower() || tardis.crash().isToxic();
    }

    private boolean canKeepPlayers() {
        return AITServerConfig.INSTANCE.instance().keepPlayersDuringRegeneration
                && this.tardis().subsystems().lifeSupport().isEnabled();
    }

    private void protectPlayers() {
        for (ServerPlayerEntity player : tardis.asServer().world().getPlayers()) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 60, 0, false, false));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 60, 4, false, false));
            player.fallDistance = 0;
        }
    }

    private void teleportPlayersToDoor() {
        ServerWorld world = tardis.asServer().world();
        BlockPos door = tardis.getDesktop().getDoorPos().getPos();

        for (ServerPlayerEntity player : List.copyOf(world.getPlayers())) {
            player.teleport(world, door.getX() + 0.5, door.getY(), door.getZ() + 0.5, player.getYaw(), player.getPitch());
            player.fallDistance = 0;
        }
    }
}
