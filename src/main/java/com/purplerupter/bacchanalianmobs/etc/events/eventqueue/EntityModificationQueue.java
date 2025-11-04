//package com.purplerupter.bacchanalianmobs.etc.events.eventqueue;
//
//import com.purplerupter.bacchanalianmobs.etc.conditions.utils.IsWithinRenderDistance;
//import com.purplerupter.bacchanalianmobs.etc.utils.server.RenderDistanceManager;
//import net.minecraft.entity.EntityLiving;
//import net.minecraft.entity.player.EntityPlayer;
//
//import java.util.ArrayList;
//import java.util.LinkedList;
//import java.util.List;
//import java.util.Queue;
//
//public class EntityModificationQueue {
//    public static final List<EntityLiving> ENTITIES_TO_MODIFICATION_WAITING_PLAYER = new ArrayList<>();
//    public static final Queue<EntityLiving> ENTITIES_TO_MODIFICATION_WAITING_PLAYER_READY = new LinkedList<>();
//    public static final List<EntityLiving> MINIONS_TO_MODIFICATION_WAITING_OWNER = new ArrayList<>();
//    public static final Queue<EntityLiving> MINIONS_TO_MODIFICATION_WAITING_OWNER_READY = new LinkedList<>();
//
//    public static void addEntityToModificationQueue(final EntityLiving entity) {
//        if (!ENTITIES_TO_MODIFICATION_WAITING_PLAYER.contains(entity) && ENTITIES_TO_MODIFICATION_WAITING_PLAYER_READY.contains(entity)) {
//            ENTITIES_TO_MODIFICATION_WAITING_PLAYER.add(entity);
//        }
//    }
//
//    public static void addMinionToModificationQueue(final EntityLiving minion) {
//        if (!MINIONS_TO_MODIFICATION_WAITING_OWNER.contains(minion) && !MINIONS_TO_MODIFICATION_WAITING_OWNER_READY.contains(minion)) {
//            MINIONS_TO_MODIFICATION_WAITING_OWNER.add(minion);
//        }
//    }
//
//    public static void triggeredByNewPlayer(final EntityPlayer player) {
//        for (final EntityLiving entity : ENTITIES_TO_MODIFICATION_WAITING_PLAYER) {
//            if (isPlayerCloseEnough(player, entity)) {
//                ENTITIES_TO_MODIFICATION_WAITING_PLAYER.remove(entity);
//                ENTITIES_TO_MODIFICATION_WAITING_PLAYER_READY.add(entity);
//            }
//        }
//    }
//
//    public static void triggeredByOwner(final EntityLiving owner) {
//        // TODO
//    }
//
//    // TODO изобретаю велосипед, копирую уже существующий метод, или нет?
//    private static boolean isPlayerCloseEnough(final EntityPlayer player, final EntityLiving entity) {
//        return IsWithinRenderDistance.isWithinRenderDistance(
//                entity,
//                player,
//                RenderDistanceManager.getRenderDistanceDimension((short) entity.dimension),
//                true
//        );
//    }
//}