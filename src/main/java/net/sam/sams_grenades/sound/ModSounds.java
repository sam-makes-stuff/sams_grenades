package net.sam.sams_grenades.sound;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.sam.sams_grenades.SamsGrenades;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, SamsGrenades.MOD_ID);

    public static final RegistryObject<SoundEvent> LASER = SOUND_EVENTS.register("laser",
            () ->  SoundEvent.createVariableRangeEvent(new ResourceLocation(SamsGrenades.MOD_ID, "laser")));

    public static final RegistryObject<SoundEvent> CHARGE_2 = SOUND_EVENTS.register("charge_2",
            () ->  SoundEvent.createVariableRangeEvent(new ResourceLocation(SamsGrenades.MOD_ID, "charge_2")));

    public static final RegistryObject<SoundEvent> FLASHBANG_EXPLODE = SOUND_EVENTS.register("flashbang_explode",
            () ->  SoundEvent.createVariableRangeEvent(new ResourceLocation(SamsGrenades.MOD_ID, "flashbang_explode")));

    public static final RegistryObject<SoundEvent> FLASH_1 = SOUND_EVENTS.register("flash_1",
            () ->  SoundEvent.createVariableRangeEvent(new ResourceLocation(SamsGrenades.MOD_ID, "flash_1")));

    public static final RegistryObject<SoundEvent> FLASH_3 = SOUND_EVENTS.register("flash_3",
            () ->  SoundEvent.createVariableRangeEvent(new ResourceLocation(SamsGrenades.MOD_ID, "flash_3")));

    public static final RegistryObject<SoundEvent> FLASH_5 = SOUND_EVENTS.register("flash_5",
            () ->  SoundEvent.createVariableRangeEvent(new ResourceLocation(SamsGrenades.MOD_ID, "flash_5")));

    public static final RegistryObject<SoundEvent> FLASH_BUILDUP = SOUND_EVENTS.register("flash_buildup",
            () ->  SoundEvent.createVariableRangeEvent(new ResourceLocation(SamsGrenades.MOD_ID, "flash_buildup")));

    public static final RegistryObject<SoundEvent> GOONADE_EXPLODE = SOUND_EVENTS.register("goonade_explode",
            () ->  SoundEvent.createVariableRangeEvent(new ResourceLocation(SamsGrenades.MOD_ID, "goonade_explode")));

    public static final RegistryObject<SoundEvent> PARTY_HORN = SOUND_EVENTS.register("party_horn",
            () ->  SoundEvent.createVariableRangeEvent(new ResourceLocation(SamsGrenades.MOD_ID, "party_horn")));

    // Call this from your main mod class's constructor
    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}