package net.sam.sams_grenades.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.sam.sams_grenades.SamsGrenades;
import net.sam.sams_grenades.entity.StrangeContraptionEntity;
import net.sam.sams_grenades.util.ClientWorldData;
import net.sam.sams_grenades.util.OrbitalLaserUtils;

@Mod.EventBusSubscriber(modid = SamsGrenades.MOD_ID, value = Dist.CLIENT)
public class OrbitalLaserRenderer {

    static float base_radius = 4.0f * OrbitalLaserUtils.radius / 8.0f;

    @SubscribeEvent
    public static void onRenderWorld(RenderLevelStageEvent event) {

        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        RenderSystem.disableBlend();
        for (BlockPos pos : ClientWorldData.blockCoordinates){
            PoseStack poseStack = event.getPoseStack();
            Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
            float partialTick = event.getPartialTick();
            double x = pos.getX();
            double z = pos.getZ();
            //double y = camera.getEntity().level().getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ());
            Level level = camera.getEntity().level();
            BlockPos top = StrangeContraptionEntity.findHighestBlock(level, (int)x , (int) z);
            double y = top != null ? top.getY() : level.getMinBuildHeight();
            Vec3 camPos = camera.getPosition();
            poseStack.pushPose();
            poseStack.translate(x -camPos.x, y -camPos.y, z -camPos.z);

            // Beam parameters
            double speed = (double)Minecraft.getInstance().level.getGameTime() * 0.5;
            float red = 1.0f;
            float green = 0.65f * (float)((Math.sin(speed)) * (Math.sin(speed)));
            float blue = 0.0f;

            float[] rgb1 = new float[] {red, green, blue}; // red beam
            MultiBufferSource.BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
            renderBeaconBeam(poseStack, bufferSource, partialTick, rgb1, base_radius);

            poseStack.popPose();
            bufferSource.endBatch();

        }
        RenderSystem.enableBlend();
    }


    @SubscribeEvent
    public static void onRender(RenderGuiOverlayEvent.Post event) {
        for (BlockPos pos : ClientWorldData.blockCoordinates){
            Player player = Minecraft.getInstance().player;
            double dist = Math.sqrt((player.getX() - pos.getX()) * (player.getX() - pos.getX()) + (player.getZ() - pos.getZ()) * (player.getZ() - pos.getZ()));
            if(dist < base_radius){
                drawOverlay(event.getGuiGraphics(), 10);
            } else if (dist < StrangeContraptionEntity.radius) {
                int opacity = (int) (10 - (((dist - base_radius)/(StrangeContraptionEntity.radius - base_radius)) * 10));
                if(opacity > 0){
                    drawOverlay(event.getGuiGraphics(), opacity);
                }
            }
        }
    }

    public static void renderBeaconBeam(PoseStack poseStack, MultiBufferSource bufferSource, float partialTick, float[] color, float radius) {

        long gameTime = Minecraft.getInstance().level.getGameTime();
        BeaconRenderer.renderBeaconBeam(
                poseStack,
                bufferSource,
                new ResourceLocation(SamsGrenades.MOD_ID, "textures/entity/beacon_beam.png"),
                partialTick,
                1,
                gameTime,
                0,
                BeaconRenderer.MAX_RENDER_Y,
                color,
                radius,
                0
        );
        BeaconRenderer.renderBeaconBeam(
                poseStack,
                bufferSource,
                new ResourceLocation(SamsGrenades.MOD_ID, "textures/entity/beacon_beam.png"),
                partialTick,
                1,
                gameTime + 20,
                0,
                BeaconRenderer.MAX_RENDER_Y,
                color,
                radius,
                0
        );
    }

    private static void drawOverlay(GuiGraphics gui, int opacity) {
        double speed = (double)Minecraft.getInstance().level.getGameTime() * 0.5;
        int red = (int)(1.0f * 255);
        int green = (int)(0.65f * (float)((Math.sin(speed)) * (Math.sin(speed))) * 255);
        int blue = (int)(0.0f * 255);
        int color = FastColor.ABGR32.color(opacity, red, green,blue);
        gui.fill(0, 0, gui.guiWidth(), gui.guiHeight(), color);
    }
}

