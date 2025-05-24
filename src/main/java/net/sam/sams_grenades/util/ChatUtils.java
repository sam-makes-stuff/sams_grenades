package net.sam.sams_grenades.util;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public class ChatUtils {

    public static void messageAll(MinecraftServer server, String message, int rgbHex){
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            Component finalMessage = Component.literal(message).withStyle(style -> style.withColor(rgbHex));
            p.sendSystemMessage(finalMessage);
        }
    }

}
