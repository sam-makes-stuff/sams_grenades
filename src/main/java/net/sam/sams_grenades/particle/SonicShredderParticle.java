package net.sam.sams_grenades.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.world.phys.AABB;

public class SonicShredderParticle extends TextureSheetParticle {

    public static float radius = 4.0f; //just the culling hitbox, not the render size
    public SonicShredderParticle(ClientLevel level, double x, double y, double z,
                                 double xd, double yd, double zd, SonicShredderParticleOptions options, SpriteSet sprites) {
        super(level, x, y, z);
        this.xd = options.velX;
        this.yd = options.velY;
        this.zd = options.velZ;
        this.hasPhysics = false;
        this.gravity = 0.0f;
        this.setBoundingBox(new AABB(
                this.x - radius, this.y - radius, this.z - radius,
                this.x + radius, this.y + radius, this.z + radius
        ));

    }


    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    public static class Provider implements ParticleProvider<SonicShredderParticleOptions> {

        public SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SonicShredderParticleOptions options, ClientLevel level,
                                       double x, double y, double z, double xd, double yd, double zd) {
            SonicShredderParticle particle = new SonicShredderParticle(level, x, y, z, xd, yd, zd, options, this.sprites);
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
    }

    @Override
    public void setLocationFromBoundingbox() {
        AABB aabb = this.getBoundingBox();
        this.x = (aabb.minX + aabb.maxX) / 2.0D;
        this.y = (aabb.minY + aabb.maxY) / 2.0D;
        this.z = (aabb.minZ + aabb.maxZ) / 2.0D;
    }

}
