package io.github.fareskingtube.hardcore_revived.sounds;

import io.github.fareskingtube.hardcore_revived.Constants;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;

public class ModSounds {
    private static final Map<SoundEvent, ResourceLocation> SOUNDS = new LinkedHashMap<>();

    public static final SoundEvent BASS =
            registerSound(SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "bass")));

    public static final SoundEvent BIND =
            registerSound(SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "bind")));

    public static final SoundEvent HEART_BEAT =
            registerSound(SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "heart_beat")));

    public static final SoundEvent LASER =
            registerSound(SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "laser")));

    public static final SoundEvent PUNCH =
            registerSound(SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "punch")));

    public static SoundEvent registerSound(SoundEvent sound) {
        SOUNDS.put(sound, sound.getLocation());
        return sound;
    }

    public static void registerModSounds(BiConsumer<SoundEvent, ResourceLocation> consumer) {
        Constants.LOG.info("Registering Mod Sounds for " + Constants.MOD_ID);
        SOUNDS.forEach(consumer);
    }
}
