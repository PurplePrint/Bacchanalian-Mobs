package com.purplerupter.bacchanalianmobs.aaalib.systems.conditions;

import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedEntityData;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedPlayerData;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.cache.manager.AsyncCacheManager;
import com.purplerupter.bacchanalianmobs.etc.utils.server.RenderDistanceManager;
import net.minecraft.util.math.BlockPos;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class NearbyPlayers_new {

    public static final int RENDER_DISTANCE_THRESHOLD = 4;

    public static List<CachedPlayerData> getNearbyPlayersData(CachedEntityData entityData) {
        final int renderDistanceArea = RenderDistanceManager.getRenderDistanceDimension(entityData.dimensionID) + RENDER_DISTANCE_THRESHOLD;
        return getPlayersInArea(renderDistanceArea, entityData);
    }

//    public static List<CachedPlayerData> getPlayersInArea(final int renderDistanceArea, final CachedEntityData entityData) {
    public static List<CachedPlayerData> getPlayersInArea(final int renderDistanceArea, final EntityDataProvider entityData) {
        return getPlayersInArea(
                entityData.getDimensionID(),
                entityData.getPosX() - (renderDistanceArea * 16), entityData.getPosX() + (renderDistanceArea * 16),
                entityData.getPosZ() - (renderDistanceArea * 16), entityData.getPosZ() + (renderDistanceArea * 16)
        );
    }

    public static List<CachedPlayerData> getPlayersInArea(final int dim, final int minX, final int maxX, final int minZ, final int maxZ) {
        final ConcurrentHashMap<UUID, CachedPlayerData> map = AsyncCacheManager.PER_DIMENSIONAL_CACHED_PLAYERS.get(dim);
        if (map == null)
            return Collections.emptyList();

        return map.values().stream()
                .filter(data -> {
                    BlockPos pos = data.position;
                    return pos.getX() >= minX && pos.getX() <= maxX &&
                            pos.getZ() >= minZ && pos.getZ() <= maxZ;
                })
                .collect(Collectors.toList());
    }
}
