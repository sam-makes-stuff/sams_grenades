package net.sam.sams_grenades.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.sam.sams_grenades.item.ModItems;

public class MolotovEntity extends ThrowableItemProjectile{

    public static float radius = 8.0f;

    public MolotovEntity(EntityType<? extends ThrowableItemProjectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    public MolotovEntity(Level pLevel) {

        super(ModEntities.MOLOTOV.get(), pLevel);
    }

    public MolotovEntity(Level pLevel, LivingEntity livingEntity) {
        super(ModEntities.MOLOTOV.get(), livingEntity, pLevel);
    }

    @Override
    protected Item getDefaultItem() {

        return ModItems.MOLOTOV.get();
    }

    public void explode() {
        if (this.level() instanceof ServerLevel serverLevel) {

            BlockPos center = this.blockPosition();
            int radInt = (int) Math.floor(radius);
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radInt, -2, -radInt), center.offset(radInt, 1, radInt))) {

                double dx = pos.getX() - center.getX();
                double dz = pos.getZ() - center.getZ();

                if (dx * dx + dz * dz <= radius * radius) {
                    BlockPos above = pos.above();
                    BlockState block = serverLevel.getBlockState(above);
                    boolean replaceable = (!block.isSolid() && !block.liquid());
                    if (replaceable) {
                        float ran = serverLevel.random.nextFloat();
                        if (ran < 0.8) {
                            serverLevel.setBlock(above, Blocks.FIRE.defaultBlockState(), 3);
                        }
                    }
                }
            }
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
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0F, 1.3F );
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GHAST_SHOOT, SoundSource.PLAYERS, 1.0F, 0.7F );
        this.explode();
    }

}