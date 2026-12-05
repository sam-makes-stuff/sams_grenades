package net.sam.sams_grenades.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingBreatheEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.sam.sams_grenades.effect.ModEffects;
import net.sam.sams_grenades.networking.ModPackets;
import net.sam.sams_grenades.networking.packet.S2CExpireFlashbangFlashPacket;
import net.sam.sams_grenades.networking.packet.S2CNewFlashbangFlashPacket;
import org.checkerframework.checker.units.qual.C;

@Mod.EventBusSubscriber
public class FlashbangServerUtils {


    @SubscribeEvent
    public static void addFlashedEntity(MobEffectEvent.Added event){
        LivingEntity e = event.getEntity();
        if(event.getEffectInstance().getEffect() == ModEffects.FLASHED.get()){
            ModPackets.sendToAllClients(new S2CNewFlashbangFlashPacket(e.getId()));
        }
    }

    @SubscribeEvent
    public static void removeFlashedEntity(MobEffectEvent.Remove event){
        LivingEntity e = event.getEntity();
        if(event.getEffectInstance() == null) return;
        if(event.getEffectInstance().getEffect() == ModEffects.FLASHED.get()){
            ModPackets.sendToAllClients(new S2CExpireFlashbangFlashPacket(e.getId()));
        }
    }

    @SubscribeEvent
    public static void expiredFlashedEntity(MobEffectEvent.Expired event){
        LivingEntity e = event.getEntity();
        if(event.getEffectInstance() == null) return;
        if(event.getEffectInstance().getEffect() == ModEffects.FLASHED.get()){
            ModPackets.sendToAllClients(new S2CExpireFlashbangFlashPacket(e.getId()));
        }
    }
}
