package dev.amble.ait.core.sounds.flight;

import dev.amble.ait.AITMod;
import dev.amble.ait.core.AITSounds;
import dev.amble.lib.register.unlockable.UnlockableRegistry;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.ResourceType;

public class FlightSoundRegistry extends UnlockableRegistry<FlightSound> {
    private static final FlightSoundRegistry instance = new FlightSoundRegistry();

    // just for spotless apply to apply
    public FlightSoundRegistry() {
        super(FlightSound::fromInputStream, FlightSound.CODEC, "fx/flight", true, AITMod.MOD_ID);
    }

    public static FlightSoundRegistry getInstance() {
        return instance;
    }

    public static FlightSound DEFAULT;

    @Override
    public void onCommonInit() {
        super.onCommonInit();
        this.defaults();
        ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(this);
    }

    @Override
    protected void defaults() {
        DEFAULT = register(new FlightSound(AITMod.id("default"), AITSounds.FLIGHT_LOOP.getId(), 80, "default"));
    }

    @Override
    public FlightSound fallback() {
        return DEFAULT;
    }

    @Override
    public void readFromServer(PacketByteBuf buf) {

    }
}
