package com.purplerupter.bacchanalianmobs.reaching.main;

import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobBreaking;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobFeatures;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobPillarBreaking;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobPillaring;
import com.purplerupter.bacchanalianmobs.etc.datastorage.features.CustomJumpOverPit;
import com.purplerupter.bacchanalianmobs.etc.utils.entity.ValidEntityClass;
import com.purplerupter.bacchanalianmobs.reaching.ai.BreakPillarAI;
import com.purplerupter.bacchanalianmobs.targetselection.ITargetAndReaching;
import com.purplerupter.bacchanalianmobs.transport.config.TransportConfig;
import com.purplerupter.bacchanalianmobs.reaching.ai.AdvancedReachingAI;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.entity.EntityLiving;

import javax.annotation.Nullable;
import java.util.*;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class AdvancedTargetReachingMain {

//    public static final Map<Integer, EnumReachTargetAI> REACH_AI_PRIORITIES = new HashMap<>(); // smaller number = more important
    public static final Int2ObjectOpenHashMap<EnumReachTargetAI> REACH_AI_PRIORITIES = new Int2ObjectOpenHashMap<>(); // smaller number = more important
    private static final Object prioritiesMonitor = new Object();
    public static final int PRIORITY_MIN = 100;
    public static final int PRIORITY_MAX = 10_000;

    public static IntSet getPrioritiesKeySet() {
        synchronized (prioritiesMonitor) {
            return REACH_AI_PRIORITIES.keySet();
        }
    }

//    public static void setAdvancedReachingForMob(
    public static AdvancedReachingAI setAdvancedReachingForMob(
            final EntityLiving mob,
            final @Nullable CustomMobFeatures features,
            final @Nullable CustomMobBreaking breaking, final @Nullable CustomMobPillaring pillaring,
            final @Nullable TransportConfig transport,
            final @Nullable CustomJumpOverPit jumpOverPit, final @Nullable CustomMobPillarBreaking pillarBreaking
    ) {
//        final Set<EnumReachTargetAI> availableAIs = new HashSet<>();
        final EnumSet<EnumReachTargetAI> availableAIs = EnumSet.noneOf(EnumReachTargetAI.class);

        final AdvancedReachingAI reachingAI = new AdvancedReachingAI(
                mob, availableAIs,
                breaking, pillaring, transport, jumpOverPit, pillarBreaking
        );

//        if (isTransportFlightForced(transport))
//            availableAIs.add(EnumReachTargetAI.TRANSPORT_FLIGHT_FORCED);
        if (isShortLeapAvailable(features, mob))
            availableAIs.add(EnumReachTargetAI.SHORT_LEAP);
        if (isJumpOverPitAvailable(jumpOverPit, mob))
            availableAIs.add(EnumReachTargetAI.JUMP_OVER_PIT);
        if (isPillarBreakingAvailable(pillarBreaking, mob)) {
            availableAIs.add(EnumReachTargetAI.PILLAR_BREAKER);
            setPillarBreakingAI(mob, pillarBreaking, reachingAI);
        }
        if (isTransportFlightAvailable(transport))
            availableAIs.add(EnumReachTargetAI.TRANSPORT_FLIGHT);
        if (isPillaringAvailable(pillaring))
            availableAIs.add(EnumReachTargetAI.PILLARING);
        if (isDiggingAvailable(breaking))
            availableAIs.add(EnumReachTargetAI.DIGGING);

//        mob.tasks.addTask(AdvancedReachingAI.TASK_PRIORITY, new AdvancedReachingAI(
        // TODO временно. Возможно, есть более подходящее место, чтобы разместить этот код
//        mob.tasks.addTask(0, reachingAI);
        mob.tasks.addTask(reachingAI.getTaskPriority(), reachingAI);

        ((ITargetAndReaching) mob).setReachingLauncher(reachingAI);

        return reachingAI;
    }

    public static void initReachAIPriorities() {
        addEntryToPriorityMap(EnumReachTargetAI.DIGGING);
        addEntryToPriorityMap(EnumReachTargetAI.PILLARING);
        addEntryToPriorityMap(EnumReachTargetAI.PILLAR_BREAKER);
//        addEntryToPriorityMap(EnumReachTargetAI.TRANSPORT_SWIM);
        addEntryToPriorityMap(EnumReachTargetAI.TRANSPORT_FLIGHT);
        addEntryToPriorityMap(EnumReachTargetAI.JUMP_OVER_PIT);
        addEntryToPriorityMap(EnumReachTargetAI.SHORT_LEAP);
    }

    private static void addEntryToPriorityMap(EnumReachTargetAI reachTargetAI) {
        REACH_AI_PRIORITIES.put(getDefaultPriority(reachTargetAI), reachTargetAI);
    }

    private static int getDefaultPriority(EnumReachTargetAI reachTargetAI) {
        switch (reachTargetAI) {
//            case TRANSPORT_FLIGHT_FORCED:
//                return increasePriority(4);
            case TRANSPORT_LAVA:
                return increasePriority(5);
            case SHORT_LEAP:
                return increasePriority(7);
            case JUMP_OVER_PIT:
                return increasePriority(9);
            case PILLAR_BREAKER:
                return increasePriority(11);
            case TRANSPORT_FLIGHT:
                return increasePriority(13);
            case PILLARING:
                return increasePriority(20);
            case DIGGING:
                return increasePriority(22);
        }

        return Integer.MIN_VALUE;
    }

    private static int increasePriority(final int number) {
        return increasePriority(PRIORITY_MIN, number);
    }
    private static int increasePriority(final int startFrom, final int number) {
        return startFrom + (number * 10);
    }

    private static void setPillarBreakingAI(
            final EntityLiving mob, final CustomMobPillarBreaking pillarBreaking, final AdvancedReachingAI reachingAI
    ) {
        // TODO test
        if (false) {
            mob.tasks.addTask(BreakPillarAI.TASK_PRIORITY, new BreakPillarAI(
                    mob, pillarBreaking, reachingAI
            ));
        }
    }

    public static boolean isShortLeapAvailable(final @Nullable CustomMobFeatures features, final EntityLiving entity) {
        if (features == null) {
            return false;
        }
        if (features.shortLeap == null) {
            return false;
        }
        if (features.shortLeap.chancePerSecond <= 0
                || features.shortLeap.minimumInterval <= 0 || features.shortLeap.maximumInteval <= 0
                || features.shortLeap.leapDistance < 1) {
            return false;
        }

        return true;
    }

    public static boolean isJumpOverPitAvailable(final @Nullable CustomJumpOverPit jumpOverPit, final EntityLiving entity) {
        if (jumpOverPit == null) {
            return false;
        }
        if (jumpOverPit.leapConfig == null) {
            return false;
        }

        if (ValidEntityClass.isEntityFlying(entity)) {
            return false;
        }

        return true;
    }

    public static boolean isDiggingAvailable(@Nullable CustomMobBreaking breaking) {
        if (breaking == null) {
            return false;
        }

        if (!breaking.breakSoftBlocks && !breaking.breakStoneBlocks) {
            return false;
        }

        return true;
    }

    public static boolean isPillaringAvailable(@Nullable CustomMobPillaring pillaring) {
        if (pillaring == null) {
            return false;
        }

        if (!pillaring.allowPillaring) {
            return false;
        }

        return true;
    }

    public static boolean isPillarBreakingAvailable(final @Nullable CustomMobPillarBreaking pillarBreaking, final EntityLiving entity) {
        if (pillarBreaking == null) {
            if (debug) { System.out.println("Config object is null"); }
            return false;
        }

        if (CustomMobPillarBreaking.isInvalidEnum(pillarBreaking)) {
            if (debug) { System.err.println("Invalid enum"); }
            return false;
        }
        if (CustomMobPillarBreaking.isInvalidNumbers(pillarBreaking)) {
            if (debug) { System.err.println("Invalid numbers"); }
            return false;
        }

        if (ValidEntityClass.isEntityFlying(entity)) {
            return false;
        }

        return true;
    }

    public static boolean isLavaTransportAvailable() {
        // TODO

        return false;
    }

    public static boolean isTransportFlightForced(@Nullable TransportConfig transportConfig) {
        if (transportConfig == null) {
            return false;
        }

        return transportConfig.forceToFlight;
    }

    public static boolean isTransportFlightAvailable(@Nullable TransportConfig transportConfig) {
        if (transportConfig == null) {
//            Crash.crashGame(); // TODO зачем???
            return false;
        }

        return transportConfig.allowFlight;
    }

//    public static boolean isTransportSwimAvailable(@Nullable TransportConfig transportConfig) {
//        if (transportConfig == null) {
//            return false;
//        }
//
//        return transportConfig.allowBoat;
//    }
}
