package dev.amble.ait.mixin.server;

import java.util.Iterator;
import java.util.List;

import dev.amble.ait.core.entities.ConsoleControlEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

@Mixin(StructureTemplate.class)
public abstract class StructureTemplateMixin {

    @Shadow
    @Final
    private List<StructureTemplate.StructureEntityInfo> entities;

    @Redirect(method = "saveFromWorld", at = @At(value = "INVOKE", target = "Lnet/minecraft/structure/StructureTemplate;addEntitiesFromWorld(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/BlockPos;)V", ordinal = 0))
    private void ait$saveFromWorld(StructureTemplate instance, World world, BlockPos firstCorner, BlockPos secondCorner) {
        List<Entity> list = world.getEntitiesByClass(Entity.class, Box.enclosing(firstCorner, secondCorner), entity -> !(entity instanceof PlayerEntity) && !(entity instanceof ConsoleControlEntity));
        this.entities.clear();

        for (Entity entity : list) {
            Vec3d pos = new Vec3d(entity.getX() - firstCorner.getX(), entity.getY() - firstCorner.getY(), entity.getZ() - firstCorner.getZ());

            NbtCompound nbt = new NbtCompound();
            entity.saveNbt(nbt);

            BlockPos blockPos = entity instanceof PaintingEntity painting ? painting.getAttachedBlockPos().subtract(firstCorner) : BlockPos.ofFloored(pos);

            this.entities.add(new StructureTemplate.StructureEntityInfo(pos, blockPos, nbt.copy()));
        }
    }
}
