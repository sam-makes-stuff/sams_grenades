package net.sam.sams_grenades.networking.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.sam.sams_grenades.client.Flashbang;

import java.util.function.Supplier;

public class S2CExpireFlashbangFlashPacket {

    private final int entityId;

    public S2CExpireFlashbangFlashPacket(int entityId) {
        this.entityId = entityId;
    }

    public static void encode(S2CExpireFlashbangFlashPacket pkt, FriendlyByteBuf buf) {
        buf.writeInt(pkt.entityId);
    }

    public static S2CExpireFlashbangFlashPacket decode(FriendlyByteBuf buf) {
        return new S2CExpireFlashbangFlashPacket(buf.readInt());
    }

    public static void handle(S2CExpireFlashbangFlashPacket pkt, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                    Flashbang.expireFlashbangFlash(pkt.entityId)
            );
        });
        ctx.get().setPacketHandled(true);
    }

}
