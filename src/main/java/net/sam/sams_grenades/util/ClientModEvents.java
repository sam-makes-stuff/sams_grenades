package net.sam.sams_grenades.util;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.sam.sams_grenades.SamsGrenades;
import net.sam.sams_grenades.particle.*;

@Mod.EventBusSubscriber(modid = SamsGrenades.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientModEvents {
    @SubscribeEvent
    public static void onRegisterParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.SMOKE_GRENADE_SMOKE_PARTICLE.get(), SmokeGrenadeSmokeParticle.Provider::new);
        event.registerSpriteSet(ModParticles.FLASHBANG_FLASH_PARTICLE.get(), FlashbangFlashParticle.Provider::new);
        event.registerSpriteSet(ModParticles.LASER_PARTICLE.get(), LaserParticle.Provider::new);
        event.registerSpriteSet(ModParticles.LONG_LASER_PARTICLE.get(), LongLaserParticle.Provider::new);
        event.registerSpriteSet(ModParticles.RING_PARTICLE.get(), RingParticle.Provider::new);
        event.registerSpriteSet(ModParticles.SONIC_SHREDDER_PARTICLE.get(), SonicShredderParticle.Provider::new);
        event.registerSpriteSet(ModParticles.CONFETTI_PARTICLE.get(), ConfettiParticle.Provider::new);
    }
}