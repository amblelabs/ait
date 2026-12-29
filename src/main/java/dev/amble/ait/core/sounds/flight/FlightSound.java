package dev.amble.ait.core.sounds.flight;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.amble.ait.AITMod;
import dev.amble.ait.api.Nameable;
import dev.amble.ait.core.AITSounds;
import dev.amble.ait.data.Loyalty;
import dev.amble.lib.register.unlockable.Unlockable;

import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public record FlightSound(Identifier id, Identifier soundId, int length, String name, Optional<Loyalty> loyalty) implements Unlockable, Nameable {

    public static final Codec<FlightSound> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Identifier.CODEC.fieldOf("id").forGetter(FlightSound::id),
                    Identifier.CODEC.fieldOf("sound").forGetter(FlightSound::soundId),
                    Codec.INT.fieldOf("length").forGetter(FlightSound::length),
                    Codec.STRING.optionalFieldOf("name", "").forGetter(FlightSound::name),
                    Loyalty.CODEC.optionalFieldOf("loyalty").forGetter(FlightSound::loyalty)
            ).apply(instance, FlightSound::new)
    );

    public FlightSound {
        if (name.isEmpty()) {
            name = id.getPath();
        }
    }

    @Override
    public Identifier id() {
        return this.id;
    }

    public FlightSound(Identifier id, Identifier soundId, int length, String name) {
        this(id, soundId, length, name, Optional.empty());
    }

    @Override
    public UnlockType unlockType() {
        return UnlockType.FLIGHT_SOUND;
    }

    @Override
    public Optional<Loyalty> requirement() {
        return this.loyalty;
    }

    @Override
    public Text text() {
        return Text.translatableWithFallback(this.id().toTranslationKey("flight"), this.name());
    }

    public SoundEvent sound() {
        SoundEvent sfx = Registries.SOUND_EVENT.get(this.soundId());

        if (sfx == null) {
            AITMod.LOGGER.error("Unknown sound event: {} in flight sfx {}", this.soundId(), this.id());
            sfx = AITSounds.ERROR;
        }

        return sfx;
    }

    public static FlightSound fromInputStream(InputStream stream) {
        return fromJson(JsonParser.parseReader(new InputStreamReader(stream)).getAsJsonObject());
    }

    public static FlightSound fromJson(JsonObject json) {
        AtomicReference<FlightSound> created = new AtomicReference<>();

        CODEC.decode(JsonOps.INSTANCE, json)
                .ifSuccess(var -> created.set(var.getFirst()))
                .ifError(err -> {created.set(null);AITMod.LOGGER.error("Error decoding datapack flight sfx: {}", err.message());});

        return created.get();
    }
}
