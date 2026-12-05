package net.sam.sams_grenades;

import com.mojang.logging.LogUtils;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.sam.sams_grenades.command.CommandInit;
import net.sam.sams_grenades.config.CommonConfig;
import net.sam.sams_grenades.config.FantasyGrenadesEnabledCondition;
import net.sam.sams_grenades.effect.ModEffects;
import net.sam.sams_grenades.entity.ModEntities;
import net.sam.sams_grenades.entity.renderer.SonicShredderRenderer;
import net.sam.sams_grenades.item.ModItems;
import net.sam.sams_grenades.networking.ModPackets;
import net.sam.sams_grenades.particle.ModParticles;
import net.sam.sams_grenades.sound.ModSounds;
import org.slf4j.Logger;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(SamsGrenades.MOD_ID)
public class SamsGrenades
{

    // Define mod id in a common place for everything to reference
    public static final String MOD_ID = "sams_grenades";
    // Directly reference a slf4j logger
    private static final Logger LOGGER = LogUtils.getLogger();
    public SamsGrenades()
    {

        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        IEventBus forgeEventBus = MinecraftForge.EVENT_BUS;

        forgeEventBus.addListener(CommandInit::register);
        ModEntities.register(modEventBus);
        ModItems.register(modEventBus);
        ModParticles.register(modEventBus);
        ModCreativeModTabs.register(modEventBus);
        ModSounds.register(modEventBus);
        ModEffects.register(modEventBus);
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CommonConfig.SPEC, "sams_grenades-common.toml");
        CraftingHelper.register(FantasyGrenadesEnabledCondition.Serializer.INSTANCE);

        // Register ourselves for server and other game events we are interested in
        MinecraftForge.EVENT_BUS.register(this);
        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);

    }

    private void commonSetup(final FMLCommonSetupEvent event)
    {
        ModPackets.registerClient();
    }


    // Add the example block item to the building blocks tab
    private void addCreative(BuildCreativeModeTabContentsEvent event)
    {
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event)
    {

    }


    // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents
    {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event)
        {
            EntityRenderers.register(ModEntities.HE_GRENADE.get(), ThrownItemRenderer::new);
            EntityRenderers.register(ModEntities.SMOKE_GRENADE.get(), ThrownItemRenderer::new);
            EntityRenderers.register(ModEntities.BLIZZARD_BOMB.get(), ThrownItemRenderer::new);
            EntityRenderers.register(ModEntities.WARP_GRENADE.get(), ThrownItemRenderer::new);
            EntityRenderers.register(ModEntities.STRANGE_CONTRAPTION.get(), ThrownItemRenderer::new);
            EntityRenderers.register(ModEntities.FLASHBANG.get(), ThrownItemRenderer::new);
            EntityRenderers.register(ModEntities.GOONADE.get(), ThrownItemRenderer::new);
            EntityRenderers.register(ModEntities.MOLOTOV.get(), ThrownItemRenderer::new);
            EntityRenderers.register(ModEntities.SONIC_SHREDDER.get(), SonicShredderRenderer::new);
            EntityRenderers.register(ModEntities.PARTY_POPPER.get(), ThrownItemRenderer::new);
        }

    }
}
