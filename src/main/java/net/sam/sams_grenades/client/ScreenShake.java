package net.sam.sams_grenades.client;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.sam.sams_grenades.SamsGrenades;

import java.util.LinkedList;

@Mod.EventBusSubscriber(modid = SamsGrenades.MOD_ID, value = Dist.CLIENT)
public class ScreenShake {
    private static LinkedList<int[]> shakeSources = new LinkedList<>(); //entries are [shakeIntensity, shakeDuration]
    private static final RandomSource random = RandomSource.create();

    private static int currentIntensity;
    private static boolean isShaking;

    private static float shakeX;
    private static float shakeY;
    private static float shakeZ;

    private static float shakeToX;
    private static float shakeToY;
    private static float shakeToZ;

    private static double currentPartialTick = 0.0;
    private static double previousPartialTick = 0.0;
    private static double timeSinceLastShake = 0.0;

    private static final double shakeRate = 25; //milliseconds

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if(event.phase == TickEvent.Phase.END){
            if (Minecraft.getInstance().player != null && !Minecraft.getInstance().isPaused()) {
                tickShakeSources();
            }
        }
    }

    public static void addShakeSource(int intensity, int duration){
        int[] newSource = {intensity, duration};
        shakeSources.add(newSource);
        System.out.println("Added shakesource");
        System.out.println(String.format("Intensity : %d", intensity));
        System.out.println(String.format("Duration : %d", duration));
        System.out.println(String.format("Shakesources size : %d", shakeSources.size()));
    }

    public static void tickShakeSources(){
        if(shakeSources.size() > 0){
            isShaking = true;

            //calculate total shake intensity and decrement durations
            int totalIntensity = 0;
            for(int[] source : shakeSources){
                int intensity = source[0];
                totalIntensity += intensity;
                source[1] --;
            }
            currentIntensity = totalIntensity;

            LinkedList<int[]> nonZeroSources = new LinkedList<>();
            //clear out any shake sources with no duration
            for(int[] source : shakeSources){
                if(source[1] > 0){
                    nonZeroSources.add(source);
                }
            }
            shakeSources = nonZeroSources;

        } else{
            isShaking = false;
            currentIntensity = 0;
        }
    }


    @SubscribeEvent
    public static void onComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (isShaking) {
            currentPartialTick = event.getPartialTick();
            double timeDif;
            if(previousPartialTick > currentPartialTick){
                timeDif = 50 * (1 - previousPartialTick + currentPartialTick); //milliseconds
            }else{
                timeDif = 50 * (currentPartialTick - previousPartialTick); //milliseconds
            }
            //System.out.println(timeDif);
            timeSinceLastShake += timeDif;
            if (timeSinceLastShake >= shakeRate){
                shakeToX = (random.nextFloat() - 0.5f) * 2.0f * currentIntensity;
                shakeToY = (random.nextFloat() - 0.5f) * 2.0f * currentIntensity;
                timeSinceLastShake = 0.0;
            }
            float lerpFactor = 0.10f;
            shakeX = Mth.lerp(lerpFactor, shakeX, shakeToX);
            shakeY = Mth.lerp(lerpFactor, shakeY, shakeToY);
            shakeZ = Mth.lerp(lerpFactor, shakeZ, shakeToZ);
            event.setYaw(event.getYaw() + shakeX);
            event.setPitch(event.getPitch() + shakeY);
            event.setRoll(event.getRoll() + shakeZ);
            previousPartialTick = currentPartialTick;
        }
    }

}
