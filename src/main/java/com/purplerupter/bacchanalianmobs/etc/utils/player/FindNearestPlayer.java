package com.purplerupter.bacchanalianmobs.etc.utils.player;

import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.etc.utils.server.RenderDistanceManager;
import com.purplerupter.bacchanalianmobs.raid.executing.RaidTick;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.aaalib.systems.conditions.utils.IsWithinRenderDistance.isWithinRenderDistance;

public class FindNearestPlayer {

//    public static final int RENDER_DISTANCE_BONUS_THRESHOLD = 4;

    public static EntityPlayer findNearestPlayer(final Entity entity, final World world) {
        if (world.getMinecraftServer() == null || !(world instanceof WorldServer)) {
            if (debug) { System.err.println("Attempt to access the player list NOT FROM the server side!"); }
            if (CommonConfig.debugCrashGame) {
                Crash.crashGame();
            }
            return null;
        }

        /**
         * Но! В одиночке (singleplayer), Forge часто держит чанки в памяти чуть больше, чем клиент реально рисует
         * — и может быть рассинхрон между реальной renderDistance на клиенте и значением на сервере (особенно при запуске через GUI).
         */
        final List<EntityPlayer> allPlayers = world.playerEntities;

        if (allPlayers.isEmpty()) {
//            return null;
            if (world.getMinecraftServer().isSinglePlayer()) {
                // Проблема - при входе в мир одиночной игры, игра вылетает, потому что метод возвращает null
                return tryToGetOnlyPlayerInSingleGame(world, entity);

            } else {
                if (debug) { System.err.println("Unexpected behavior: the player list is empty!"); }
                if (CommonConfig.debugCrashGame) {
                    Crash.crashGame();
                }
//                return null;
                return fallbackToNBT(entity);
            }
        }

        if (allPlayers.size() == 1) {
            return allPlayers.get(0);
        }

        final int currentDimension = entity.dimension;
//        final int renderDistance = getRenderDistance(world.getMinecraftServer(), currentDimension);
        final int renderDistance = RenderDistanceManager.getRenderDistanceDimension(currentDimension);

        final List<EntityPlayer> nearbyPlayers = new ArrayList<>();
        for (EntityPlayer player : allPlayers) {
            if (!isWithinRenderDistance(entity, player, renderDistance, true)) {
                continue;
            }
            nearbyPlayers.add(player);
        }

        if (nearbyPlayers.isEmpty()) {
            if (debug) { System.err.println("No nearby players for entity " + entity); }
//            return null;
            return fallbackToNBT(entity);
        }

        final List<Integer> distances = new ArrayList<>();
        for (EntityPlayer player : nearbyPlayers) {
            final int distance = (int) player.getDistanceSq(entity);
            distances.add(distance);
        }

        final int min = Collections.min(distances);
//        int index = 0;
//        for (final int entry : distances) {
//            if (entry <= min) {
//                return nearbyPlayers.get(index);
//            }
//            index++;
//        }
        for (int index = 0; index < distances.size(); index++) {
            if (distances.get(index) <= min) {
                if (nearbyPlayers.get(index).isCreative() || nearbyPlayers.get(index).isSpectator())
                    continue;
                return nearbyPlayers.get(index);
            }
        }

        // TODO remove debug
//        for (EntityPlayer player : allPlayers) {
//            player.sendMessage(new TextComponentString("Unable to find nearest player!!!"));
//        }

//        return null;
        return fallbackToNBT(entity);
    }

    @Nullable
    private static EntityPlayerMP fallbackToNBT(final Entity mob) {
        // Мобы сохраняют имя ближайшего игрока в NBT тег в момент первого присоединения к миру
        if (debug) { System.out.println("Fallback to NBT..."); }
        if (mob.getEntityData().hasKey(RaidTick.TARGET_PLAYER_FOR_MOB_TAG)) {
            final String targetPlayerName = mob.getEntityData().getString(RaidTick.TARGET_PLAYER_FOR_MOB_TAG);
            if (targetPlayerName != null && !targetPlayerName.isEmpty()) {
                if (mob.world.getMinecraftServer() != null) {
                    return mob.world.getMinecraftServer().getPlayerList().getPlayerByUsername(targetPlayerName);
                }
            }
        }

        if (debug) { System.out.println("Not found!"); }
        return null;
    }

    private static EntityPlayerMP tryToGetOnlyPlayerInSingleGame(final World world, final Entity mob) {
        if (debug) { System.out.println("Try to get only player in single player..."); }
        try {
            final List<EntityPlayerMP> players = world.getMinecraftServer().getPlayerList().getPlayers();
            if (!players.isEmpty()) {
                if (debug) { System.out.println("Player list is not empty: " + world.getMinecraftServer().getPlayerList().getPlayers()); }
                return world.getMinecraftServer().getPlayerList().getPlayers().get(0);
            } else {
//                return null;
                return fallbackToNBT(mob);
            }

        } catch (NullPointerException npe) {
            if (debug) { System.err.println("Unable to get the only player on singleplayer server"); }
            if (debug) { npe.printStackTrace(); }
            if (CommonConfig.debugCrashGame) {
                Crash.crashGame();
            }
        }
//        return null;
        return fallbackToNBT(mob);
    }
}
