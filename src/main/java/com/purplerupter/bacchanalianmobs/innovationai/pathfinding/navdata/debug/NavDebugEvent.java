package com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.debug;

import net.minecraft.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.debug.InitNavDebug.DEBUG_FEATHER;

public class NavDebugEvent {
    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().register(DEBUG_FEATHER);
    }
}