package com.purplerupter.bacchanalianmobs.aaalib.cache.data.world.main;

import com.purplerupter.bacchanalianmobs.aaalib.cache.data.util.PlayerID;
import com.purplerupter.bacchanalianmobs.aaalib.cache.manager.main.EnumUpdateFrequencyMode;

import java.util.HashSet;
import java.util.Set;

public class SnapshotRelatedDataBase {
    private long lastUpdateTime = 0;
    public EnumUpdateFrequencyMode updateFrequency;

    private final Set<PlayerID> playersCallingForUpdate = new HashSet<>(); // Игроки, находящиеся достаточно близко, чтобы прогружать чанк
    private final Set<PlayerID> playersCallingForEntitySpawn = new HashSet<>(); // Игроки, находящиеся достаточно близко, чтобы в этом чанке спавнились мобы. TODO механика из будущего

    public void setLastUpdateTime(final long time) {
        this.lastUpdateTime = time;
    }

    public long getLastUpdateTime() {
        return this.lastUpdateTime;
    }
}