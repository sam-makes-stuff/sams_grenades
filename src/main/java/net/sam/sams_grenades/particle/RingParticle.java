package net.sam.sams_grenades.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class RingParticle extends TextureSheetParticle {

    public static float radius = 152.0f; //just the culling hitbox, not the render size
    public static int fadeInTime = 10;
    public static int fadeOutTime = 10;

    private final Quaternionf fixedOrientation = new Quaternionf();

    public int ticks = 0;
    public float rotSpeed;


    public RingParticle(ClientLevel level, double x, double y, double z,
                        double xd, double yd, double zd, RingParticleOptions options) {
        super(level, x, y, z, xd, yd, zd);
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
        this.lifetime = options.lifetime;
        this.quadSize = options.quadSize;
        this.rotSpeed = options.rotSpeed;
        this.alpha = 0.0f; // start invisible, will fade in with tick()
        this.hasPhysics = false;
        this.setBoundingBox(new AABB(
                this.x - radius, this.y - radius, this.z - radius,
                this.x + radius, this.y + radius, this.z + radius
        ));

    }


    protected RingParticle(ClientLevel pLevel, double pX, double pY, double pZ) {
        super(pLevel, pX, pY, pZ);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    public static class Provider implements ParticleProvider<RingParticleOptions> {

        public final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(RingParticleOptions options, ClientLevel level,
                                       double x, double y, double z, double xd, double yd, double zd) {
            RingParticle particle = new RingParticle(level, x, y, z, xd, yd, zd, options);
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

        Quaternionf finalOrientation = new Quaternionf(this.fixedOrientation);
        finalOrientation.rotateX((float)Math.PI/2);

        float currentRoll = Mth.lerp(partialTicks, this.oRoll, this.roll);
        if (currentRoll != 0.0F) {
            // For a quad defined by QUAD_POSITIONS, its local Z is its normal.
            // So, rotating around Z spins it.
            finalOrientation.mul(new Quaternionf().rotateZ(currentRoll));
        }

//        float currentRoll = Mth.lerp(partialTicks, this.oRoll, this.roll);
//        if (currentRoll != 0.0F) {
//            finalOrientation.mul(new Quaternionf().rotateZ(currentRoll));
//        }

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

        vertexConsumer.vertex(corners[3].x(), corners[3].y(), corners[3].z()).uv(u0, v0).color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(packedLight).endVertex();
        vertexConsumer.vertex(corners[2].x(), corners[2].y(), corners[2].z()).uv(u1, v0).color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(packedLight).endVertex();
        vertexConsumer.vertex(corners[1].x(), corners[1].y(), corners[1].z()).uv(u1, v1).color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(packedLight).endVertex();
        vertexConsumer.vertex(corners[0].x(), corners[0].y(), corners[0].z()).uv(u0, v1).color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(packedLight).endVertex();
    }

    @Override
    public void tick(){
        super.tick();
        this.ticks += 1;
        this.oRoll = this.roll;
        this.roll += this.rotSpeed;
        float temp = (float) ticks /fadeInTime;
        if(temp >= 1.0f){
            temp = 1.0f;
        }
        this.alpha = temp;
    }

    @Override
    public int getLightColor(float partialTick) {
        return 0xF000F0; // This makes the particle fully lit (maximum brightness)
    }


}
