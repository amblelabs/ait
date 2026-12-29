package dev.amble.ait.data;

import java.lang.reflect.Type;

import com.google.gson.*;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public class Corners {
    @Exclude
    private final Box box;

    private final BlockPos first;
    private final BlockPos second;

    public Corners(BlockPos first, BlockPos second) {
        this.box = new Box(first.toCenterPos(), second.toCenterPos());

        this.first = first;
        this.second = second;
    }

    public Box getBox() {
        return box;
    }

    public BlockPos getFirst() {
        return first;
    }

    public BlockPos getSecond() {
        return second;
    }

    @Override
    public String toString() {
        return "Corners{" + "box=" + box + ", first=" + first + ", second=" + second + '}';
    }

    public static Object serializer() {
        return new Serializer();
    }

    public NbtCompound toNbt() {
        NbtCompound nbt = new NbtCompound();

        nbt.put("first", writePos(first));
        nbt.put("second", writePos(second));

        return nbt;
    }

    public static Corners fromNbt(NbtCompound nbt) {
        return new Corners(readPos(nbt.getCompound("first")), readPos(nbt.getCompound("second")));
    }

    private static NbtCompound writePos(BlockPos pos) {
        NbtCompound nbt = new NbtCompound();
        nbt.putInt("X", pos.getX());
        nbt.putInt("Y", pos.getY());
        nbt.putInt("Z", pos.getZ());
        return nbt;
    }

    private static BlockPos readPos(NbtCompound nbt) {
        return new BlockPos(nbt.getInt("X"), nbt.getInt("Y"), nbt.getInt("Z"));
    }

    private static class Serializer implements JsonDeserializer<Corners> {

        @Override
        public Corners deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
                throws JsonParseException {
            JsonObject corners = json.getAsJsonObject();

            return new Corners(context.deserialize(corners.get("first"), BlockPos.class),
                    context.deserialize(corners.get("second"), BlockPos.class));
        }
    }
}
