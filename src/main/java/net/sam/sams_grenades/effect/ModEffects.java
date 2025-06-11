package net.sam.sams_grenades.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.sam.sams_grenades.SamsGrenades;

public class ModEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, SamsGrenades.MOD_ID);

    public static final RegistryObject<MobEffect> GOOEY = MOB_EFFECTS.register("gooey", () -> new GooeyEffect(MobEffectCategory.HARMFUL, 65280));

    public static final RegistryObject<MobEffect> FLASHED = MOB_EFFECTS.register("flashed", () -> new FlashedEffect(MobEffectCategory.HARMFUL, 16777215));

    public static void register(IEventBus eventBus){
        MOB_EFFECTS.register(eventBus);
    }

}
