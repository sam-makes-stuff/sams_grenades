package net.sam.sams_grenades.util;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.sam.sams_grenades.SamsGrenades;
import net.sam.sams_grenades.particle.ModParticles;
import net.sam.sams_grenades.particle.SmokeGrenadeSmokeParticle;

@Mod.EventBusSubscriber(modid = SamsGrenades.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientModEvents {
    @SubscribeEvent
    public static void onRegisterParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.SMOKE_GRENADE_SMOKE_PARTICLE.get(), SmokeGrenadeSmokeParticle.Provider::new);
    }
}