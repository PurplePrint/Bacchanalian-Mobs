package com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata;

import com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.debug.InitNavDebug;
import com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.newimpl.event.NavigationDataEvents;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

public class InitNavData {
    public static void initNavData$Pre(FMLPreInitializationEvent event) {
        System.out.println("Init stuff for entities navigation data: preInit");
        MinecraftForge.EVENT_BUS.register(new NavigationDataEvents());
        InitNavDebug.initNavDebug(event);
    }
}