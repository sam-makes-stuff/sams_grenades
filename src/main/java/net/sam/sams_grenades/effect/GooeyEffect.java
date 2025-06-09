package net.sam.sams_grenades.effect;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.UUID;

public class GooeyEffect extends MobEffect {

    private static final UUID SPEED_MODIFIER_UUID = UUID.fromString("0773816b-cce1-4dde-8936-7fbf01c1099d");

    public GooeyEffect(MobEffectCategory pCategory, int pColor) {
        super(pCategory, pColor);
    }

    @Override
    public void applyEffectTick(LivingEntity pLivingEntity, int pAmplifier) {

        if(pLivingEntity == null){return;}
        AttributeInstance speed = pLivingEntity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.removeModifier(SPEED_MODIFIER_UUID);
            AttributeModifier modifier = new AttributeModifier(
                    SPEED_MODIFIER_UUID,
                    "temporary_speed_boost",
                    -0.6,
                    AttributeModifier.Operation.MULTIPLY_TOTAL // multiplies total value (e.g. 0.1 * (1 + 1.0) = 0.2)
            );
            speed.addPermanentModifier(modifier); // or addTransientModifier(modifier) for effect that doesn't persist between saves
        }
        super.applyEffectTick(pLivingEntity, pAmplifier);
    }

    @Override
    public boolean isDurationEffectTick(int pDuration, int pAmplifier) {
        return true;
    }

    public void removeAttributeModifiers(LivingEntity pLivingEntity, AttributeMap pAttributeMap, int pAmplifier) {
        super.removeAttributeModifiers(pLivingEntity, pAttributeMap, pAmplifier);
        AttributeInstance speedAttr = pLivingEntity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            speedAttr.removeModifier(SPEED_MODIFIER_UUID);
        }

    }
}
