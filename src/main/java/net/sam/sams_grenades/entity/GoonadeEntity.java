package net.sam.sams_grenades.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.sam.sams_grenades.effect.ModEffects;
import net.sam.sams_grenades.item.ModItems;

import java.util.List;

public class GoonadeEntity extends ThrowableItemProjectile{

    public static int maxFuseTime = 100;
    public static float radius = 4.0f;
    public static float bounceRadius = 2.0f;
    public static double bounciness = 0.60f;
    public static int maxBounces = 3;

    public int bounces = 0;
    public int fuseTime = 0;



    public GoonadeEntity(EntityType<? extends ThrowableItemProjectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    public GoonadeEntity(Level pLevel) {

        super(ModEntities.GOONADE.get(), pLevel);
    }

    public GoonadeEntity(Level pLevel, LivingEntity livingEntity) {
        super(ModEntities.GOONADE.get(), livingEntity, pLevel);
    }

    public void setFuseTime(int time){
        this.fuseTime = time;
    }

    @Override
    protected Item getDefaultItem() {

        return ModItems.GOONADE.get();
    }

    public void bounceExplode(){
        if (this.level() instanceof ServerLevel serverLevel) {

            AABB area = new AABB(this.blockPosition()).inflate(bounceRadius);
            List<Entity> nearbyEntities = serverLevel.getEntities(null, area);
            for (Entity entity : nearbyEntities) {
                if (entity instanceof LivingEntity e) {

                    double xRel = e.getX() - this.getX();
                    double yRel = e.getY() - this.getY();
                    double zRel = e.getZ() - this.getZ();


                    if (xRel * xRel + yRel * yRel + zRel * zRel <= (bounceRadius + 1) * (bounceRadius + 1)) {
                        e.addEffect(new MobEffectInstance(ModEffects.GOOEY.get(), 80, 0, true, false, true));
                    }
                }
            }

            serverLevel.sendParticles(ParticleTypes.SNEEZE, this.getX(), this.getY(), this.getZ(), 10, 0, 0, 0, 0.2);
            BlockPos center = this.blockPosition();
            int radInt = (int) Math.floor(bounceRadius);
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radInt, -radInt, -radInt), center.offset(radInt, radInt, radInt))) {
                double dx = pos.getX() - center.getX();
                double dz = pos.getZ() - center.getZ();
                double dy = pos.getY() - center.getY();
                if (dx * dx + dz * dz + dy * dy <= bounceRadius * bounceRadius) {
                    boolean explodable = (serverLevel.getBlockState(pos).getBlock().getExplosionResistance() < 1200 && !serverLevel.getBlockState(pos).isAir());
                    BlockState block = serverLevel.getBlockState(pos);
                    boolean notConvertable = (block.is(Blocks.SLIME_BLOCK))
                            || (block.is(Blocks.SLIME_BLOCK))
                            || (block.is(Blocks.SOUL_FIRE))
                            || (block.is(Blocks.FIRE))
                            || (block.is(Blocks.SNOW))
                            || (block.liquid())
                            || (!block.isSolid());
                    if (explodable && !notConvertable) {
                        serverLevel.setBlock(pos, Blocks.SLIME_BLOCK.defaultBlockState(), 3);
                    }
                }
            }
        }

    }

    public void explode(){
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SNEEZE, this.getX(), this.getY(), this.getZ(), 100, 0, 0, 0, 0.5);
            BlockPos center = this.blockPosition();
            int radInt = (int) Math.floor(radius);
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radInt, -radInt, -radInt), center.offset(radInt, radInt, radInt))) {

                double dx = pos.getX() - center.getX();
                double dz = pos.getZ() - center.getZ();
                double dy = pos.getY() - center.getY();

                if (dx * dx + dz * dz + dy * dy <= radius * radius) {
                    boolean explodable = (serverLevel.getBlockState(pos).getBlock().getExplosionResistance() < 1200 && !serverLevel.getBlockState(pos).isAir());
                    BlockState block = serverLevel.getBlockState(pos);
                    boolean notConvertable = (block.is(Blocks.SLIME_BLOCK))
                            || (block.is(Blocks.SLIME_BLOCK))
                            || (block.is(Blocks.SOUL_FIRE))
                            || (block.is(Blocks.FIRE))
                            || (block.is(Blocks.SNOW))
                            || (block.liquid())
                            || (!block.isSolid());
                    System.out.println(block.is(Blocks.SNOW));
                    System.out.println(block.liquid());
                    System.out.println(!block.isSolid());
                    if (explodable && !notConvertable) {
                        serverLevel.setBlock(pos, Blocks.SLIME_BLOCK.defaultBlockState(), 3);
                    }
                }
            }



            AABB area = new AABB(this.blockPosition()).inflate(radius);
            List<Entity> nearbyEntities = serverLevel.getEntities(null, area);
            for (Entity entity : nearbyEntities) {
                if (entity instanceof LivingEntity e) {
                    double xRel = e.getX() - this.getX();
                    double yRel = e.getY() - this.getY();
                    double zRel = e.getZ() - this.getZ();
                    if (xRel * xRel + yRel * yRel + zRel * zRel <= (radius + 1) * (radius + 1)) {
                        e.addEffect(new MobEffectInstance(ModEffects.GOOEY.get(), 200, 0, true, false, true));
                    }
                }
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

        Vec3 vec3 = result.getLocation().subtract(this.getX(), this.getY(), this.getZ());
        this.setDeltaMovement(vec3);
        Vec3 vec31 = vec3.normalize().scale((double)0.05F);
        this.setPosRaw(this.getX() - vec31.x, this.getY() - vec31.y, this.getZ() - vec31.z);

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
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SLIME_DEATH, SoundSource.PLAYERS, 2.0F, 1.5F );
        }

        if(bounces > maxBounces){
            explode();
        }
        bounceExplode();
        bounces++;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        pCompound.putInt("fuseTime", this.fuseTime);
        pCompound.putInt("bounces", this.bounces);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        this.fuseTime = pCompound.getInt("fuseTime");
        this.bounces = pCompound.getInt("bounces");
    }
}