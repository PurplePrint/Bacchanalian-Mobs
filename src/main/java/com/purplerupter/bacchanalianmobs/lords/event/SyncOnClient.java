//package com.purplerupter.bacchanalianmobs.lords.event;
//
//import com.purplerupter.bacchanalianmobs.lords.LordsMain;
//import net.minecraft.entity.Entity;
//import net.minecraft.entity.EntityLiving;
//import net.minecraft.util.ClassInheritanceMultiMap;
//import net.minecraft.world.World;
//import net.minecraftforge.event.world.ChunkEvent;
//import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
//import net.minecraftforge.fml.common.gameevent.PlayerEvent;
//
//public class SyncOnClient {
//    @SubscribeEvent
//    public void onChunkLoad(ChunkEvent.Load event) {
//        if (!event.getWorld().isRemote) {
//
//            for (ClassInheritanceMultiMap<Entity> entityList : event.getChunk().getEntityLists()) {
//                for (Entity entity : entityList) {
//
//                    if (entity instanceof EntityLiving) {
//                        if (LordsMain.isLord( (EntityLiving) entity) ) {
//
//                        }
//                    }
//
//                }
//            }
//
//        }
//    }
//}
