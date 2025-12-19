package com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.debug;

import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import net.minecraft.item.Item;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

public class InitNavDebug {

    public static final Item DEBUG_FEATHER = new ItemDebugFeather();

    public static void initNavDebug(FMLPreInitializationEvent event) {
//        if (CommonConfig.ingameDebug) {
//            System.out.println("Init debug features for entities navigation");
////            MinecraftForge.EVENT_BUS.register(new NavDebugEvent());
//        }
    }
}