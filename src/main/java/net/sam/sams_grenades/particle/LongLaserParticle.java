package net.sam.sams_grenades.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class LongLaserParticle extends TextureSheetParticle {

    private final Quaternionf fixedOrientation = new Quaternionf();
    public static float radius = 1.0f;
    public int ticks = 0;
    public float speed;

    public LongLaserParticle(ClientLevel level, double x, double y, double z,
                             double xd, double yd, double zd, LongLaserParticleOptions options) {
        super(level, x, y, z, xd, yd, zd);
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
        this.lifetime = options.lifetime;
        this.speed = options.speed;
        this.quadSize = 16.0f;
        //this.quadSize = 0.4F + level.random.nextFloat() * 0.3F; // SIZE HERE
        this.alpha = 1.0f;
        this.hasPhysics = false;

        this.setBoundingBox(new AABB(
                this.x - radius, this.y - radius, this.z - radius,
                this.x + radius, this.y + radius, this.z + radius
        ));

    }

    protected LongLaserParticle(ClientLevel pLevel, double pX, double pY, double pZ) {
        super(pLevel, pX, pY, pZ);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static class Provider implements ParticleProvider<LongLaserParticleOptions> {

        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(LongLaserParticleOptions options, ClientLevel level,
                                       double x, double y, double z, double xd, double yd, double zd) {
            LongLaserParticle particle = new LongLaserParticle(level, x, y, z, xd, yd, zd, options);
            particle.pickSprite(sprites);
            return particle;
        }

    }

    @Override
    public boolean shouldCull() {
        return false; // Always render the particle, even if far away
    }


    @Override
    public void render(VertexConsumer vertexConsumer, Camera camera, float partialTicks) {
        Vec3 camPos = camera.getPosition();
        float pX = (float) (Mth.lerp(partialTicks, this.xo, this.x));
        float pY = (float) (Mth.lerp(partialTicks, this.yo, this.y));
        float pZ = (float) (Mth.lerp(partialTicks, this.zo, this.z));

        float particleRelX = pX - (float)camPos.x();
        float particleRelY = pY - (float)camPos.y();
        float particleRelZ = pZ - (float)camPos.z();

        // --- Cylindrical Billboarding Logic ---
        Quaternionf finalOrientation = new Quaternionf(this.fixedOrientation);

        float dx = pX - (float)camera.getPosition().x;
        float dz = pZ - (float)camera.getPosition().z;
        if (dx * dx + dz * dz > 1.0E-5F) {
            Quaternionf yawRotation = new Quaternionf();
            Vector3f lookDir = new Vector3f(dx, 0, dz).normalize();
            if (lookDir.isFinite()) {
                yawRotation.lookAlong(lookDir, new Vector3f(0, 1, 0));
                Quaternionf cameraRotation = camera.rotation();
                Vector3f cameraForwardXZ = cameraRotation.transform(new Vector3f(0, 0, -1)); // Camera's forward vector
                cameraForwardXZ.y = 0; // Project onto XZ plane
                if (cameraForwardXZ.lengthSquared() > 1.0E-5F) {
                    cameraForwardXZ.normalize();
                    float angleToCamera = (float) Mth.atan2(dx, dz); // Angle from origin to (dx, dz)
                    yawRotation.identity().rotateY(angleToCamera + Mth.PI); // +PI because atan2 is from +X, and +Z is 90deg from that, also to make it face
                } else {
                    yawRotation.identity(); // Camera looking straight up/down, no defined XZ yaw
                }


            } else {
                yawRotation.identity(); // Particle is at camera's XZ, no specific yaw
            }
            finalOrientation.mul(yawRotation); // Apply the yaw rotation
        }

        float currentRoll = Mth.lerp(partialTicks, this.oRoll, this.roll);
        if (currentRoll != 0.0F) {
            finalOrientation.mul(new Quaternionf().rotateZ(currentRoll));
        }

        Vector3f[] corners = new Vector3f[4];
        for (int i = 0; i < 4; ++i) {

            Vector3f[] qp = new Vector3f[]{new Vector3f(-0.5F, -0.5F, 0.0F), new Vector3f(0.5F, -0.5F, 0.0F), new Vector3f(0.5F, 0.5F, 0.0F), new Vector3f(-0.5F, 0.5F, 0.0F)};
            corners[i] = new Vector3f(qp[i]);
        }

        float qSize = this.getQuadSize(partialTicks);


        for (int i = 0; i < 4; ++i) {
            Vector3f v = corners[i];
            v.rotate(finalOrientation); // Use the calculated finalOrientation
            v.mul(qSize);
            v.add(particleRelX, particleRelY, particleRelZ); // Add camera-relative position
        }

        int packedLight = this.getLightColor(partialTicks);
        float u0 = this.getU0(); float u1 = this.getU1();
        float v0 = this.getV0(); float v1 = this.getV1();

        vertexConsumer.vertex(corners[0].x(), corners[0].y(), corners[0].z()).uv(u0, v1).color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(packedLight).endVertex();
        vertexConsumer.vertex(corners[1].x(), corners[1].y(), corners[1].z()).uv(u1, v1).color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(packedLight).endVertex();
        vertexConsumer.vertex(corners[2].x(), corners[2].y(), corners[2].z()).uv(u1, v0).color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(packedLight).endVertex();
        vertexConsumer.vertex(corners[3].x(), corners[3].y(), corners[3].z()).uv(u0, v0).color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(packedLight).endVertex();
    }

    @Override
    public void tick(){
        super.tick();
        this.ticks += 1;
        this.yd = speed;
    }

    @Override
    public int getLightColor(float partialTick) {
        return 0xF000F0; // This makes the particle fully lit (maximum brightness)
    }
}
