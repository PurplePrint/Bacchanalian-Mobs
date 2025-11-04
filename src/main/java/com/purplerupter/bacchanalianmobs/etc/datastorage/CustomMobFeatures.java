package com.purplerupter.bacchanalianmobs.etc.datastorage;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.purplerupter.bacchanalianmobs.etc.datastorage.features.*;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.SpawnModFeatures;
import net.minecraft.entity.EntityLiving;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;

import javax.annotation.Nullable;

import java.util.List;

import static com.purplerupter.bacchanalianmobs.features.FeaturesSpawnHandler.processFeatures;

public class CustomMobFeatures {

    public CustomJumpOverPit jumpOverPit;
    public boolean avoidExplosions;
    public CustomContusion contusion;
    public @Nullable CustomShortLeap shortLeap;
    public CustomLongLeap longLeap;
    public CustomRiding riding;

    public CustomThrowWeb throwWeb;
    public boolean webOnAttack_attacker;
    public boolean webOnAttack_victim;
    public CustomTempWebBehind tempWebBehind;

    public byte chargeCreeperChance;
    public byte breach_MaxDistanceToTarget;
    public boolean fireCrater;

    public CustomEnderSwap enderSwap;

    public CustomMobFeatures(@Nullable CustomJumpOverPit jumpOverPit, boolean avoidExplosions, @Nullable CustomContusion contusion,
                             @Nullable CustomShortLeap shortLeap, @Nullable CustomLongLeap leap,
                             @Nullable CustomRiding riding, @Nullable CustomThrowWeb throwWeb,
                             boolean webOnAttack_attacker, boolean webOnAttack_victim, @Nullable CustomTempWebBehind tempWebBehind,
                             byte chargeCreeperChance, byte breach_MaxDistanceToTarget, boolean fireCrater,
                             @Nullable CustomEnderSwap enderSwap
    ) {

        this.jumpOverPit = jumpOverPit;
        this.avoidExplosions = avoidExplosions;
        this.contusion = contusion;
        this.shortLeap = shortLeap;
        this.longLeap = leap;
        this.riding = riding;

        this.throwWeb = throwWeb;
        this.webOnAttack_attacker = webOnAttack_attacker;
        this.webOnAttack_victim = webOnAttack_victim;
        this.tempWebBehind = tempWebBehind;

        this.chargeCreeperChance = chargeCreeperChance;
        this.breach_MaxDistanceToTarget = breach_MaxDistanceToTarget;
        this.fireCrater = fireCrater;

        this.enderSwap = enderSwap;
    }

    public static CustomMobFeatures readFromNBTAndProcess(EntityLiving livingEntity, String entityID) {
        CustomMobFeatures features = null;
        NBTTagCompound tag = livingEntity.getEntityData().getCompoundTag(
                SpawnModFeatures.RAID_CONFIG_FEATURES);

        try {
            JsonParser parser = new JsonParser();
            JsonObject featuresJson = parser.parse(
                    tag.getString("AllFeaturesJsonString")
            ).getAsJsonObject();

            features = processFeatures(
                    livingEntity, entityID,
                    featuresJson
            );

        } catch (Exception e) {
            System.out.println("'readFromNBTAndProcess' for CustomMobFeatures was failed");
            e.printStackTrace();
        }

        return features;
    }

    public static CustomMobFeatures processPrefer(CustomMobFeatures alpha, CustomMobFeatures beta) {

        if (alpha.jumpOverPit == null && beta.jumpOverPit != null) {
            alpha.jumpOverPit = beta.jumpOverPit;
        }
        if (alpha.jumpOverPit != null && beta.jumpOverPit != null) {
            boolean fallSafetyCheckEnabled = alpha.jumpOverPit.fallSafetyCheckEnabled || beta.jumpOverPit.fallSafetyCheckEnabled;
//            CustomJumpOverPit.FallSafetyCheck fallSafetyCheck = null;
            if (fallSafetyCheckEnabled) {
//                if (alpha.jumpOverPit.fallSafetyCheck == null && beta.jumpOverPit.fallSafetyCheck != null) {
//                    alpha.jumpOverPit.fallSafetyCheck = beta.jumpOverPit.fallSafetyCheck;
//                }

//                if (alpha.jumpOverPit.fallSafetyCheck != null && beta.jumpOverPit.fallSafetyCheck != null) {
//                    fallSafetyCheck = new CustomJumpOverPit.FallSafetyCheck(
//                            (short) Math.max(alpha.jumpOverPit.fallSafetyCheck.searchRadius, beta.jumpOverPit.fallSafetyCheck.searchRadius),
//                            Math.max(alpha.jumpOverPit.fallSafetyCheck.searchRadius, beta.jumpOverPit.fallSafetyCheck.searchRadius)
//                    );
//                }
            }

            CustomLongLeap leapConfig = processPreferLongLeap(alpha.jumpOverPit.leapConfig, beta.jumpOverPit.leapConfig);

            alpha.jumpOverPit = new CustomJumpOverPit(leapConfig, fallSafetyCheckEnabled);
        }

        if (alpha.contusion == null && beta.contusion != null) {
            alpha.contusion = beta.contusion;
        }
        if (alpha.contusion != null && beta.contusion != null) {
            byte maxDistance = (byte) Math.max(alpha.contusion.maxDistance, beta.contusion.maxDistance);
            int maxDuration = Math.max(alpha.contusion.maxDuration, beta.contusion.maxDuration);
            float durationMultiplier = Math.max(alpha.contusion.durationMultiplier, beta.contusion.durationMultiplier);

            alpha.contusion = new CustomContusion(maxDistance, maxDuration, durationMultiplier);
        }

        if (alpha.shortLeap == null && beta.shortLeap != null) {
            alpha.shortLeap = beta.shortLeap;
        }
        if (alpha.shortLeap != null && beta.shortLeap != null) {
            short minimumInterval = (short) Math.min(alpha.shortLeap.minimumInterval, beta.shortLeap.minimumInterval);
            short maximumInterval = (short) Math.min(alpha.shortLeap.maximumInteval, beta.shortLeap.maximumInteval);
            byte chancePerSecond = (byte) Math.max(alpha.shortLeap.chancePerSecond, beta.shortLeap.chancePerSecond);
            double minimumDistanceToTarget = Math.min(alpha.shortLeap.minimumDistanceToTarget, beta.shortLeap.minimumDistanceToTarget);
            double leapDistance = Math.max(alpha.shortLeap.leapDistance, beta.shortLeap.leapDistance);

            alpha.shortLeap = new CustomShortLeap(minimumInterval, maximumInterval, chancePerSecond, minimumDistanceToTarget, leapDistance);
        }

        alpha.longLeap = processPreferLongLeap(alpha.longLeap, beta.longLeap);

        if (alpha.riding == null && beta.riding != null) {
            alpha.riding = beta.riding;
        }
        if (alpha.riding != null && beta.riding != null) {
            byte chanceBasic = (byte) Math.max(alpha.riding.chanceBasic, beta.riding.chanceBasic);
//            float difficultyTarget = Math.max(alpha.riding.difficultyTarget, beta.riding.difficultyTarget);
//            float difficultyMin = Math.min(alpha.riding.difficultyMin, beta.riding.difficultyMin);
//            float difficultyMax = Math.max(alpha.riding.difficultyMax, beta.riding.difficultyMax);
            byte chanceMultiplied = (byte) Math.max(alpha.riding.chanceMultiplied, beta.riding.chanceMultiplied);

//            alpha.riding = new CustomRiding(alpha.riding.horseType, chanceBasic, difficultyTarget, difficultyMin, difficultyMax);
            alpha.riding = new CustomRiding(alpha.riding.horseType, chanceBasic, chanceMultiplied);
        }

        if (alpha.throwWeb == null && beta.throwWeb != null) {
            alpha.throwWeb = beta.throwWeb;
        }
        if (alpha.throwWeb != null && beta.throwWeb != null) {
            byte chance = (byte) Math.max(alpha.throwWeb.chance, beta.throwWeb.chance);
            short maxDistanceToThrow = (short) Math.max(alpha.throwWeb.maxDistanceToThrow, beta.throwWeb.maxDistanceToThrow);
            // TODO ???
//            float velocity;
//            float inaccuracy;
            alpha.throwWeb = new CustomThrowWeb(chance, maxDistanceToThrow, alpha.throwWeb.velocity, alpha.throwWeb.inaccuracy);
        }

        // TODO WebOnAttack: attacker and victim???

        if (alpha.tempWebBehind == null && beta.tempWebBehind != null) {
            alpha.tempWebBehind = beta.tempWebBehind;
        }
        if (alpha.tempWebBehind != null && beta.tempWebBehind != null) {
            short webSearchRadius = (short) Math.max(alpha.tempWebBehind.webSearchRadius, beta.tempWebBehind.webSearchRadius);
            int lifeSpan = Math.max(alpha.tempWebBehind.lifeSpan, beta.tempWebBehind.lifeSpan);
            alpha.tempWebBehind = new CustomTempWebBehind(webSearchRadius, lifeSpan);
        }

        if (alpha.chargeCreeperChance > 0) {
            alpha.chargeCreeperChance = (byte) Math.max(alpha.chargeCreeperChance, beta.chargeCreeperChance);
        }

        if (alpha.breach_MaxDistanceToTarget > 0) {
            alpha.breach_MaxDistanceToTarget = (byte) Math.max(alpha.breach_MaxDistanceToTarget, beta.breach_MaxDistanceToTarget);
        }

        if (alpha.enderSwap == null && beta.enderSwap != null) {
            alpha.enderSwap = beta.enderSwap;
        }
        if (alpha.enderSwap != null && beta.enderSwap != null) {
//            short minDistance; // TODO стоит ли???
            short maxDistance = (short) Math.max(alpha.enderSwap.maxDistance, beta.enderSwap.maxDistance);
            int cooldown = Math.min(alpha.enderSwap.cooldown, beta.enderSwap.cooldown);
//            boolean playSound;

            final List<PotionEffect> effects = alpha.enderSwap.effects;
            for (PotionEffect newEffect : beta.enderSwap.effects) {
                // Если тот же эффект - совместить настройки, чтобы получить максимальную силу
                boolean skip = false;
                for (PotionEffect oldEffect : effects) {
                    if ( oldEffect.getEffectName().equals(
                            newEffect.getEffectName()) ) {

                        effects.remove(oldEffect);
                        effects.add(new PotionEffect(
                                oldEffect.getPotion(),
                                Math.max(oldEffect.getDuration(), newEffect.getDuration()),
                                Math.max(oldEffect.getAmplifier(), newEffect.getAmplifier())
                        ));
                        skip = true;
                        break;

                    }
                }

                if (!skip) {
                    effects.add(newEffect);
                }
            }

            alpha.enderSwap = new CustomEnderSwap(alpha.enderSwap.minDistance, maxDistance, cooldown, alpha.enderSwap.playSound, effects);
        }

        return alpha;
    }

    private static CustomLongLeap processPreferLongLeap(CustomLongLeap alpha, CustomLongLeap beta) {
        if (alpha == null && beta != null) {
            alpha = beta;
        }
        if (alpha != null && beta == null) {
            beta = alpha;
        }

        if (alpha != null && beta != null) {
            short minDistanceToLeap = (short) Math.min(alpha.minDistanceToLeap, beta.minDistanceToLeap);
            double flightTime = Math.min(alpha.flightTime, beta.flightTime);
            short focusTimer = (short) Math.min(alpha.focusTimer, beta.focusTimer);
            short sightAngleToFocus = (short) Math.max(alpha.sightAngleToFocus, beta.sightAngleToFocus);
            short torsoAngleToFocus = (short) Math.max(alpha.torsoAngleToFocus, beta.torsoAngleToFocus);

            return new CustomLongLeap(minDistanceToLeap, flightTime, focusTimer, sightAngleToFocus, torsoAngleToFocus);
        }

        return null;
    }
}
