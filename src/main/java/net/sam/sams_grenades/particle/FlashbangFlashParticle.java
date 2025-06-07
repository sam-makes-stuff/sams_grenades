package net.sam.sams_grenades.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.phys.AABB;

public class FlashbangFlashParticle extends TextureSheetParticle {

    public static float radius = 1.0f;

    public FlashbangFlashParticle(ClientLevel level, double x, double y, double z,
                                  double xd, double yd, double zd) {
        super(level, x, y, z, xd, yd, zd);
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
        this.lifetime = 80;
        this.quadSize = 1.0f;
        //this.quadSize = 0.4F + level.random.nextFloat() * 0.3F; // SIZE HERE
        this.alpha = 1.0f;



        this.setBoundingBox(new AABB(
                this.x - radius, this.y - radius, this.z - radius,
                this.x + radius, this.y + radius, this.z + radius
        ));

    }

    protected FlashbangFlashParticle(ClientLevel pLevel, double pX, double pY, double pZ) {
        super(pLevel, pX, pY, pZ);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {

        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z, double xd, double yd, double zd) {
            FlashbangFlashParticle particle = new FlashbangFlashParticle(level, x, y, z, xd, yd, zd);
            particle.pickSprite(sprites); // required for textures
            return particle;
        }

    }

    @Override
    public boolean shouldCull() {
        return false; // Always render the particle, even if far away
    }

    @Override
    public int getLightColor(float partialTick) {
        return 0xF000F0;
    }

}
