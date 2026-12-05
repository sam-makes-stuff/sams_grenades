package net.sam.sams_grenades.entity;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.sam.sams_grenades.item.ModItems;
import net.sam.sams_grenades.particle.ConfettiParticle;
import net.sam.sams_grenades.particle.ConfettiParticleOptions;
import net.sam.sams_grenades.particle.SonicShredderParticleOptions;
import net.sam.sams_grenades.sound.ModSounds;

public class PartyPopperEntity extends ThrowableItemProjectile{

    public static int maxFuseTime = 100;
    public static float radius = 8.0f;
    public static double bounciness = 0.25;
    public static int particleCount = 300;
    public int fuseTime = 0;



    public PartyPopperEntity(EntityType<? extends ThrowableItemProjectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    public PartyPopperEntity(Level pLevel) {

        super(ModEntities.PARTY_POPPER.get(), pLevel);
    }

    public PartyPopperEntity(Level pLevel, LivingEntity livingEntity) {
        super(ModEntities.PARTY_POPPER.get(), livingEntity, pLevel);
    }

    public void setFuseTime(int time){
        this.fuseTime = time;
    }

    @Override
    protected Item getDefaultItem() {

        return ModItems.PARTY_POPPER.get();
    }

    public void explode(){
        if (this.level() instanceof ServerLevel serverLevel) {

            float pitch = Mth.randomBetween(serverLevel.random, 0.85F, 1.2F);
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.PARTY_HORN.get(), SoundSource.PLAYERS, 2.0F, pitch);

            for(int i = 0; i < particleCount; i++){
                float speedXZ = serverLevel.random.nextFloat() * 0.7f;
                float speedY = serverLevel.random.nextFloat() * 2.8f;
                float theta = (float) (serverLevel.random.nextFloat() * 2 * Math.PI);
                float phi = (float) (serverLevel.random.nextFloat() * (2/3) * Math.PI + (Math.PI * 1/3));
                double xd = speedXZ * Mth.cos(theta) * Mth.sin(phi);
                double zd = speedXZ * Mth.sin(theta) * Mth.sin(phi);
                double yd = speedY * Mth.cos(phi);
                ConfettiParticleOptions options = new ConfettiParticleOptions(xd,yd,zd);
                serverLevel.sendParticles(options,this.getX(), this.getY(), this.getZ(), 1, 0,0.2,0,0);
            }
            this.discard();
        }
    }

    @Override
    public void tick(){

        super.tick();

        this.fuseTime += 1;
        if(fuseTime >= maxFuseTime){
            explode();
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
        if(newVel.length() >= 0.02){
            this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 1.0F, 1.3F );
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        pCompound.putInt("fuseTime", this.fuseTime);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        this.fuseTime = pCompound.getInt("fuseTime");
    }
}