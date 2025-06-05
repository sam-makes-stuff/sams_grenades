package net.sam.sams_grenades.entity;

import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.sam.sams_grenades.item.ModItems;

import java.util.List;

public class WarpGrenadeEntity extends ThrowableItemProjectile{

    public static int maxFuseTime = 60;
    public static double radius = 10.0;
    public static double bounciness = 0.45;
    public static double maxRandomTeleportDistance = 32.0;
    public int fuseTime = 0;



    public WarpGrenadeEntity(EntityType<? extends ThrowableItemProjectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    public WarpGrenadeEntity(Level pLevel) {
        super(ModEntities.WARP_GRENADE.get(), pLevel);
    }

    public WarpGrenadeEntity(Level pLevel, LivingEntity livingEntity) {
        super(ModEntities.WARP_GRENADE.get(), livingEntity, pLevel);
    }

    public void setFuseTime(int time){
        this.fuseTime = time;
    }

    @Override
    protected Item getDefaultItem() {

        return ModItems.WARP_GRENADE.get();
    }

    public void explode(){
        if (!this.level().isClientSide()) {

            if(this.level() instanceof ServerLevel serverLevel){

                if(this.getOwner() instanceof Player p){
                    p.teleportTo(this.getX(), this.getY(), this.getZ());
                    p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 140, 0, false, false, true));
                    p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 0, false, false, true));
                }
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 2.0F, 0.5F );
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENDERMAN_STARE, SoundSource.PLAYERS, 2.0F, 1.0F );

                randomTeleportNearbyEntities(serverLevel);

                spawnWarpParticles(serverLevel, this.position(), radius);}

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

    public void randomTeleportNearbyEntities(ServerLevel serverLevel){
        AABB area = new AABB(this.blockPosition()).inflate(radius + 1);
        List<Entity> nearbyEntities= serverLevel.getEntities(null, area);
        for(Entity entity : nearbyEntities){
            if(entity instanceof LivingEntity e){
                if((e.getX() - this.getX()) * (e.getX() - this.getX()) + (e.getZ() - this.getZ()) * (e.getZ() - this.getZ()) < radius * radius){
                    if(e.getY() - this.getY() < 3){
                        if(e.isAlive() && e != this.getOwner()){
                            double d0 = e.getX();
                            double d1 = e.getY();
                            double d2 = e.getZ();
                            for(int i = 0; i < 16; ++i) {
                                double d3 = e.getX() + (e.getRandom().nextDouble() - 0.5D) * maxRandomTeleportDistance;
                                double d4 = Mth.clamp(e.getY() + (double)(e.getRandom().nextInt(16) - 8), serverLevel.getMinBuildHeight(), (serverLevel.getMinBuildHeight() + (serverLevel).getLogicalHeight() - 1));
                                double d5 = e.getZ() + (e.getRandom().nextDouble() - 0.5D) * maxRandomTeleportDistance;
                                if (e.isPassenger()) {
                                    e.stopRiding();
                                }

                                Vec3 vec3 = e.position();
                                serverLevel.gameEvent(GameEvent.TELEPORT, vec3, GameEvent.Context.of(e));
                                net.minecraftforge.event.entity.EntityTeleportEvent.ChorusFruit event = net.minecraftforge.event.ForgeEventFactory.onChorusFruitTeleport(e, d3, d4, d5);
                                if (e.randomTeleport(event.getTargetX(), event.getTargetY(), event.getTargetZ(), true)) {
                                    SoundEvent soundevent = e instanceof Fox ? SoundEvents.FOX_TELEPORT : SoundEvents.CHORUS_FRUIT_TELEPORT;
                                    serverLevel.playSound(null, d0, d1, d2, soundevent, SoundSource.PLAYERS, 1.0F, 1.0F);
                                    e.playSound(soundevent, 1.0F, 1.0F);
                                    break;
                                }
                            }
                        }
                    }
                }
            }

        }
    }

    public void spawnWarpParticles(ServerLevel level, Vec3 center, double radius) {

        int count = (int) radius * 150;
        for (int i = 0; i < count; i++) {

            double angle = ((double) i / count) * 2 * Math.PI; // angle in radians
            double x = center.x + radius * Math.cos(angle);
            double z = center.z + radius * Math.sin(angle);
            double y = center.y;

            level.sendParticles(ParticleTypes.PORTAL, x,y,z, 1, 0, 0.8, 0,0);
        }

        level.sendParticles(ParticleTypes.REVERSE_PORTAL, center.x,center.y,center.z, 500, 0.2, 0.2, 0.2,0.4);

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
            this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENDERMAN_HURT, SoundSource.PLAYERS, 1.0F, 1.7F );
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