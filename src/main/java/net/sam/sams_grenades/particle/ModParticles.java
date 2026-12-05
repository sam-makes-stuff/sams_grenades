package net.sam.sams_grenades.particle;

import com.mojang.serialization.Codec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.sam.sams_grenades.SamsGrenades;

@Mod.EventBusSubscriber(modid = "sams_grenades", bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, SamsGrenades.MOD_ID);

    public static final RegistryObject<SimpleParticleType> SMOKE_GRENADE_SMOKE_PARTICLE =
            PARTICLES.register("smoke_grenade_smoke_particle", () -> new SimpleParticleType(true));

    public static final RegistryObject<SimpleParticleType> FLASHBANG_FLASH_PARTICLE =
            PARTICLES.register("flashbang_flash_particle", () -> new SimpleParticleType(true));

    public static final RegistryObject<SimpleParticleType> LASER_PARTICLE =
            PARTICLES.register("laser_particle", () -> new SimpleParticleType(true));

    public static final RegistryObject<ParticleType<LongLaserParticleOptions>> LONG_LASER_PARTICLE =
            PARTICLES.register("long_laser_particle", () -> {
                ParticleType<LongLaserParticleOptions> type = new ParticleType<LongLaserParticleOptions>(false, LongLaserParticleOptions.DESERIALIZER) {
                    @Override
                    public Codec<LongLaserParticleOptions> codec() {
                        return LongLaserParticleOptions.codec(this);
                    }
                };
                LongLaserParticleOptions.TYPE = type;
                return type;
            });

    public static final RegistryObject<ParticleType<RingParticleOptions>> RING_PARTICLE =
            PARTICLES.register("ring_particle", () -> {
                ParticleType<RingParticleOptions> type = new ParticleType<RingParticleOptions>(false, RingParticleOptions.DESERIALIZER) {
                    @Override
                    public Codec<RingParticleOptions> codec() {
                        return RingParticleOptions.codec(this);
                    }
                };
                RingParticleOptions.TYPE = type;
                return type;
            });

    public static final RegistryObject<ParticleType<SonicShredderParticleOptions>> SONIC_SHREDDER_PARTICLE =
            PARTICLES.register("sonic_shredder_particle", () -> {
                ParticleType<SonicShredderParticleOptions> type = new ParticleType<SonicShredderParticleOptions>(false, SonicShredderParticleOptions.DESERIALIZER) {
                    @Override
                    public Codec<SonicShredderParticleOptions> codec() {
                        return SonicShredderParticleOptions.codec(this);
                    }
                };
                SonicShredderParticleOptions.TYPE = type;
                return type;
            });

    public static final RegistryObject<ParticleType<ConfettiParticleOptions>> CONFETTI_PARTICLE =
            PARTICLES.register("confetti_particle", () -> {
                ParticleType<ConfettiParticleOptions> type = new ParticleType<ConfettiParticleOptions>(false, ConfettiParticleOptions.DESERIALIZER) {
                    @Override
                    public Codec<ConfettiParticleOptions> codec() {
                        return ConfettiParticleOptions.codec(this);
                    }
                };
                ConfettiParticleOptions.TYPE = type;
                return type;
            });

    public static void register(IEventBus bus){
        PARTICLES.register(bus);
    }
}