package com.purplerupter.bacchanalianmobs.dynamicdifficulty.utils;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedEntityData;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedPlayerData;
import com.purplerupter.bacchanalianmobs.aaalib.datastructures.set.RandomElement;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityPlayerDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.systems.conditions.NearbyPlayers_old;
import com.purplerupter.bacchanalianmobs.aaalib.systems.targetplayer.GetTargetPlayer;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.DynamicDifficulty;
import it.unimi.dsi.fastutil.doubles.DoubleOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.entity.Entity;

import javax.annotation.Nullable;
import java.math.BigInteger;
import java.util.Collections;
import java.util.Random;
import java.util.Set;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.dynamicdifficulty.MultiplayerDifficultyAndTimeModeConfig.*;
import static com.purplerupter.bacchanalianmobs.etc.utils.DimensionTimeTracker.getTimeInDimension;

public class NearbyDifficulty {

    public static final byte MODE_EQUIPMENT = 1;
    public static final byte MODE_SCALING_PROPS = 2;
    public static final byte MODE_FEATURES = 4;
    public static final byte MODE_CONDITIONS = 5;
    public static final byte MODE_MULTIPLIERS = 10;

//    public static double getNearbyDifficulty(final CachedEntityData entity, final byte mode) {
    public static double getNearbyDifficulty(final EntityDataProvider entity, final byte mode) {
//        final Set<CachedPlayerData> nearbyPlayers = NearbyPlayers_old.getNearbyPlayersActual(entity);
        final Set<EntityPlayerDataProvider> nearbyPlayers = NearbyPlayers_old.getNearbyPlayersActual(entity);
//        final @Nullable CachedPlayerData targetPlayer = GetTargetPlayer.getTargetPlayerData(entity); // Target player == the nearest player
        final @Nullable EntityPlayerDataProvider targetPlayer = GetTargetPlayer.getTargetPlayerData(entity); // Target player == the nearest player
        return getNearbyDifficulty(entity, nearbyPlayers, targetPlayer, mode);
    }

//    public static double getNearbyDifficulty_OLD_METHOD(final Entity entity, final byte mode) {
//        final Set<CachedPlayerData> nearbyPlayers = NearbyPlayers_old.getNearbyPlayersActual(entity);
//        final @Nullable CachedPlayerData targetPlayer = GetTargetPlayer.getTargetPlayerData(entity); // Target player == the nearest player
//        return getNearbyDifficulty_OLD_METHOD(nearbyPlayers, targetPlayer, mode);
//    }

    public static double getNearbyDifficulty(final Entity entity, final byte mode) {
        return getNearbyDifficulty(CachedEntityData.getCacheFromEntity(entity), mode);
    }

//    private static double getNearbyDifficulty_OLD_METHOD(final Set<CachedPlayerData> nearbyPlayers, final @Nullable CachedPlayerData targetPlayer, final byte mode) {
    private static double getNearbyDifficulty(
//            final CachedEntityData entity, // Используется для вызова difficultyFallback()
            final EntityDataProvider entity,
//            final Set<CachedPlayerData> nearbyPlayers, final @Nullable CachedPlayerData targetPlayer, final byte mode
            final Set<EntityPlayerDataProvider> nearbyPlayers, final @Nullable EntityPlayerDataProvider targetPlayer, final byte mode
    ) {
        final boolean noDifficultySourceFallback;

        if (nearbyPlayers.isEmpty() && targetPlayer != null) {
            nearbyPlayers.add(targetPlayer);
            noDifficultySourceFallback = false;

        } else if (nearbyPlayers.isEmpty() && targetPlayer == null) {
            noDifficultySourceFallback = true;

        } else {
            noDifficultySourceFallback = false;
        }

        if (noDifficultySourceFallback) {
            return DynamicDifficulty.difficultyFallback(entity);
        }

        final DoubleOpenHashSet nearbyPlayersDifficulties = getNearbyPlayersDifficulties(nearbyPlayers);


        final String nearbyMode;
        switch (mode) {
            case MODE_EQUIPMENT:
                nearbyMode = equipmentDifficultyMode; break;
            case MODE_SCALING_PROPS:
                nearbyMode = scalingPropsHealthDifficultyMode; break;
//            case 3:
//                nearbyMode = scalingPropsHealthTimeMode; break;
            case MODE_FEATURES: // Features config mode
                nearbyMode = featuresScaleDifficultyMode; break;
            case MODE_CONDITIONS: // Conditions
                nearbyMode = conditionsDifficultyMode; break;
            case MODE_MULTIPLIERS:
                nearbyMode = multipliersDifficultyMode; break;
            default:
                if (debug) { System.out.println("Error! nearbyMode not specified"); }
                nearbyMode = null; break;
        }

        if (nearbyMode != null) {
            final double returnValue;
            switch (nearbyMode) {
                case "MAX":
                    returnValue = Collections.max(nearbyPlayersDifficulties);
//                    if (debug) { System.out.println("The 'MAX' difficulty selection mode chosen. Return this amount of points: " + returnValue); }
                    return returnValue;

                case "MIN":
                    returnValue = Collections.min(nearbyPlayersDifficulties);
//                    if (debug) { System.out.println("The 'MIN' difficulty selection mode chosen. Return this amount of points: " + returnValue); }
                    return returnValue;

                case "RANDOM":
//                    Random random = new Random();
//                    returnValue = nearbyPlayersDifficulties.get(random.nextInt(nearbyPlayersDifficulties.size()));
                    returnValue = RandomElement.getRandomElement(nearbyPlayersDifficulties, BacchanalianMobs.random);
//                    if (debug) { System.out.println("The 'RANDOM' difficulty selection mode chosen. Return this amount of points: " + returnValue); }
                    return returnValue;

                case "AVERAGE":
                    int size = nearbyPlayersDifficulties.size();
                    double sum = 0;
                    for (final double value : nearbyPlayersDifficulties) {
                        sum += value;
                    }
                    returnValue = sum / (double) size;
//                    if (debug) { System.out.println("The 'AVERAGE' difficulty selection mode chosen. Return this amount of points: " + returnValue); }
                    return returnValue;

                case "NEAREST":
//                    final CachedPlayerData targetPlayer = GetTargetPlayer.getTargetPlayerData(entity); // Target player == the nearest player
                    if (targetPlayer == null) {
//                        Crash.crashGameIfAllowed();
//                        return 0;
                        return DynamicDifficulty.difficultyFallback(entity);
                    }
//                    return targetPlayer.persistent.getDouble(DynamicDifficulty.DIFFICULTY_POINTS_NBT_TAG);
//                    return targetPlayer.getPersistentNBT().getDouble(DynamicDifficulty.DIFFICULTY_POINTS_NBT_TAG);
                    return targetPlayer.readFromPersistentNBT(nbt -> nbt.getDouble(DynamicDifficulty.DIFFICULTY_POINTS_NBT_TAG));

                default:
//                    if (debug) { System.out.println("Error! The nearby mode is invalid. It's: " + equipmentDifficultyMode + ". Valid values: " +
//                            "\"MAX\", \"MIN\", \"RANDOM\", \"AVERAGE\"."); }
//                    return 0;
                    return DynamicDifficulty.difficultyFallback(entity);
            }

        } else {
            System.err.println("nearbyMode is null");
//            return 0;
            return DynamicDifficulty.difficultyFallback(entity);
        }
    }

//    private static DoubleOpenHashSet getNearbyPlayersDifficulties(final Set<CachedPlayerData> nearbyPlayers) {
    private static DoubleOpenHashSet getNearbyPlayersDifficulties(final Set<EntityPlayerDataProvider> nearbyPlayers) {
        final DoubleOpenHashSet nearbyPlayersDifficulties = new DoubleOpenHashSet();
        for (final EntityPlayerDataProvider playerData : nearbyPlayers) {
//            final NBTTagCompound persistentData = playerData.persistent;
//            final NBTTagCompound persistentData = playerData.getPersistentNBT();
//            double playerDifficultyAmount = persistentData.getDouble(DynamicDifficulty.DIFFICULTY_POINTS_NBT_TAG); // TODO Нужно ли хранить в поле объекта напрямую???
            final double playerDifficultyAmount = playerData.readFromPersistentNBT(
                    nbt -> nbt.getDouble(DynamicDifficulty.DIFFICULTY_POINTS_NBT_TAG)
            ); // TODO Нужно ли хранить в поле объекта напрямую???

            nearbyPlayersDifficulties.add(playerDifficultyAmount);
        }

        if (nearbyPlayersDifficulties.isEmpty()) {
//            if (debug) { System.out.println("The nearbyPlayersDifficulties is empty or null. It will be replaced with default value (0)"); }
            nearbyPlayersDifficulties.add(0D);
        }
        return nearbyPlayersDifficulties;
    }

//    public static long getNearbyTime(final Entity entity, final byte mode) {
    public static long getNearbyTime(final EntityDataProvider entity, final byte mode) {
        final Set<EntityPlayerDataProvider> nearbyPlayers = NearbyPlayers_old.getNearbyPlayersActual(entity);
//        final CachedPlayerData targetPlayer = GetTargetPlayer.getTargetPlayerData(entity);
        final EntityPlayerDataProvider targetPlayer = GetTargetPlayer.getTargetPlayerData(entity);
        return getNearbyTime(nearbyPlayers, targetPlayer, mode);
    }

    @Deprecated
    public static long getNearbyTime(final CachedEntityData entity, final byte mode) {
        final Set<EntityPlayerDataProvider> nearbyPlayers = NearbyPlayers_old.getNearbyPlayersActual(entity);
//        final CachedPlayerData targetPlayer = GetTargetPlayer.getTargetPlayerData(entity);
        final EntityPlayerDataProvider targetPlayer = GetTargetPlayer.getTargetPlayerData(entity);
        return getNearbyTime(nearbyPlayers, targetPlayer, mode);
    }

//    public static long getNearbyTime(final Entity entity) {
//    private static long getNearbyTime(final Set<CachedPlayerData> nearbyPlayers, final CachedPlayerData targetPlayer, final byte mode) {
    private static long getNearbyTime(final Set<EntityPlayerDataProvider> nearbyPlayers, final EntityPlayerDataProvider targetPlayer, final byte mode) {
//        List<EntityPlayerMP> nearbyPlayers = getNearbyPlayers(entity);
//        final Set<CachedPlayerData> nearbyPlayers = getNearbyPlayers(entity);
//        List<Long> nearbyPlayersTimeList = new ArrayList<>();
        final LongOpenHashSet nearbyPlayersTimeList = new LongOpenHashSet();
        long returnValue;

        if (!nearbyPlayers.isEmpty() && nearbyPlayers != null) {
//            for (EntityPlayerMP player : nearbyPlayers) {
            for (final EntityPlayerDataProvider player : nearbyPlayers) {
                if (debug) { System.out.println("A player: " + player); }
                long time = getTimeInDimension(player);
                if (debug) { System.out.println("Time amount for this player: " + time); }

                nearbyPlayersTimeList.add(time);
            }
        } else { if (debug) { System.out.println("The list of nearby players is empty or null! Return '0'"); } return 0; }

        if (debug) { System.out.println(nearbyPlayersTimeList); }
        final String nearbyMode;
        switch (mode) {
            case MODE_EQUIPMENT:
                nearbyMode = equipmentDifficultyMode; break;
            case MODE_SCALING_PROPS:
                nearbyMode = scalingPropsHealthDifficultyMode; break;
//            case 3:
//                nearbyMode = scalingPropsHealthTimeMode; break;
            case MODE_FEATURES: // Features config mode
                nearbyMode = featuresScaleDifficultyMode; break;
            case MODE_CONDITIONS: // Conditions
                nearbyMode = conditionsDifficultyMode; break;
            case MODE_MULTIPLIERS:
                nearbyMode = multipliersDifficultyMode; break;
            default:
                if (debug) { System.out.println("Error! nearbyMode not specified"); }
                nearbyMode = null; break;
        }
//        switch (scalingPropsHealthTimeMode) {
        if (nearbyMode != null) {
            switch (nearbyMode) {
                case "MAX":
                    returnValue = Collections.max(nearbyPlayersTimeList);
                    if (debug) { System.out.println("The 'MAX' time selection mode chosen. Return this amount of time: " + returnValue); }
                    return returnValue;

                case "MIN":
                    returnValue = Collections.min(nearbyPlayersTimeList);
                    if (debug) { System.out.println("The 'MIN' time selection mode chosen. Return this amount of time: " + returnValue); }
                    return returnValue;

                case "RANDOM":
                    Random random = new Random();
//                returnValue = nearbyPlayersTimeList.get(random.nextInt(nearbyPlayersTimeList.size()));
                    returnValue = RandomElement.getRandomElement(nearbyPlayersTimeList, random);
                    if (debug) { System.out.println("The 'RANDOM' time selection mode chosen. Return this amount of time: " + returnValue); }
                    return returnValue;

                case "AVERAGE":
                    int size = nearbyPlayersTimeList.size();
//                double sum = 0;
                    BigInteger sum = BigInteger.valueOf(0);
                    for (long value : nearbyPlayersTimeList) {
                        sum.add(BigInteger.valueOf(value));
                    }
                    returnValue = sum.divide(BigInteger.valueOf(size)).longValue();
                    if (debug) { System.out.println("The 'AVERAGE' time selection mode chosen. Return this amount of time: " + returnValue); }
                    return returnValue;

                case "NEAREST":
                    if (targetPlayer == null) {
                        return 0;
                    }
                    return getTimeInDimension(targetPlayer);

                default:
                    if (debug) { System.out.println("Error! The nearby mode is invalid. It's: " + equipmentDifficultyMode + ". Valid values: " +
                                "\"MAX\", \"MIN\", \"RANDOM\", \"AVERAGE\"."); }
                    return 0;
            }

        } else {
            System.out.println("nearbyMode is null");
            return 0;
        }
    }
}
