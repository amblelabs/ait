package dev.amble.ait.module.gun.core.item;

import java.util.List;
import java.util.function.Predicate;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.AITSounds;
import dev.amble.ait.core.AITStatusEffects;
import dev.amble.ait.networking.payloads.gun.ShootGunPayload;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.registry.Registries;
import org.jetbrains.annotations.Nullable;

import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.ItemStack;
import net.minecraft.item.RangedWeaponItem;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ClickType;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class BaseGunItem extends RangedWeaponItem {
    public static final Predicate<ItemStack> GUN_PROJECTILES = stack -> stack.isOf(GunItems.STASER_BOLT_MAGAZINE);
    public static final double MAX_AMMO = 64;
    public static final String AMMO_KEY = "ammo";

    public BaseGunItem(Settings settings) {
        super(settings);
    }

    static {

        ServerPlayNetworking.registerGlobalReceiver(ShootGunPayload.ID, (payload, context) -> {
            if (!payload.shoot())
                return;

            PlayerEntity player = context.player();
            ItemStack stack = player.getMainHandStack();

            if (!(stack.getItem() instanceof BaseGunItem gun) || player.getItemCooldownManager().isCoolingDown(gun))
                return;

            double current = gun.getCurrentAmmo(stack);

            if (current <= 0) {
                player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.BLOCK_STONE_BUTTON_CLICK_OFF, SoundCategory.PLAYERS, 1.0f, 1.0f);
                return;
            }

            float divergence = player.hasStatusEffect(AITStatusEffects.ZEITON_HIGH) ? 20f : gun.getAimDeviation(payload.ads());
            BaseGunItem.fireBolt(player.getWorld(), player, stack, 4.0f, divergence);

            gun.setCurrentAmmo(Math.max(0, current - (payload.ads() ? 2 : 1)), stack);
            player.getItemCooldownManager().set(gun, gun.getCooldown());
        });
    }

    @Override
    public ItemStack getDefaultStack() {
        ItemStack stack = new ItemStack(this);
        this.setCurrentAmmo(0, stack);
        return stack;
    }

    @Environment(EnvType.CLIENT)
    public static void shootGun(boolean shoot, boolean isAds) {
        ClientPlayNetworking.send(new ShootGunPayload(shoot, isAds));
    }

    @Environment(EnvType.CLIENT)
    public void tryShoot(World world, Entity entity, boolean selected) {
        if (world.isClient() && entity instanceof PlayerEntity && selected) {
            MinecraftClient client = MinecraftClient.getInstance();
            BaseGunItem.shootGun(client.options.attackKey.isPressed(), client.options.useKey.isPressed());
            client.options.attackKey.setPressed(false);
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, world, entity, slot, selected);

        if (world.isClient() && entity instanceof PlayerEntity player && !player.getItemCooldownManager().isCoolingDown(this))
            this.tryShoot(world, entity, selected);
    }

    @Override
    public boolean onClicked(ItemStack stack, ItemStack otherStack, Slot slot, ClickType clickType, PlayerEntity player, StackReference cursorStackReference) {
        if (otherStack.getItem() instanceof StaserBoltMagazine magazine && clickType == ClickType.RIGHT) {
            double ammo = this.getCurrentAmmo(stack);
            double magazineAmmo = magazine.getCurrentFuel(otherStack);

            if (ammo < this.getMaxAmmo()) {
                this.setCurrentAmmo(ammo + magazineAmmo, stack);
                magazine.setCurrentFuel(Math.max(0, ammo + magazineAmmo - this.getMaxAmmo()), otherStack);
                return true;
            }
        }

        return super.onClicked(stack, otherStack, slot, clickType, player, cursorStackReference);
    }

    @Override
    public Predicate<ItemStack> getProjectiles() {
        return GUN_PROJECTILES;
    }

    public double getCurrentAmmo(ItemStack stack) {
        if (stack.getItem() != this)
            return 0;

        return stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt().getDouble(AMMO_KEY);
    }

    public void setCurrentAmmo(double value, ItemStack stack) {
        if (stack.getItem() == this)
            NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, nbt -> nbt.putDouble(AMMO_KEY, Math.min(value, this.getMaxAmmo())));
    }

    public double getMaxAmmo() {
        return MAX_AMMO;
    }

    public float getAimDeviation(boolean isAds) {
        return isAds ? 0.2f : 1.42323f;
    }

    public int getCooldown() {
        return 20;
    }

    @Override
    public int getRange() {
        return 24;
    }

    @Override
    protected void shoot(LivingEntity shooter, ProjectileEntity projectile, int index, float speed, float divergence, float yaw, @Nullable LivingEntity target) {
    }

    private static void fireBolt(World world, LivingEntity shooter, ItemStack gun, float speed, float divergence) {
        StaserBoltMagazine magazine = (StaserBoltMagazine) GunItems.STASER_BOLT_MAGAZINE;
        PersistentProjectileEntity bolt = magazine.createStaserbolt(world, magazine.getDefaultStack(), shooter);

        if (shooter instanceof PlayerEntity)
            bolt.setCritical(true);

        bolt.setSound(AITSounds.STASER);

        Vec3d direction = shooter.getRotationVec(1.0f);
        bolt.setVelocity(direction.x, direction.y, direction.z, speed, divergence);
        bolt.setPosition(shooter.getX(), shooter.getY() + 1.2, shooter.getZ());

        gun.damage(3, shooter, LivingEntity.getSlotForHand(Hand.MAIN_HAND));
        world.spawnEntity(bolt);
        world.playSound(null, shooter.getX(), shooter.getY(), shooter.getZ(), AITSounds.STASER, SoundCategory.PLAYERS, 0.25f, 1.0f);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);

        double currentAmmo = this.getCurrentAmmo(stack);
        Formatting ammoColor = currentAmmo > this.getMaxAmmo() / 4 ? Formatting.GREEN : Formatting.RED;

        tooltip.add(Text.translatable("message.ait.ammo", currentAmmo)
                .formatted(ammoColor)
                .append(Text.literal(" / ").formatted(Formatting.GRAY))
                .append(Text.literal(String.valueOf(this.getMaxAmmo())).formatted(Formatting.GRAY)));
    }
}