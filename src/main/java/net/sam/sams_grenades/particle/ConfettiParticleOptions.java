package net.sam.sams_grenades.particle;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Locale;

public class ConfettiParticleOptions implements ParticleOptions {
    public static ParticleType<ConfettiParticleOptions> TYPE;

    // --- Custom Data Fields ---
    public final double velX;
    public final double velY;
    public final double velZ;
    // --- Constructor ---
    public ConfettiParticleOptions(double velX, double velY, double velZ) {
        this.velX = velX;
        this.velY = velY;
        this.velZ = velZ;
    }
    public static Codec<ConfettiParticleOptions> codec(ParticleType<ConfettiParticleOptions> type) {
        return RecordCodecBuilder.create(instance -> instance.group(
                Codec.DOUBLE.fieldOf("velX").forGetter(o -> o.velX),
                Codec.DOUBLE.fieldOf("velY").forGetter(o -> o.velY),
                Codec.DOUBLE.fieldOf("velZ").forGetter(o -> o.velZ)
        ).apply(instance, ConfettiParticleOptions::new));
    }


    // --- Deserializer for Network and Commands ---
    public static final Deserializer<ConfettiParticleOptions> DESERIALIZER = new Deserializer<ConfettiParticleOptions>() {
        @Override
        public ConfettiParticleOptions fromCommand(ParticleType<ConfettiParticleOptions> particleTypeIn, StringReader reader) throws CommandSyntaxException {
            reader.expect(' '); double velX = reader.readDouble();
            reader.expect(' '); double velY = reader.readDouble();
            reader.expect(' '); double velZ = reader.readDouble();
            return new ConfettiParticleOptions(velX, velY, velZ);
        }

        @Override
        public ConfettiParticleOptions fromNetwork(ParticleType<ConfettiParticleOptions> particleTypeIn, FriendlyByteBuf buffer) {
            double velX = buffer.readDouble();
            double velY = buffer.readDouble();
            double velZ = buffer.readDouble();
            return new ConfettiParticleOptions(velX, velY, velZ);
        }
    };

    // --- ParticleOptions Interface Methods ---
    @Override
    public ParticleType<?> getType() {
        if (ConfettiParticleOptions.TYPE == null) {
            throw new IllegalStateException("ConfettiParticleOptions.TYPE has not been initialized! This must be set during ParticleType registration.");
        }
        return ConfettiParticleOptions.TYPE;
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeDouble(this.velX);
        buffer.writeDouble(this.velY);
        buffer.writeDouble(this.velZ);
    }

    @Override
    public String writeToString() {
        return String.format(Locale.ROOT, "%s %.2f %.2f %.2f",
                ForgeRegistries.PARTICLE_TYPES.getKey(this.getType()),
                this.velX, this.velY, this.velZ);
    }
}