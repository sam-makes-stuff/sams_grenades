package net.sam.sams_grenades.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.sam.sams_grenades.WorldData;
import net.sam.sams_grenades.networking.ModPackets;
import net.sam.sams_grenades.networking.packet.S2CNewOrbitalLaserPacket;

public class SummonOrbitalLaserCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("summonOrbitalLaser")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("pos", Vec3Argument.vec3())
                .executes(ctx -> {
                    try {
                        ServerLevel level = ctx.getSource().getLevel();
                        summonOrbitalLaser(level, Vec3Argument.getVec3(ctx, "pos"));

                        return 1;
                    }catch (Exception e){
                        ctx.getSource().sendFailure(Component.literal(e.getMessage()));
                        e.printStackTrace(); // Also print to server log
                        return 0;
                    }
                })));
    }

    private static void summonOrbitalLaser(ServerLevel level, Vec3 pos){

        BlockPos landPos = BlockPos.containing(pos.x,pos.y,pos.z);
        WorldData.addSaveBlockCoordinate(landPos, level);
        ModPackets.sendToAllClients(new S2CNewOrbitalLaserPacket(landPos));
    }
}
