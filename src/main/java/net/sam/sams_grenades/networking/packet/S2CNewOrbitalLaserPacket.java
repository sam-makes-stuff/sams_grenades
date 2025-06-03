package net.sam.sams_grenades.networking.packet;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.sam.sams_grenades.util.ClientWorldData;

import java.util.function.Supplier;

public class S2CNewOrbitalLaserPacket {

    private final BlockPos blockPos;

    public S2CNewOrbitalLaserPacket(BlockPos blockPos) {
        this.blockPos = blockPos;
    }

    public static void encode(S2CNewOrbitalLaserPacket pkt, FriendlyByteBuf buf) {
        buf.writeBlockPos(pkt.blockPos);
    }

    public static S2CNewOrbitalLaserPacket decode(FriendlyByteBuf buf) {
        return new S2CNewOrbitalLaserPacket(buf.readBlockPos());
    }

    public static void handle(S2CNewOrbitalLaserPacket pkt, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                    ClientWorldData.addToBlockCoordinates(pkt.blockPos)
            );
        });
        ctx.get().setPacketHandled(true);
    }

}
