package com.purplerupter.bacchanalianmobs.aaalib.systems.conditions;

import com.purplerupter.bacchanalianmobs.aaalib.cache.WorldCachedPlayersData;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedEntityData;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityPlayerDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.systems.conditions.utils.GetRenderDistance;
import com.purplerupter.bacchanalianmobs.aaalib.systems.conditions.utils.IsWithinRenderDistance;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldServer;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class NearbyPlayers_old {

    public static EntityPlayerMP getNearbyPlayer(Entity entity) {
        WorldServer world = (WorldServer) entity.world;
        int currentDimension = entity.dimension;
        int renderDistanceRadius = GetRenderDistance.getRenderDistance(world.getMinecraftServer(), currentDimension) + 1; // '+ 1' это подстраховка


//        for (EntityPlayerMP player : world.getMinecraftServer().getPlayerList().getPlayers()) {
//            if (player.dimension == currentDimension) {
//                if (isWithinRenderDistance(entity, player, renderDistanceRadius)) {
//                    return player;
//                }
//            }
//        }
        for (EntityPlayer player1 : world.playerEntities) {
            EntityPlayerMP player = (EntityPlayerMP) player1;
            if (IsWithinRenderDistance.isWithinRenderDistance(entity, player, renderDistanceRadius)) {
                return player;
            }
        }
        return null;
    }

    // TODO небольшие улучшения, избавиться от лишних проверок и лишнего выполнения кода
    public static List<EntityPlayerMP> getNearbyPlayers(Entity entity) {
        List<EntityPlayerMP> playerList = new ArrayList<>();

        if (!entity.getEntityWorld().isRemote) {
//            if (debug) { System.out.println("Server is valid and not remote (i.e., this is server-side code)"); }
            MinecraftServer server = entity.getEntityWorld().getMinecraftServer();
            if (server == null) {
                return playerList;
            }

            for (final EntityPlayerMP player : server.getPlayerList().getPlayers()) {
//                if (debug) { System.out.println("Player: " + player.getName() + " // in dimension: " + player.dimension); }

                if (player.dimension == entity.dimension) {
                    if (debug) { System.out.println("Player " + player.getName() + " - Same dimension as entity"); }

                    int renderDistanceRadius = GetRenderDistance.getRenderDistance(server, player.dimension) + 1;
                    if (debug) { System.out.println("The render distance is: " + renderDistanceRadius); }

                    if (IsWithinRenderDistance.isWithinRenderDistance(entity, player, renderDistanceRadius)) {
                        if (debug) { System.out.println("Adding player " + player.getName() + " to the playerList"); }
                        playerList.add(player);
                    } else {
                        if (debug) { System.out.println("The player " + player.getName() + " is too far away!"); }
                    }
                }
            }
        }

        return playerList;
    }

    @Deprecated
    public static Set<EntityPlayerDataProvider> getNearbyPlayersActual(final Entity entity) {
        return WorldCachedPlayersData.getPlayersWithinRenderDistance(entity);
    }

    @Deprecated
    public static Set<EntityPlayerDataProvider> getNearbyPlayersActual(final CachedEntityData entity) {
        return WorldCachedPlayersData.getPlayersWithinRenderDistance(entity);
    }

//    public static Set<CachedPlayerData> getNearbyPlayersActual(final EntityDataProvider entity) {
    public static Set<EntityPlayerDataProvider> getNearbyPlayersActual(final EntityDataProvider entity) {
        return WorldCachedPlayersData.getPlayersWithinRenderDistance(entity);
    }

}
