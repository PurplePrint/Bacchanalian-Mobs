package com.purplerupter.bacchanalianmobs.lords.spawn.data;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Objects;

public class LordCompressionStorage {
    public final String playerName;
    public final short dimension;
    public final String mobID;
    public int canceledMobsCount;

    public LordCompressionStorage(@Nullable String playerName, short dimension, String mobID, int canceledMobsCount) {
        this.playerName = playerName;
        this.dimension = dimension;
        this.mobID = mobID;
        this.canceledMobsCount = canceledMobsCount;
    }

    public static LordCompressionStorage getStorageForPlayer(String playerName, short dimension, String mobID, List<LordCompressionStorage> list) {
        for (LordCompressionStorage storage : list) {
            if (storage.playerName.equals(playerName)) {
                if (storage.dimension == dimension && storage.mobID.equals(mobID)) {
                    return storage;
                }
            }
        }
//        return new LordCompressionStorage(playerName, dimension, mobID, 0);
        return null;
    }

    public static LordCompressionStorage anyStorageForMob(List<LordCompressionStorage> list, String mobID, short dimension) {
        if (list.isEmpty())
            return createNewStorageNoPlayer(mobID, dimension);
        for (LordCompressionStorage storage : list) {
            if (storage.mobID.equals(mobID) && storage.dimension == dimension) {
                return storage;
            }
        }
        return createNewStorageNoPlayer(mobID, dimension);
    }

    private static LordCompressionStorage createNewStorageNoPlayer(String mobID, short dimension) {
        return new LordCompressionStorage(null, dimension, mobID, 0);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        LordCompressionStorage that = (LordCompressionStorage) obj;
        return playerName.equals(that.playerName) && dimension == that.dimension && mobID.equals(that.mobID);
    }

    @Override
    public int hashCode() {
        return Objects.hash(playerName, dimension, mobID);
    }

    @Override
    public String toString() {
        return "Storage: player=" + this.playerName + ", mobID=" + this.mobID + ", in dimension " + this.dimension + ". Canceled mobs count: " + this.canceledMobsCount;
    }
}
