package net.sam.sams_grenades.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;
import net.sam.sams_grenades.WorldData;
import net.sam.sams_grenades.networking.ModPackets;
import net.sam.sams_grenades.networking.packet.S2CNewOrbitalLaserPacket;
import net.sam.sams_grenades.networking.packet.S2CRemoveOrbitalLaserPacket;
import net.sam.sams_grenades.particle.ModParticles;

import java.util.List;

@Mod.EventBusSubscriber
public class OrbitalLaserUtils {

    public static final int radius = 16;
    public static final int blocksBrokenPerTick = 24;
    public static final double chance = 0.5;

    @SubscribeEvent
    public static void tickLasers(TickEvent.ServerTickEvent event) {

        if (event.side != LogicalSide.SERVER) {
            return;
        }
        if (event.phase != TickEvent.Phase.START) {
            return;
        }

        Iterable<ServerLevel> levels = event.getServer().getAllLevels();
        for (ServerLevel l : levels) {
            List<BlockPos> lasers = WorldData.getOrCreate(l).getBlockCoordinates();
            for (BlockPos laser : lasers) {

                int topMost = -100;
                for (int i = -radius; i < radius + 1; i++) {
                    for (int j = -radius; j < radius + 1; j++) {
                        BlockPos pos = new BlockPos(laser.getX() + i, 0, laser.getZ() + j);
                        int top = l.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) - 1;
                        if (top > topMost) {
                            topMost = top;
                        }
                    }
                }
                BlockPos posCenter = new BlockPos(laser.getX(), topMost, laser.getZ());
                destroyBlockAtPos(l, posCenter);
//                destroySpiral(l, laser, topMost);
//                destroySpiralBackwards(l, laser, topMost);
                destroyCircle(l, laser);
                //solidifyLiquids(l, laser, topMost);
                laserEntities(l, laser, topMost);
                doParticles(l, laser);
            }
        }
    }


    public static int destroyBlockAtPos(ServerLevel l, BlockPos pos){
        boolean breakable = !(l.getBlockState(pos).is(Blocks.BEDROCK) || l.getBlockState(pos).isAir());
        if (breakable) {
            if (l.getBlockState(pos).liquid()) {
                l.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                return 0;
            }
            l.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);

            if(l.getRandom().nextDouble() < 0.2){
                l.sendParticles(ParticleTypes.LAVA, pos.getX(), pos.getY(), pos.getZ(),2, 0.5, 0.5, 0.0, 1);
            }
            return 1;
        }else{
            return 0;
        }
    }

    public static void solidifyLiquids(ServerLevel l, BlockPos laser, int topMost){
        for (int i = -radius-1; i < radius+1; i++) {

            BlockPos pos1 = new BlockPos(laser.getX() + i, topMost, laser.getZ() + radius + 1);
            BlockPos pos2 = new BlockPos(laser.getX() + radius + 1, topMost, laser.getZ() - i);
            BlockPos pos3 = new BlockPos(laser.getX() - i, topMost, laser.getZ() - radius - 1);
            BlockPos pos4 = new BlockPos(laser.getX() - radius - 1, topMost, laser.getZ() + i);
            if(!(l.getBlockState(pos1).is(Blocks.BEDROCK) || l.getBlockState(pos1).isAir())){
                if(l.getRandom().nextDouble() < 0.5){
                    l.setBlock(pos1, Blocks.MAGMA_BLOCK.defaultBlockState(), 3);
                }else{
                    l.setBlock(pos1, Blocks.SMOOTH_BASALT.defaultBlockState(), 3);
                }
            }if(!(l.getBlockState(pos2).is(Blocks.BEDROCK) || l.getBlockState(pos2).isAir())){
                if(l.getRandom().nextDouble() < 0.5){
                    l.setBlock(pos2, Blocks.MAGMA_BLOCK.defaultBlockState(), 3);
                }else{
                    l.setBlock(pos2, Blocks.SMOOTH_BASALT.defaultBlockState(), 3);
                }
            }if(!(l.getBlockState(pos3).is(Blocks.BEDROCK) || l.getBlockState(pos3).isAir())){
                if(l.getRandom().nextDouble() < 0.5){
                    l.setBlock(pos3, Blocks.MAGMA_BLOCK.defaultBlockState(), 3);
                }else{
                    l.setBlock(pos3, Blocks.SMOOTH_BASALT.defaultBlockState(), 3);
                }
            }if(!(l.getBlockState(pos4).is(Blocks.BEDROCK) || l.getBlockState(pos4).isAir())){
                if(l.getRandom().nextDouble() < 0.5){
                    l.setBlock(pos4, Blocks.MAGMA_BLOCK.defaultBlockState(), 3);
                }else{
                    l.setBlock(pos4, Blocks.SMOOTH_BASALT.defaultBlockState(), 3);
                }
            }
        }
    }


    public static void destroySpiral(ServerLevel l, BlockPos laser, int topMost){

        int destroyedCount = 0;

        for(int layer = 1; layer < radius + 1; layer++){

            for (int i = -layer; i < layer; i++) {

                if(destroyedCount >= blocksBrokenPerTick){
                    break;
                }

                BlockPos pos = new BlockPos(laser.getX() + i, topMost, laser.getZ() + layer);
                destroyedCount += destroyBlockAtPos(l, pos);
            }

            for (int i = -layer; i < layer; i++) {

                if(destroyedCount >= blocksBrokenPerTick){
                    break;
                }

                BlockPos pos = new BlockPos(laser.getX() + layer, topMost, laser.getZ() - i);
                destroyedCount += destroyBlockAtPos(l, pos);
            }

            for (int i = -layer; i < layer; i++) {

                if(destroyedCount >= blocksBrokenPerTick){
                    break;
                }

                BlockPos pos = new BlockPos(laser.getX() - i, topMost, laser.getZ() - layer);
                destroyedCount += destroyBlockAtPos(l, pos);
            }

            for (int i = -layer; i < layer; i++) {

                if(destroyedCount >= blocksBrokenPerTick){
                    break;
                }

                BlockPos pos = new BlockPos(laser.getX() - layer, topMost, laser.getZ() + i);
                destroyedCount += destroyBlockAtPos(l, pos);
            }
        }
    }

    public static void destroySpiralBackwards(ServerLevel l, BlockPos laser, int topMost){

        int destroyedCount = 0;

        for(int layer = 1; layer < radius + 1; layer++){

            for (int i = -layer; i < layer; i++) {

                if(destroyedCount >= blocksBrokenPerTick){
                    break;
                }

                BlockPos pos = new BlockPos(laser.getX() - i, topMost, laser.getZ() - layer);
                destroyedCount += destroyBlockAtPos(l, pos);
            }

            for (int i = -layer; i < layer; i++) {

                if(destroyedCount >= blocksBrokenPerTick){
                    break;
                }

                BlockPos pos = new BlockPos(laser.getX() - layer, topMost, laser.getZ() + i);
                destroyedCount += destroyBlockAtPos(l, pos);
            }

            for (int i = -layer; i < layer; i++) {

                if(destroyedCount >= blocksBrokenPerTick){
                    break;
                }

                BlockPos pos = new BlockPos(laser.getX() + i, topMost, laser.getZ() + layer);
                destroyedCount += destroyBlockAtPos(l, pos);
            }

            for (int i = -layer; i < layer; i++) {

                if(destroyedCount >= blocksBrokenPerTick){
                    break;
                }

                BlockPos pos = new BlockPos(laser.getX() + layer, topMost, laser.getZ() - i);
                destroyedCount += destroyBlockAtPos(l, pos);
            }
        }
    }

    public static void destroyCircle(ServerLevel level, BlockPos laser){
        for(int i = -radius; i < radius +1; i++){
            for(int j = -radius; j < radius +1; j++){
                if(i * i + j * j < radius * radius){

                    double weight = (chance * (1 - Math.sqrt((i * i + j * j) / (double)(radius * radius))));
                    System.out.println((i * i + j * j) / (double)(radius * radius));
                    if(level.getRandom().nextDouble() < weight){
                        int x = laser.getX() + i;
                        int z = laser.getZ() + j;
                        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) - 1;
                        if(!(y < level.getHeight(Heightmap.Types.MOTION_BLOCKING, laser.getX() , laser.getZ()) - 1)){
                            BlockPos destroyPos = new BlockPos(x,y,z);
                            destroyBlockAtPos(level, destroyPos);
                        }
                    }
                }
            }
        }
    }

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

    public static void doParticles(ServerLevel level, BlockPos laser){
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, laser.getX(), laser.getZ()) + 1;
        double radius = 4.0f * OrbitalLaserUtils.radius / 8.0f;
        double angle = level.getRandom().nextDouble() * 2 * Math.PI;
        double x = Math.sin(angle) * radius + laser.getX();
        double z = Math.cos(angle) * radius + laser.getZ();

        List<ServerPlayer> allPlayers = level.getServer().getPlayerList().getPlayers();
        for(ServerPlayer p : allPlayers){
            level.sendParticles(p, ModParticles.LONG_LASER_PARTICLE.get(),true, x, y, z, 1, 0, 0, 0, 0);
        }
    }

    public static void laserEntities(ServerLevel level, BlockPos laser, int topMost){
        AABB damageArea = new AABB(laser.getX() - radius, topMost - 1, laser.getZ() - radius, laser.getX() + radius, 1024, laser.getZ() + radius);
        List<Entity> nearbyEntities = level.getEntities(null, damageArea);
        for(Entity entity : nearbyEntities){
            if(entity instanceof LivingEntity e){
                Holder<DamageType> laserDamage = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.ON_FIRE);
                DamageSource damageSource = new DamageSource(laserDamage);
                float damage = 2.0f;

                if(e.hurt(damageSource, damage)){
                    e.invulnerableTime = 15;
                    level.sendParticles(ParticleTypes.LAVA, e.getX(), e.getY(), e.getZ(),2, 0.0, 0.0, 0.0, 1);
                }
            }
        }
    }
}

