package net.sam.sams_grenades.util;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.common.Mod;
import net.sam.sams_grenades.WorldData;
import net.sam.sams_grenades.networking.ModPackets;
import net.sam.sams_grenades.networking.packet.S2CNewOrbitalLaserPacket;
import net.sam.sams_grenades.networking.packet.S2CRemoveOrbitalLaserPacket;

@Mod.EventBusSubscriber
public class OrbitalLaserUtils {

    public static final int radius = 16;

    public static void summonOrbitalLaser(ServerLevel level, Vec3 pos){

        BlockPos landPos = BlockPos.containing(pos.x,pos.y,pos.z);
        WorldData.addSaveBlockCoordinate(landPos, level);
        ModPackets.sendToAllClients(new S2CNewOrbitalLaserPacket(landPos));

    }

    public static void removeOrbitalLaser(ServerLevel level, Vec3 pos){

        BlockPos landPos = BlockPos.containing(pos.x,pos.y,pos.z);
        WorldData.removeSaveBlockCoordinate(landPos, level);
        ModPackets.sendToAllClients(new S2CRemoveOrbitalLaserPacket(landPos));
    }
}

