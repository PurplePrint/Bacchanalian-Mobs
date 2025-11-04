package com.purplerupter.bacchanalianmobs.aaalib.cache;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedEntityData;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedPlayerData;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityPlayerDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.util.nbt.PlayerTag;
import com.purplerupter.bacchanalianmobs.etc.utils.server.RenderDistanceManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.common.DimensionManager;

import java.util.*;
import java.util.stream.Collectors;

public class WorldCachedPlayersData extends WorldSavedData {
    public static final String DATA_NAME = "world_cached_players_data";
    public static final String TAG_NAME = BacchanalianMobs.NBT_PREFIX + "CachedPlayers";

    private final Set<CachedPlayerData> cachedPlayers = new HashSet<>();

    public static final int LAZY_PLAYER_UPDATE_INTERVAL = 7_000; // milliseconds

    public WorldCachedPlayersData(String name) {
        super(name);
    }

    public WorldCachedPlayersData() {
        super(DATA_NAME);
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        cachedPlayers.clear();
        NBTTagList list = nbt.getTagList(TAG_NAME, 10); // 10 = Compound
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound tag = list.getCompoundTagAt(i);
            cachedPlayers.add(CachedPlayerData.fromNBT(tag));
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        NBTTagList list = new NBTTagList();
        for (CachedPlayerData player : cachedPlayers) {
            list.appendTag(player.toNBT());
        }
        compound.setTag(TAG_NAME, list);
        return compound;
    }

    public void updatePlayerLazy(final EntityPlayer player) {
        // Обновление существующего или добавление нового
        // 'Lazy' - потому что между обновлениями должна быть минимальная задержка
        final UUID uuid = player.getUniqueID();
        final long currentTime = System.currentTimeMillis();
        for (final CachedPlayerData data : cachedPlayers) {
            // Не обновлять данные слишком часто - незачем
            if (currentTime - data.lastTimeUpdate <= LAZY_PLAYER_UPDATE_INTERVAL) {
                continue;
            }

            if (data.uuid.equals(uuid)) {
                // Удалить данные о недоступных игроках (с читами), чтобы расчеты Entity игнорировали их
                if (player.isCreative() || player.isSpectator()) {
                    cachedPlayers.remove(data);
                    markDirty();
                    return;
                }

                data.updatePosition(player);
                data.updateLastTimeOnline();
//                data.health = player.getHealth();
                data.updateHealth(player.getHealth());
//                data.persistent = PlayerTag.getPersistent(player).copy();
                data.updatePersistentData(PlayerTag.getPersistent(player).copy());
                markDirty();
                return;
            }
        }
        // Новая запись, если игрок ещё не добавлен
        cachedPlayers.add(new CachedPlayerData(player));
        markDirty();
    }

//    public List<CachedPlayerData> getSortedByDistanceXZ(final double x, final double z) {
//        return cachedPlayers.stream()
//                .sorted(Comparator.comparingDouble(p -> p.distanceSqXZ(x, z)))
//                .collect(Collectors.toList());
//    }

    public List<CachedPlayerData> getSortedByDistanceXZ(final double x, final double z) {
        return cachedPlayers.stream()
                .sorted(Comparator.comparingDouble(p -> p.distanceSqXZ(x, z)))
                .collect(Collectors.toList());
    }

    @Deprecated
    public static Set<EntityPlayerDataProvider> getPlayersWithinRenderDistance(final Entity entity) {
        final int renderDistance = RenderDistanceManager.getRenderDistanceDimension(entity.dimension);
        final WorldCachedPlayersData source = WorldCachedPlayersData.get(entity);
        return getPlayersWithinRenderDistance(entity.chunkCoordX, entity.chunkCoordZ, renderDistance, source);
    }

    @Deprecated
    public static Set<EntityPlayerDataProvider> getPlayersWithinRenderDistance(final CachedEntityData entity) {
        final int renderDistance = RenderDistanceManager.getRenderDistanceDimension(entity.dimensionID);
        final WorldCachedPlayersData source = WorldCachedPlayersData.get(entity.dimensionID);
        return getPlayersWithinRenderDistance(entity.getChunkCoordX(), entity.getChunkCoordZ(), renderDistance, source);
    }

    public static Set<EntityPlayerDataProvider> getPlayersWithinRenderDistance(final EntityDataProvider entity) {
        final int renderDistance = RenderDistanceManager.getRenderDistanceDimension(entity.getDimensionID());
        final WorldCachedPlayersData source = WorldCachedPlayersData.get(entity);
        return getPlayersWithinRenderDistance(entity.getChunkCoordX(), entity.getChunkCoordZ(), renderDistance, source);
    }

//    public static Set<CachedPlayerData> getPlayersWithinRenderDistance(
    public static Set<EntityPlayerDataProvider> getPlayersWithinRenderDistance(
            final int x, final int z, final int renderDistance,
            final WorldCachedPlayersData source
    ) {
        final Set<EntityPlayerDataProvider> passedPlayers = new HashSet<>();
        for (final CachedPlayerData playerData : source.cachedPlayers) {
            if (playerData.isWithingDistance(x, z, renderDistance)) {
                passedPlayers.add(playerData);
            }
        }
        return passedPlayers;
    }

    public static WorldCachedPlayersData get(final EntityDataProvider entity) {
        return get(entity.getWorld_Actual());
    }

    @Deprecated
    public static WorldCachedPlayersData get(final Entity entity) {
        return get(entity.getEntityWorld());
    }

    public static WorldCachedPlayersData get(final int dimensionID) {
        return get(DimensionManager.getWorld(dimensionID));
    }

    public static WorldCachedPlayersData get(final World world) {
        final MapStorage storage = world.getMapStorage();
        WorldCachedPlayersData data = (WorldCachedPlayersData) storage.getOrLoadData(WorldCachedPlayersData.class, DATA_NAME);
        if (data == null) {
            data = new WorldCachedPlayersData();
            storage.setData(DATA_NAME, data);
        }
        return data;
    }

    public CachedPlayerData getPlayerDataFromCache(final String playerName) {
        for (final CachedPlayerData playerData : cachedPlayers) {
            if (playerData.name.equals(playerName)) {
                return playerData;
            }
        }

        throw new RuntimeException("Unable to find " + CachedPlayerData.class.getSimpleName()
                + " for player " + playerName + ": a player with this name is not saved in the world's NBT.");
    }
}