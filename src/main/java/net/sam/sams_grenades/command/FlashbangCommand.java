package net.sam.sams_grenades.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.sam.sams_grenades.networking.ModPackets;
import net.sam.sams_grenades.networking.packet.S2CFlashbangPacket;

public class FlashbangCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("flashbang")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("intensity", DoubleArgumentType.doubleArg())
                .then(Commands.argument("duration", DoubleArgumentType.doubleArg())
                .then(Commands.argument("fadeTime", DoubleArgumentType.doubleArg())
                .executes(ctx -> {
                    try {
                        ModPackets.sendToAllClients(new S2CFlashbangPacket(DoubleArgumentType.getDouble(ctx,"intensity"), DoubleArgumentType.getDouble(ctx,"duration"), DoubleArgumentType.getDouble(ctx,"fadeTime"),0,0,0));
                        return 1;
                    }catch (Exception e){
                        ctx.getSource().sendFailure(Component.literal(e.getMessage()));
                        e.printStackTrace(); // Also print to server log
                        return 0;
                    }
                })))));
    }
}
