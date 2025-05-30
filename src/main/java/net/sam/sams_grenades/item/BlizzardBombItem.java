package net.sam.sams_grenades.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.sam.sams_grenades.entity.BlizzardBombEntity;

public class BlizzardBombItem extends Item {
    public BlizzardBombItem(Properties pProperties) {
        super(pProperties);
    }

    public static float throwDistanceMult = 0.6f;

    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pHand) {

        pLevel.playSound(null, pPlayer.getX(), pPlayer.getY(), pPlayer.getZ(), SoundEvents.CHAIN_BREAK, SoundSource.PLAYERS, 2.0F, 1.5F);
        ItemStack itemstack = pPlayer.getItemInHand(pHand);
        pPlayer.startUsingItem(pHand);
        return InteractionResultHolder.consume(itemstack);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000; // same as bow
    }

    @Override
    public void releaseUsing(ItemStack pStack, Level pLevel, LivingEntity pEntityLiving, int pTimeLeft) {

        if (pEntityLiving instanceof Player player) {
            int useTime  = this.getUseDuration(pStack) - pTimeLeft;

            if (!pLevel.isClientSide) {
                pLevel.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 1.0F, 0.2F);

                BlizzardBombEntity grenade = new BlizzardBombEntity(pLevel, player);
                grenade.setFuseTime(useTime);
                grenade.setItem(pStack);
                grenade.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F * throwDistanceMult, 1.0F);
                pLevel.addFreshEntity(grenade);

                player.getCooldowns().addCooldown(this, 60);

                if (!player.getAbilities().instabuild) {
                    pStack.shrink(1);
                }
            }
        }
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        super.onUseTick(level, entity, stack, remainingUseDuration);

        if (!(entity instanceof Player player)) return;

        int usedTime = this.getUseDuration(stack) - remainingUseDuration;

        if (usedTime >= BlizzardBombEntity.maxFuseTime) {
            player.releaseUsingItem(); // force release
        }
    }

}
