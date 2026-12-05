package net.sam.sams_grenades;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import net.sam.sams_grenades.item.FantasyGrenades;
import net.sam.sams_grenades.item.ModItems;

public class ModCreativeModTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SamsGrenades.MOD_ID);

    public static final RegistryObject<CreativeModeTab> SAMS_UTILITY_TAB = CREATIVE_MODE_TABS.register("sams_grenades_tab",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(ModItems.HE_GRENADE.get()))
                    .title(Component.translatable("creativetab.sams_grenades_tab"))
                    .displayItems((pParameters, pOutput) -> {
                        // Tactical grenades
                        pOutput.accept(ModItems.HE_GRENADE.get());
                        pOutput.accept(ModItems.SMOKE_GRENADE.get());
                        pOutput.accept(ModItems.FLASHBANG.get());
                        pOutput.accept(ModItems.MOLOTOV.get());

                        // Fantasy grenades
                        if (FantasyGrenades.isEnabled()) {
                            pOutput.accept(ModItems.BLIZZARD_BOMB.get());
                            pOutput.accept(ModItems.WARP_GRENADE.get());
                            pOutput.accept(ModItems.GOONADE.get());
                            pOutput.accept(ModItems.SONIC_SHREDDER.get());
                            pOutput.accept(ModItems.PARTY_POPPER.get());
                            pOutput.accept(ModItems.STRANGE_CONTRAPTION.get());
                        }
                    })
                    .build());
    public static void register (IEventBus eventBus){
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
