package net.sam.sams_grenades;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;

public class ModDamageTypes {
    public static final ResourceKey<DamageType> LASER_BEAM =
            ResourceKey.create(
                    Registries.DAMAGE_TYPE,
                    new ResourceLocation(SamsGrenades.MOD_ID, "laser_beam")
            );
}