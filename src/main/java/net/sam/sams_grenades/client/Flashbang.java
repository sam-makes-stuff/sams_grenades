package net.sam.sams_grenades.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.EffectInstance;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.sam.sams_grenades.SamsGrenades;
import net.sam.sams_grenades.effect.ModEffects;
import net.sam.sams_grenades.entity.FlashbangEntity;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

@Mod.EventBusSubscriber(modid = SamsGrenades.MOD_ID, value = Dist.CLIENT)
public class Flashbang {
    //entries are [intensity, fadeIntensity, duration, fadeTime, x, y, z]
    //intensity 0.0 - 1.0
    //fadeIntensity placeholder which will be decremented
    //duration in ticks
    //fadetime in ticks
    private static LinkedList<double[]> flashSources = new LinkedList<>();
    private static List<FlashbangFlash> flashbangFlashes = new ArrayList<>();
    private static double currentIntensity;
    public static boolean isFlashed;

    private static double decrementRate;


    private static double currentPartialTick = 0.0;
    private static double previousPartialTick = 0.0;

    private static final ResourceLocation FLASHBANG = new ResourceLocation(SamsGrenades.MOD_ID, "textures/client/flashbang.png");
    private static final ResourceLocation FLASHBANG_FLASH = new ResourceLocation(SamsGrenades.MOD_ID, "textures/particle/flashbang_flash.png");

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if(event.phase == TickEvent.Phase.END){
            if (Minecraft.getInstance().player != null && !Minecraft.getInstance().isPaused()) {
                tickFlashSources();
            }
        }
    }

    public static void addFlashSource(double intensity, double duration, double fadeTime, double x, double y, double z){
        double[] newSource = {intensity, intensity, duration, fadeTime, x, y, z}; //second intensity is so we can decrement as it fades
        flashSources.add(newSource);

//        System.out.println("Added flashsource");
//        System.out.println(String.format("Intensity : %f", intensity));
//        System.out.println(String.format("Fade Intensity : %f", intensity));
//        System.out.println(String.format("Duration : %f", duration));
//        System.out.println(String.format("flashsource size : %d", flashSources.size()));
        if(duration >= 3){
            Minecraft.getInstance().getSoundManager().play(new SimpleSoundInstance(new ResourceLocation(SamsGrenades.MOD_ID, "flash_5"),
                    SoundSource.PLAYERS,
                    1.0f,
                    1.0f,
                    net.minecraft.util.RandomSource.create(),
                    false,
                    0,
                    SoundInstance.Attenuation.NONE,
                    0,
                    0,
                    0,
                    true)
            );
        } else if(duration >= 2.0){
            Minecraft.getInstance().getSoundManager().play(new SimpleSoundInstance(new ResourceLocation(SamsGrenades.MOD_ID, "flash_3"),
                    SoundSource.PLAYERS,
                    1.0f,
                    1.0f,
                    net.minecraft.util.RandomSource.create(),
                    false,
                    0,
                    SoundInstance.Attenuation.NONE,
                    0,
                    0,
                    0,
                    true)
            );
        } else {
            Minecraft.getInstance().getSoundManager().play(new SimpleSoundInstance(new ResourceLocation(SamsGrenades.MOD_ID, "flash_1"),
                    SoundSource.PLAYERS,
                    1.0f,
                    1.0f,
                    net.minecraft.util.RandomSource.create(),
                    false,
                    0,
                    SoundInstance.Attenuation.NONE,
                    0,
                    0,
                    0,
                    true)
            );
        }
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

    public static void expireFlashbangFlash(int entityId){
        for(FlashbangFlash f : flashbangFlashes){
            if(f.attachedToId == entityId){
                f.lifetime = 0;
            }
        }
    }

    public static void addFlashbangFlash(int entityId){
        Entity e = Minecraft.getInstance().level.getEntity(entityId);
        flashbangFlashes.add(new FlashbangFlash(entityId, e));
    }


    public static class FlashbangFlash {
        //assume attached to flashbang entity
        public Entity attachedTo;
        public int attachedToId;
        public Vec3 position;
        public float age = 0;
        public double xOffset = 0;
        public double yOffset = 0.2;
        public double zOffset = 0;
        public boolean onMob = false;
        public int lifetime = FlashbangEntity.flashBuildUpTime + 5;
        public static float baseSize = 32.0f;
        public static float maxSizeMult = 2.0f;
        public float size = baseSize;
        public float currentPartialTick = 0f;
        public float lastPartialTick = 0f;
        public FlashbangFlash(int attachedToId, Entity attachedTo) {
            this.attachedTo = attachedTo;
            this.attachedToId = attachedToId;
            this.position = attachedTo.position();
            //update values if attached to mob instead of flashbang
            if(this.attachedTo instanceof LivingEntity e){
                onMob = true;
                this.lifetime = 99999;
            }
        }

        public boolean update() {
            return age > lifetime;
        }

        public void follow(float partialTick){
            Vec3 eyePos = attachedTo.getEyePosition().subtract(attachedTo.position());
            xOffset = eyePos.x;
            yOffset = eyePos.y;
            zOffset = eyePos.z;
            this.position = attachedTo.getPosition(partialTick).add(xOffset, yOffset, zOffset);
            currentPartialTick = partialTick;
            double timeDif;
            if(previousPartialTick > currentPartialTick){
                timeDif = (1 - previousPartialTick + currentPartialTick); //ticks
            }else{
                timeDif = (currentPartialTick - previousPartialTick); //ticks
            }
            this.age += timeDif / 4; //divide by 4 cos i think its ticking 4x but not sure kinda bandaid fix
            if(this.onMob){
                this.size = baseSize;
            }else{
                this.size = baseSize * ((age/lifetime) * maxSizeMult);
            }
            //this.size = baseSize;
            //System.out.println(size);
            //System.out.println(age);
            lastPartialTick = currentPartialTick;
        }

    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event){
        List<FlashbangFlash> temp = new ArrayList<>();
        for(FlashbangFlash f : flashbangFlashes){
            if(!f.update()){
                temp.add(f);
            }
        }
        flashbangFlashes = temp;
    }

    @SubscribeEvent
    public static void onRenderWorld(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;

        for(FlashbangFlash flash : flashbangFlashes){
            flash.follow(event.getPartialTick());
        }

        renderFlashbangFlashes(
                event.getPoseStack(),
                event.getLevelRenderer(),
                event.getCamera(),
                event.getPartialTick()
        );


//        for(double[] source : flashSources){
//            Minecraft mc = Minecraft.getInstance();
//            LocalPlayer player = mc.player;
//            Camera camera = event.getCamera();
//            PoseStack poseStack = event.getPoseStack();
//            drawFlashAtPos(source[4], source[5], source[6], player, mc, camera, poseStack, FlashbangFlash.maxSizeMult * FlashbangFlash.baseSize);
//        }


    }

    public static void renderFlashbangFlashes(PoseStack poseStack, LevelRenderer levelRenderer, Camera camera, float partialTicks) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            if(flashbangFlashes.isEmpty()){return;}
            MultiBufferSource.BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
            //Vec3 camPos = camera.getPosition();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableDepthTest();
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer player = mc.player;
            for (FlashbangFlash flash : flashbangFlashes) {
                if(flash.onMob){
                    drawFlashAtPos(flash.position.x, flash.position.y, flash.position.z, player, mc, camera, poseStack, flash.size, false);
                }else{
                    drawFlashAtPos(flash.position.x, flash.position.y, flash.position.z, player, mc, camera, poseStack, flash.size, true);
                }

            }
            bufferSource.endBatch();
            RenderSystem.enableDepthTest();        });
    }

    public static void drawFlashAtPos(double x, double y, double z, LocalPlayer player, Minecraft mc, Camera camera, PoseStack poseStack, float size, boolean doDistanceScaling){
        double xRel = player.getX() - x;
        double yRel = player.getY() - y;
        double zRel = player.getZ() - z;
        Vec3 pos = new Vec3(x,y,z);
        Vec3 camPos = camera.getPosition();
        if(xRel * xRel + yRel * yRel + zRel * zRel <= FlashbangEntity.radius * FlashbangEntity.radius){
            Vec3 eyePos = player.getEyePosition();
            BlockHitResult hitResult = player.level().clip(new ClipContext(
                    eyePos,
                    pos,
                    ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.WATER,
                    player
            ));

            boolean transparent = !mc.level.getBlockState(hitResult.getBlockPos()).canOcclude();
            if(hitResult.getType() == HitResult.Type.MISS || transparent){
                //System.out.println("show flash");
                float scale;
                if(doDistanceScaling){
                    double fov = mc.options.fov().get();
                    double baseFov = 110.0;
                    double fovScale = fov / baseFov;
                    double distanceToNum = camera.getPosition().distanceTo(pos);
                    scale = (float)(0.01 * distanceToNum * fovScale);
                }else{
                    scale = 0.05f;
                }
                poseStack.pushPose();
                poseStack.translate(pos.x - camPos.x, pos.y - camPos.y, pos.z - camPos.z);
                poseStack.mulPose(Minecraft.getInstance().gameRenderer.getMainCamera().rotation());
                poseStack.scale(-scale, -scale, scale);

                ////////////// draw the flashbang buildup sprite
                RenderSystem.disableCull();
                RenderSystem.setShader(GameRenderer::getPositionTexShader);
                RenderSystem.setShaderTexture(0, FLASHBANG_FLASH);

                Matrix4f matrix = poseStack.last().pose();
                BufferBuilder buffer = Tesselator.getInstance().getBuilder();
                buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
                float half = size * 0.5f;
                buffer.vertex(matrix, -half, -half, 0).uv(0, 1).endVertex();
                buffer.vertex(matrix,  half, -half, 0).uv(1, 1).endVertex();
                buffer.vertex(matrix,  half,  half, 0).uv(1, 0).endVertex();
                buffer.vertex(matrix, -half,  half, 0).uv(0, 0).endVertex();
                BufferUploader.drawWithShader(buffer.end());
                RenderSystem.enableCull();
                RenderSystem.disableBlend();
                poseStack.popPose();
            }
        }
    }
}
