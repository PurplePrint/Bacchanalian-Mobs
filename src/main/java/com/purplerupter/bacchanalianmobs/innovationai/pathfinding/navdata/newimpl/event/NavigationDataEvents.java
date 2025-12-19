package com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.newimpl.event;

import com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.newimpl.storage.NavDataStorage;
import com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.newimpl.update.NavGridUpdater;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.event.world.NoteBlockEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class NavigationDataEvents {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onWorldLoad(WorldEvent.Load event) {
        if (true) {
            return;
        }

        if (event.getWorld() == null || event.getWorld().isRemote)
            return;

        NavDataStorage.initNavDataFor(event.getWorld());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onChunkLoad(ChunkEvent.Load event) {
        if (event.getWorld() == null || event.getWorld().isRemote || event.getChunk() == null)
            return;

        NavDataStorage.initNavDataFor(event.getChunk(), event.getWorld());
    }

    @SubscribeEvent
    public void onAnyBlockChange(BlockEvent event) {
        if (event.getWorld().isRemote)
            return;
        if (event instanceof BlockEvent.CropGrowEvent.Pre || event instanceof NoteBlockEvent)
            return;
        // Обновление редстоун-лампочки тоже не нужно
        if (event instanceof BlockEvent.NeighborNotifyEvent)
            return;

//        if (event instanceof BlockEvent.BreakEvent) {
//            NavGridUpdater.processBlockEvent$Break((BlockEvent.BreakEvent) event);
//
//        } else if (event instanceof BlockEvent.EntityPlaceEvent) {
//            NavGridUpdater.processBlockEvent$Place((BlockEvent.EntityPlaceEvent) event);
//
////        } else if (event instanceof BlockEvent.EntityMultiPlaceEvent) {
//
//        } else if (event instanceof BlockEvent.FluidPlaceBlockEvent) {
//            NavGridUpdater.processBlockEvent$FluidPlace((BlockEvent.FluidPlaceBlockEvent) event);
//
//        }

        NavGridUpdater.processBlockEvent(event);
    }
}