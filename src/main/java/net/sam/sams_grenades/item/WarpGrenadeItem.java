package net.sam.sams_grenades.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.sam.sams_grenades.entity.WarpGrenadeEntity;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class WarpGrenadeItem extends Item {
    public WarpGrenadeItem(Properties pProperties) {
        super(pProperties);
    }

    public static float throwDistanceMult = 1.0f;

    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pHand) {
        if (!FantasyGrenades.isEnabled()) {
            return FantasyGrenades.denyUse(pLevel, pPlayer, pHand);
        }

        pLevel.playSound(null, pPlayer.getX(), pPlayer.getY(), pPlayer.getZ(), SoundEvents.ENDERMAN_AMBIENT, SoundSource.PLAYERS, 2.0F, 1.5F);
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

                WarpGrenadeEntity grenade = new WarpGrenadeEntity(pLevel, player);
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
        return UseAnim.SPEAR;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        super.onUseTick(level, entity, stack, remainingUseDuration);

        if (!(entity instanceof Player player)) return;

        int usedTime = this.getUseDuration(stack) - remainingUseDuration;

        if (usedTime >= WarpGrenadeEntity.maxFuseTime) {
            player.releaseUsingItem(); // force release
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Teleports the thrower to its location")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Randomly teleports entities in the explosion area")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("May come with unwanted side effects")
                .withStyle(ChatFormatting.DARK_RED));
        tooltip.add(Component.literal(String.format("Radius : %.1f", WarpGrenadeEntity.radius))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal(String.format("Fuse : %.1fs", WarpGrenadeEntity.maxFuseTime / 20.0))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal(String.format("Cookable : Yes"))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal(String.format("Bounciness : %.1f", WarpGrenadeEntity.bounciness))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal(String.format("Distance Multiplier : %.1f", throwDistanceMult))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal(String.format("Gravity : Yes", throwDistanceMult))
                .withStyle(ChatFormatting.GOLD));
    }

}
