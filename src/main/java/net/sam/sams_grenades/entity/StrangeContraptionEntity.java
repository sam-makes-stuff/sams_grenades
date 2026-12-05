package net.sam.sams_grenades.entity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.sam.sams_grenades.item.ModItems;
import net.sam.sams_grenades.networking.ModPackets;
import net.sam.sams_grenades.networking.packet.S2CScreenShakePacket;
import net.sam.sams_grenades.particle.LongLaserParticleOptions;
import net.sam.sams_grenades.particle.ModParticles;
import net.sam.sams_grenades.particle.RingParticleOptions;
import net.sam.sams_grenades.sound.ModSounds;
import net.sam.sams_grenades.util.OrbitalLaserUtils;

import org.jetbrains.annotations.Nullable;

import java.util.List;

public class StrangeContraptionEntity extends ThrowableItemProjectile{
    public static double ringHeight = 60.0;
    public static double ringSpacing = 40.0;
    public static int maxChargeTime = 20 * 7;
    public int chargeTime = 0;
    public static int maxDuration = 5 * 20;
    public int duration = 0;
    public boolean activated = false;
    public boolean blasting = false;

    public boolean firstRing = false;
    public boolean secondRing = false;
    public boolean thirdRing = false;
    public static int radius = 24;
    public static final double chance = 0.5;

    public Holder<DamageType> laserDamage;

    public int summonedX;
    public int summonedY;
    public int summonedZ;

    public StrangeContraptionEntity(EntityType<? extends ThrowableItemProjectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.setNoGravity(true);
        laserDamage = this.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.ON_FIRE);
    }

    public StrangeContraptionEntity(Level pLevel) {

        super(ModEntities.STRANGE_CONTRAPTION.get(), pLevel);
    }

    public StrangeContraptionEntity(Level pLevel, LivingEntity livingEntity) {
        super(ModEntities.STRANGE_CONTRAPTION.get(), livingEntity, pLevel);
        this.setNoGravity(true);
        laserDamage = this.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.ON_FIRE);
    }

    @Override
    protected Item getDefaultItem() {

        return ModItems.STRANGE_CONTRAPTION.get();
    }

    @Override
    public void tick(){
        super.tick();
        if(this.level() instanceof ServerLevel serverLevel){
            this.setDeltaMovement(this.getDeltaMovement().scale(1.0/0.99));
            if(this.activated){
                this.setDeltaMovement(Vec3.ZERO);
                this.hasImpulse = false;
                this.chargeTime += 1;

                double speed = serverLevel.getGameTime() * 0.5;
                float red = 1.0f;
                float green = 0.65f * (float)((Math.sin(speed)) * (Math.sin(speed)));
                float blue = 0.0f;
                DustParticleOptions dust = new DustParticleOptions(new Vec3(red, green, blue).toVector3f(), 2.0f);
                List<ServerPlayer> allPlayers = serverLevel.getServer().getPlayerList().getPlayers();
                for(ServerPlayer p : allPlayers){
                    serverLevel.sendParticles(p, dust, true, this.getX(), this.getY(), this.getZ(), 25, 0.2 , 10, 0.2, 1);
                }

            }
            if(this.chargeTime >= maxChargeTime && activated){

                OrbitalLaserUtils.summonOrbitalLaser(serverLevel, this.position());
                this.summonedX = this.getBlockX();
                this.summonedY = this.getBlockY();
                this.summonedZ = this.getBlockZ();
                this.activated = false;
                this.blasting = true;
                this.setInvisible(true);
                serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.LASER.get(), SoundSource.PLAYERS, 64.0f, 1.0f);

            }
            if(this.blasting){
                this.duration += 1;
                doParticles();

                BlockPos posCenter = new BlockPos(this.getBlockX(), serverLevel.getHeight(Heightmap.Types.MOTION_BLOCKING, this.getBlockX(), this.getBlockZ()) - 1, this.getBlockZ());
                //destroyCircle(serverLevel, posCenter);
                destroyCircleLostCitiesCompat(serverLevel, posCenter);
                shakeNearby();
                damageNearby(posCenter.getY());

                if(this.duration >= maxDuration){
                    Vec3 pos = new Vec3(this.summonedX, this.summonedY, this.summonedZ);
                    OrbitalLaserUtils.removeOrbitalLaser(serverLevel, pos);
                    this.discard();
                }
            }

            if(this.chargeTime >= 20 && !firstRing){
                this.firstRing = true;
                spawnRing(320.0f, maxChargeTime - 20 + maxDuration, -0.03f, ringHeight + ringSpacing * 2);
                //serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.CHARGE_2.get(), SoundSource.PLAYERS, 64.0f, 1.3f);
                playSoundAllY(serverLevel, this.getX(), this.getZ(), ModSounds.CHARGE_2.get(), SoundSource.PLAYERS, 64.0f, 1.3f);
            }

            if(this.chargeTime >= 60 && !secondRing){
                this.secondRing = true;
                spawnRing(192.0f, maxChargeTime - 60 + maxDuration, -0.09f, ringHeight + ringSpacing);
                //serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.CHARGE_2.get(), SoundSource.PLAYERS, 64.0f, 1.3f);
                playSoundAllY(serverLevel, this.getX(), this.getZ(), ModSounds.CHARGE_2.get(), SoundSource.PLAYERS, 64.0f, 1.3f);
            }

            if(this.chargeTime >= 100 && !thirdRing){
                this.thirdRing = true;
                spawnRing(64.0f, maxChargeTime - 100 + maxDuration, -0.18f, ringHeight);
                //serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.CHARGE_2.get(), SoundSource.PLAYERS, 64.0f, 1.3f);
                playSoundAllY(serverLevel, this.getX(), this.getZ(), ModSounds.CHARGE_2.get(), SoundSource.PLAYERS, 64.0f, 1.3f);
            }
        }
    }

    public void playSoundAllY(ServerLevel serverLevel, double x, double z, SoundEvent sound, SoundSource source, float volume, float pitch){
        int topY = serverLevel.getMaxBuildHeight();
        int minY = serverLevel.getMinBuildHeight();
        for (int y = topY - 1; y >= minY; y--) {
            serverLevel.playSound(null, x,y,z,sound,source,volume,pitch);
        }
    }


    public void spawnRing(float quadSize, int lifeTime, float rotSpeed, double yOffset){
        if(this.level() instanceof ServerLevel level){
            RingParticleOptions options = new RingParticleOptions(quadSize, lifeTime,rotSpeed);
            List<ServerPlayer> players = level.players();
            for(ServerPlayer p : players){
                level.sendParticles(p, options, true,this.getX(), this.getY() + yOffset, this.getZ(), 1, 0,0,0,0);
            }
        }
    }

    public void doParticles(){
        if(this.level() instanceof ServerLevel level){
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, this.getBlockX(), this.getBlockZ()) + 1;
            double radius = 4.0f * this.radius / 8.0f;
            double angle = level.getRandom().nextDouble() * 2 * Math.PI;
            double x = Math.sin(angle) * radius + this.getBlockX();
            double z = Math.cos(angle) * radius + this.getBlockZ();

            List<ServerPlayer> allPlayers = level.getServer().getPlayerList().getPlayers();
            int lifeTime = maxDuration - duration;
            LongLaserParticleOptions options = new LongLaserParticleOptions(lifeTime,3);
            for(ServerPlayer p : allPlayers){
                level.sendParticles(p, options,true, x, y, z, 1, 0, 0, 0, 0);
                level.sendParticles(p, ModParticles.SMOKE_GRENADE_SMOKE_PARTICLE.get(), true, x, y, z, 10, 0, 0, 0, 0.3);
            }
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result){
        super.onHitBlock(result);
        this.activated = true;
        this.setDeltaMovement(Vec3.ZERO);
        this.hasImpulse = false;
    }

    @Override
    public void push(double x, double y, double z) {
        if (!activated) {
            super.push(x, y, z);
        }
    }

    public static void destroyCircle(ServerLevel level, BlockPos laser){
        for(int i = -radius; i < radius +1; i++){
            for(int j = -radius; j < radius +1; j++){
                if(i * i + j * j < radius * radius){

                    double weight = (chance * (1 - Math.sqrt((i * i + j * j) / (double)(radius * radius))));
                    if(level.getRandom().nextDouble() < weight){
                        int x = laser.getX() + i;
                        int z = laser.getZ() + j;
                        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
                        //BlockPos testpos = new BlockPos(laser.getX(),level.getHeight(Heightmap.Types.MOTION_BLOCKING, laser.getX(),  laser.getZ()) - 1,  laser.getZ());
                        //if(!(y < level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, laser.getX() , laser.getZ()) - 1)){
                        BlockPos destroyPos = new BlockPos(x,y,z);
                        String testmessage = level.getBlockState(destroyPos).getBlock().toString();
                        List<ServerPlayer> players = level.players();
                        for(ServerPlayer p : players){
                            p.displayClientMessage(Component.literal(testmessage).withStyle(ChatFormatting.RED), true);
                        }
                        destroyBlockAtPos(level, destroyPos);
                       // }
                    }
                }
            }
        }
    }

    public static void destroyCircleLostCitiesCompat(ServerLevel level, BlockPos laser){
        for(int i = -radius; i < radius +1; i++){
            for(int j = -radius; j < radius +1; j++){
                if(i * i + j * j < radius * radius){

                    double weight = (chance * (1 - Math.sqrt((i * i + j * j) / (double)(radius * radius))));
                    if(level.getRandom().nextDouble() < weight){
                        int x = laser.getX() + i;
                        int z = laser.getZ() + j;
                        BlockPos destroyPos = findHighestBlock(level, x,z);
                        if(destroyPos == null){
                            continue; // column is entirely air, nothing to destroy
                        }
                        BlockPos centerTop = findHighestBlock(level, laser.getX(), laser.getZ());
                        int centerY = centerTop != null ? centerTop.getY() : level.getMinBuildHeight();
                        if(!(destroyPos.getY() < centerY)){
                            destroyBlockAtPos(level, destroyPos);
                        }
                    }
                }
            }
        }
    }

    /**
     * Scans down from the build limit for the first non-air block in the column.
     * Returns null if the column is entirely air (e.g. over the void, or an unloaded chunk on the client).
     */
    @Nullable
    public static BlockPos findHighestBlock(Level level, int x, int z) {
        int topY = level.getMaxBuildHeight();
        int minY = level.getMinBuildHeight();

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int y = topY - 1; y >= minY; y--) {
            pos.set(x, y, z);
            BlockState state = level.getBlockState(pos);
            if (!state.isAir()) {
                return pos.immutable();
            }
        }
        return null;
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
                l.sendParticles(ParticleTypes.LAVA, pos.getX(), pos.getY(), pos.getZ(),1, 0.5, 0.5, 0.0, 1);
            }
            return 1;
        }else{
            return 0;
        }
    }

    public void shakeNearby(){
        if(this.level() instanceof ServerLevel level){

            List<ServerPlayer> players = level.getServer().getPlayerList().getPlayers();
            for(ServerPlayer p : players){
                double xRel = p.getX() - this.getBlockX();
                double zRel = p.getZ() - this.getBlockZ();
                double dist = Math.sqrt(xRel * xRel + zRel * zRel);
                if(dist <= radius){
                    int intensity = 10;
                    ModPackets.sendToPlayer(p, new S2CScreenShakePacket(intensity, 1));
                }else{
                    int intensity = (int)(10 - ((dist - radius) * 0.5));
                    if(intensity > 0){
                        ModPackets.sendToPlayer(p, new S2CScreenShakePacket(intensity, 1));
                    }
                }
            }

        }
    }

    public void damageNearby(int midPos){
        if(this.level() instanceof ServerLevel level){
            AABB box = new AABB(this.getX() - radius, midPos, this.getZ() - radius, this.getX() + radius, 1000, this.getZ() + radius);
            System.out.println(box);
            List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, box);
            for(LivingEntity e : entities){
                double xRel = e.getX() - this.getBlockX();
                double zRel = e.getZ() - this.getBlockZ();
                if(xRel * xRel + zRel * zRel <= radius * radius){
                    DamageSource damageSource = new DamageSource(laserDamage, this.getOwner());
                    float damage = 4.0f;
                    if(e.hurt(damageSource, damage)){
                        e.invulnerableTime = 15;
                        e.setSecondsOnFire(5);
                        level.sendParticles(ParticleTypes.LAVA, e.getX(), e.getY(), e.getZ(),1, 0.0, 0.0, 0.0, 1);
                    }
                }
            }
        }
    }


    @Override
    public void addAdditionalSaveData(CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);

        pCompound.putInt("duration", this.duration);
        pCompound.putInt("chargeTime", this.chargeTime);
        pCompound.putBoolean("activated", this.activated);
        pCompound.putBoolean("blasting", this.blasting);
        pCompound.putBoolean("firstRing", this.firstRing);
        pCompound.putBoolean("secondRing", this.secondRing);
        pCompound.putBoolean("thirdRing", this.thirdRing);
        pCompound.putInt("summonedX", this.summonedX);
        pCompound.putInt("summonedY", this.summonedY);
        pCompound.putInt("summonedZ", this.summonedZ);

    }

    @Override
    public void readAdditionalSaveData(CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        this.duration = pCompound.getInt("duration");
        this.chargeTime = pCompound.getInt("chargeTime");
        this.activated = pCompound.getBoolean("activated");
        this.blasting = pCompound.getBoolean("blasting");
        this.firstRing = pCompound.getBoolean("firstRing");
        this.secondRing = pCompound.getBoolean("secondRing");
        this.thirdRing = pCompound.getBoolean("thirdRing");
        this.summonedX = pCompound.getInt("summonedX");
        this.summonedY = pCompound.getInt("summonedY");
        this.summonedZ = pCompound.getInt("summonedZ");

    }
}