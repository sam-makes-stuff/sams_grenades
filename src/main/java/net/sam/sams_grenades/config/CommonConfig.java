package net.sam.sams_grenades.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class CommonConfig {

    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

//    public static final ForgeConfigSpec.ConfigValue<String> AIRDROP_CHEST_1_LOOTPOOL;
//    public static final ForgeConfigSpec.ConfigValue<String> AIRDROP_CHEST_2_LOOTPOOL;
//    public static final ForgeConfigSpec.ConfigValue<String> AIRDROP_CHEST_3_LOOTPOOL;
//    public static final ForgeConfigSpec.ConfigValue<String> AIRDROP_CHEST_4_LOOTPOOL;

    static {
        BUILDER.push("Common config for Sam's Grenades");

//        AIRDROP_CHEST_1_LOOTPOOL = BUILDER.comment("Lootpool to use for first chest in the airdrop").define("Chest 1 Lootpool", "minecraft:chests/abandoned_mineshaft");
//        AIRDROP_CHEST_2_LOOTPOOL = BUILDER.comment("Lootpool to use for second chest in the airdrop").define("Chest 2 Lootpool", "minecraft:chests/abandoned_mineshaft");
//        AIRDROP_CHEST_3_LOOTPOOL = BUILDER.comment("Lootpool to use for third chest in the airdrop").define("Chest 3 Lootpool", "minecraft:chests/abandoned_mineshaft");
//        AIRDROP_CHEST_4_LOOTPOOL = BUILDER.comment("Lootpool to use for fourth chest in the airdrop").define("Chest 4 Lootpool", "minecraft:chests/abandoned_mineshaft");

        BUILDER.pop();
        SPEC = BUILDER.build();
    }

}
