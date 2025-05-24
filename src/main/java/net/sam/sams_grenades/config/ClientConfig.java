package net.sam.sams_grenades.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class ClientConfig {

    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    static {
        BUILDER.push("Config for Sam's Grenades");

        //Define configs

        BUILDER.pop();
        SPEC = BUILDER.build();
    }

}
