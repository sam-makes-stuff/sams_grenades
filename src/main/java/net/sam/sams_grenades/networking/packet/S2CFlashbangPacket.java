package net.sam.sams_grenades.networking.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.sam.sams_grenades.client.Flashbang;

import java.util.function.Supplier;

public class S2CFlashbangPacket {

    private final double intensity;
    private final double duration;
    private final double fadeTime;

    public S2CFlashbangPacket(double intensity, double duration, double fadeTime) {
        this.intensity = intensity;
        this.duration = duration;
        this.fadeTime = fadeTime;
    }
    public static void encode(S2CFlashbangPacket pkt, FriendlyByteBuf buf) {
        buf.writeDouble(pkt.intensity);
        buf.writeDouble(pkt.duration);
        buf.writeDouble(pkt.fadeTime);
    }

    public static S2CFlashbangPacket decode(FriendlyByteBuf buf) {
        return new S2CFlashbangPacket(buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    public static void handle(S2CFlashbangPacket pkt, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                    Flashbang.addFlashSource(pkt.intensity, pkt.duration, pkt.fadeTime)
            );
        });
        ctx.get().setPacketHandled(true);
    }
}
