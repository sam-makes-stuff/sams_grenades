package net.sam.sams_grenades.item;

import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.sam.sams_grenades.SamsGrenades;

public class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, SamsGrenades.MOD_ID);

    public static void register(IEventBus bus){
        ITEMS.register(bus);
    }

    //////////////////////////////////////////////////////////////////////////////////////////////////////
    //ADD ITEMS BELOW

    public static final RegistryObject<Item> HE_GRENADE = ITEMS.register("he_grenade",
            () -> new HEGrenadeItem(new Item.Properties()));

    public static final RegistryObject<Item> SMOKE_GRENADE = ITEMS.register("smoke_grenade",
            () -> new SmokeGrenadeItem(new Item.Properties()));

    public static final RegistryObject<Item> BLIZZARD_BOMB = ITEMS.register("blizzard_bomb",
            () -> new BlizzardBombItem(new Item.Properties()));

    public static final RegistryObject<Item> WARP_GRENADE = ITEMS.register("warp_grenade",
            () -> new WarpGrenadeItem(new Item.Properties()));

    public static final RegistryObject<Item> STRANGE_CONTRAPTION = ITEMS.register("strange_contraption",
            () -> new StrangeContraptionItem(new Item.Properties()));

    public static final RegistryObject<Item> FLASHBANG = ITEMS.register("flashbang",
            () -> new FlashbangItem(new Item.Properties()));

    public static final RegistryObject<Item> GOONADE = ITEMS.register("goonade",
            () -> new GoonadeItem(new Item.Properties()));

    public static final RegistryObject<Item> MOLOTOV = ITEMS.register("molotov",
            () -> new MolotovItem(new Item.Properties()));

    public static final RegistryObject<Item> SONIC_SHREDDER = ITEMS.register("sonic_shredder",
            () -> new SonicShredderItem(new Item.Properties()));

    public static final RegistryObject<Item> PARTY_POPPER = ITEMS.register("party_popper",
            () -> new PartyPopperItem(new Item.Properties()));
}
