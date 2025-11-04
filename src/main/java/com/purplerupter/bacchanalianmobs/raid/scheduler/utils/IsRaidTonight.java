package com.purplerupter.bacchanalianmobs.raid.scheduler.utils;

import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import net.minecraft.world.World;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

import static com.purplerupter.bacchanalianmobs.etc.utils.world.TimeUtils.getDayLength;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.RaidSchedulerConfig.intervalBetweenRaids;

public class IsRaidTonight {

//    private static int cachedDayNumber = -1;
    private static final Int2IntOpenHashMap cachedDayNumber = new Int2IntOpenHashMap(); // Это нужно исключительно для отладки, чтобы избежать слишком частых сообщений

    public static boolean isRaidTonight(final World world) {
        if (!cachedDayNumber.containsKey(world.provider.getDimension())) {
            cachedDayNumber.put(world.provider.getDimension(), -1);
        }

        int dayNumber = (int) (world.getWorldTime() / getDayLength()) + 1;
        final boolean raidTonight = (float) dayNumber % (float) intervalBetweenRaids == 0;

//        if (debug && dayNumber != cachedDayNumber.get(world.provider.getDimension())) {
        if (dayNumber != cachedDayNumber.get(world.provider.getDimension())) {
            System.out.println("Current day number: " + dayNumber + " || Interval between raids: " + intervalBetweenRaids
                    + " || Is raid tonight? " + raidTonight);
            // TODO remove debug
            System.out.println("(float) dayNumber % (float) intervalBetweenRaids == " + (float) dayNumber % (float) intervalBetweenRaids);
//            System.out.println("Is raid tonight? " + raidTonight);
            cachedDayNumber.put(world.provider.getDimension(), dayNumber);
        }

        return raidTonight;
    }
}