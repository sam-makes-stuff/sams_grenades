package net.sam.sams_grenades.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.sam.sams_grenades.item.ModItems;
import net.sam.sams_grenades.particle.ModParticles;

import java.util.List;

public class BlizzardBombEntity extends ThrowableItemProjectile{

    public static int maxFuseTime = 100;
    public static double bounciness = 0.25;
    public static int duration = 600;

    public int fuseTime = 0;
    public int currentDuration = 0;
    public boolean isSmoking = false;

    public static float radius = 6.0f;

    public BlizzardBombEntity(EntityType<? extends ThrowableItemProjectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    public BlizzardBombEntity(Level pLevel) {

        super(ModEntities.BLIZZARD_BOMB.get(), pLevel);
    }

    public BlizzardBombEntity(Level pLevel, LivingEntity livingEntity) {
        super(ModEntities.BLIZZARD_BOMB.get(), livingEntity, pLevel);
    }

    public void setFuseTime(int time){
        this.fuseTime = time;
    }

    @Override
    protected Item getDefaultItem() {

        return ModItems.BLIZZARD_BOMB.get();
    }

    @Override
    public void tick(){

        super.tick();
        this.fuseTime += 1;
        if(fuseTime >= maxFuseTime && !isSmoking){
            isSmoking = true;
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 2.0F, 1.5F );
        }

        if(this.currentDuration > duration){
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.POWDER_SNOW_STEP, SoundSource.PLAYERS, 2.0F, 0.5F );
            this.discard();
        }

        if(isSmoking) {
            this.currentDuration += 1;
            if (this.level() instanceof ServerLevel serverLevel) {

                serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY(), this.getZ(), 10, 0.2, 0, 0.2, radius / 20.0);

                BlockPos center = this.blockPosition();
                int radInt = (int) Math.floor(radius);
                for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radInt, -2, -radInt), center.offset(radInt, 1, radInt))) {

                    double dx = pos.getX() - center.getX();
                    double dz = pos.getZ() - center.getZ();

                    if (dx * dx + dz * dz <= radius * radius) {
                        boolean explodable = (serverLevel.getBlockState(pos).getBlock().getExplosionResistance() < 1200 && !serverLevel.getBlockState(pos).isAir());
                        boolean notIce = (serverLevel.getBlockState(pos).is(Blocks.PACKED_ICE) || serverLevel.getBlockState(pos).is(Blocks.ICE) || serverLevel.getBlockState(pos).is(Blocks.WATER));
                        if (explodable && !notIce) {
                            int ran = serverLevel.random.nextInt(2);
                            if (ran == 0) {
                                serverLevel.setBlock(pos, Blocks.PACKED_ICE.defaultBlockState(), 3);
                            } else {
                                serverLevel.setBlock(pos, Blocks.ICE.defaultBlockState(), 3);
                            }
                        }
                    }
                }


                AABB area = new AABB(this.blockPosition()).inflate(radius + 1);
                List<Entity> nearbyEntities = serverLevel.getEntities(null, area);
                for (Entity entity : nearbyEntities) {
                    if (entity instanceof LivingEntity e) {
                        if ((e.getX() - this.getX()) * (e.getX() - this.getX()) + (e.getZ() - this.getZ()) * (e.getZ() - this.getZ()) < radius * radius) {
                            if (e.getY() - this.getY() < 2) {
                                e.setTicksFrozen(145);
                                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2, true, false, true));
                            }
                        }
                    }
                }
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

        if(newVel.length() >= 0.02){
            this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 2.0F, 2.0F );
        }

    }

    @Override
    public void addAdditionalSaveData(CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        pCompound.putBoolean("isSmoking", this.isSmoking);
        pCompound.putInt("currentDuration", this.currentDuration);
        pCompound.putInt("fuseTime", this.fuseTime);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        this.isSmoking = pCompound.getBoolean("isSmoking");
        this.currentDuration = pCompound.getInt("currentDuration");
        this.fuseTime = pCompound.getInt("fuseTime");
    }
}