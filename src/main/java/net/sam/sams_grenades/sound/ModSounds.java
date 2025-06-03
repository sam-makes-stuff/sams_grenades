package net.sam.sams_grenades.sound;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.sam.sams_grenades.SamsGrenades;
import net.sam.sams_grenades.item.SmokeGrenadeItem;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, SamsGrenades.MOD_ID);

    public static final RegistryObject<SoundEvent> LASER = SOUND_EVENTS.register("laser",
            () ->  SoundEvent.createVariableRangeEvent(new ResourceLocation(SamsGrenades.MOD_ID, "laser")));

    // Call this from your main mod class's constructor
    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}