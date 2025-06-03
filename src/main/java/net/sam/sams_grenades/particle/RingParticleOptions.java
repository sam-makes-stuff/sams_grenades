package net.sam.sams_grenades.particle;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.registries.ForgeRegistries; // For writeToString

import java.util.Locale; // For writeToString

public class RingParticleOptions implements ParticleOptions {
    public static ParticleType<RingParticleOptions> TYPE;

    // --- Custom Data Fields ---
    public final float quadSize;
    public final int lifetime;
    public final float rotSpeed;
    // --- Constructor ---
    public RingParticleOptions(float quadSize, int lifetime, float rotSpeed) {
        this.quadSize = quadSize;
        this.lifetime = lifetime;
        this.rotSpeed = rotSpeed;
    }
    public static Codec<RingParticleOptions> codec(ParticleType<RingParticleOptions> type) {
        // This is needed if you want to set the static TYPE field, though it's usually set during registration.
        // CustomParticleOptions.TYPE = type; // Optional: ensure TYPE is set if needed elsewhere.
        return RecordCodecBuilder.create(instance -> instance.group(
                Codec.FLOAT.fieldOf("quad_size").forGetter(o -> o.quadSize),
                Codec.INT.fieldOf("lifetime").forGetter(o -> o.lifetime),
                Codec.FLOAT.fieldOf("quad_size").forGetter(o -> o.quadSize)
        ).apply(instance, RingParticleOptions::new));
    }


    // --- Deserializer for Network and Commands ---
    public static final ParticleOptions.Deserializer<RingParticleOptions> DESERIALIZER = new ParticleOptions.Deserializer<RingParticleOptions>() {
        @Override
        public RingParticleOptions fromCommand(ParticleType<RingParticleOptions> particleTypeIn, StringReader reader) throws CommandSyntaxException {
            reader.expect(' '); float quadSize = reader.readFloat();
            reader.expect(' '); int lifetime = reader.readInt();
            reader.expect(' '); float rotSpeed = reader.readFloat();
            return new RingParticleOptions(quadSize, lifetime, rotSpeed);
        }

        @Override
        public RingParticleOptions fromNetwork(ParticleType<RingParticleOptions> particleTypeIn, FriendlyByteBuf buffer) {
            float quadSize = buffer.readFloat();
            int lifetime = buffer.readVarInt();
            float rotSpeed = buffer.readFloat();
            return new RingParticleOptions(quadSize, lifetime, rotSpeed);
        }
    };

    // --- ParticleOptions Interface Methods ---
    @Override
    public ParticleType<?> getType() {
        if (RingParticleOptions.TYPE == null) {
            throw new IllegalStateException("CustomParticleOptions.TYPE has not been initialized! This must be set during ParticleType registration.");
        }
        return RingParticleOptions.TYPE;
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeFloat(this.quadSize);
        buffer.writeVarInt(this.lifetime); // Use writeVarInt
        buffer.writeFloat(this.rotSpeed);
        // Write other parameters
    }

    @Override
    public String writeToString() {
        // Used for commands like /particle, and for display/logging.
        // Format: "modid:particle_name param1 param2 param3 ..."
        return String.format(Locale.ROOT, "%s %.2f %d %.2f",
                ForgeRegistries.PARTICLE_TYPES.getKey(this.getType()), // Gets "yourmodid:particle_name"
                this.quadSize, this.lifetime, this.rotSpeed);
    }
}