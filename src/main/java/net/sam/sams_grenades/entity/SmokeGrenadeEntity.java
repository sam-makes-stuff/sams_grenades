package net.sam.sams_grenades.entity;

import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.sam.sams_grenades.SamsGrenades;
import net.sam.sams_grenades.item.ModItems;
import net.sam.sams_grenades.particle.ModParticles;
import net.sam.sams_grenades.particle.SmokeGrenadeSmokeParticle;

import java.util.List;

public class SmokeGrenadeEntity extends ThrowableItemProjectile{

    public static int maxFuseTime = 120;
    public static double bounciness = 0.25;
    public static int duration = 600;

    public int fuseTime = 0;
    public int currentDuration = 0;
    public boolean isSmoking = false;

    public static float radius = 6.0f;
    private double theta = Math.PI;
    private double phi = 0.0;
    private double minStep = 0.3;
    private double rotSpeed = 1.5;

    public SmokeGrenadeEntity(EntityType<? extends ThrowableItemProjectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    public SmokeGrenadeEntity(Level pLevel) {

        super(ModEntities.SMOKE_GRENADE.get(), pLevel);
    }

    public SmokeGrenadeEntity(Level pLevel, LivingEntity livingEntity) {
        super(ModEntities.SMOKE_GRENADE.get(), livingEntity, pLevel);
    }

    public void setFuseTime(int time){
        this.fuseTime = time;
    }

    @Override
    protected Item getDefaultItem() {

        return ModItems.SMOKE_GRENADE.get();
    }

    @Override
    public void tick(){

        super.tick();
        this.fuseTime += 1;
        if(fuseTime >= maxFuseTime && !isSmoking){
            isSmoking = true;
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SHULKER_SHOOT, SoundSource.PLAYERS, 1.0F, 0.7F );
        }

        if(this.currentDuration > duration){
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.LAVA_EXTINGUISH, SoundSource.PLAYERS, 1.0F, 0.7F );
            this.discard();
        }

        if(isSmoking){
            this.currentDuration += 1;
            if(this.level() instanceof ServerLevel serverLevel) {

                List<ServerPlayer> allPlayers = serverLevel.getServer().getPlayerList().getPlayers();
                for(ServerPlayer p : allPlayers){
                    if (distanceTo(p) < radius * 0.95){
                        p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0, true, false, false));
                    }
                }

                for(int i = 0; i < 36; i++){
                    double angle1 = Math.random() * 2 * Math.PI;
                    double angle2 = Math.random() * 2 * Math.PI;
                    double rad = radius + Math.random() * 0.3 * radius;
                    double x = rad * Math.sin(angle1) * Math.cos(angle2);
                    double y = rad * Math.sin(angle1) * Math.sin(angle2);
                    double z = rad * Math.cos(angle1);

                    Vec3 pointOnSphere = new Vec3(x,y,z);
                    Vec3 pointToSpawnAt = pointOnSphere.add(this.position());
                    serverLevel.sendParticles(ModParticles.SMOKE_GRENADE_SMOKE_PARTICLE.get(), pointToSpawnAt.x, pointToSpawnAt.y, pointToSpawnAt.z, 1, 0.0, 0.0, 0.0, 0.0);
                    serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, this.getX(),this.getY(),this.getZ(), 1, 0.0, 0.0, 0.0, radius/400.0);
//                for(int i = 0; i < (int)(rotSpeed/minStep); i++){
//                    this.phi -= minStep;
//                    if(phi >= 2 * Math.PI || phi <= -2 * Math.PI){
//                        phi = 0;
//                        theta += minStep;
//                    }
//                    double z = radius * Math.sin(theta) * Math.cos(phi);
//                    double x = radius * Math.sin(theta) * Math.sin(phi);
//                    double y = radius * Math.cos(theta);
//
//                    Vec3 pointOnSphere = new Vec3(x,y,z);
//                    Vec3 pointOnSphere2 = new Vec3(-x,y,-z);
//                    Vec3 pointToSpawnAt = pointOnSphere.add(this.position());
//                    Vec3 pointToSpawnAt2 = pointOnSphere.add(this.position());
//
//                    serverLevel.sendParticles(ModParticles.SMOKE_GRENADE_SMOKE_PARTICLE.get(), pointToSpawnAt.x, pointToSpawnAt.y, pointToSpawnAt.z, 1, 0.0, 0.0, 0.0, 0.01);
//                    serverLevel.sendParticles(ModParticles.SMOKE_GRENADE_SMOKE_PARTICLE.get(), pointToSpawnAt2.x, pointToSpawnAt2.y, pointToSpawnAt2.z, 1, 0.0, 0.0, 0.0, 0.01);
                }

                //serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, this.getX(),this.getY(),this.getZ(), 100, 2.0, 2.0, 2.0, 0.0);
            }
        }

    }

    public int getUseDuration(ItemStack pStack) {
        return 72000;
    }

    @Override
    protected void onHitBlock(BlockHitResult result){
        super.onHitBlock(result);

        Vec3 vel = this.getDeltaMovement();
        Direction dir = result.getDirection();
        Vec3 newVel = Vec3.ZERO;
        if(dir == Direction.UP){
            Vec3 norm = new Vec3(0,1,0);
            newVel = (vel.subtract(norm.scale(vel.dot(norm)).scale(2))).scale(bounciness);
            this.setDeltaMovement(newVel);
        } else if (dir == Direction.DOWN){
            Vec3 norm = new Vec3(0,-1,0);
            newVel = (vel.subtract(norm.scale(vel.dot(norm)).scale(2))).scale(bounciness);
            this.setDeltaMovement(newVel);
        }else if (dir == Direction.EAST){
            Vec3 norm = new Vec3(1,0,0);
            newVel = (vel.subtract(norm.scale(vel.dot(norm)).scale(2))).scale(bounciness);
            this.setDeltaMovement(newVel);
        }else if (dir == Direction.WEST){
            Vec3 norm = new Vec3(-1,0,0);
            newVel = (vel.subtract(norm.scale(vel.dot(norm)).scale(2))).scale(bounciness);
            this.setDeltaMovement(newVel);
        }else if (dir == Direction.NORTH){
            Vec3 norm = new Vec3(0,0,1);
            newVel = (vel.subtract(norm.scale(vel.dot(norm)).scale(2))).scale(bounciness);
            this.setDeltaMovement(newVel);
        }else if (dir == Direction.SOUTH){
            Vec3 norm = new Vec3(0,0,-1);
            newVel = (vel.subtract(norm.scale(vel.dot(norm)).scale(2))).scale(bounciness);
            this.setDeltaMovement(newVel);
        }
    }

}