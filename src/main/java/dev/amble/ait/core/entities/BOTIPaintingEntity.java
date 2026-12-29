package dev.amble.ait.core.entities;

import java.util.Optional;

import dev.amble.ait.module.planet.core.util.ISpaceImmune;
import org.jetbrains.annotations.Nullable;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.decoration.AbstractDecorationEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.server.network.EntityTrackerEntry;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public abstract class BOTIPaintingEntity extends AbstractDecorationEntity implements ISpaceImmune {
    private static final int WIDTH = 48;
    private static final int HEIGHT = 32;

    public BOTIPaintingEntity(EntityType<? extends BOTIPaintingEntity> entityType, World world) {
        super(entityType, world);
    }

    public static Optional<BOTIPaintingEntity> placePainting(EntityType<? extends BOTIPaintingEntity> entityType, World world, BlockPos pos, Direction facing) {
        BOTIPaintingEntity paintingEntity = entityType.create(world);

        if (paintingEntity == null) return Optional.empty();
        paintingEntity.setPosition(pos.getX(), pos.getY(), pos.getZ());
        paintingEntity.setFacing(facing);

        if (paintingEntity.canStayAttached()) {
            return Optional.of(paintingEntity);
        } else {
            return Optional.empty();
        }
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putByte("facing", (byte) this.facing.getHorizontal());
        super.writeCustomDataToNbt(nbt);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        this.facing = Direction.fromHorizontal(nbt.getByte("facing"));
        super.readCustomDataFromNbt(nbt);
        this.setFacing(this.facing);
    }

    @Override
    protected Box calculateBoundingBox(BlockPos pos, Direction side) {
        Vec3d center = Vec3d.ofCenter(pos).offset(side, -0.46875).offset(side.rotateYCounterclockwise(), getOffset(WIDTH)).offset(Direction.UP, getOffset(HEIGHT));

        double width = WIDTH / 16.0;
        double height = HEIGHT / 16.0;

        return Box.of(center, side.getAxis() == Direction.Axis.X ? 0.0625 : width, height, side.getAxis() == Direction.Axis.Z ? 0.0625 : width);
    }

    private static double getOffset(int pixels) {
        return pixels % 32 == 0 ? 0.5 : 0.0;
    }

    @Override
    public void onBreak(@Nullable Entity entity) {

    }

    @Override
    public void refreshPositionAndAngles(double x, double y, double z, float yaw, float pitch) {
        this.setPosition(x, y, z);
    }

    @Override
    public void updateTrackedPositionAndAngles(double x, double y, double z, float yaw, float pitch, int interpolationSteps) {
        this.setPosition(x, y, z);
    }

    @Override
    public Vec3d getSyncedPos() {
        return Vec3d.of(this.attachedBlockPos);
    }

    @Override
    public Packet<ClientPlayPacketListener> createSpawnPacket(EntityTrackerEntry entityTrackerEntry) {
        return new EntitySpawnS2CPacket(this, this.facing.getId(), this.getAttachedBlockPos());
    }

    @Override
    public void onSpawnPacket(EntitySpawnS2CPacket packet) {
        super.onSpawnPacket(packet);
        this.setFacing(Direction.byId(packet.getEntityData()));
    }

    @Override
    public void onPlace() {
        this.playSound(SoundEvents.ENTITY_PAINTING_PLACE, 1.0f, 1.0f);
    }
}