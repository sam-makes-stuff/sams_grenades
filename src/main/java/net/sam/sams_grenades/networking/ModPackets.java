package net.sam.sams_grenades.networking;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.sam.sams_grenades.SamsGrenades;
import net.sam.sams_grenades.networking.packet.S2CClearOrbitalLasersPacket;
import net.sam.sams_grenades.networking.packet.S2CNewOrbitalLaserPacket;
import net.sam.sams_grenades.networking.packet.S2CRemoveOrbitalLaserPacket;
import net.sam.sams_grenades.networking.packet.S2CSpawnParticlePacket;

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

        INSTANCE.registerMessage(id, S2CSpawnParticlePacket.class,
                S2CSpawnParticlePacket::encode,
                S2CSpawnParticlePacket::decode,
                S2CSpawnParticlePacket::handle);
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
