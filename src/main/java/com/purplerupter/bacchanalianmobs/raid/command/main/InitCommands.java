package com.purplerupter.bacchanalianmobs.raid.command.main;

import com.purplerupter.bacchanalianmobs.raid.command.StartRaidForPlayer;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;

public class InitCommands {
    public static void initRaidCommands(FMLServerStartingEvent event) {
        event.registerServerCommand(new StartRaidForPlayer());
    }
}
