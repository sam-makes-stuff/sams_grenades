package net.sam.sams_grenades.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ConfettiParticle extends TextureSheetParticle {

    public static float radius = 4.0f;

    public static double rotSpeed = 0.1f;
    public int rotateDirection = (random.nextInt(2) * 2) - 3;
    public ConfettiParticle(ClientLevel level, double x, double y, double z,
                            double xd, double yd, double zd, ConfettiParticleOptions options, SpriteSet sprites) {
        super(level, x, y, z);
        this.xd = options.velX;
        this.yd = options.velY;
        this.zd = options.velZ;

        this.quadSize = 0.5f;
        this.hasPhysics = true;
        this.gravity = 2.0f;
        this.lifetime = 200;

    }


    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    public static class Provider implements ParticleProvider<ConfettiParticleOptions> {

        public SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(ConfettiParticleOptions options, ClientLevel level,
                                       double x, double y, double z, double xd, double yd, double zd) {
            ConfettiParticle particle = new ConfettiParticle(level, x, y, z, xd, yd, zd, options, this.sprites);
            particle.pickSprite(sprites);
            return particle;
        }

    }

    @Override
    public boolean shouldCull() {
        return false; // Always render the particle, even if far away
    }

    @Override
    public int getLightColor(float partialTick) {
        return 0xF000F0; // This makes the particle fully lit (maximum brightness)
    }

    @Override
    public void tick(){
        super.tick();

        if(this.yd < 0){
            this.gravity = 0.3f;
        }
        if(this.yd < -0.1){
            this.yd = -0.1;
        }
        if(this.onGround){
            this.yd = 0;
        }

        this.xd = this.xd * 0.99;
        this.zd = this.zd * 0.99;

        double rotateAmount = new Vec3(this.xd, this.yd, this.zd).length() * rotSpeed * rotateDirection;
        this.oRoll = this.roll;
        this.roll += rotateAmount;

    }

    @Override
    public void setLocationFromBoundingbox() {
        AABB aabb = this.getBoundingBox();
        this.x = (aabb.minX + aabb.maxX) / 2.0D;
        this.y = (aabb.minY + aabb.maxY) / 2.0D;
        this.z = (aabb.minZ + aabb.maxZ) / 2.0D;
    }

}
