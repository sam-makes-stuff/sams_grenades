package net.sam.sams_grenades.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.sam.sams_grenades.SamsGrenades;

import java.util.LinkedList;

@Mod.EventBusSubscriber(modid = SamsGrenades.MOD_ID, value = Dist.CLIENT)
public class Flashbang {
    //entries are [intensity, fadeIntensity, duration, fadeTime]
    //intensity 0.0 - 1.0
    //fadeIntensity placeholder which will be decremented
    //duration in ticks
    //fadetime in ticks
    private static LinkedList<double[]> flashSources = new LinkedList<>();

    private static double lastIntensity;
    private static double currentIntensity;
    private static boolean isFlashed;

    private static double decrementRate;


    private static double currentPartialTick = 0.0;
    private static double previousPartialTick = 0.0;

    private static final ResourceLocation FLASHBANG = new ResourceLocation(SamsGrenades.MOD_ID, "textures/client/flashbang.png");

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if(event.phase == TickEvent.Phase.END){
            if (Minecraft.getInstance().player != null && !Minecraft.getInstance().isPaused()) {
                tickFlashSources();
            }
        }
    }

    public static void addFlashSource(double intensity, double duration, double fadeTime){
        double[] newSource = {intensity, intensity, duration, fadeTime}; //second intensity is so we can decrement as it fades
        flashSources.add(newSource);

        System.out.println("Added flashsource");
        System.out.println(String.format("Intensity : %f", intensity));
        System.out.println(String.format("Fade Intensity : %f", intensity));
        System.out.println(String.format("Duration : %f", duration));
        System.out.println(String.format("flashsource size : %d", flashSources.size()));
    }

    public static void tickFlashSources(){
        if(flashSources.size() > 0){
            isFlashed = true;

            //calculate total shake intensity and decrement durations
            double totalIntensity = 0.0;
            for(double[] source : flashSources){

                //if still within max flash duration
                if(source[2] > 0.0){
                    totalIntensity += source[0];
                    source[2] -= 1.0;
                }else{
                    //either fading or completely finished
                    //fading
                    if(source[1] > 0.0){
                        totalIntensity += source[1];
                        decrementRate = ((20.0 / source[3]) * source[0]) / 10.0;
                        source[1] -= decrementRate;
                    }
                }
            }
            if(totalIntensity > 1.0){totalIntensity = 1.0;}
            currentIntensity = totalIntensity;
            LinkedList<double[]> nonZeroSources = new LinkedList<>();
            //clear out any shake sources with no duration
            for(double[] source : flashSources){
                if(source[1] > 0){
                    nonZeroSources.add(source);
                }
            }
            flashSources = nonZeroSources;
        } else{
            isFlashed = false;
            currentIntensity = 0;
        }
    }


    @SubscribeEvent
    public static void onRender(RenderGuiOverlayEvent.Post event) {

        if (isFlashed) {
            currentPartialTick = event.getPartialTick();
            double timeDif;
            if(previousPartialTick > currentPartialTick){
                timeDif = 50 * (1 - previousPartialTick + currentPartialTick); //milliseconds
            }else{
                timeDif = 50 * (currentPartialTick - previousPartialTick); //milliseconds
            }

            RenderSystem.enableBlend();
            RenderSystem.depthMask(true);
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, (float) currentIntensity * 0.2f);
            RenderSystem.setShaderTexture(0, FLASHBANG);
            GuiGraphics gui = event.getGuiGraphics();
            gui.blit(FLASHBANG,0,0,gui.guiWidth(),gui.guiHeight(),0,0,16,16,16,16);
            RenderSystem.disableBlend();
            RenderSystem.depthMask(false);

        }
    }

    private static void drawOverlay(GuiGraphics gui, int opacity) {
        int color = FastColor.ABGR32.color(20, 255, 255 ,255);
        int color2 = FastColor.ABGR32.transparent(color);
        gui.fill(0, 0, gui.guiWidth(), gui.guiHeight(), color);
    }
}