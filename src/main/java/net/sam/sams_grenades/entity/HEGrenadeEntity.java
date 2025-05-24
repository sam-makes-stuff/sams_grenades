package net.sam.sams_grenades.entity;

import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.sam.sams_grenades.item.ModItems;

public class HEGrenadeEntity extends ThrowableItemProjectile{

    public static int maxFuseTime = 120;
    public static float explosionRadius = 6.0f;
    public static double bounciness = 0.25;

    public int fuseTime = 0;



    public HEGrenadeEntity(EntityType<? extends ThrowableItemProjectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    public HEGrenadeEntity(Level pLevel) {

        super(ModEntities.HE_GRENADE.get(), pLevel);
    }

    public HEGrenadeEntity( Level pLevel, LivingEntity livingEntity) {
        super(ModEntities.HE_GRENADE.get(), livingEntity, pLevel);
    }

    public void setFuseTime(int time){
        this.fuseTime = time;
    }

    @Override
    protected Item getDefaultItem() {

        return ModItems.HE_GRENADE.get();
    }

    public void explode(){
        if (!this.level().isClientSide()) {

            this.level().explode(this, this.getX(), this.getY(), this.getZ(), explosionRadius, Level.ExplosionInteraction.TNT);
            this.discard();
        }
    }

    @SubscribeEvent
    public void onDamage(LivingDamageEvent event){
        if(event.getSource().getEntity() == this){
            event.setCanceled(true);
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
        // Stop movement and prevent the grenade from disappearing
        //this.setDeltaMovement(Vec3.ZERO);
        //this.hasImpulse = false;
    }

}