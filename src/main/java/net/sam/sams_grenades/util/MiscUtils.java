package net.sam.sams_grenades.util;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

public class MiscUtils {

    public static List<LivingEntity> getLivingEntitiesInRange(BlockPos blockPos, int radius, ServerLevel serverLevel){

        List<LivingEntity> returnEntities = new ArrayList<>();
        AABB area = new AABB(blockPos).inflate(radius);
        List<Entity> nearbyEntities = serverLevel.getEntities(null, area);

        for (Entity entity : nearbyEntities) {
            if (entity instanceof LivingEntity e) {
                if(isEntityInRadius(blockPos, radius, e)){
                    returnEntities.add(e);
                }
            }
        }
        System.out.println(returnEntities.size());
        return returnEntities;
    }

    public static boolean isEntityInRadius(BlockPos blockPos, int radius, LivingEntity entity){
        double xRel = entity.getX() - blockPos.getX();
        double yRel = entity.getY() - blockPos.getY();
        double zRel = entity.getZ() - blockPos.getZ();

        return((xRel * xRel) + (yRel * yRel) + (zRel * zRel) <= radius * radius);
    }
}
