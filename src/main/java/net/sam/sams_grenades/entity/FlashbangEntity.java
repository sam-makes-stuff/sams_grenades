package net.sam.sams_grenades.entity;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.sam.sams_grenades.effect.ModEffects;
import net.sam.sams_grenades.item.ModItems;
import net.sam.sams_grenades.networking.ModPackets;
import net.sam.sams_grenades.networking.packet.S2CFlashbangPacket;
import net.sam.sams_grenades.networking.packet.S2CNewFlashbangFlashPacket;
import net.sam.sams_grenades.sound.ModSounds;

import java.util.List;

public class FlashbangEntity extends ThrowableItemProjectile{

    public static int maxFuseTime = 100;
    public static int flashBuildUpTime = 10;
    public static float radius = 32.0f;
    public static double bounciness = 0.25;
    public static int baseDuration = 60;
    public static int baseFadeTime = 80;
    public static double minFlashModifier = 0.25;

    public int fuseTime = 0;
    public boolean hasStartedBuildUp = false;


    public FlashbangEntity(EntityType<? extends ThrowableItemProjectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    public FlashbangEntity(Level pLevel) {

        super(ModEntities.FLASHBANG.get(), pLevel);
    }

    public FlashbangEntity(Level pLevel, LivingEntity livingEntity) {
        super(ModEntities.FLASHBANG.get(), livingEntity, pLevel);
    }

    public void setFuseTime(int time){
        this.fuseTime = time;
    }

    @Override
    protected Item getDefaultItem() {

        return ModItems.FLASHBANG.get();
    }

    public void flash(){
        if(this.level() instanceof ServerLevel level){
            level.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.FLASHBANG_EXPLODE.get(), SoundSource.PLAYERS, 3.0F, 1.0F);
            AABB box = new AABB(this.getX() - radius, this.getY() - radius, this.getZ() - radius, this.getX() + radius, this.getY() + radius, this.getZ() + radius);
            List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, box);
            for(LivingEntity e : entities){
                Vec3 eyePos = e.getEyePosition();
                BlockHitResult hitResult = e.level().clip(new ClipContext(
                        eyePos,
                        this.position(),
                        ClipContext.Block.COLLIDER,
                        ClipContext.Fluid.WATER,
                        e
                ));
                Vec3 look = e.getLookAngle();
                Vec3 to = (this.position().subtract(e.getEyePosition())).normalize();
                boolean transparent = !level.getBlockState(hitResult.getBlockPos()).canOcclude();
                double angle = Math.acos(look.dot(to));
                double modifierFade = ((1 - minFlashModifier) * (Math.cos(angle/2) * Math.cos(angle/2))) * ((1 - minFlashModifier) * (Math.cos(angle/2) * Math.cos(angle/2))) + minFlashModifier;
                double modifierFlash = (Math.cos(angle/2) * Math.cos(angle/2)) * (Math.cos(angle/2) * Math.cos(angle/2));
                if(hitResult.getType() == HitResult.Type.MISS || transparent){
                    int duration = (int) (baseDuration * modifierFlash);
                    int fadeTime = (int) (baseFadeTime * modifierFade);
                    e.addEffect(new MobEffectInstance(ModEffects.FLASHED.get(), duration + fadeTime - 5, 0, true, false, true));
                    if(e instanceof ServerPlayer p){
                        ModPackets.sendToPlayer(p, new S2CFlashbangPacket(1, duration, fadeTime, this.getX(), this.getY(), this.getZ()));
                    }
                }
            }
        }
    }

    @Override
    public void tick(){

        super.tick();
        if((fuseTime > maxFuseTime - flashBuildUpTime) && !hasStartedBuildUp){
            hasStartedBuildUp = true;
            if(!this.level().isClientSide()){
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.FLASH_BUILDUP.get(), SoundSource.PLAYERS, 2.0F, 1.0F );
                ModPackets.sendToAllClients(new S2CNewFlashbangFlashPacket(this.getId()));
            }
        }


        if(fuseTime >= maxFuseTime){
            flash();
            this.discard();
        }
        this.fuseTime += 1;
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
            this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.DECORATED_POT_BREAK, SoundSource.PLAYERS, 2.0F, 2.0F );
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        pCompound.putInt("fuseTime", this.fuseTime);
        pCompound.putBoolean("hasStartedBuildUp", this.hasStartedBuildUp);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        this.fuseTime = pCompound.getInt("fuseTime");
        this.hasStartedBuildUp = pCompound.getBoolean("hasStartedBuildUp");
    }
}