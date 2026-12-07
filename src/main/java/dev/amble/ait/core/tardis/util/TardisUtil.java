package dev.amble.ait.core.tardis.util;

import java.util.*;
import java.util.function.Predicate;

import dev.amble.ait.AITMod;
import dev.amble.ait.api.ExtraPushableEntity;
import dev.amble.ait.api.tardis.TardisEvents;
import dev.amble.ait.core.AITSounds;
import dev.amble.ait.core.AITTags;
import dev.amble.ait.core.blockentities.DoorBlockEntity;
import dev.amble.ait.core.blocks.ExteriorBlock;
import dev.amble.ait.core.entities.FlightTardisEntity;
import dev.amble.ait.core.tardis.ServerTardis;
import dev.amble.ait.core.tardis.Tardis;
import dev.amble.ait.core.tardis.TardisDesktop;
import dev.amble.ait.core.tardis.handler.FuelHandler;
import dev.amble.ait.core.tardis.manager.ServerTardisManager;
import dev.amble.ait.core.util.WorldUtil;
import dev.amble.ait.core.world.TardisServerWorld;
import dev.amble.ait.data.Loyalty;
import dev.amble.ait.data.schema.exterior.ExteriorVariantSchema;
import dev.amble.ait.mixin.lookup.EntityTrackingSectionAccessor;
import dev.amble.ait.mixin.lookup.SectionedEntityCacheAccessor;
import dev.amble.ait.mixin.lookup.SimpleEntityLookupAccessor;
import dev.amble.ait.mixin.lookup.WorldInvoker;
import dev.amble.lib.data.CachedDirectedGlobalPos;
import dev.amble.lib.data.DirectedBlockPos;
import dev.amble.lib.util.ServerLifecycleHooks;
import dev.amble.lib.util.TeleportUtil;
import dev.drtheo.scheduler.api.TimeUnit;
import dev.drtheo.scheduler.api.common.Scheduler;
import dev.drtheo.scheduler.api.common.TaskStage;
import it.unimi.dsi.fastutil.longs.LongBidirectionalIterator;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.util.TriState;
import org.jetbrains.annotations.Nullable;

import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypeFilter;
import net.minecraft.util.function.LazyIterationConsumer;
import net.minecraft.util.math.*;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.entity.EntityLike;
import net.minecraft.world.entity.EntityTrackingSection;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.explosion.ExplosionBehavior;

@SuppressWarnings("unused")
public class TardisUtil {

    public static final Identifier REGION_LANDING_CODE = AITMod.id("region_landing_code");
    public static final Identifier SNAP = AITMod.id("snap");
    public static final Identifier FLYING_SPEED = AITMod.id("flying_speed");
    public static final Identifier TOGGLE_ANTIGRAVS = AITMod.id("toggle_antigravs");
    public static final Identifier PHASE = AITMod.id("phase");
    public static final Identifier DOOR_TRANSITION = AITMod.id("door_transition");
    public static final ExplosionBehavior EXPLOSION_BEHAVIOR = new ExplosionBehavior() {
        @Override
        public boolean canDestroyBlock(Explosion explosion, BlockView world, BlockPos pos, BlockState state, float power) {
            MinecraftServer server = ServerLifecycleHooks.get();
            if (server == null) return false;
            if (!server.getGameRules().getBoolean(AITMod.TARDIS_GRIEFING)) return false;

            return super.canDestroyBlock(explosion, world, pos, state, power);
        }
    };
    // a crossbow arrow (3.15 a tick) times the door's 1.2 stretch, rounded up
    public static final double DOOR_REACH = 4;
    // noclip things never reach a block's collision callback, riders go with their vehicle
    public static final Predicate<Entity> CAN_PASS_DOOR = entity -> !entity.noClip && !entity.hasVehicle();

    public static boolean doCreateFire(World world) {
        return world.getGameRules().getBoolean(AITMod.TARDIS_FIRE_GRIEFING);
    }

    public static void init() {
        ServerPlayNetworking.registerGlobalReceiver(SNAP, (server, player, handler, buf, responseSender) -> {
            UUID uuid = buf.readUuid();
            ServerTardisManager.getInstance().getTardis(server, uuid, tardis -> {
                Loyalty loyalty = tardis.loyalty().get(player);

                if (tardis.flight().isFlying()) {
                    return;
                }

                if (!loyalty.isOf(Loyalty.Type.PILOT))
                    return;

                player.getWorld().playSound(null, player.getBlockPos(), AITSounds.SNAP, SoundCategory.PLAYERS, 4f, 1f);

                BlockPos exteriorPos = tardis.travel().position().getPos();

                BlockPos pos = TardisServerWorld.isTardisDimension(player.getServerWorld())
                        ? tardis.getDesktop().getDoorPos().getPos()
                        : exteriorPos;

                if ((player.squaredDistanceTo(exteriorPos.getX(), exteriorPos.getY(), exteriorPos.getZ())) > 200
                        && (tardis.hasWorld() && player.getWorld() != tardis.world()))
                    return;

                server.execute(() -> {
                    if (!player.isSneaking()) {
                        tardis.door().interact(player.getServerWorld(), null, player);
                    } else {
                        boolean isLocked = tardis.door().locked();
                        tardis.door().interactToggleLock(player);
                        player.getWorld().playSound(
                                null,
                                pos,
                                isLocked ? AITSounds.REMOTE_UNLOCK : AITSounds.REMOTE_LOCK,
                                SoundCategory.BLOCKS,
                                1.0F,
                                1.0F
                        );
                    }
                });
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(FLYING_SPEED, (server, player, handler, buf, responseSender) -> {
            UUID uuid = buf.readUuid();
            String direction = buf.readString();
            server.execute(() -> {
                Tardis tardis = getPilotedTardis(player, uuid);
                if (tardis == null) return;
                switch (direction) {
                    case "up":
                        tardis.travel().increaseSpeed();
                        break;
                    case "down":
                        tardis.travel().decreaseSpeed();
                        break;
                }
            });
        });
        ServerPlayNetworking.registerGlobalReceiver(TOGGLE_ANTIGRAVS, (server, player, handler, buf, responseSender) -> {
            UUID uuid = buf.readUuid();
            server.execute(() -> {
                Tardis tardis = getPilotedTardis(player, uuid);
                if (tardis == null) return;
                tardis.travel().antigravs().toggle();
            });
        });
        ServerPlayNetworking.registerGlobalReceiver(PHASE, (server, player, handler, buf, responseSender) -> {
            UUID uuid = buf.readUuid();
            server.execute(() -> {
                Tardis tardis = getPilotedTardis(player, uuid);
                if (tardis == null) return;
                ((FlightTardisEntity) player.getVehicle()).startPhase(player, tardis);
            });
        });
    }

    private static @Nullable Tardis getPilotedTardis(ServerPlayerEntity player, UUID uuid) {
        if (!(player.getVehicle() instanceof FlightTardisEntity entity) || entity.getPlayer() != player
                || !entity.isLinked())
            return null;

        Tardis tardis = entity.tardis().get();

        if (tardis == null || !tardis.flight().isFlying() || !tardis.getUuid().equals(uuid))
            return null;

        return tardis;
    }

    public static boolean inBox(Box a, Box b) {
        return a.minX < b.maxX && a.maxX > b.minX && a.minZ < b.maxZ && a.maxZ > b.minZ;
    }

    public static Vec3d offsetInteriorDoorPosition(Tardis tardis) {
        return TardisUtil.offsetInteriorDoorPosition(tardis.getDesktop());
    }

    public static Vec3d offsetInteriorDoorPosition(TardisDesktop desktop) {
        return TardisUtil.offsetInteriorDoorPos(desktop.getDoorPos()).add(desktop.getDoorShift());
    }

    public static Vec3d offsetDoorPosition(Vec3d pos, byte rotation) {
        return switch (rotation) {
            case 1, 2, 3 -> new Vec3d(pos.getX() + 1.1f, pos.getY(), pos.getZ() - 0.5f);
            case 4 -> new Vec3d(pos.getX() + 1.5f, pos.getY(), pos.getZ() + 0.5f);
            case 5, 6, 7 -> new Vec3d(pos.getX() + 1.5f, pos.getY(), pos.getZ() + 1.1f);
            case 8 -> new Vec3d(pos.getX() + 0.5f, pos.getY(), pos.getZ() + 1.5f);
            case 9, 10, 11 -> new Vec3d(pos.getX(), pos.getY(), pos.getZ() + 1.5f);
            case 12 -> new Vec3d(pos.getX() - 0.5f, pos.getY(), pos.getZ() + 0.5f);
            case 13, 14, 15 -> new Vec3d(pos.getX() - 0.3f, pos.getY(), pos.getZ() - 0.5f);
            default -> new Vec3d(pos.getX() + 0.5f, pos.getY(), pos.getZ() - 0.5f);
        };
    }

    public static Vec3d offsetDoorPosition(DirectedBlockPos directed) {
        return offsetDoorPosition(new Vec3d(directed.getPos().getX(), directed.getPos().getY(), directed.getPos().getZ()), directed.getRotation());
    }

    public static Vec3d offsetInteriorDoorPos(DirectedBlockPos directed) {
        BlockPos pos = directed.getPos();

        return switch (directed.getRotation()) {
            case 4 -> new Vec3d(pos.getX() + 0.4f, pos.getY(), pos.getZ() + 0.5f);
            case 8 -> new Vec3d(pos.getX() + 0.5f, pos.getY(), pos.getZ() + 0.4f);
            case 12 -> new Vec3d(pos.getX() + 0.6f, pos.getY(), pos.getZ() + 0.5f);
            default -> new Vec3d(pos.getX() + 0.5f, pos.getY(), pos.getZ() + 0.6f);
        };
    }

    // TODO - move to amblekit
    public static Vec3d offsetPos(DirectedBlockPos directed, float value) {
        BlockPos pos = directed.getPos();

        return new Vec3d(pos.getX() + value * (double) directed.getVector().getX(),
                pos.getY() + value * (double) directed.getVector().getY(),
                pos.getZ() + value * (double) directed.getVector().getZ());
    }

    private static DirectedBlockPos exteriorDirectedPos(Tardis tardis) {
        CachedDirectedGlobalPos position = tardis.travel().position();
        ServerWorld world = position.getWorld();

        if (world != null) {
            BlockState state = world.getBlockState(position.getPos());

            if (state.getBlock() instanceof ExteriorBlock) {
                byte rotation = state.get(ExteriorBlock.ROTATION).byteValue();

                if (rotation != position.getRotation())
                    tardis.travel().forcePosition(cached -> cached.rotation(rotation));

                return DirectedBlockPos.create(position.getPos(), rotation);
            }
        }

        return position.toPos();
    }

    public static void teleportOutside(Tardis tardis, Entity entity) {
        TardisEvents.LEAVE_TARDIS.invoker().onLeave(tardis, entity);
        TardisUtil.teleportWithDoorOffset(tardis.travel().position().getWorld(), entity,
                exteriorDirectedPos(tardis), tardis.getDesktop().getDoorPos(), tardis.getExterior().getVariant(), tardis.getDesktop().getDoorShift());
    }

    public static void dropOutside(Tardis tardis, Entity entity) {
        TardisEvents.LEAVE_TARDIS.invoker().onLeave(tardis, entity);

        if (!(entity instanceof LivingEntity living))
            return;

        CachedDirectedGlobalPos percentageOfDestination = tardis.travel().getProgress();
        Scheduler scheduler = Scheduler.get();

        ServerWorld vortexWorld = WorldUtil.getTimeVortex();

        if (vortexWorld == null)
            return;

        TeleportUtil.teleport(living, vortexWorld, new Vec3d(vortexWorld.getRandom().nextBetween(0, 256), 0, vortexWorld.getRandom().nextBetween(0, 256)), living.getBodyYaw());

        scheduler.runTaskLater(() -> {
            if (living.getWorld() == vortexWorld) {
                TeleportUtil.teleport(living, tardis.travel().destination().getWorld(),
                        percentageOfDestination.getPos().toCenterPos(), living.getBodyYaw());
            }
        }, TaskStage.END_SERVER_TICK, TimeUnit.SECONDS, 4);
    }

    public static void teleportInside(ServerTardis tardis, Entity entity) {
        if (TardisEvents.ENTER_TARDIS.invoker().onEnter(tardis, entity) == TardisEvents.Interaction.FAIL) return;
        TardisUtil.teleportWithDoorOffset(tardis.world(), entity, tardis.getDesktop().getDoorPos(),
                exteriorDirectedPos(tardis), tardis.getExterior().getVariant(), tardis.getDesktop().getDoorShift());
    }

    public static void teleportToInteriorPosition(ServerTardis tardis, Entity entity, BlockPos pos) {
        if (!(entity instanceof ServerPlayerEntity player)) return;
        if (TardisEvents.ENTER_TARDIS.invoker().onEnter(tardis, entity) == TardisEvents.Interaction.FAIL) return;

        WorldUtil.teleportToWorld(player, tardis.world(),
                new Vec3d(pos.getX(), pos.getY(), pos.getZ()), entity.getYaw(), player.getPitch());

        player.networkHandler.sendPacket(new EntityVelocityUpdateS2CPacket(player));
    }

    private static void teleportWithDoorOffset(ServerWorld world, Entity entity, DirectedBlockPos directed,
                                               DirectedBlockPos from, ExteriorVariantSchema variant, Vec3d doorShift) {
        if (!AITMod.CONFIG.tntCanTeleportThroughDoors && entity instanceof TntEntity) {
            return;
        }

        if (entity instanceof ExtraPushableEntity pushable && pushable.ait$pushBehaviour() == TriState.FALSE)
            return;

        BlockPos pos = directed.getPos();
        boolean isDoor = world.getBlockEntity(pos) instanceof DoorBlockEntity;

        Vec3d vec = isDoor
                ? TardisUtil.offsetInteriorDoorPos(directed).add(doorShift)
                : TardisUtil.offsetDoorPosition(directed).add(0, 0.125, 0);

        world.getServer().execute(() -> {
            if (entity.isRemoved() || entity.getVehicle() instanceof FlightTardisEntity)
                return;

            if (entity instanceof ExtraPushableEntity pushable)
                pushable.ait$setPushBehaviour(TriState.FALSE);

            if (!(entity instanceof ServerPlayerEntity) && entity.getType().isIn(AITTags.EntityTypes.BOSS))
                return;

            float yaw = RotationPropertyHelper.toDegrees(directed.getRotation()) + (isDoor ? 0 : 180f);

            float turnDegrees = RotationPropertyHelper.toDegrees(from.getRotation()) - RotationPropertyHelper.toDegrees(directed.getRotation());
            float turn = turnDegrees * MathHelper.RADIANS_PER_DEGREE;
            Vec3d rel = entity.getPos().subtract(offset(isDoor ? TardisUtil.offsetDoorPosition(from).add(0, 0.125, 0)
                    : TardisUtil.offsetInteriorDoorPos(from).add(doorShift), from, -0.5f)).rotateY(turn);

            double cos = MathHelper.cos(yaw * MathHelper.RADIANS_PER_DEGREE);
            double sin = MathHelper.sin(yaw * MathHelper.RADIANS_PER_DEGREE);
            double half = Math.max(0, (variant.portalWidth() - entity.getWidth()) / 2);
            double side = MathHelper.clamp(rel.x * cos + rel.z * sin, -half, half);

            Vec3d to = offset(vec, directed, -0.5f).add(side * cos,
                    MathHelper.clamp(rel.y, 0, Math.max(0, variant.portalHeight() - entity.getHeight())), side * sin);

            Vec3d heading = new Vec3d(-sin, 0, cos);
            double reach = (1 + entity.getWidth()) / 2 * (Math.abs(sin) + Math.abs(cos));
            Vec3d front = to.add(heading.multiply(Math.max(0, reach - to.subtract(pos.toCenterPos()).dotProduct(heading))));

            for (int i = 0; i <= 16; i++) {
                Vec3d at = front.add(heading.multiply(i / 16d));

                if (world.isSpaceEmpty(entity, entity.getDimensions(entity.getPose()).getBoxAt(at))) {
                    to = at;
                    break;
                }
            }

            if (entity instanceof ServerPlayerEntity player) {
                float lookYaw = player.getYaw() - turnDegrees;

                PacketByteBuf buf = PacketByteBufs.create();
                buf.writeFloat(-turnDegrees);
                ServerPlayNetworking.send(player, DOOR_TRANSITION, buf);

                WorldUtil.teleportToWorld(player, world, to, lookYaw, player.getPitch());
            } else {
                entity.setVelocity(entity.getVelocity().rotateY(turn));

                if (entity.getWorld().getRegistryKey() == world.getRegistryKey()) {
                    entity.refreshPositionAndAngles(to.x, to.y, to.z, yaw, entity.getPitch());
                } else {
                    if (entity instanceof MobEntity mob && mob.isLeashed()
                            && (mob.getHoldingEntity() == null || mob.getHoldingEntity().getWorld() != world))
                        mob.detachLeash(true, true);

                    entity.teleport(world, to.x, to.y, to.z, Set.of(), yaw, entity.getPitch());
                }

                Entity moved = world.getEntity(entity.getUuid());

                if (moved != null)
                    moved.velocityModified = true;
            }
            if (entity instanceof ExtraPushableEntity pushable)
                Scheduler.get().runTaskLater(() -> pushable.ait$setPushBehaviour(TriState.DEFAULT),
                        TaskStage.END_SERVER_TICK, TimeUnit.SECONDS, 3);
        });
    }

    public static Vec3d offset(Vec3d vec, DirectedBlockPos direction, double value) {
        Vec3i vec3i = direction.getVector();

        return new Vec3d(vec.x + value * (double) vec3i.getX(), vec.y + value * (double) vec3i.getY(),
                vec.z + value * (double) vec3i.getZ());
    }

    public static void giveEffectToInteriorPlayers(ServerTardis tardis, StatusEffectInstance effect) {
        if (!tardis.hasWorld()) return;
        for (PlayerEntity player : tardis.world().getPlayers()) {
            player.addStatusEffect(effect);
        }
    }

    public static @Nullable PlayerEntity getAnyPlayerInsideInterior(ServerWorld world) {
        for (PlayerEntity player : world.getPlayers()) {
            return player;
        }
        return null;
    }

    public static <T extends Entity> List<T> getEntitiesInBox(Class<T> clazz, World world, Box box,
            Predicate<T> predicate) {
        return fastFlatLookup(clazz, world, box, predicate);
    }

    private static <T extends EntityLike> void forEachInFlatBox(SectionedEntityCacheAccessor<T> accessor, Box box,
            LazyIterationConsumer<EntityTrackingSection<T>> consumer) {
        int j = ChunkSectionPos.getSectionCoord(box.minX - 2.0);
        int l = ChunkSectionPos.getSectionCoord(box.minZ - 2.0);

        int m = ChunkSectionPos.getSectionCoord(box.maxX + 2.0);
        int o = ChunkSectionPos.getSectionCoord(box.maxZ + 2.0);

        for (int p = j; p <= m; p++) {
            long q = ChunkSectionPos.asLong(p, 0, 0);
            long r = ChunkSectionPos.asLong(p, -1, -1);

            LongBidirectionalIterator longIterator = accessor.getTrackedPositions().subSet(q, r + 1L).iterator();

            while (longIterator.hasNext()) {
                long s = longIterator.nextLong();
                int u = ChunkSectionPos.unpackZ(s);

                if (u < l || u > o)
                    continue;

                EntityTrackingSection<T> section = accessor.getTrackingSections().get(s);

                if (section == null || section.isEmpty() || !section.getStatus().shouldTrack()
                        || !consumer.accept(section).shouldAbort())
                    continue;

                return;
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static <U extends T, T extends EntityLike> void forEachIntersects(SectionedEntityCacheAccessor<T> cache,
            TypeFilter<T, U> filter, Box box, LazyIterationConsumer<U> consumer) {
        TardisUtil.forEachInFlatBox(cache, box, section -> {
            EntityTrackingSectionAccessor<T> accessor = (EntityTrackingSectionAccessor<T>) section;
            Collection<T> collection = accessor.getCollection().getAllOfType((Class<T>) filter.getBaseClass());

            if (collection.isEmpty())
                return LazyIterationConsumer.NextIteration.CONTINUE;

            for (T entityLike : collection) {
                U downcast = filter.downcast(entityLike);

                if (downcast == null || !TardisUtil.inBox(entityLike.getBoundingBox(), box)
                        || !consumer.accept(downcast).shouldAbort())
                    continue;

                return LazyIterationConsumer.NextIteration.ABORT;
            }

            return LazyIterationConsumer.NextIteration.CONTINUE;
        });
    }

    @SuppressWarnings("unchecked")
    private static <T extends Entity> List<T> fastFlatLookup(Class<T> clazz, World world, Box box,
            Predicate<T> predicate) {
        List<T> result = new ArrayList<>();
        world.getProfiler().visit("getEntities");

        SectionedEntityCacheAccessor<T> cache = (SectionedEntityCacheAccessor<T>) ((SimpleEntityLookupAccessor<T>) ((WorldInvoker) world)
                .getEntityLookup()).getCache();

        TardisUtil.forEachIntersects(cache, TypeFilter.instanceOf(clazz), box, entity -> {
            if (predicate.test(entity))
                result.add(entity);

            return LazyIterationConsumer.NextIteration.CONTINUE;
        });

        return result;
    }

    public static List<LivingEntity> getLivingEntitiesInInterior(Tardis tardis, int area) {
        if (!(tardis instanceof ServerTardis serverTardis) || !serverTardis.hasWorld()) return List.of();
        DirectedBlockPos directedPos = tardis.getDesktop().getDoorPos();

        if (directedPos == null)
            return List.of();

        BlockPos pos = tardis.getDesktop().getDoorPos().getPos();

        return serverTardis.world().getEntitiesByClass(LivingEntity.class,
                new Box(pos.north(area).east(area).up(area), pos.south(area).west(area).down(area)), (e) -> true);
    }

    public static List<Entity> getEntitiesInInterior(Tardis tardis, int area) {
        if (!(tardis instanceof ServerTardis serverTardis) || !serverTardis.hasWorld()) return List.of();
        DirectedBlockPos directedPos = tardis.getDesktop().getDoorPos();

        if (directedPos == null)
            return List.of();

        BlockPos pos = directedPos.getPos();

        return serverTardis.world().getEntitiesByClass(Entity.class,
                new Box(pos.north(area).east(area).up(area), pos.south(area).west(area).down(area)), e -> true);
    }

    public static List<LivingEntity> getLivingEntitiesInInterior(ServerTardis tardis) {
        return getLivingEntitiesInInterior(tardis, 20);
    }

    public static boolean isInteriorEmpty(ServerTardis tardis) {
        return tardis.hasWorld() ? tardis.world().getPlayers().isEmpty() : true;
    }

    public static void sendMessageToInterior(ServerTardis tardis, Text text) {
        if (!tardis.hasWorld()) return;

        for (ServerPlayerEntity player : tardis.world().getPlayers()) {
            player.sendMessage(text, true);
        }
    }

    public static void sendMessageToLinked(ServerTardis tardis, Text message) {
        NetworkUtil.getLinkedPlayers(tardis).forEach(player -> player.sendMessage(message, true));
    }

    public static Optional<ServerPlayerEntity> findNearestPlayer(CachedDirectedGlobalPos position) {
        ServerWorld world = position.getWorld();
        BlockPos pos = position.getPos();
        ServerPlayerEntity nearestPlayer = null;
        double nearestDistance = Double.MAX_VALUE;

        for (ServerPlayerEntity player : world.getPlayers()) {
            double distance = player.squaredDistanceTo(pos.getX(), pos.getY(), pos.getZ());
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearestPlayer = player;
            }
        }

        return Optional.ofNullable(nearestPlayer);
    }

    public static boolean isNearTardis(PlayerEntity player, Tardis tardis, double radius) {
        return radius >= distanceFromTardis(player, tardis);
    }

    public static double distanceFromTardis(PlayerEntity player, Tardis tardis) {
        BlockPos pPos = player.getBlockPos();
        BlockPos tPos = tardis.travel().position().getPos();
        return Math.sqrt(tPos.getSquaredDistance(pPos));
    }

    public static double estimatedFuelCost(PlayerEntity player, Tardis tardis, double distance) {
        int speed = Math.max(tardis.travel().speed(), 1);
        double ticksRequired = distance / speed;
        double perTick = FuelHandler.getPerTickFuelCost(speed, tardis.travel().instability(), tardis.travel().autopilot());
        return perTick * ticksRequired;
    }
}
