package net.sam.sams_grenades.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.sam.sams_grenades.WorldData;
import net.sam.sams_grenades.networking.ModPackets;
import net.sam.sams_grenades.networking.packet.S2CClearOrbitalLasersPacket;

public class ClearOrbitalLasersCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("clearOrbitalLasers")
                .requires(source -> source.hasPermission(2))
                        .executes(ctx -> {
                            try {
                                ServerPlayer player = ctx.getSource().getPlayerOrException();
                                ServerLevel level = ctx.getSource().getLevel();
                                clear(level);

                                return 1;
                            }catch (Exception e){
                                ctx.getSource().sendFailure(Component.literal(e.getMessage()));
                                e.printStackTrace(); // Also print to server log
                                return 0;
                            }
                        }));
    }

    private static void clear(ServerLevel level){
        WorldData.getOrCreate(level).clearBlockCoordinates();
        ModPackets.sendToAllClients(new S2CClearOrbitalLasersPacket());
    }
}
