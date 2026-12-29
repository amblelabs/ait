package dev.amble.ait.compat.jei;

import dev.amble.ait.AITMod;
import dev.amble.ait.compat.jei.client.FabricatorRecipeCategory;
import dev.amble.ait.core.AITBlocks;
import dev.amble.ait.core.AITItems;
import dev.amble.ait.core.item.blueprint.BlueprintRegistry;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.*;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@JeiPlugin
public class AITJeiPlugin implements IModPlugin {

    @Override
    public @NotNull Identifier getPluginUid() {
        return Identifier.of(AITMod.MOD_ID, "jei_plugin");
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.registerSubtypeInterpreter(VanillaTypes.ITEM_STACK, AITItems.BLUEPRINT, BlueprintSubtypeInterpreter.INSTANCE);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(AITBlocks.FABRICATOR.asItem(), FabricatorRecipeCategory.TYPE);
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new FabricatorRecipeCategory());
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(FabricatorRecipeCategory.TYPE, BlueprintRegistry.getInstance().toList());
    }

    public static class BlueprintSubtypeInterpreter implements ISubtypeInterpreter<ItemStack> {
        public static final BlueprintSubtypeInterpreter INSTANCE = new BlueprintSubtypeInterpreter();

        @Override
        public @Nullable Object getSubtypeData(ItemStack ingredient, UidContext context) {
            NbtComponent customData = ingredient.get(DataComponentTypes.CUSTOM_DATA);
            if (customData == null) return null;

            NbtCompound nbt = customData.copyNbt();
            if (!nbt.contains("Blueprint")) return null;

            return nbt.getString("Blueprint");
        }

        @Override
        public @NotNull String getLegacyStringSubtypeInfo(ItemStack ingredient, UidContext context) {
            Object data = getSubtypeData(ingredient, context);
            return data != null ? data.toString() : "";
        }
    }
}
