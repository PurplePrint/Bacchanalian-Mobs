package com.purplerupter.bacchanalianmobs.lords.client.data;

import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Iterator;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

@SideOnly(Side.CLIENT)
public class CleanUpUnloadedEntitiesData {
    @SubscribeEvent
    public void onChunkUnload(ChunkEvent.Unload event) {
        if (!event.getWorld().isRemote) {
//            if (debug) { System.out.println("Unable to run this event on the server side! Client-only code."); }
            return;
        }

//        if (debug) { System.out.println(ClientDataStorage.class.getSimpleName() + " map keySet is: " + ClientDataStorage.DATA_MAP.keySet()); }

        Iterator<Integer> iterator = ClientDataStorage.DATA_MAP.keySet().iterator();
        while (iterator.hasNext()) {
            int id = iterator.next();
            if (event.getWorld().getEntityByID(id) == null) {
                iterator.remove();
            }
        }
    }
}
