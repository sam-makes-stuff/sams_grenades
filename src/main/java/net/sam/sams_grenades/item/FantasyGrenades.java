package net.sam.sams_grenades.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.sam.sams_grenades.config.CommonConfig;

/** Shared helpers for gating the fantasy grenades behind the common config toggle. */
public final class FantasyGrenades {

    private FantasyGrenades() {}

    public static boolean isEnabled() {
        return CommonConfig.ENABLE_FANTASY_GRENADES.get();
    }

    /** Cancels the throw and tells the player why. Call from a fantasy grenade's use() when disabled. */
    public static InteractionResultHolder<ItemStack> denyUse(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide) {
            player.displayClientMessage(Component.literal("Fantasy grenades are disabled in the config")
                    .withStyle(ChatFormatting.RED), true);
        }
        return InteractionResultHolder.fail(player.getItemInHand(hand));
    }
}
