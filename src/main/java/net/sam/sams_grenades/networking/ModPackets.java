package net.sam.sams_grenades.networking;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.sam.sams_grenades.SamsGrenades;
import net.sam.sams_grenades.networking.packet.*;

public class ModPackets {

    private static int id = 0;

    private static final SimpleChannel INSTANCE = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation(SamsGrenades.MOD_ID, "main"))
            .networkProtocolVersion(() -> "1.0")
            .clientAcceptedVersions(s -> true)
            .serverAcceptedVersions(s -> true)
            .simpleChannel();


    public static void registerServer(){
//        INSTANCE.messageBuilder(C2SUpdateSpawnerPacket.class, id, NetworkDirection.PLAY_TO_SERVER)
//                .encoder(C2SUpdateSpawnerPacket::encode)
//                .decoder(C2SUpdateSpawnerPacket::new)
//                .consumerMainThread(C2SUpdateSpawnerPacket::handle)
//                .add();
//        id++;
    }

    public static void registerClient(){
        INSTANCE.registerMessage(id, S2CNewOrbitalLaserPacket.class,
                S2CNewOrbitalLaserPacket::encode,
                S2CNewOrbitalLaserPacket::decode,
                S2CNewOrbitalLaserPacket::handle);
        id++;

        INSTANCE.registerMessage(id, S2CClearOrbitalLasersPacket.class,
                S2CClearOrbitalLasersPacket::encode,
                S2CClearOrbitalLasersPacket::decode,
                S2CClearOrbitalLasersPacket::handle);
        id++;

        INSTANCE.registerMessage(id, S2CRemoveOrbitalLaserPacket.class,
                S2CRemoveOrbitalLaserPacket::encode,
                S2CRemoveOrbitalLaserPacket::decode,
                S2CRemoveOrbitalLaserPacket::handle);
        id++;

        INSTANCE.registerMessage(id, S2CScreenShakePacket.class,
                S2CScreenShakePacket::encode,
                S2CScreenShakePacket::decode,
                S2CScreenShakePacket::handle);
        id++;

        INSTANCE.registerMessage(id, S2CFlashbangPacket.class,
                S2CFlashbangPacket::encode,
                S2CFlashbangPacket::decode,
                S2CFlashbangPacket::handle);
        id++;

        INSTANCE.registerMessage(id, S2CNewFlashbangFlashPacket.class,
                S2CNewFlashbangFlashPacket::encode,
                S2CNewFlashbangFlashPacket::decode,
                S2CNewFlashbangFlashPacket::handle);
        id++;

        INSTANCE.registerMessage(id, S2CExpireFlashbangFlashPacket.class,
                S2CExpireFlashbangFlashPacket::encode,
                S2CExpireFlashbangFlashPacket::decode,
                S2CExpireFlashbangFlashPacket::handle);
        id++;
    }


    public static void sendToServer(Object msg){
        INSTANCE.send(PacketDistributor.SERVER.noArg(), msg);
    }

    public static void sendToAllClients(Object msg){
        INSTANCE.send(PacketDistributor.ALL.noArg(), msg);
    }

    public static void sendToPlayer(ServerPlayer player, Object packet){
        INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }
}
