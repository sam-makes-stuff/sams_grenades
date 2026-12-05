package net.sam.sams_grenades.config;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionSerializer;
import net.sam.sams_grenades.SamsGrenades;

/**
 * Recipe condition that passes only while fantasy grenades are enabled in the common config.
 * Usage in a recipe JSON: "conditions": [{ "type": "sams_grenades:fantasy_grenades_enabled" }]
 */
public final class FantasyGrenadesEnabledCondition implements ICondition {

    public static final FantasyGrenadesEnabledCondition INSTANCE = new FantasyGrenadesEnabledCondition();
    private static final ResourceLocation NAME = new ResourceLocation(SamsGrenades.MOD_ID, "fantasy_grenades_enabled");

    private FantasyGrenadesEnabledCondition() {}

    @Override
    public ResourceLocation getID() {
        return NAME;
    }

    @Override
    public boolean test(IContext context) {
        return CommonConfig.ENABLE_FANTASY_GRENADES.get();
    }

    @Override
    public String toString() {
        return NAME.toString();
    }

    public static final class Serializer implements IConditionSerializer<FantasyGrenadesEnabledCondition> {

        public static final Serializer INSTANCE = new Serializer();

        @Override
        public void write(JsonObject json, FantasyGrenadesEnabledCondition value) {}

        @Override
        public FantasyGrenadesEnabledCondition read(JsonObject json) {
            return FantasyGrenadesEnabledCondition.INSTANCE;
        }

        @Override
        public ResourceLocation getID() {
            return NAME;
        }
    }
}
