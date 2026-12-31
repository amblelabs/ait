package dev.amble.ait.core.item;

import static net.minecraft.block.entity.BeaconBlockEntity.playSound;

import java.util.Iterator;
import java.util.Optional;

import dev.amble.ait.api.tardis.link.LinkableItem;
import dev.amble.ait.core.AITSounds;
import dev.amble.ait.core.tardis.Tardis;
import dev.amble.ait.core.util.WorldUtil;
import dev.amble.ait.data.enummap.EnumSet;
import dev.amble.ait.data.enummap.Ordered;
import dev.amble.lib.data.CachedDirectedGlobalPos;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Instrument;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class TardisGoatHorn extends LinkableItem {

    private final TagKey<Instrument> instrumentTag;
    private final EnumSet<TardisGoatHorn.Protocols> protocols;

    public TardisGoatHorn(Settings settings, TagKey<Instrument> instrumentTag, TardisGoatHorn.Protocols... abs) {
        super(settings.maxCount(1), true);
        this.instrumentTag = instrumentTag;

        this.protocols = new EnumSet<>(TardisGoatHorn.Protocols::values);
        this.protocols.addAll(abs);
    }

    public enum Protocols implements Ordered {
        SNAP, HAIL, PERCEPTION, SKELETON;

        @Override
        public int index() {
            return ordinal();
        }
    }

    @Override
    public void onItemEntityDestroyed(ItemEntity entity) {
        Entity owner = entity.getOwner();

        if (!(owner instanceof ServerPlayerEntity player))
            return;

        Tardis tardis = KeyItem.getTardisStatic(entity.getWorld(), entity.getStack());

        if (tardis == null)
            return;

        tardis.loyalty().subLevel(player, 35);
        tardis.getDesktop().playSoundAtEveryConsole(AITSounds.CLOISTER);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack itemStack = user.getStackInHand(hand);
        Optional<RegistryEntry<Instrument>> optional = this.getInstrument(itemStack);

        if (optional.isEmpty())
            return TypedActionResult.fail(itemStack);

        Instrument instrument = optional.get().value();
        user.setCurrentHand(hand);
        playSound(world, user.getBlockPos(), instrument.soundEvent().value());
        user.getItemCooldownManager().set(this, instrument.useDuration());
        user.incrementStat(Stats.USED.getOrCreateStat(this));

        Tardis tardis = TardisGoatHorn.getTardisStatic(world, itemStack);

        if (tardis == null || tardis.travel() == null)
            return TypedActionResult.fail(itemStack);

        CachedDirectedGlobalPos destination = tardis.travel().destination();
        BlockPos pos = destination.getPos();
        Text message = Text.translatable("message.ait.tardis_goat_horn.destination", pos.getX(),
                        pos.getY(), pos.getZ(), WorldUtil.worldText(destination.getDimension(), false))
                .formatted(Formatting.GRAY);

        user.sendMessage(message, true);

        return TypedActionResult.consume(itemStack);
    }

    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) {
        return this.getInstrument(stack).map(entry -> entry.value().useDuration()).orElse(0);
    }

    private Optional<RegistryEntry<Instrument>> getInstrument(ItemStack stack) {
        RegistryEntry<Instrument> instrument = stack.get(DataComponentTypes.INSTRUMENT);

        if (instrument != null)
            return Optional.of(instrument);

        Iterator<RegistryEntry<Instrument>> iterator = Registries.INSTRUMENT.iterateEntries(this.instrumentTag).iterator();
        return iterator.hasNext() ? Optional.of(iterator.next()) : Optional.empty();
    }

    @Override
    public UseAction getUseAction(ItemStack stack) {
        return UseAction.TOOT_HORN;
    }
}