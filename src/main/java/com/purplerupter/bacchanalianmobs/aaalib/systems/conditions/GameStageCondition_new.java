package com.purplerupter.bacchanalianmobs.aaalib.systems.conditions;

import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedPlayerData;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityDataProvider;
import com.purplerupter.bacchanalianmobs.etc.utils.server.RenderDistanceManager;

import java.util.List;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.aaalib.systems.conditions.NearbyPlayers_new.RENDER_DISTANCE_THRESHOLD;
import static com.purplerupter.bacchanalianmobs.aaalib.systems.conditions.NearbyPlayers_new.getPlayersInArea;

public class GameStageCondition_new {

//    public static boolean isGameStageNearby_new(final CachedEntityData entityData, final String stage) {
    public static boolean isGameStageNearby_new(final EntityDataProvider entityData, final String stage) {
        final int renderDistanceArea = RenderDistanceManager.getRenderDistanceDimension(entityData.getDimensionID()) + RENDER_DISTANCE_THRESHOLD;
        final List<CachedPlayerData> cachedPlayers = getPlayersInArea(renderDistanceArea, entityData);

        if (cachedPlayers.isEmpty()) {
            if (debug) { System.out.println("There are no players in this area."); }
            return false;
        }

        for (final CachedPlayerData playerData : cachedPlayers) {
            if (playerData.gameStages.contains(stage)) {
                return true;
            }
        }

        return false;
    }

    // TODO Don't Repeat Yourself
//    public static boolean isGameStageNearby_new(final CachedEntityData entityData, final List<String> stages) {
    public static boolean isGameStageNearby_new(final EntityDataProvider entityData, final List<String> stages) {
        final int renderDistanceArea = RenderDistanceManager.getRenderDistanceDimension(entityData.getDimensionID()) + RENDER_DISTANCE_THRESHOLD;
        final List<CachedPlayerData> cachedPlayers = getPlayersInArea(renderDistanceArea, entityData);

        if (cachedPlayers.isEmpty()) {
            if (debug) { System.out.println("There are no players in this area."); }
            return false;
        }

        for (final CachedPlayerData playerData : cachedPlayers) {
            if (playerData.gameStages.containsAll(stages)) {
                return true;
            }
        }

        return false;
    }

}