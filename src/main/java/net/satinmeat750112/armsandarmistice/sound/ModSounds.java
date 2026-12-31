package net.satinmeat750112.armsandarmistice.sound;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.satinmeat750112.armsandarmistice.ArmsAndArmistice;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ArmsAndArmistice.MODID);

    public static final RegistryObject<SoundEvent> M4_SHERMAN_FIRE = SOUND_EVENTS.register(
            "m4_sherman_fire",
            () -> SoundEvent.createVariableRangeEvent(
                    new ResourceLocation(ArmsAndArmistice.MODID, "m4_sherman_fire"))
    );

    public static final RegistryObject<SoundEvent> M4_SHERMAN_ENGINE = SOUND_EVENTS.register(
            "m4_sherman_engine",
            () -> SoundEvent.createVariableRangeEvent(
                    new ResourceLocation(ArmsAndArmistice.MODID, "m4_sherman_engine"))
    );

    public static final RegistryObject<SoundEvent> M4_SHERMAN_TRACKS = SOUND_EVENTS.register(
            "m4_sherman_tracks",
            () -> SoundEvent.createVariableRangeEvent(
                    new ResourceLocation(ArmsAndArmistice.MODID, "m4_sherman_tracks"))
    );

    public static final RegistryObject<SoundEvent> M4_SHERMAN_ENGINE_OFF = SOUND_EVENTS.register(
            "m4_sherman_engine_off",
            () -> SoundEvent.createVariableRangeEvent(
                    new ResourceLocation(ArmsAndArmistice.MODID, "m4_sherman_engine_off"))
    );

    public static final RegistryObject<SoundEvent> VEHICLE_HIT_LIGHT = SOUND_EVENTS.register(
            "vehicle_hit_light", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ArmsAndArmistice.MODID, "vehicle_hit_light")));

    public static final RegistryObject<SoundEvent> VEHICLE_HIT_HEAVY = SOUND_EVENTS.register(
            "vehicle_hit_heavy", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ArmsAndArmistice.MODID, "vehicle_hit_heavy")));

    public static final RegistryObject<SoundEvent> VEHICLE_RICOCHET = SOUND_EVENTS.register(
            "vehicle_ricochet", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ArmsAndArmistice.MODID, "vehicle_ricochet")));

    private ModSounds() {
    }

    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}
