package net.sam.sams_grenades.particle;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.sam.sams_grenades.SamsGrenades;

@Mod.EventBusSubscriber(modid = "sams_grenades", bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, SamsGrenades.MOD_ID);

    public static final RegistryObject<SimpleParticleType> SMOKE_GRENADE_SMOKE_PARTICLE =
            PARTICLES.register("smoke_grenade_smoke_particle", () -> new SimpleParticleType(true));

    public static void register(IEventBus bus){
        PARTICLES.register(bus);
    }
}