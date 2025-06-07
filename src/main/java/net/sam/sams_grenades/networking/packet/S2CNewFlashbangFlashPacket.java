package net.sam.sams_grenades.networking.packet;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.sam.sams_grenades.client.Flashbang;
import net.sam.sams_grenades.util.ClientWorldData;

import java.util.function.Supplier;

public class S2CNewFlashbangFlashPacket {

    private final int entityId;

    public S2CNewFlashbangFlashPacket(int entityId) {
        this.entityId = entityId;
    }

    public static void encode(S2CNewFlashbangFlashPacket pkt, FriendlyByteBuf buf) {
        buf.writeInt(pkt.entityId);
    }

    public static S2CNewFlashbangFlashPacket decode(FriendlyByteBuf buf) {
        return new S2CNewFlashbangFlashPacket(buf.readInt());
    }

    public static void handle(S2CNewFlashbangFlashPacket pkt, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                    Flashbang.addFlashbangFlash(pkt.entityId)
            );
        });
        ctx.get().setPacketHandled(true);
    }

}
