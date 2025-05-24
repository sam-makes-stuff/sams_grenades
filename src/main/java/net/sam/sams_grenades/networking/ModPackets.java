package net.sam.sams_grenades.networking;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.sam.sams_grenades.SamsGrenades;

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
//        INSTANCE.registerMessage(id, S2CNewAirdropPacket.class,
//                S2CNewAirdropPacket::encode,
//                S2CNewAirdropPacket::decode,
//                S2CNewAirdropPacket::handle);
//        id++;
//
//        INSTANCE.registerMessage(id, S2CClearAirdropsPacket.class,
//                S2CClearAirdropsPacket::encode,
//                S2CClearAirdropsPacket::decode,
//                S2CClearAirdropsPacket::handle);
//        id++;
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
