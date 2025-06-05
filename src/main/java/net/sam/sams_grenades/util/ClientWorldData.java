package net.sam.sams_grenades.util;

import net.minecraft.core.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.sam.sams_grenades.SamsGrenades;
import net.sam.sams_grenades.client.ScreenShake;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = SamsGrenades.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientWorldData {

    public static final List<BlockPos> blockCoordinates = new ArrayList<>();


    public static void addToBlockCoordinates(BlockPos blockPos) {
        blockCoordinates.add(blockPos);
    }

    public static void removeFromBlockCoordinates(BlockPos blockPos){
        blockCoordinates.removeIf(blockPos::equals);
    }

    public static void clearBlockCoordinates(){
        blockCoordinates.clear();
    }
}
