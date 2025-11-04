package com.purplerupter.bacchanalianmobs.lords.spawn.data;

import java.util.List;
import java.util.Objects;

public class LordPreferredDistanceStorage {
    public final String playerName;
    public final short dimension;
    public final String mobID;
    public int failedAttempts;

    public LordPreferredDistanceStorage(String playerName, short dimension, String mobID, int failedAttempts) {
        this.playerName = playerName;
        this.dimension = dimension;
        this.mobID = mobID;
        this.failedAttempts = failedAttempts;
    }

    public static LordPreferredDistanceStorage getStorageForPlayer(String playerName, short dimension, String mobID, List<LordPreferredDistanceStorage> list) {
        for (LordPreferredDistanceStorage storage : list) {
            if (storage.playerName.equals(playerName)) {
                if (storage.dimension == dimension && storage.mobID.equals(mobID)) {
                    return storage;
                }
            }
        }
//        return new LordPreferredDistanceStorage(playerName, dimension, mobID, 0);
        LordPreferredDistanceStorage storage = new LordPreferredDistanceStorage(playerName, dimension, mobID, 0);
        list.add(storage);
        return storage;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        LordPreferredDistanceStorage that = (LordPreferredDistanceStorage) obj;
        return playerName.equals(that.playerName) && dimension == that.dimension && mobID.equals(that.mobID);
    }

    @Override
    public int hashCode() {
        return Objects.hash(playerName, dimension, mobID);
    }
}
