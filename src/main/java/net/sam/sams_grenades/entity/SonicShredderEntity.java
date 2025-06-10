package net.sam.sams_grenades.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.sam.sams_grenades.item.ModItems;
import net.sam.sams_grenades.networking.ModPackets;
import net.sam.sams_grenades.networking.packet.S2CFlashbangPacket;
import net.sam.sams_grenades.particle.ModParticles;
import net.sam.sams_grenades.particle.RingParticleOptions;
import net.sam.sams_grenades.particle.SonicShredderParticleOptions;
import net.sam.sams_grenades.sound.ModSounds;
import net.sam.sams_grenades.util.MiscUtils;
import net.sam.sams_grenades.util.OrbitalLaserUtils;

import java.util.List;

public class SonicShredderEntity extends ThrowableItemProjectile{

    public static int maxBlasts = 3;
    public static int timeBetweenBlasts = 50;
    public static int tunnelRadius = 3;
    public static int initialDelay = 60;
    public static int initialBeatDelay = 35;
    public static int maxTimeout = 600;

    public boolean activated = false;
    public int duration = 0;
    public int blasts = 0;
    public int beats = 0;
    public int timeout = 0;

    public double finalXVel = 0;
    public double finalYVel = 0;
    public double finalZVel = 0;

    public SonicShredderEntity(EntityType<? extends ThrowableItemProjectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.setNoGravity(true);
    }

    public SonicShredderEntity(Level pLevel) {

        super(ModEntities.SONIC_SHREDDER.get(), pLevel);
    }

    public SonicShredderEntity(Level pLevel, LivingEntity livingEntity) {
        super(ModEntities.SONIC_SHREDDER.get(), livingEntity, pLevel);
        this.setNoGravity(true);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.SONIC_SHREDDER.get();
    }

    @Override
    public void tick(){
        super.tick();
        if(this.level() instanceof ServerLevel level){

            timeout++;
            if(timeout > maxTimeout){
                this.discard();
            }
            this.setDeltaMovement(this.getDeltaMovement().scale(1.0/0.99));
            if(this.activated){
                this.setDeltaMovement(Vec3.ZERO);
                exhaustParticle((float) this.finalXVel, (float) this.finalYVel, (float) this.finalZVel);
                if(duration >= blasts * timeBetweenBlasts + initialDelay){
                    blast();
                }
                if(duration >= beats * timeBetweenBlasts + initialBeatDelay){
                    beat();
                }
                duration++;
            }

            if(blasts >= maxBlasts){
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GHAST_DEATH, SoundSource.PLAYERS, 2.0F, 0.5F );
                this.discard();
            }
        }
    }

    public void exhaustParticle(float x, float y, float z){
        if(this.level() instanceof ServerLevel serverLevel){
            double speed = 0.1;
            SonicShredderParticleOptions options = new SonicShredderParticleOptions(-x * speed,-y * speed,-z * speed);
            serverLevel.sendParticles(options,this.getX(), this.getY(), this.getZ(), 5, 0.05,0.05,0.05,0);
        }
    }

    public int getUseDuration(ItemStack pStack) {
        return 72000;
    }

    @Override
    protected void onHitBlock(BlockHitResult result){
        super.onHitBlock(result);
        Vec3 vec3 = result.getLocation().subtract(this.getX(), this.getY(), this.getZ());
        this.setDeltaMovement(vec3);
        Vec3 vec31 = vec3.normalize().scale((double)0.05F);
        this.setPosRaw(this.getX() - vec31.x, this.getY() - vec31.y, this.getZ() - vec31.z);
        this.hasImpulse = false;
        this.activated = true;
        Vec3 lastVel = this.getDeltaMovement().normalize();
        this.finalXVel = lastVel.x;
        this.finalYVel = lastVel.y;
        this.finalZVel = lastVel.z;
    }

    public void blast(){
        blasts++;
        Vec3 finalVel = new Vec3(finalXVel,finalYVel,finalZVel);
        if(this.level() instanceof ServerLevel serverLevel){
            BlockHitResult hitResult = this.level().clip(new ClipContext(
                    this.position(),
                    this.position().add(finalVel.scale(30)),
                    ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.WATER,
                    this
            ));
            if(hitResult.getType() != HitResult.Type.MISS){
                BlockPos hitPos = hitResult.getBlockPos();
                this.level().playSound(null, hitPos.getX(), hitPos.getY(), hitPos.getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 2.0F, 1.0F );

                for(int i = -tunnelRadius; i <= tunnelRadius; i++){
                    for(int j = -tunnelRadius; j <= tunnelRadius; j++){
                        for(int k = -tunnelRadius; k <= tunnelRadius; k++){
                            BlockPos destroyPos = hitPos.offset(i,j,k);
                            double relX = hitPos.getX() - destroyPos.getX();
                            double relY = hitPos.getY() - destroyPos.getY();
                            double relZ = hitPos.getZ() - destroyPos.getZ();
                            double distSquared = (relX * relX) + (relY * relY) + (relZ * relZ);
                            if(distSquared <= tunnelRadius * tunnelRadius){
                                serverLevel.destroyBlock(destroyPos, true);
                                float rand = serverLevel.random.nextFloat();
                                if(rand < 0.3f){
                                    serverLevel.sendParticles(ParticleTypes.SCULK_SOUL, destroyPos.getX(), destroyPos.getY(), destroyPos.getZ(), 1, 0.0, 0.0, 0.0, 0.3);
                                }
                            }
                        }
                    }
                }
            }

            List<LivingEntity> entities = MiscUtils.getLivingEntitiesInRange(this.blockPosition(), tunnelRadius + 1, serverLevel);
            for(LivingEntity e : entities){
                DamageSource damageSource = serverLevel.damageSources().sonicBoom(this.getOwner());
                float damage = 20.0f;
                e.hurt(damageSource, damage);
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        pCompound.putBoolean("activated", this.activated);
        pCompound.putInt("blasts", this.blasts);
        pCompound.putInt("beats", this.beats);
        pCompound.putInt("timeout", this.timeout);
        pCompound.putInt("duration", this.duration);
        pCompound.putDouble("finalXVel", this.finalXVel);
        pCompound.putDouble("finalYVel", this.finalYVel);
        pCompound.putDouble("finalZVel", this.finalZVel);

    }

    @Override
    public void readAdditionalSaveData(CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        this.activated = pCompound.getBoolean("activated");
        this.blasts = pCompound.getInt("blasts");
        this.beats = pCompound.getInt("beats");
        this.timeout = pCompound.getInt("timeout");
        this.duration = pCompound.getInt("duration");
        this.finalXVel = pCompound.getDouble("finalXVel");
        this.finalYVel = pCompound.getDouble("finalYVel");
        this.finalZVel = pCompound.getDouble("finalZVel");
    }

    public void beat(){
        beats++;
        Vec3 finalVel = new Vec3(finalXVel,finalYVel,finalZVel);
        if(this.level() instanceof ServerLevel serverLevel){
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 2.0F, 1.0F );
            BlockHitResult hitResult = this.level().clip(new ClipContext(
                    this.position(),
                    this.position().add(finalVel.scale(999)),
                    ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.WATER,
                    this
            ));
            if(hitResult.getType() != HitResult.Type.MISS){
                BlockPos hitPos = hitResult.getBlockPos();
                double dist = this.position().subtract(new Vec3(hitPos.getX(), hitPos.getY(), hitPos.getZ())).length();
                double distBetweenParticle = 0.5;
                Vec3 towards = (this.position().subtract(new Vec3(hitPos.getX(), hitPos.getY(), hitPos.getZ()))).normalize();
                int particles = (int)(dist / distBetweenParticle);
                for(int i = 0; i <= particles; i++){
                    Vec3 summonPos = this.position().add(towards.scale(-i * distBetweenParticle));
                    serverLevel.sendParticles(ParticleTypes.SONIC_BOOM, summonPos.x, summonPos.y, summonPos.z, 1, 0, 0 ,0, 0);
                }
            }
        }
    }
}