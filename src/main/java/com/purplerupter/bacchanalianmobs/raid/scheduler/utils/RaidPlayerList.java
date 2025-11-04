package com.purplerupter.bacchanalianmobs.raid.scheduler.utils;

import java.util.List;
import java.util.Objects;

public class RaidPlayerList {

    public final String playerName;
    public final short dimension;

    public RaidPlayerList(String playerName, short dimension) {
        this.playerName = playerName;
        this.dimension = dimension;
    }

    public static boolean containsPlayer(List<RaidPlayerList> list, String playerName) {
        for (RaidPlayerList entry : list) {
            if (entry.playerName.equals(playerName)) {
                return true;
            }
        }
        return false;
    }

//    public static List<RaidPlayerList> removeEntry(List<RaidPlayerList> lists, String playerName) {
//        List<RaidPlayerList> newList = new ArrayList<>();
//        for (RaidPlayerList entry : lists) {
//            if (entry.playerName.equals(playerName)) {
//                continue;
//            }
//            newList.add(entry);
//        }
//        return newList;
//    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        RaidPlayerList that = (RaidPlayerList) obj;
        return playerName.equals(that.playerName) && dimension == that.dimension;
    }

    @Override
    public int hashCode() {
        return Objects.hash(playerName, dimension);
    }

    @Override
    public String toString() {
        return "Player: " + this.playerName + " // Dimension: " + this.dimension;
    }

}
