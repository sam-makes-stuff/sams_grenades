package net.sam.sams_grenades.util;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.sam.sams_grenades.config.CommonConfig;

public class Airdrop {

    public static void triggerAirdrop(ServerLevel level, BlockPos center) {
        int spacing = 1; // how far apart the chests are
        BlockPos[] positions = new BlockPos[] {
                center.offset(spacing, 0, 0),
                center.offset(-spacing, 0, 0),
                center.offset(0, 0, spacing),
                center.offset(0, 0, -spacing),
        };

        level.setBlock(positions[0], Blocks.CHEST.defaultBlockState(), 3);
        if(level.getBlockEntity(positions[0]) instanceof ChestBlockEntity chest){
            chest.setLootTable(new ResourceLocation(CommonConfig.AIRDROP_CHEST_1_LOOTPOOL.get()),level.getRandom().nextLong());
        }

        level.setBlock(positions[1], Blocks.CHEST.defaultBlockState(), 3);
        if(level.getBlockEntity(positions[1]) instanceof ChestBlockEntity chest){
            chest.setLootTable(new ResourceLocation(CommonConfig.AIRDROP_CHEST_2_LOOTPOOL.get()),level.getRandom().nextLong());
        }

        level.setBlock(positions[2], Blocks.CHEST.defaultBlockState(), 3);
        if(level.getBlockEntity(positions[2]) instanceof ChestBlockEntity chest){
            chest.setLootTable(new ResourceLocation(CommonConfig.AIRDROP_CHEST_3_LOOTPOOL.get()),level.getRandom().nextLong());
        }

        level.setBlock(positions[3], Blocks.CHEST.defaultBlockState(), 3);
        if(level.getBlockEntity(positions[3]) instanceof ChestBlockEntity chest){
            chest.setLootTable(new ResourceLocation(CommonConfig.AIRDROP_CHEST_4_LOOTPOOL.get()),level.getRandom().nextLong());
        }



//        FallingBlockEntity fallingChest1 = FallingBlockEntity.fall(level, positions[0], Blocks.CHEST.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.EAST));
//        fallingChest1.time = 1;
//        fallingChest1.dropItem = false;
//        level.addFreshEntity(fallingChest1);
//        if(level.getBlockEntity(positions[0]) instanceof ChestBlockEntity chest){
//            chest.setLootTable(new ResourceLocation(CommonConfig.AIRDROP_CHEST_1_LOOTPOOL.get()),level.getRandom().nextLong());
//        }
//
//        FallingBlockEntity fallingChest2 = FallingBlockEntity.fall(level, positions[1], Blocks.CHEST.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.WEST));
//        fallingChest2.time = 1;
//        fallingChest2.dropItem = false;
//        level.addFreshEntity(fallingChest2);
//        if(level.getBlockEntity(positions[1]) instanceof ChestBlockEntity chest){
//            chest.setLootTable(new ResourceLocation(CommonConfig.AIRDROP_CHEST_1_LOOTPOOL.get()),level.getRandom().nextLong());
//        }
//
//        FallingBlockEntity fallingChest3 = FallingBlockEntity.fall(level, positions[2], Blocks.CHEST.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH));
//        fallingChest3.time = 1;
//        fallingChest3.dropItem = false;
//        level.addFreshEntity(fallingChest3);
//        if(level.getBlockEntity(positions[2]) instanceof ChestBlockEntity chest){
//            chest.setLootTable(new ResourceLocation(CommonConfig.AIRDROP_CHEST_1_LOOTPOOL.get()),level.getRandom().nextLong());
//        }
//
//        FallingBlockEntity fallingChest4 = FallingBlockEntity.fall(level, positions[3], Blocks.CHEST.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH));
//        fallingChest4.time = 1;
//        fallingChest4.dropItem = false;
//        level.addFreshEntity(fallingChest4);
//        if(level.getBlockEntity(positions[3]) instanceof ChestBlockEntity chest){
//            chest.setLootTable(new ResourceLocation(CommonConfig.AIRDROP_CHEST_1_LOOTPOOL.get()),level.getRandom().nextLong());
//        }

    }
}
