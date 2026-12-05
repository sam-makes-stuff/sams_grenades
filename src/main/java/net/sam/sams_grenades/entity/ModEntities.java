package net.sam.sams_grenades.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.sam.sams_grenades.SamsGrenades;

public class ModEntities {


    public static void register(IEventBus bus){
        ENTITIES.register(bus);
    }

    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, SamsGrenades.MOD_ID);

    public static final RegistryObject<EntityType<HEGrenadeEntity>> HE_GRENADE = ENTITIES.register("he_grenade",
        () -> EntityType.Builder.<HEGrenadeEntity>of(HEGrenadeEntity::new, MobCategory.MISC)
                .sized(0.1F, 0.1F)
                .build("he_grenade"));

    public static final RegistryObject<EntityType<SmokeGrenadeEntity>> SMOKE_GRENADE = ENTITIES.register("smoke_grenade",
            () -> EntityType.Builder.<SmokeGrenadeEntity>of(SmokeGrenadeEntity::new, MobCategory.MISC)
                    .sized(0.1F, 0.1F)
                    .build("smoke_grenade"));

    public static final RegistryObject<EntityType<BlizzardBombEntity>> BLIZZARD_BOMB = ENTITIES.register("blizzard_bomb",
            () -> EntityType.Builder.<BlizzardBombEntity>of(BlizzardBombEntity::new, MobCategory.MISC)
                    .sized(0.1F, 0.1F)
                    .build("blizzard_bomb"));

    public static final RegistryObject<EntityType<WarpGrenadeEntity>> WARP_GRENADE = ENTITIES.register("warp_grenade",
            () -> EntityType.Builder.<WarpGrenadeEntity>of(WarpGrenadeEntity::new, MobCategory.MISC)
                    .sized(0.1F, 0.1F)
                    .build("warp_grenade"));

    public static final RegistryObject<EntityType<StrangeContraptionEntity>> STRANGE_CONTRAPTION = ENTITIES.register("strange_contraption",
            () -> EntityType.Builder.<StrangeContraptionEntity>of(StrangeContraptionEntity::new, MobCategory.MISC)
                    .sized(0.1F, 0.1F)
                    .build("strange_contraption"));

    public static final RegistryObject<EntityType<FlashbangEntity>> FLASHBANG = ENTITIES.register("flashbang",
            () -> EntityType.Builder.<FlashbangEntity>of(FlashbangEntity::new, MobCategory.MISC)
                    .sized(0.1F, 0.1F)
                    .build("flashbang"));

    public static final RegistryObject<EntityType<GoonadeEntity>> GOONADE = ENTITIES.register("goonade",
            () -> EntityType.Builder.<GoonadeEntity>of(GoonadeEntity::new, MobCategory.MISC)
                    .sized(0.1F, 0.1F)
                    .build("goonade"));

    public static final RegistryObject<EntityType<MolotovEntity>> MOLOTOV = ENTITIES.register("molotov",
            () -> EntityType.Builder.<MolotovEntity>of(MolotovEntity::new, MobCategory.MISC)
                    .sized(0.1F, 0.1F)
                    .build("molotov"));

    public static final RegistryObject<EntityType<SonicShredderEntity>> SONIC_SHREDDER = ENTITIES.register("sonic_shredder",
            () -> EntityType.Builder.<SonicShredderEntity>of(SonicShredderEntity::new, MobCategory.MISC)
                    .sized(0.1F, 0.1F)
                    .build("sonic_shredder"));

    public static final RegistryObject<EntityType<PartyPopperEntity>> PARTY_POPPER = ENTITIES.register("party_popper",
            () -> EntityType.Builder.<PartyPopperEntity>of(PartyPopperEntity::new, MobCategory.MISC)
                    .sized(0.1F, 0.1F)
                    .build("party_popper"));

}
