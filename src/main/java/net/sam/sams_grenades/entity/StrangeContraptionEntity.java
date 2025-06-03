package net.sam.sams_grenades.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.sam.sams_grenades.item.ModItems;
import net.sam.sams_grenades.particle.LongLaserParticleOptions;
import net.sam.sams_grenades.particle.ModParticles;
import net.sam.sams_grenades.particle.RingParticleOptions;
import net.sam.sams_grenades.sound.ModSounds;
import net.sam.sams_grenades.util.OrbitalLaserUtils;

import java.util.List;

public class StrangeContraptionEntity extends ThrowableItemProjectile{
    public static double ringHeight = 60.0;
    public static double ringSpacing = 40.0;
    public static int maxChargeTime = 20 * 7;
    public int chargeTime = 0;
    public static int maxDuration = 5 * 20;
    public int duration = 0;
    public static double bounciness = 0.25;
    public boolean activated = false;
    public boolean blasting = false;

    public boolean firstRing = false;
    public boolean secondRing = false;
    public boolean thirdRing = false;

    public Vec3 summonedPos;

    public StrangeContraptionEntity(EntityType<? extends ThrowableItemProjectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.setNoGravity(true);
    }

    public StrangeContraptionEntity(Level pLevel) {

        super(ModEntities.STRANGE_CONTRAPTION.get(), pLevel);
    }

    public StrangeContraptionEntity(Level pLevel, LivingEntity livingEntity) {
        super(ModEntities.STRANGE_CONTRAPTION.get(), livingEntity, pLevel);
        this.setNoGravity(true);
    }

    @Override
    protected Item getDefaultItem() {

        return ModItems.STRANGE_CONTRAPTION.get();
    }

    @Override
    public void tick(){

        super.tick();
        this.setDeltaMovement(this.getDeltaMovement().scale(1.0/0.99));
        if(this.activated){
            this.setDeltaMovement(Vec3.ZERO);
            this.hasImpulse = false;
            this.chargeTime += 1;
            if(this.level() instanceof ServerLevel serverLevel){

                double speed = serverLevel.getGameTime() * 0.5;
                float red = 1.0f;
                float green = 0.65f * (float)((Math.sin(speed)) * (Math.sin(speed)));
                float blue = 0.0f;
                DustParticleOptions dust = new DustParticleOptions(new Vec3(red, green, blue).toVector3f(), 2.0f);
                List<ServerPlayer> allPlayers = serverLevel.getServer().getPlayerList().getPlayers();
                for(ServerPlayer p : allPlayers){
                    serverLevel.sendParticles(p, dust, true, this.getX(), this.getY(), this.getZ(), 25, 0.2 , 10, 0.2, 1);
                }
            }
        }
        if(this.chargeTime >= maxChargeTime && activated){
            if(this.level() instanceof ServerLevel serverLevel){
                OrbitalLaserUtils.summonOrbitalLaser(serverLevel, this.position());
                this.summonedPos = this.position();
                this.activated = false;
                this.blasting = true;
                this.setInvisible(true);
                serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.LASER.get(), SoundSource.PLAYERS, 2.0f, 1.0f);
            }
        }
        if(this.blasting){
            this.duration += 1;
            doParticles();
            if(this.duration >= maxDuration){
                if(this.level() instanceof ServerLevel serverLevel){
                    OrbitalLaserUtils.removeOrbitalLaser(serverLevel, this.summonedPos);
                    this.discard();
                }
            }
        }

        if(this.chargeTime >= 20 && !firstRing){
            this.firstRing = true;
            spawnRing(320.0f, maxChargeTime - 20 + maxDuration, -0.03f, ringHeight + ringSpacing * 2);
        }

        if(this.chargeTime >= 60 && !secondRing){
            this.secondRing = true;
            spawnRing(192.0f, maxChargeTime - 60 + maxDuration, -0.09f, ringHeight + ringSpacing);
        }

        if(this.chargeTime >= 100 && !thirdRing){
            this.thirdRing = true;
            spawnRing(64.0f, maxChargeTime - 100 + maxDuration, -0.18f, ringHeight);
        }

    }


    public void spawnRing(float quadSize, int lifeTime, float rotSpeed, double yOffset){
        if(this.level() instanceof ServerLevel level){
            RingParticleOptions options = new RingParticleOptions(quadSize, lifeTime,rotSpeed);
            List<ServerPlayer> players = level.players();
            for(ServerPlayer p : players){
                level.sendParticles(p, options, true,this.getX(), this.getY() + yOffset, this.getZ(), 1, 0,0,0,0);
            }
        }
    }

    public void doParticles(){
        if(this.level() instanceof ServerLevel level){
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, this.getBlockX(), this.getBlockZ()) + 1;
            double radius = 4.0f * OrbitalLaserUtils.radius / 8.0f;
            double angle = level.getRandom().nextDouble() * 2 * Math.PI;
            double x = Math.sin(angle) * radius + this.getBlockX();
            double z = Math.cos(angle) * radius + this.getBlockZ();

            List<ServerPlayer> allPlayers = level.getServer().getPlayerList().getPlayers();
            int lifeTime = maxDuration - duration;
            LongLaserParticleOptions options = new LongLaserParticleOptions(lifeTime,3);
            for(ServerPlayer p : allPlayers){
                level.sendParticles(p, options,true, x, y, z, 1, 0, 0, 0, 0);
            }
        }

    }

    @Override
    protected void onHitBlock(BlockHitResult result){
        super.onHitBlock(result);
        this.activated = true;
        this.setDeltaMovement(Vec3.ZERO);
        this.hasImpulse = false;
    }

    @Override
    public void push(double x, double y, double z) {
        if (!activated) {
            super.push(x, y, z);
        }
    }
}