package com.purplerupter.bacchanalianmobs.raid.scheduler;

import com.purplerupter.bacchanalianmobs.raid.config.object.RaidProfile;
import com.purplerupter.bacchanalianmobs.raid.scheduler.utils.RaidPlayerList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

import static com.purplerupter.bacchanalianmobs.etc.utils.world.TimeUtils.isNightPadded;
import static com.purplerupter.bacchanalianmobs.aaalib.util.nbt.PlayerTag.getPersistent;
import static com.purplerupter.bacchanalianmobs.raid.RaidMain.RAID_STRING;
import static com.purplerupter.bacchanalianmobs.raid.config.RaidConfig.getRaidProfileForPlayer;
import static com.purplerupter.bacchanalianmobs.raid.executing.RaidTick.oneTimeActionsAlreadyProcessed;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.tick.RaidSchedulerTick.*;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.utils.Notify.notifyPlayerAboutDelayedRaidByArea;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.utils.Notify.notifyPlayerAboutDelayedRaidNextNight;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.utils.RaidPlayerList.containsPlayer;

public class RaidScheduler {

    //    public static final Map< String, Short > playersWithRaid = new HashMap<>();
    public static final List<RaidPlayerList> playersWithRaid = new ArrayList<>();
    public static final String ACTIVE_RAID_TAG = RAID_STRING + "RaidActive";
    public static final String ACTIVE_DELAYED_RAID_TAG = RAID_STRING + "RaidActive_Delayed";
    public static final List<String> playersWithDelayedRaid = new ArrayList<>();
    public static final String DELAYED_RAID_TAG = RAID_STRING + "RaidDelayed";
    public static final List<String> playersWithRaidNextNight = new ArrayList<>();
    public static final String RAID_NEXT_NIGHT = RAID_STRING + "RaidNextNight";
    public static final String RAID_NEXT_NIGHT_STATE = RAID_STRING + "NextNight_State";
//    public static final String RAID_NEXT_NIGHT_DAY_NUMBER = RAID_STRING + "NextNight_Day";
//    public static final String RAID_NEXT_NIGHT_ONE_MORE = RAID_STRING + "NextNight_OneMore";

    public static final List<String> playersWithFinishedRaid = new ArrayList<>();
    public static final String RAID_IS_FINISHED = RAID_STRING + "RaidIsFinished";

    public static final List<String> skippedPlayersByMissingProfile = new ArrayList<>();
    public static final String SKIP_CAUSE_MISSING_PROFILE = RAID_STRING + "SkipRaidCauseMissingProfile";

    public static final String ONE_TIME_RAID_ACTIONS_FINISHED = RAID_STRING + "OneTimeRaidActionsFinished";

    public static void noRaidProfileForPlayer(EntityPlayer player, boolean delayed) {
        if (debug) { System.out.println("Something went wrong: selected profile for player " + player.getName()
                + " is null! Unable to run raid for this player!"); }

        skippedPlayersByMissingProfile.add(player.getName());
        getPersistent(player).setBoolean(SKIP_CAUSE_MISSING_PROFILE, true);

        // TODO переделать
        if (delayed) {
            player.sendMessage(new TextComponentString("Unable to start delayed raid for you: there is no profile!"));
        } else {
            player.sendMessage(new TextComponentString("No raid for you!"));
        }
    }

//    public static void startRaidForPlayer(EntityPlayer player, RaidProfile profile) {
//        startRaidForPlayer(player, profile, false);
//    }

    public static void startRaidForPlayer(EntityPlayer player, RaidProfile profile, boolean delayedRaid, boolean command) {
        if (containsPlayer(playersWithRaid, player.getName())) {
            if (debug) { System.out.println("Player " + player.getName()
                    + " already has an active raid. Unable to start another one."); }
            return;
        }

        NBTTagCompound persistentTag = getPersistent(player);

        if (!anyActiveRaid)
            anyActiveRaid = true;
        persistentTag.setBoolean(ACTIVE_RAID_TAG, true);
        if (delayedRaid) {
            persistentTag.setBoolean(ACTIVE_DELAYED_RAID_TAG, true);
        }
        playersWithRaid.add(new RaidPlayerList(player.getName(), (short) player.dimension));

        // TODO сделать нормальное применение этих данных
        if (command) {
            int raidNumber = 0;
            if (persistentTag.hasKey(TOTAL_RAID_COUNT_FOR_PLAYER)) {
                raidNumber = persistentTag.getInteger(TOTAL_RAID_COUNT_FOR_PLAYER);
            }
            raidNumber++;
            persistentTag.setInteger(TOTAL_RAID_COUNT_FOR_PLAYER, raidNumber);

            persistentTag.setBoolean(ONE_TIME_RAID_ACTIONS_FINISHED, true);
        }

        raidProfileForPlayer.put(player.getName(), profile);
        if (debug) { System.out.println("Raid profile is: " + profile.toString()); }
        persistentTag.setString(SELECTED_PROFILE, profile.profileName);

        player.sendMessage(new TextComponentString("Raid with profile name "
                + profile.profileName + " was started for you."
                + (delayedRaid ? " This raid was delayed!" : "")
        ));
    }

    public static void addDelayedRaidForPlayer(EntityPlayer player) {
        getPersistent(player).setBoolean(DELAYED_RAID_TAG, true);
        playersWithDelayedRaid.add(player.getName());
        notifyPlayerAboutDelayedRaidByArea(player);
    }

    public static void startRaidNextNight(EntityPlayer player) {
        boolean isDay = !isNightPadded(player.world);
        byte state = isDay ? (byte) 1 : (byte) 2;
        startRaidNextNight(player, state);
    }

    public static void startRaidNextNight(EntityPlayer player, byte state) {
        NBTTagCompound persistent = getPersistent(player);

        persistent.setBoolean(RAID_NEXT_NIGHT, true);
        persistent.setByte(RAID_NEXT_NIGHT_STATE, state);
//        getPersistent(player).setInteger(RAID_NEXT_NIGHT_DAY_NUMBER, getCurrentDayNumber(player.world));
        playersWithRaidNextNight.add(player.getName());
        persistent.setBoolean(DELAYED_RAID_TAG, false);
        playersWithDelayedRaid.remove(player.getName());
        notifyPlayerAboutDelayedRaidNextNight(player);
    }

    public static void startActivatedDelayedRaid(EntityPlayer player, World world) {
        String name = player.getName();
        NBTTagCompound persistentTag = getPersistent(player);

        playersWithRaidNextNight.remove(name);
        persistentTag.removeTag(RAID_NEXT_NIGHT);
        persistentTag.removeTag(RAID_NEXT_NIGHT_STATE);

        RaidProfile profile = oneTimeActionsForProfile(player, name, persistentTag, world, true);
        if (profile != null) {
            playersWithRaid.add(new RaidPlayerList(name, (short) player.dimension));
            startRaidForPlayer(player, profile, true, false);
        }
    }

    public static void stopRaidForPlayer(EntityPlayer player) {
//        getPersistent(player).setBoolean(ACTIVE_RAID_TAG, false);
//        playersWithRaid.remove(player.getName());
        RaidPlayerList entryToRemove = null;
        for (RaidPlayerList entry : playersWithRaid) {
            if (entry.playerName.equals(player.getName())) {
                entryToRemove = entry;
                break;
            }
        }
        if (entryToRemove != null) {
            playersWithRaid.remove(entryToRemove);
        }
        playersWithFinishedRaid.add(player.getName());
        getPersistent(player).setBoolean(RAID_IS_FINISHED, true);

        raidProfileForPlayer.remove(player.getName());
        resetPlayerTag(player, SELECTED_PROFILE);

        resetPlayerTag(player, ACTIVE_RAID_TAG);
        resetPlayerTag(player, ACTIVE_DELAYED_RAID_TAG);
        resetPlayerTag(player, ONE_TIME_RAID_ACTIONS_FINISHED);

        oneTimeActionsAlreadyProcessed.remove(player.getName());

        resetPlayerTag(player, RAID_NEXT_NIGHT_STATE);
        resetPlayerTag(player, RAID_NEXT_NIGHT);

        player.sendMessage(new TextComponentString("Raid was stopped for you"));
        findAnotherActiveRaid(); // Если список игроков с активным рейдом пуст, нужно оповестить об этом планировщик
//        System.out.println("Player persistent tag: " + getPersistent(player));
    }

    public static void resetRaidCycle_Global(World world) {
        System.out.println("Reset raid cycle global");
        // Сбросить значения тегов, актуальных для планирования предыдущего рейда, и обнулить списки
        for (RaidPlayerList entry : playersWithRaid) {
            resetPlayerTagByName(entry.playerName, ACTIVE_RAID_TAG, world);
            resetPlayerTagByName(entry.playerName, ONE_TIME_RAID_ACTIONS_FINISHED, world);
        }
        playersWithRaid.clear();
        for (String name : skippedPlayersByMissingProfile) {
            resetPlayerTagByName(name, SKIP_CAUSE_MISSING_PROFILE, world);
            resetPlayerTagByName(name, ONE_TIME_RAID_ACTIONS_FINISHED, world);
        }
        skippedPlayersByMissingProfile.clear();
        alreadyNotifiedPlayers_RaidTonight.clear();

        for (String name : playersWithFinishedRaid) {
            resetPlayerTagByName(name, RAID_IS_FINISHED, world);
        }
        playersWithFinishedRaid.clear();
    }

    public static void resetPlayerTagByName(String playerName, String tagName, World world) {
        EntityPlayer player;
        try {
            player = world.getMinecraftServer().getServer().getPlayerList().getPlayerByUsername(playerName);
            resetPlayerTag(player, tagName);
        } catch (Exception e) {
            System.out.println("Unable to reset NBT tag " + tagName + " for player " + playerName + " (see below)");
            e.printStackTrace();
        }
    }

    public static void resetPlayerTag(EntityPlayer player, String tagName) {
        getPersistent(player).removeTag(tagName);
    }

    private static void findAnotherActiveRaid() {
        if (playersWithRaid.isEmpty()) {
            anyActiveRaid = false;
            tempBool = false;
        }
        else System.out.println(playersWithRaid); // TODO remove
    }

    public static RaidProfile oneTimeActionsForProfile(EntityPlayer player, String name, NBTTagCompound persistentTag,
                                                       World world, boolean delayed) {
        if (debug) { System.out.println("Perform one-time raid actions for player " + name); }

        int raidNumber = 0;
        if (persistentTag.hasKey(TOTAL_RAID_COUNT_FOR_PLAYER)) {
            raidNumber = persistentTag.getInteger(TOTAL_RAID_COUNT_FOR_PLAYER);
        }
        raidNumber++;
        persistentTag.setInteger(TOTAL_RAID_COUNT_FOR_PLAYER, raidNumber);

        RaidProfile profile = getRaidProfileForPlayer(player, world, raidNumber);
        if (profile == null) {
            getPersistent(player).setBoolean(ONE_TIME_RAID_ACTIONS_FINISHED, true);
            noRaidProfileForPlayer(player, delayed);
            return null; // TODO ???
        }
        if (debug) { System.out.println("Raid profile is: " + profile.toString()); }
        persistentTag.setString(SELECTED_PROFILE, profile.profileName);

        persistentTag.setBoolean(ONE_TIME_RAID_ACTIONS_FINISHED, true);
        return profile;
    }

    public static boolean isDelayedRaidForPlayer(EntityPlayer player) {
        if (getPersistent(player).hasKey(DELAYED_RAID_TAG)) {
            if (getPersistent(player).getBoolean(DELAYED_RAID_TAG)) {
                return true;
            }
        }
        return false;
    }
}
