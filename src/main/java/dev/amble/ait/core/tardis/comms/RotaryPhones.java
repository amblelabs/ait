package dev.amble.ait.core.tardis.comms;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import dev.amble.ait.AITMod;
import dev.amble.ait.compat.DependencyChecker;
import dev.amble.ait.core.blockentities.RotaryPhoneBlockEntity;
import dev.amble.ait.core.item.PhoneItem;
import dev.amble.ait.core.tardis.ServerTardis;
import dev.amble.ait.core.world.TardisServerWorld;
import dev.amble.ait.networking.payloads.CopyNumberPayload;
import dev.amble.ait.networking.payloads.DialPhonePayload;
import dev.amble.ait.networking.payloads.OpenDialPayload;
import dev.amble.ait.networking.payloads.RemoveRecentPayload;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import org.jetbrains.annotations.Nullable;

import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class RotaryPhones {
    public static final int CALL_COOLDOWN = 200;
    private static final double REACH = 8;

    private static final Object2LongMap<UUID> LAST_CALL = new Object2LongOpenHashMap<>();
    private static Set<UUID> displayed = new HashSet<>();

    private RotaryPhones() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(RotaryPhones::tick);

        ServerPlayNetworking.registerGlobalReceiver(DialPhonePayload.ID,
                (payload, context) -> dial(context.player(), payload.pos(), payload.number()));

        ServerPlayNetworking.registerGlobalReceiver(RemoveRecentPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();

            if (player.squaredDistanceTo(Vec3d.ofCenter(payload.pos())) <= REACH * REACH
                    && player.getServerWorld().getBlockEntity(payload.pos()) instanceof RotaryPhoneBlockEntity phone)
                phone.removeRecent(payload.number());
        });
    }

    public static void use(ServerPlayerEntity player, ServerWorld world, RotaryPhoneBlockEntity phone) {
        if (world instanceof TardisServerWorld interior) {
            useExtension(player, interior, phone.getPos());
            return;
        }

        PhoneDirectory.Entry entry = lineFor(world, phone);

        if (player.isSneaking()) {
            if (ServerPlayNetworking.canSend(player, CopyNumberPayload.ID))
                ServerPlayNetworking.send(player, new CopyNumberPayload(PhoneDirectory.format(entry.number())));


            CommsMessages.actionBar(player, Text.translatable("tardis.message.phone.copied",
                    PhoneDirectory.format(entry.number())).formatted(Formatting.GOLD));
            return;
        }

        if (!DependencyChecker.hasVoiceChat()) {
            CommsMessages.actionBar(player, Text.translatable("tardis.message.phone.no_voice_chat").formatted(Formatting.RED));
            return;
        }

        ItemStack held = player.getMainHandStack();
        UUID session = PhoneItem.session(held);
        TardisPhones.Handset handset = session == null ? null : TardisPhones.get(session);

        if (handset != null && handset.line().equals(entry.id())) {
            TardisPhones.hangUp(player, held, true);
            return;
        }

        if (TardisComms.status(entry.id()) == TardisComms.Status.INCOMING) {
            if (TardisPhones.liftPhone(player, world, entry))
                TardisComms.answer(world.getServer(), player, entry.id());

            return;
        }

        UUID holder = TardisPhones.holderFor(entry.id());

        if (holder != null || TardisComms.status(entry.id()) != TardisComms.Status.IDLE) {
            ServerPlayerEntity other = holder == null ? null : world.getServer().getPlayerManager().getPlayer(holder);
            Text name = other == null ? Text.literal("?") : other.getDisplayName();

            CommsMessages.actionBar(player, Text.translatable("tardis.message.comms.handset_taken", name).formatted(Formatting.GRAY));
            return;
        }

        open(player, phone, entry);
    }

    private static void useExtension(ServerPlayerEntity player, TardisServerWorld interior, BlockPos pos) {
        if (!DependencyChecker.hasVoiceChat()) {
            CommsMessages.actionBar(player, Text.translatable("tardis.message.phone.no_voice_chat").formatted(Formatting.RED));
            return;
        }

        ServerTardis tardis = interior.getTardis();
        ItemStack held = player.getMainHandStack();
        UUID session = PhoneItem.session(held);
        TardisPhones.Handset handset = session == null ? null : TardisPhones.get(session);

        if (handset != null && handset.anchorId().equals(TardisPhones.extensionAnchor(interior, pos))) {
            TardisPhones.hangUp(player, held, false);
            return;
        }

        if (TardisComms.status(tardis.getUuid()) == TardisComms.Status.INCOMING) {
            if (!PhoneItem.isFor(held, tardis.getUuid()))
                TardisPhones.liftExtension(player, tardis, interior, pos);

            TardisComms.answer(interior.getServer(), player, tardis.getUuid());
            return;
        }

        if (player.isSneaking()) {
            TardisPhones.liftExtension(player, tardis, interior, pos);
            return;
        }

        AITMod.openScreen(player, 4, tardis.getUuid(), pos);
    }

    public static void rememberExtension(TardisServerWorld world, BlockPos pos) {
        world.phoneExtensions().add(pos.toImmutable());
    }

    public static void forgetExtension(TardisServerWorld world, BlockPos pos) {
        world.phoneExtensions().remove(pos);
    }

    public static Set<BlockPos> extensions(ServerWorld world) {
        return world instanceof TardisServerWorld interior ? interior.phoneExtensions() : Set.of();
    }

    public static void ringExtensions(ServerWorld world, Set<BlockPos> phones) {
        if (world instanceof TardisServerWorld interior)
            interior.setRingingExtensions(phones);
    }

    private static void open(ServerPlayerEntity player, RotaryPhoneBlockEntity phone, PhoneDirectory.Entry entry) {
        ServerPlayNetworking.send(player, new OpenDialPayload(phone.getPos(), entry.number(),
                cooldown(player.getServer(), entry.id()), List.copyOf(phone.recents())));
    }

    private static void dial(ServerPlayerEntity player, BlockPos pos, String input) {
        ServerWorld world = player.getServerWorld();
        MinecraftServer server = world.getServer();

        if (world instanceof TardisServerWorld)
            return;

        if (player.squaredDistanceTo(Vec3d.ofCenter(pos)) > REACH * REACH
                || !(world.getBlockEntity(pos) instanceof RotaryPhoneBlockEntity phone))
            return;

        PhoneDirectory.Entry entry = lineFor(world, phone);

        if (TardisComms.status(entry.id()) != TardisComms.Status.IDLE || TardisPhones.holderFor(entry.id()) != null)
            return;

        int cooldown = cooldown(server, entry.id());

        if (cooldown > 0) {
            CommsMessages.actionBar(player, Text.translatable("tardis.message.phone.cooldown",
                    (cooldown + 19) / 20).formatted(Formatting.RED));
            return;
        }

        UUID target = PhoneDirectory.get(server).lookup(input);

        if (target == null || target.equals(entry.id())) {
            CommsMessages.actionBar(player, Text.translatable("tardis.message.phone.no_such_number",
                    PhoneDirectory.format(PhoneDirectory.normalize(input))).formatted(Formatting.RED));
            return;
        }

        if (!TardisPhones.liftPhone(player, world, entry))
            return;

        CommsLine line = CommsLine.resolve(server, entry.id());

        if (line != null && TardisComms.dial(server, player, line, target))
            LAST_CALL.put(entry.id(), server.getTicks());
    }

    private static int cooldown(MinecraftServer server, UUID line) {
        if (!LAST_CALL.containsKey(line))
            return 0;

        return (int) Math.max(0, CALL_COOLDOWN - (server.getTicks() - LAST_CALL.getLong(line)));
    }

    public static PhoneDirectory.Entry lineFor(ServerWorld world, RotaryPhoneBlockEntity phone) {
        PhoneDirectory directory = PhoneDirectory.get(world.getServer());
        UUID id = phone.line();
        PhoneDirectory.Entry entry = id == null ? null : directory.phone(id);

        if (entry != null && entry.world().equals(world.getRegistryKey()) && entry.pos().equals(phone.getPos()))
            return entry;

        entry = directory.register(world.getRegistryKey(), phone.getPos(), world.getRandom());
        phone.setLine(entry.id());

        return entry;
    }

    public static void removed(ServerWorld world, BlockPos pos, @Nullable UUID line) {
        if (world instanceof TardisServerWorld interior) {
            TardisPhones.releaseAnchor(world.getServer(), TardisPhones.extensionAnchor(world, pos));
            forgetExtension(interior, pos);
            return;
        }

        if (line == null)
            return;

        MinecraftServer server = world.getServer();
        PhoneDirectory directory = PhoneDirectory.get(server);
        PhoneDirectory.Entry entry = directory.phone(line);

        if (entry == null || !entry.world().equals(world.getRegistryKey()) || !entry.pos().equals(pos))
            return;

        TardisPhones.releaseLine(server, line);
        TardisComms.endFor(server, line);
        directory.unregister(line);
        LAST_CALL.removeLong(line);
    }

    @Nullable public static RotaryPhoneBlockEntity blockEntity(ServerWorld world, PhoneDirectory.Entry entry) {
        if (!world.isChunkLoaded(entry.pos()))
            return null;

        return world.getBlockEntity(entry.pos()) instanceof RotaryPhoneBlockEntity phone && entry.id().equals(phone.line())
                ? phone : null;
    }

    private static void tickExtensions(MinecraftServer server) {
        for (ServerWorld world : server.getWorlds()) {
            if (!(world instanceof TardisServerWorld interior) || interior.phoneExtensions().isEmpty())
                continue;

            if (TardisComms.status(interior.getTardis().getUuid()) != TardisComms.Status.INCOMING)
                interior.setRingingExtensions(Set.of());

            Set<BlockPos> ringing = interior.ringingExtensions();

            for (BlockPos pos : interior.phoneExtensions()) {
                if (interior.isChunkLoaded(pos) && interior.getBlockEntity(pos) instanceof RotaryPhoneBlockEntity phone)
                    phone.setDisplay(ringing.contains(pos), TardisPhones.anchored(TardisPhones.extensionAnchor(interior, pos)));
            }
        }
    }

    private static void tick(MinecraftServer server) {
        Set<UUID> ringing = TardisComms.ringingLines();
        Set<UUID> lifted = TardisPhones.liftedLines();
        Set<UUID> active = new HashSet<>(ringing);
        active.addAll(lifted);

        Set<UUID> touched = new HashSet<>(displayed);
        touched.addAll(active);

        PhoneDirectory directory = PhoneDirectory.get(server);

        for (UUID id : touched) {
            PhoneDirectory.Entry entry = directory.phone(id);

            if (entry == null)
                continue;

            ServerWorld world = server.getWorld(entry.world());
            RotaryPhoneBlockEntity phone = world == null ? null : blockEntity(world, entry);

            if (phone != null)
                phone.setDisplay(ringing.contains(id), lifted.contains(id));
        }

        displayed = active;

        tickExtensions(server);

        if (server.getTicks() % 1200 == 0)
            LAST_CALL.object2LongEntrySet().removeIf(entry -> server.getTicks() - entry.getLongValue() >= CALL_COOLDOWN);
    }
}
