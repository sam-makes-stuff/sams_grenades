package net.sam.sams_grenades.entity;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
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
import net.sam.sams_grenades.item.ModItems;

public class SonicShredderEntity extends ThrowableItemProjectile{

    public static float radius = 8.0f;

    public boolean activated = false;
    public int fuseTime = 0;



    public SonicShredderEntity(EntityType<? extends ThrowableItemProjectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    public SonicShredderEntity(Level pLevel) {

        super(ModEntities.SONIC_SHREDDER.get(), pLevel);
    }

    public SonicShredderEntity(Level pLevel, LivingEntity livingEntity) {
        super(ModEntities.SONIC_SHREDDER.get(), livingEntity, pLevel);
    }

    public void setFuseTime(int time){
        this.fuseTime = time;
    }

    @Override
    protected Item getDefaultItem() {

        return ModItems.SONIC_SHREDDER.get();
    }

    public void explode(){
        if (!this.level().isClientSide()) {

            this.level().explode(this, this.getX(), this.getY(), this.getZ(), radius, Level.ExplosionInteraction.TNT);
            this.discard();
        }
    }

    @Override
    public void tick(){

        super.tick();

    }

    public int getUseDuration(ItemStack pStack) {
        return 72000;
    }

    @Override
    protected void onHitBlock(BlockHitResult result){
        super.onHitBlock(result);
        this.activated = true;
        this.setDeltaMovement(Vec3.ZERO);
        this.hasImpulse = false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        pCompound.putBoolean("activated", this.activated);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        this.activated = pCompound.getBoolean("activated");
    }
}