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

public class SonicShredderParticleOptions implements ParticleOptions {
    public static ParticleType<SonicShredderParticleOptions> TYPE;

    // --- Custom Data Fields ---
    public final double velX;
    public final double velY;
    public final double velZ;
    // --- Constructor ---
    public SonicShredderParticleOptions(double velX, double velY, double velZ) {
        this.velX = velX;
        this.velY = velY;
        this.velZ = velZ;
    }
    public static Codec<SonicShredderParticleOptions> codec(ParticleType<SonicShredderParticleOptions> type) {
        return RecordCodecBuilder.create(instance -> instance.group(
                Codec.DOUBLE.fieldOf("velX").forGetter(o -> o.velX),
                Codec.DOUBLE.fieldOf("velY").forGetter(o -> o.velY),
                Codec.DOUBLE.fieldOf("velZ").forGetter(o -> o.velZ)
        ).apply(instance, SonicShredderParticleOptions::new));
    }


    // --- Deserializer for Network and Commands ---
    public static final Deserializer<SonicShredderParticleOptions> DESERIALIZER = new Deserializer<SonicShredderParticleOptions>() {
        @Override
        public SonicShredderParticleOptions fromCommand(ParticleType<SonicShredderParticleOptions> particleTypeIn, StringReader reader) throws CommandSyntaxException {
            reader.expect(' '); double velX = reader.readDouble();
            reader.expect(' '); double velY = reader.readDouble();
            reader.expect(' '); double velZ = reader.readDouble();
            return new SonicShredderParticleOptions(velX, velY, velZ);
        }

        @Override
        public SonicShredderParticleOptions fromNetwork(ParticleType<SonicShredderParticleOptions> particleTypeIn, FriendlyByteBuf buffer) {
            double velX = buffer.readDouble();
            double velY = buffer.readDouble();
            double velZ = buffer.readDouble();
            return new SonicShredderParticleOptions(velX, velY, velZ);
        }
    };

    // --- ParticleOptions Interface Methods ---
    @Override
    public ParticleType<?> getType() {
        if (SonicShredderParticleOptions.TYPE == null) {
            throw new IllegalStateException("SonicShredderParticleOptions.TYPE has not been initialized! This must be set during ParticleType registration.");
        }
        return SonicShredderParticleOptions.TYPE;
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