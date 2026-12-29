package dev.amble.ait.core.advancement;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.amble.ait.AITMod;
import org.jetbrains.annotations.ApiStatus;

import net.minecraft.advancement.AdvancementCriterion;
import net.minecraft.advancement.criterion.AbstractCriterion;
import net.minecraft.predicate.entity.EntityPredicate;
import net.minecraft.predicate.entity.LootContextPredicate;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;


public class SimpleCriterion extends AbstractCriterion<SimpleCriterion.Conditions> {
    protected final Identifier id;

    protected SimpleCriterion(Identifier id) {
        this.id = id;
    }

    @Override
    public Codec<Conditions> getConditionsCodec() {
        return Conditions.CODEC;
    }

    public Identifier getId() {
        return this.id;
    }

    public void trigger(ServerPlayerEntity player) {
        this.trigger(player, Conditions::requirementsMet);
    }

    /**
     * @return a newly created conditions object
     */
    public Conditions conditions() {
        return new Conditions(Optional.empty());
    }

    public AdvancementCriterion<Conditions> advancementCriterion() {
        return this.create(this.conditions());
    }

    public SimpleCriterion register() {
        AITMod.LOGGER.info("Registering criterion: {}", this.id);

        Registry.register(Registries.CRITERION, this.id, this);
        return this;
    }

    public static SimpleCriterion create(Identifier id) {
        return new SimpleCriterion(id);
    }

    @ApiStatus.Internal
    public static SimpleCriterion create(String name) {
        return new SimpleCriterion(AITMod.id(name));
    }

    public record Conditions(Optional<LootContextPredicate> player) implements AbstractCriterion.Conditions {
        public static final Codec<Conditions> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.LOOT_CONTEXT_PREDICATE_CODEC.optionalFieldOf("player").forGetter(Conditions::player)
        ).apply(instance, Conditions::new));

        boolean requirementsMet() {
            return true;
        }
    }
}