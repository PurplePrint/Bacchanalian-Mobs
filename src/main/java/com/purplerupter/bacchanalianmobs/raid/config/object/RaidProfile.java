package com.purplerupter.bacchanalianmobs.raid.config.object;

import java.util.List;

public class RaidProfile {

    public static final int DEFAULT_RAID_DURATION = 12_000;

    public final String profileName;
    public final String messageTranslationKey; // TODO ???
    public int duration = DEFAULT_RAID_DURATION;
    public final List<RaidMobSpawn> mobSpawns;

    public RaidProfile(String profileName, String messageTranslationKey, int duraton, List<RaidMobSpawn> mobSpawns) {
        this.profileName = profileName;
        this.messageTranslationKey = messageTranslationKey;
        this.duration = duraton;
        this.mobSpawns = mobSpawns;
    }

    @Override
    public String toString() {
        return "Profile name: " + this.profileName + ", message key: " + this.messageTranslationKey
                + ", duration: " + this.duration + ".\n" +
                "MOB SPAWNS: \n\n" + mobSpawnsToString(this.mobSpawns) + "\nEnd of profile.";
    }

    private static String mobSpawnsToString(List<RaidMobSpawn> mobSpawns) {
        String returnString = "";
        int number = 1;
        for (RaidMobSpawn mobSpawn : mobSpawns) {
            returnString = returnString + "n" + number + " called " + mobSpawn.spawnName + ":\n";
            returnString = returnString + mobSpawn.toString();
            returnString = returnString + "\n  ===  ===  ===  \n";
            number++;
        }
        return returnString;
    }
}
