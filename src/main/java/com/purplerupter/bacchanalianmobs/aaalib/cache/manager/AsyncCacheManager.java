package com.purplerupter.bacchanalianmobs.aaalib.cache.manager;

import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedPlayerData;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AsyncCacheManager {
    public static final Map< Integer, ConcurrentHashMap<UUID, CachedPlayerData> > PER_DIMENSIONAL_CACHED_PLAYERS = new ConcurrentHashMap<>();


}