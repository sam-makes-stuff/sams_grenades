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

public class LongLaserParticleOptions implements ParticleOptions {
    public static ParticleType<LongLaserParticleOptions> TYPE;

    // --- Custom Data Fields ---
    public final int lifetime;
    public final float speed;
    // --- Constructor ---
    public LongLaserParticleOptions(int lifetime, float speed) {
        this.lifetime = lifetime;
        this.speed = speed;
    }
    public static Codec<LongLaserParticleOptions> codec(ParticleType<LongLaserParticleOptions> type) {
        // This is needed if you want to set the static TYPE field, though it's usually set during registration.
        // CustomParticleOptions.TYPE = type; // Optional: ensure TYPE is set if needed elsewhere.
        return RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("lifetime").forGetter(o -> o.lifetime),
                Codec.FLOAT.fieldOf("speed").forGetter(o -> o.speed)
        ).apply(instance, LongLaserParticleOptions::new));
    }


    // --- Deserializer for Network and Commands ---
    public static final Deserializer<LongLaserParticleOptions> DESERIALIZER = new Deserializer<LongLaserParticleOptions>() {
        @Override
        public LongLaserParticleOptions fromCommand(ParticleType<LongLaserParticleOptions> particleTypeIn, StringReader reader) throws CommandSyntaxException {
            reader.expect(' '); int lifetime = reader.readInt();
            reader.expect(' '); float speed = reader.readFloat();
            return new LongLaserParticleOptions(lifetime, speed);
        }

        @Override
        public LongLaserParticleOptions fromNetwork(ParticleType<LongLaserParticleOptions> particleTypeIn, FriendlyByteBuf buffer) {
            int lifetime = buffer.readVarInt();
            float speed = buffer.readFloat();
            return new LongLaserParticleOptions(lifetime, speed);
        }
    };

    // --- ParticleOptions Interface Methods ---
    @Override
    public ParticleType<?> getType() {
        if (LongLaserParticleOptions.TYPE == null) {
            throw new IllegalStateException("CustomParticleOptions.TYPE has not been initialized! This must be set during ParticleType registration.");
        }
        return LongLaserParticleOptions.TYPE;
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.lifetime); // Use writeVarInt
        buffer.writeFloat(this.speed);
        // Write other parameters
    }

    @Override
    public String writeToString() {
        // Used for commands like /particle, and for display/logging.
        // Format: "modid:particle_name param1 param2 param3 ..."
        return String.format(Locale.ROOT, "%s %d %.2f",
                ForgeRegistries.PARTICLE_TYPES.getKey(this.getType()), // Gets "yourmodid:particle_name"
                this.lifetime, this.speed);
    }
}