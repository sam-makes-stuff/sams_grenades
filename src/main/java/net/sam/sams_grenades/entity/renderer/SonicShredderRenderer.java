package net.sam.sams_grenades.entity.renderer;


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.sam.sams_grenades.entity.SonicShredderEntity;

@OnlyIn(Dist.CLIENT)
public class SonicShredderRenderer<T extends Entity & ItemSupplier> extends EntityRenderer<T> {
    private static final float MIN_CAMERA_DISTANCE_SQUARED = 12.25F;
    private final ItemRenderer itemRenderer;
    private final float scale;
    private final boolean fullBright;

    public SonicShredderRenderer(EntityRendererProvider.Context pContext, float pScale, boolean pFullBright) {
        super(pContext);
        this.itemRenderer = pContext.getItemRenderer();
        this.scale = pScale;
        this.fullBright = pFullBright;
    }

    public SonicShredderRenderer(EntityRendererProvider.Context pContext) {
        this(pContext, 1.0F, false);
    }

    protected int getBlockLightLevel(T pEntity, BlockPos pPos) {
        return this.fullBright ? 15 : super.getBlockLightLevel(pEntity, pPos);
    }

    public void render(T pEntity, float pEntityYaw, float pPartialTicks, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) {
        if (pEntity.tickCount >= 2 || !(this.entityRenderDispatcher.camera.getEntity().distanceToSqr(pEntity) < 12.25D)) {
            if(pEntity instanceof SonicShredderEntity e){
                pPoseStack.pushPose();
                pPoseStack.scale(this.scale, this.scale, this.scale);
                //pPoseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
                pPoseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
                Vec3 vel = e.getDeltaMovement().lengthSqr() > 1.0E-2 ? pEntity.getDeltaMovement() : new Vec3(e.finalXVel, e.finalYVel, e.finalZVel).normalize();
                //Vec3 vel = e.getDeltaMovement();
                //ZP YAW
                //YP ROLL
                //XP PITCH
                float yaw = (float)(Mth.atan2(-vel.x, vel.z) * (180F / Math.PI));
                float pitch = -(float)(Mth.atan2(vel.y, vel.horizontalDistance()) * (180F / Math.PI));
                System.out.println(vel);
                pPoseStack.mulPose(Axis.ZP.rotationDegrees(yaw));   // Yaw = rotate around vertical axis
                pPoseStack.mulPose(Axis.XP.rotationDegrees(pitch)); // Pitch = up/down tilt

                this.itemRenderer.renderStatic(e.getItem(), ItemDisplayContext.GROUND, pPackedLight, OverlayTexture.NO_OVERLAY, pPoseStack, pBuffer, e.level(), e.getId());
                pPoseStack.popPose();
                super.render((T) e, pEntityYaw, pPartialTicks, pPoseStack, pBuffer, pPackedLight);
            }

        }
    }

    /**
     * Returns the location of an entity's texture.
     */
    public ResourceLocation getTextureLocation(Entity pEntity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}