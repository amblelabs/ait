package dev.amble.ait.data.gson;

import java.lang.reflect.Type;

import com.google.gson.*;

import com.mojang.serialization.JsonOps;
import dev.amble.lib.util.ServerLifecycleHooks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryOps;

public class ItemStackSerializer implements JsonSerializer<ItemStack>, JsonDeserializer<ItemStack> {
    @Override
    public ItemStack deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
            throws JsonParseException {
        return ItemStack.OPTIONAL_CODEC.parse(ops(), json)
                .getOrThrow(JsonParseException::new);
    }

    @Override
    public JsonElement serialize(ItemStack src, Type typeOfSrc, JsonSerializationContext context) {
        return ItemStack.OPTIONAL_CODEC.encodeStart(ops(), src)
                .getOrThrow(JsonParseException::new);
    }

    private static RegistryOps<JsonElement> ops() {
        return ServerLifecycleHooks.get().getRegistryManager().getOps(JsonOps.INSTANCE);
    }
}
