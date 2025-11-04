package com.purplerupter.bacchanalianmobs.dynamicdifficulty.passive.effects;

import com.purplerupter.bacchanalianmobs.BMobsConstants;
import com.purplerupter.bacchanalianmobs.aaalib.util.math.IntFromFloatPlusOne;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.objects.DifficultyPointsTempStorage;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.common.util.Constants;

import java.util.Collection;

import static com.purplerupter.bacchanalianmobs.dynamicdifficulty.changers.PassiveDifficultyChanger.*;

public class EffectsDifficulty {
    public static final String EFFECTS_NBT_TAG = "EffectData";

    public static final String EFFECT_ID = "effectId";
    public static final String LEVEL = "level";
    public static final String DURATION = "duration";
    public static final String TIME_STAMP = "timeStamp";
//    public static final String EFFECT_DURATION = "effectDuration"; // TODO remove
//    public static final String DIMENSION_ID = "dimensionId";
//    public static final String BIOME_ID = "biomeId";

    public void calculateDataFromNBT(
            final EntityPlayerMP player, final DifficultyPointsTempStorage storage, final long currentTimeStamp
    ) {
        final NBTTagList effectList = EffectsDifficulty.getEffectList(player);

        for (int i = 0; i < effectList.tagCount(); i++) {
            NBTTagCompound effectCompound = effectList.getCompoundTagAt(i);
//            long timeStampFromTag = effectCompound.getLong(TIME_STAMP);
            // TODO ???
//            short dimensionId = effectCompound.getShort(DIMENSION_ID);
//            String biomeId = effectCompound.getString(BIOME_ID);
            String effectId = effectCompound.getString(EFFECT_ID);
            short level = effectCompound.getShort(LEVEL);
            int duration;
//            if (currentTimeStamp != 0) {
//                duration = (int) (currentTimeStamp - timeStampFromTag);
////                changeTimeInTicks(0L);
//            } else {
//                // Насколько эта ситуация вообще вероятна?
//                duration = Math.min(difficultyUpdateInterval, effectCompound.getInteger(DURATION));
//            }
            final int difficultyIntervalInSeconds = IntFromFloatPlusOne.getIntFromDouble(
                    (double) difficultyUpdateInterval / BMobsConstants.TICK_LENGTH
            );
            duration = Math.max(0, Math.min(
//                    (int) (currentTimeStamp - timeStampFromTag),
                    effectCompound.getInteger(DURATION),
                    difficultyIntervalInSeconds
            ));
            if (duration <= 0) {
                return;
            }

////            byte currentPhase = getCurrentPhase(player);
//            EffectsConfig.EffectData effectData = getEffectData(dimensionId, biomeId, effectId, currentPhase);
//            if (effectData == null) {
//                // If this effect is not specified in the config
//                return;
//            }
//
//            double pointsForLevel;
//            if (level < effectData.getMinimumLevel()) {
//                level = 0;
//            }
//            if (level > effectData.getMaximumLevel()) {
//                level = effectData.getMaximumLevel();
//            }
//            pointsForLevel = ((double) level / (double) effectData.getTargetLevel() * effectData.getTargetPointsLevelParsed());
//
//            double pointsForDuration;
//            if (duration < effectData.getMinimumDuration()) {
//                duration = 0;
//            }
//            if (duration > effectData.getMaximumDuration()) {
//                duration = effectData.getMaximumDuration();
//            }
//            pointsForDuration = ((double) duration / (double) effectData.getTargetDuration() * effectData.getTargetPointsDurationParsed());

            double pointsForLevel = calculatePointsForLevel(player, effectId, level);
            double pointsForDuration = calculatePointsForDuration(player, effectId, duration);

            final int newDuration = Math.max(0, duration - difficultyIntervalInSeconds);
            updateDuration(player, effectId, level, newDuration);
            addPointsForEffects(storage, pointsForLevel, pointsForDuration);
        }
    }

    private static double calculatePointsForLevel(final EntityPlayer player, final String effectId, final short level) {
        return EffectsConfigHandler.getPointsForPotionLevel(player, effectId, level);
    }

    private static double calculatePointsForDuration(final EntityPlayer player, final String effectId, final int duration) {
        return EffectsConfigHandler.getPointsForPotionDuration(player, effectId, duration);
    }


    private static NBTTagCompound getPlayerData(final EntityPlayer player) {
        // Не persistent, т.к. эффекты обнуляются после респавна игрока. TODO а если не обнуляются, то что?
        return player.getEntityData();
    }

    public static NBTTagList getEffectList(final EntityPlayer player) {
        final NBTTagCompound playerData = getPlayerData(player);
        return playerData.getTagList(EFFECTS_NBT_TAG, Constants.NBT.TAG_COMPOUND);
    }

    public static void updateEffectList(final EntityPlayer player, final NBTTagList effectList) {
        final NBTTagCompound playerData = getPlayerData(player);
        playerData.setTag(EFFECTS_NBT_TAG, effectList);
    }


    public void updateDuration(final EntityPlayer player, final String effectID, final short effectLevel, final int newDuration) {
        final NBTTagList effectList = getEffectList(player);

        for (int i = 0; i < effectList.tagCount(); i++) {
            final NBTTagCompound effectCompound = effectList.getCompoundTagAt(i);

            if (effectCompound.getString(EffectsDifficulty.EFFECT_ID).equals(effectID)
                    && effectCompound.getShort(EffectsDifficulty.LEVEL) == effectLevel
            ) {

                effectCompound.setInteger(EffectsDifficulty.DURATION, newDuration);
                return;
            }
        }
    }


    public void clearNBT(EntityPlayerMP player) {
        Collection<PotionEffect> activeEffects = player.getActivePotionEffects();

        NBTTagCompound playerData = getPlayerData(player);
        playerData.removeTag(EFFECTS_NBT_TAG);

        for (PotionEffect effect : activeEffects) {
            String effectId = Potion.REGISTRY.getNameForObject(effect.getPotion()).toString();
            short level = (short) (effect.getAmplifier() + 1);
            int duration = effect.getDuration();
            long timeStamp = player.world.getTotalWorldTime();

//            short dimensionId = (short) player.world.provider.getDimension();
//            String biomeId = player.world.getBiome(player.getPosition()).getRegistryName().toString();

            NBTTagList effectList = playerData.getTagList(EFFECTS_NBT_TAG, Constants.NBT.TAG_COMPOUND);

            boolean effectFound = false;
            for (short i = 0; i < effectList.tagCount(); i++) {
                NBTTagCompound effectCompound = effectList.getCompoundTagAt(i);

                if (effectCompound.getString(EFFECT_ID).equals(effectId) &&
                        effectCompound.getShort(LEVEL) == level) {

                    long previousTimeStamp = effectCompound.getLong(TIME_STAMP);
                    int previousDuration = effectCompound.getInteger(DURATION);

                    if (previousTimeStamp + previousDuration >= timeStamp) {
                        int remainingDuration = (int) (previousTimeStamp + previousDuration - timeStamp);
                        effectCompound.setInteger(DURATION, duration + remainingDuration);
                    } else {
                        effectCompound.setInteger(DURATION, duration);
                    }

                    effectCompound.setLong(TIME_STAMP, timeStamp);
                    effectFound = true;
                    break;
                }
            }

            if (!effectFound) {
                NBTTagCompound newEffectCompound = new NBTTagCompound();
//                newEffectCompound.setShort("dimensionId", dimensionId);
//                newEffectCompound.setString("biomeId", biomeId);
                newEffectCompound.setString(EFFECT_ID, effectId);
                newEffectCompound.setShort(LEVEL,level);
                newEffectCompound.setInteger(DURATION, duration);
                newEffectCompound.setLong(TIME_STAMP, timeStamp);

                effectList.appendTag(newEffectCompound);
            }

            playerData.setTag(EFFECTS_NBT_TAG, effectList);
        }
    }
}