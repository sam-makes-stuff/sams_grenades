package net.sam.sams_grenades.networking.packet;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.sam.sams_grenades.client.ScreenShake;
import net.sam.sams_grenades.util.ClientWorldData;

import java.util.function.Supplier;

public class S2CScreenShakePacket {

    private final int intensity;
    private final int duration;

    public S2CScreenShakePacket(int intensity, int duration) {
        this.intensity = intensity;
        this.duration = duration;

    }

    public static void encode(S2CScreenShakePacket pkt, FriendlyByteBuf buf) {
        buf.writeInt(pkt.intensity);
        buf.writeInt(pkt.duration);
    }

    public static S2CScreenShakePacket decode(FriendlyByteBuf buf) {
        return new S2CScreenShakePacket(buf.readInt(), buf.readInt());
    }

    public static void handle(S2CScreenShakePacket pkt, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                    ScreenShake.addShakeSource(pkt.intensity, pkt.duration)
            );
        });
        ctx.get().setPacketHandled(true);
    }
}
