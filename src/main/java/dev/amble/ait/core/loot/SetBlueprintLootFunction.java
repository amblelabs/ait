package dev.amble.ait.core.loot;

import java.util.List;
import java.util.Optional;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.amble.ait.core.item.blueprint.BlueprintItem;
import dev.amble.ait.core.item.blueprint.BlueprintRegistry;
import dev.amble.ait.core.item.blueprint.BlueprintSchema;

import net.minecraft.item.ItemStack;
import net.minecraft.loot.condition.LootCondition;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.function.ConditionalLootFunction;
import net.minecraft.loot.function.LootFunctionType;
import net.minecraft.util.Identifier;

public class SetBlueprintLootFunction extends ConditionalLootFunction {

    public static final MapCodec<SetBlueprintLootFunction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            addConditionsField(instance)
                    .and(Identifier.CODEC.optionalFieldOf("id").forGetter(function -> function.id))
                    .apply(instance, SetBlueprintLootFunction::new));

    private final Optional<Identifier> id;

    private SetBlueprintLootFunction(List<LootCondition> conditions, Optional<Identifier> id) {
        super(conditions);
        this.id = id;
    }

    @Override
    public LootFunctionType<SetBlueprintLootFunction> getType() {
        return BlueprintRegistry.BLUEPRINT_TYPE;
    }

    @Override
    public ItemStack process(ItemStack stack, LootContext context) {
        BlueprintSchema blueprint = this.id
                .flatMap(BlueprintRegistry.getInstance()::getOptional)
                .orElseGet(() -> BlueprintRegistry.getInstance().getRandom());

        BlueprintItem.setSchema(stack, blueprint);
        return stack;
    }

    public static ConditionalLootFunction.Builder<?> builder(BlueprintSchema blueprint) {
        return builder((List<LootCondition> conditions) ->
                new SetBlueprintLootFunction(conditions, Optional.of(blueprint.id())));
    }

    public static ConditionalLootFunction.Builder<?> random() {
        return builder((List<LootCondition> conditions) ->
                new SetBlueprintLootFunction(conditions, Optional.empty()));
    }
}