package net.sam.sams_grenades.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.sam.sams_grenades.SamsGrenades;
import net.sam.sams_grenades.effect.ModEffects;

import java.util.UUID;

@Mod.EventBusSubscriber(modid = SamsGrenades.MOD_ID, value = Dist.CLIENT)
public class Gooey {

    private static final ResourceLocation GOOEY_OVERLAY = new ResourceLocation(SamsGrenades.MOD_ID, "textures/client/gooey_overlay.png");



    @SubscribeEvent
    public static void stopJump(LivingEvent.LivingJumpEvent event){
        Player player = Minecraft.getInstance().player;
        if(player == null){return;}
        if((event.getEntity().getId() == player.getId()) && player.hasEffect(ModEffects.GOOEY.get())){
            player.setDeltaMovement(new Vec3(player.getDeltaMovement().x, 0, player.getDeltaMovement().z));
        }
    }

    @SubscribeEvent
    public static void onRender(RenderGuiOverlayEvent.Pre event) {
        Player player = Minecraft.getInstance().player;
        if(player == null){return;}
        if (!Flashbang.isFlashed && player.hasEffect(ModEffects.GOOEY.get())) {
            if (event.getOverlay().id() != VanillaGuiOverlay.HOTBAR.id()) {return;}
            RenderSystem.enableBlend();
            RenderSystem.depthMask(true);
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
            GuiGraphics gui = event.getGuiGraphics();
            gui.blit(GOOEY_OVERLAY,0,0,gui.guiWidth(),gui.guiHeight(),0,0,16,16,16,16);
            RenderSystem.disableBlend();
            RenderSystem.depthMask(false);

        }
    }
}
