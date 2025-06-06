package net.sam.sams_grenades.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class CommandInit {

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {

        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        SummonOrbitalLaserCommand.register(dispatcher);
        ClearOrbitalLasersCommand.register(dispatcher);
        ScreenShakeCommand.register(dispatcher);
        FlashbangCommand.register(dispatcher);
    }
}
