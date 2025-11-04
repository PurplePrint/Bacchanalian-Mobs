package com.purplerupter.bacchanalianmobs.aaalib.systems.targetplayer;

import com.purplerupter.bacchanalianmobs.aaalib.cache.WorldCachedPlayersData;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedEntityData;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedPlayerData;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityPlayerDataProvider;
import com.purplerupter.bacchanalianmobs.etc.events.EntityJoin;
import net.minecraft.entity.Entity;

import javax.annotation.Nullable;

public class GetTargetPlayer {
//    @Deprecated
//    @Nullable
//    public static CachedPlayerData getTargetPlayerData(final CachedEntityData entity) {
    @Deprecated
    @Nullable
    public static EntityPlayerDataProvider getTargetPlayerData(final CachedEntityData entity) {
//        if (entity.getEntityData() == null) {
//            Crash.crashGameIfAllowed();
//            return null;
//        }
//
//        return getTargetPlayerData(
//                entity.dimensionID,
//                entity.getEntityData().getString(EntityJoin.NATURAL_SPAWN_TARGET_PLAYER_NAME)
//        );

        return getTargetPlayerData(EntityDataProvider.getProvider(entity));
    }

//    @Deprecated
//    @Nullable
//    public static CachedPlayerData getTargetPlayerData(final Entity entity) {
    @Deprecated
    @Nullable
    public static EntityPlayerDataProvider getTargetPlayerData(final Entity entity) {
//        return getTargetPlayerData(
//                entity.dimension,
//                entity.getEntityData().getString(EntityJoin.NATURAL_SPAWN_TARGET_PLAYER_NAME)
//        );

        return getTargetPlayerData(EntityDataProvider.getProvider(entity));
    }

//    @Deprecated // TODO нужно использовать data provider вместо кэша, или нет?
//    @Nullable
//    public static CachedPlayerData getTargetPlayerData(final EntityDataProvider entity) {
    @Nullable
    public static EntityPlayerDataProvider getTargetPlayerData(final EntityDataProvider entity) {
        if (entity == null) {
            Crash.crashGameIfAllowed();
            return null;
        }

        if (entity instanceof EntityPlayerDataProvider) {
            return (EntityPlayerDataProvider) entity;
        }

        return getTargetPlayerData(
                entity.getDimensionID(),
//                entity.getEntityData_Actual().getString(EntityJoin.NATURAL_SPAWN_TARGET_PLAYER_NAME)
                entity.readFromEntityNBT(nbt -> nbt.getString(EntityJoin.NATURAL_SPAWN_TARGET_PLAYER_NAME))
        );
    }

//    @Deprecated // TODO нужно использовать data provider вместо кэша, или нет?
    @Nullable
    public static CachedPlayerData getTargetPlayerData(final int dimensionID, final String naturalSpawnTargetPlayerName) {
        try {
//            return WorldCachedPlayersData.get(entity).getPlayerDataFromCache(
//                    entity.getEntityData().getString(EntityJoin.NATURAL_SPAWN_TARGET_PLAYER_NAME)
//            );
            return WorldCachedPlayersData.get(dimensionID).getPlayerDataFromCache(
                    naturalSpawnTargetPlayerName
            );

        } catch (Exception e) {
            return null;
        }
    }
}