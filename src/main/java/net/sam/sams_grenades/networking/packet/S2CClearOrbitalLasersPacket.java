package net.sam.sams_grenades.networking.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.sam.sams_grenades.util.ClientWorldData;

import java.util.function.Supplier;

public class S2CClearOrbitalLasersPacket {

    public S2CClearOrbitalLasersPacket() {
    }

    public static void encode(S2CClearOrbitalLasersPacket pkt, FriendlyByteBuf buf) {

    }

    public static S2CClearOrbitalLasersPacket decode(FriendlyByteBuf buf) {
        return new S2CClearOrbitalLasersPacket();
    }

    public static void handle(S2CClearOrbitalLasersPacket pkt, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                    ClientWorldData.clearBlockCoordinates()
            );
        });
        ctx.get().setPacketHandled(true);
    }

}
