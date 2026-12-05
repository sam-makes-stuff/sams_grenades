package net.sam.sams_grenades.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.sam.sams_grenades.networking.ModPackets;
import net.sam.sams_grenades.networking.packet.S2CScreenShakePacket;

public class ScreenShakeCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("shakeScreen")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("intensity", IntegerArgumentType.integer())
                .then(Commands.argument("duration", IntegerArgumentType.integer())
                .executes(ctx -> {
                    try {
                        ModPackets.sendToAllClients(new S2CScreenShakePacket(IntegerArgumentType.getInteger(ctx,"intensity"), IntegerArgumentType.getInteger(ctx,"duration")));
                        return 1;
                    }catch (Exception e){
                        ctx.getSource().sendFailure(Component.literal(e.getMessage()));
                        e.printStackTrace(); // Also print to server log
                        return 0;
                    }
                }))));
    }
}
