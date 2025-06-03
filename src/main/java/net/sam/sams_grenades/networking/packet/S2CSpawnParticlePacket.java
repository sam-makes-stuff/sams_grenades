package net.sam.sams_grenades.networking.packet;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.sam.sams_grenades.SamsGrenades;
import net.sam.sams_grenades.particle.ModParticles;
import net.sam.sams_grenades.particle.RingParticle;

import java.util.function.Supplier;

public class S2CSpawnParticlePacket {

    private final ResourceLocation id;
    private final double x;
    private final double y;
    private final double z;
    private final double vx;
    private final double vy;
    private final double vz;
    private final float yaw;
    private final float pitch;
    private final float roll;
    private final int lifetime;
    private final float quadSize;

    public S2CSpawnParticlePacket(ResourceLocation id, double x, double y, double z, double vx, double vy, double vz, float yaw, float pitch, float roll, int lifetime, float quadSize) {

        this.id = id;
        this.x = x;
        this.y = y;
        this.z = z;
        this.vx = vx;
        this.vy = vy;
        this.vz = vz;
        this.yaw = yaw;
        this.pitch = pitch;
        this.roll = roll;
        this.lifetime = lifetime;
        this.quadSize = quadSize;

    }

    public static void encode(S2CSpawnParticlePacket pkt, FriendlyByteBuf buf) {
        buf.writeResourceLocation(pkt.id);
        buf.writeDouble(pkt.x);
        buf.writeDouble(pkt.y);
        buf.writeDouble(pkt.z);
        buf.writeDouble(pkt.vx);
        buf.writeDouble(pkt.vy);
        buf.writeDouble(pkt.vz);
        buf.writeFloat(pkt.yaw);
        buf.writeFloat(pkt.pitch);
        buf.writeFloat(pkt.roll);
        buf.writeInt(pkt.lifetime);
        buf.writeFloat(pkt.quadSize);
    }

    public static S2CSpawnParticlePacket decode(FriendlyByteBuf buf) {
        return new S2CSpawnParticlePacket(
                buf.readResourceLocation(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readInt(),
                buf.readFloat());
    }

    public static void handle(S2CSpawnParticlePacket pkt, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                    spawnParticle(pkt)
            );
        });
        ctx.get().setPacketHandled(true);
    }

    public static void spawnParticle(S2CSpawnParticlePacket pkt){
        ResourceLocation id = pkt.id;
        double x = pkt.x;
        double y = pkt.y;
        double z = pkt.z;
        double vx = pkt.vx;
        double vy = pkt.vy;
        double vz = pkt.vz;
        float yaw = pkt.yaw;
        float pitch = pkt.pitch;
        float roll = pkt.roll;
        int lifetime = pkt.lifetime;
        float quadSize = pkt.quadSize;
    }

}
