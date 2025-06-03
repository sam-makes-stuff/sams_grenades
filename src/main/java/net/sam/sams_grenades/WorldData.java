package net.sam.sams_grenades;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.sam.sams_grenades.networking.ModPackets;
import net.sam.sams_grenades.networking.packet.S2CNewOrbitalLaserPacket;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber
public class WorldData extends SavedData {

    private static final String DATA_NAME = "orbital_laser_coordinates";
    private final List<BlockPos> blockCoordinates = new ArrayList<>();


    // Method to add block coordinates to the list
    public void addBlockCoordinate(BlockPos pos) {
        System.out.println("addBlockCoordinate");
        if(blockCoordinates.size() == 0)
            blockCoordinates.add(pos);
        else {
            boolean dupe = false;
            for (int i = 0; i < blockCoordinates.size(); i++) {
                if (blockCoordinates.get(i) == pos) {
                    dupe = true;
                    break;
                }
            }
            if(!dupe){
                blockCoordinates.add(pos);
            }
        }
        setDirty();  // Marks the data as dirty to ensure it's saved
    }

    public void removeBlockCoordinate(BlockPos pos){

        blockCoordinates.removeIf(pos::equals);
        setDirty();
    }

    // Method to clear block coordinates
    public void clearBlockCoordinates() {
        blockCoordinates.clear();
        setDirty();  // Marks the data as dirty to ensure it's saved
    }

    // Getter to retrieve block coordinates
    public List<BlockPos> getBlockCoordinates() {
        return blockCoordinates;
    }

    // Method to read data from NBT
    @Override
    public CompoundTag save(CompoundTag compound) {
        ListTag coordsList = new ListTag();
        for (BlockPos pos : blockCoordinates) {
            CompoundTag coordNBT = new CompoundTag();
            coordNBT.putInt("x", pos.getX());
            coordNBT.putInt("y", pos.getY());
            coordNBT.putInt("z", pos.getZ());
            coordsList.add(coordNBT);
        }
        compound.put("BlockCoords", coordsList);
        return compound;
    }

    // Method to load data from NBT
    public static WorldData load(CompoundTag nbt) {
        WorldData data = new WorldData();
        ListTag coordsList = nbt.getList("BlockCoords", Tag.TAG_COMPOUND);
        for (int i = 0; i < coordsList.size(); i++) {
            CompoundTag coordNBT = coordsList.getCompound(i);
            BlockPos pos = new BlockPos(coordNBT.getInt("x"), coordNBT.getInt("y"), coordNBT.getInt("z"));
            data.blockCoordinates.add(pos);
        }
        return data;
    }

    // Static method to get or create this data from the ServerLevel
    public static WorldData getOrCreate(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(WorldData::load, WorldData::new, DATA_NAME);
    }

    public static void addSaveBlockCoordinate(BlockPos blockPos, ServerLevel level) {
        WorldData data = WorldData.getOrCreate(level);
        data.addBlockCoordinate(blockPos);
    }

    public static void removeSaveBlockCoordinate(BlockPos blockPos, ServerLevel level) {
        WorldData data = WorldData.getOrCreate(level);
        data.removeBlockCoordinate(blockPos);
    }

    public static void clearAll(ServerLevel level){
        WorldData data = WorldData.getOrCreate(level);
        data.clearBlockCoordinates();
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event){
        Player player = event.getEntity();
        if((player.level() instanceof ServerLevel serverLevel) && (player instanceof ServerPlayer serverPlayer)){
            for(BlockPos pos : WorldData.getOrCreate(serverLevel).getBlockCoordinates()){
                ModPackets.sendToPlayer(serverPlayer, new S2CNewOrbitalLaserPacket(pos));
            }
        }
    }

}
