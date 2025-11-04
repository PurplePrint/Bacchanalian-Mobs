package com.purplerupter.bacchanalianmobs.features;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.aaalib.systems.multipliers.Multipliers;
import com.purplerupter.bacchanalianmobs.aaalib.util.math.IntFromFloatPlusOne;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobFeatures;
import com.purplerupter.bacchanalianmobs.etc.datastorage.features.*;
import com.purplerupter.bacchanalianmobs.features.creeper.Breach;
import com.purplerupter.bacchanalianmobs.features.enderman.swap.AIEnderSwap;
import com.purplerupter.bacchanalianmobs.features.general.avoidexplosions.EntityAIRunAway;
import com.purplerupter.bacchanalianmobs.features.general.jumpoverpit.JumpOverPitAI;
import com.purplerupter.bacchanalianmobs.features.general.longleap.LongLeapAI;
import com.purplerupter.bacchanalianmobs.features.general.shortening.JumpOverPitShortening;
import com.purplerupter.bacchanalianmobs.features.general.shortleap.ShortLeapAI;
import com.purplerupter.bacchanalianmobs.features.spider.web.ThrowWeb;
import com.purplerupter.bacchanalianmobs.features.spider.web.WebPlacement;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.passive.AbstractHorse;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntitySkeletonHorse;
import net.minecraft.entity.passive.EntityZombieHorse;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import java.util.*;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.etc.utils.entity.ValidEntityClass.*;
import static com.purplerupter.bacchanalianmobs.features.DefaultSettings.*;
import static com.purplerupter.bacchanalianmobs.features.FeaturesConfig.getFeaturesRule;
import static com.purplerupter.bacchanalianmobs.features.general.contusion.ExplosionHandler.addMobToContusion;
import static com.purplerupter.bacchanalianmobs.features.general.riding.StartRiding.spawnRider;

public class FeaturesSpawnHandler {

    public static final String RIDING_ALREADY_PROCESSED_NBT_TAG = BacchanalianMobs.NBT_PREFIX + "RidingAlreadyProcessed";
    public static final String POWERED_CREEPER_ALREADY_PROCESSED_NBT_TAG = BacchanalianMobs.NBT_PREFIX + "PoweredCreeperAlreadyProcessed";
    public static final String FIRE_CRATER_ENABLED_NBT_TAG = BacchanalianMobs.NBT_PREFIX + "FireCraterEnabled";

//    private static List<String> processedRules = new ArrayList<>();

    private static final Random random = new Random();

    // For natural spawn
    public static CustomMobFeatures processFeatures(EntityLiving livingentity, String entityID) {
        return processFeatures(
                livingentity, entityID,
                null, true
        );
    }

    // For raid
    public static CustomMobFeatures processFeatures(EntityLiving livingentity, String entityID, JsonObject featuresRule) {
        return processFeatures(
                livingentity, entityID,
                featuresRule, false
        );
    }

//    public static CustomMobFeatures processFeatures(EntityLiving livingentity, String entityID) {
    private static CustomMobFeatures processFeatures(
            final EntityLiving livingentity, final String entityID,
            JsonObject featuresRule, final boolean getConfigFromFile
    ) {

        final CustomMobFeatures features = getCustomMobFeatures();

//        List<String> processedRules = new ArrayList<>(); // TODO заменить на HashSet<> для большей производительности
//        HashSet<String> processedRules = new HashSet<>();
        final Set<String> processedRules = new HashSet<>();
        boolean endLoop = false;
        boolean skip = false;
        boolean getNewRules = false; // BRUH, so cringe. Infinite 'while' loop
        while (!endLoop) {

            if (featuresRule == null && !getConfigFromFile) {
//                System.out.println("Features config is null!");
                return null;
            }

            if (featuresRule != null && !getConfigFromFile) {
                // В этом случае конфиг содержит полный набор правил, поиск новых правил не нужен.
                endLoop = true;
                skip = true;
            }

//            JsonObject featuresRule = getFeaturesRule(processedRules, entityID, livingentity);
            if ( (featuresRule == null && getConfigFromFile) || getNewRules) {
//                System.out.println("IN FIRST METHOD, THE LIST IS: " + processedRules); // TODO remove
                featuresRule = getFeaturesRule(processedRules, entityID, livingentity);
            }

//            System.out.println("The features rule is: " + featuresRule); // TODO remove

            if (featuresRule != null) {
//                if (debug) { System.out.println("features rule is not null"); }

                if (!skip) {
//                    System.out.println("Skip is false!");
                    if (featuresRule.has("Last rule EMPTY")) {
                        if (debug) { System.out.println("This is the last rule, and it's not match"); }
                        break;
                    }
                    if (featuresRule.has("Last rule")) {
                        if (debug) { System.out.println("This is the last rule"); }
                        endLoop = true;
                    }
                }

                parseFeatures(livingentity, entityID, featuresRule, features);

                if (!skip) {
//                    System.out.println("Rule name: " + featuresRule.get("Rule name").getAsString()); // TODO remove
                    processedRules.add(featuresRule.get("Rule name").getAsString());
//                    System.out.println("The features list: " + processedRules);
                    getNewRules = true;
                }

//                System.out.println("The list of already processed rules: " + processedRules);

            } else {
                if (debug) { System.out.println("features rule is null! MobID is: " + entityID); }
                break;
            }
        }
        processedRules.clear();

        return features;
    }

    private static CustomMobFeatures getCustomMobFeatures() {
        CustomJumpOverPit jumpOverPit = null;
        boolean avoidExplosions = false;
        CustomContusion contusion = null;
        CustomShortLeap shortLeap = null;
        CustomLongLeap longLeap = null;
        CustomRiding riding = null;

        CustomThrowWeb throwWeb = null;
        boolean webOnAttack_attacker = false;
        boolean webOnAttack_victim = false;
        CustomTempWebBehind tempWebBehind = null;

        byte chargeCreeperChance = Byte.MIN_VALUE;
//        int breach_MaxDistanceToTarget = Integer.MIN_VALUE;
        byte breach_MaxDistanceToTarget = Byte.MIN_VALUE;
        boolean fireCrater = false;

        CustomEnderSwap enderSwap = null;

        return new CustomMobFeatures(jumpOverPit, avoidExplosions, contusion, shortLeap, longLeap, riding, throwWeb,
                webOnAttack_attacker, webOnAttack_victim, tempWebBehind,
                chargeCreeperChance, breach_MaxDistanceToTarget, fireCrater, enderSwap);
    }

    private static void parseFeatures(EntityLiving livingentity, String entityID, JsonObject featuresConfig, CustomMobFeatures features) {
//        System.out.println("Living Entity is: " + livingentity); // TODO remove
//        System.out.println("parseFeatures, config: " + featuresConfig + ", features: " + features); // TODO remove

        if (featuresConfig.has("JumpOverPit")) {
            CustomLongLeap longLeap = parseLongLeap(featuresConfig.get("JumpOverPit").getAsJsonObject());
            boolean fallSafetyCheckEnabled = featuresConfig.get("JumpOverPit").getAsJsonObject().get("Fall Safety check enabled").getAsBoolean();

            features.jumpOverPit = new CustomJumpOverPit(longLeap, fallSafetyCheckEnabled);
        }

        if (featuresConfig.has("AvoidExplosions")) {
            if (featuresConfig.get("AvoidExplosions").getAsBoolean()) {
//                livingentity.getEntityData().setBoolean("AvoidExplosions", true);
                features.avoidExplosions = true;
            }
        }

        if (featuresConfig.has("Contusion")) {
            byte maxDistance = MAX_DISTANCE;
            try {
                maxDistance = featuresConfig.get("Contusion").getAsJsonObject().get("MaxDistance").getAsByte();
            } catch (Exception e) { }

            int maxDuration = MAX_DURATION;
            try {
                maxDuration = featuresConfig.get("Contusion").getAsJsonObject().get("MaxDuration").getAsInt();
            } catch (Exception e) { }

            float durationMultiplier = DURATION_MULTIPLIER;
            try {
                durationMultiplier = featuresConfig.get("Contusion").getAsJsonObject().get("DurationMultiplier").getAsFloat();
            } catch (Exception e) { }

//            addMobToContusion(entityID, durationMultiplier, maxDuration, maxDistance);
            features.contusion = new CustomContusion(maxDistance, maxDuration, durationMultiplier);
        }

        if (featuresConfig.has("ShortLeap")) {
            short minimumInterval = MINIMUM_INTERVAL;
            try {
                minimumInterval = featuresConfig.get("ShortLeap").getAsJsonObject().get("MinimumInterval").getAsShort();
            } catch (Exception e) { }

            short maximumInterval = MAXIMUM_INTERVAL;
            try {
                maximumInterval = featuresConfig.get("ShortLeap").getAsJsonObject().get("MaximumInterval").getAsShort();
            } catch (Exception e) { }

            byte chancePerSecond = CHANCE_PER_SECOND;
            try {
                chancePerSecond = featuresConfig.get("ShortLeap").getAsJsonObject().get("Chance_per_second").getAsByte();
            } catch (Exception e) { }

            double minimumDistanceToTarget = MINIMUM_DISTANCE_TO_TARGET;
            try {
                minimumDistanceToTarget = featuresConfig.get("ShortLeap").getAsJsonObject().get("Minimum_Distance_to_target").getAsDouble();
            } catch (Exception e) { }

            double leapDistance = LEAP_DISTANCE;
            try {
                leapDistance = featuresConfig.get("ShortLeap").getAsJsonObject().get("LeapDistance").getAsDouble();
            } catch (Exception e) { }

            features.shortLeap = new CustomShortLeap(minimumInterval, maximumInterval, chancePerSecond, minimumDistanceToTarget, leapDistance);
        }

        if (featuresConfig.has("LongLeap")) {
            features.longLeap = parseLongLeap(featuresConfig);
        }

        if (featuresConfig.has("Riding")) {
//            System.out.println("Riding");
//            byte chance = RIDING_CHANCE;
            final byte basicChance = featuresConfig.get("Riding").getAsJsonObject().get("chance_basic").getAsByte();
//            if (featuresConfig.get("Riding").getAsJsonObject().has("Difficulty_target")) {
//                double difficultyTarget = featuresConfig.get("Riding").getAsJsonObject().get("Difficulty_target").getAsDouble();
//                double nearbyDifficultyMult = getNearbyDifficulty(livingentity, (byte)4);
//
//                double difficultyMin = featuresConfig.get("Riding").getAsJsonObject().get("Difficulty_min").getAsDouble();
//                double difficultyMax = featuresConfig.get("Riding").getAsJsonObject().get("Difficulty_max").getAsDouble();
//
//                if (nearbyDifficultyMult < difficultyMin) {
//                    nearbyDifficultyMult = 0;
//                }
//                if (nearbyDifficultyMult > difficultyMax) {
//                    nearbyDifficultyMult = difficultyMax;
//                }
//
//                int temp = (int) (basicChance * (nearbyDifficultyMult / difficultyTarget) );
//                chance = temp < 100 ? (byte)temp : (byte)100;
//            }
//
//            byte rnd = (byte) random.nextInt(100);
//            System.out.println("Riding rnd: " + rnd + " // Riding chance: " + chance);
//            if (rnd <= chance) {
//
//                AbstractHorse horse = null;
//                String horseConfig = featuresConfig.get("Riding").getAsJsonObject().get("HorseType").getAsString();
//                if (horseConfig.equals("Zombie")) {
//                    horse = new EntityZombieHorse(livingentity.world); }
//                if (horseConfig.equals("Skeleton")) {
//                    horse = new EntitySkeletonHorse(livingentity.world); }
//                if (horseConfig.equals("Living")) {
//                    horse = new EntityHorse(livingentity.world); }
//
//                spawnRider(livingentity, horse);
//            }
            final String horseType = featuresConfig.get("Riding").getAsJsonObject().get("HorseType").getAsString();
//            float difficultyTarget = Float.MIN_VALUE;
//            float difficultyMin = Float.MIN_VALUE;
//            float difficultyMax = Float.MIN_VALUE;
//            if (featuresConfig.get("Riding").getAsJsonObject().has("Difficulty_target")) {
//                difficultyTarget = featuresConfig.get("Riding").getAsJsonObject().get("Difficulty_target").getAsFloat();
//                difficultyMin = featuresConfig.get("Riding").getAsJsonObject().get("Difficulty_min").getAsFloat();
//                difficultyMax = featuresConfig.get("Riding").getAsJsonObject().get("Difficulty_max").getAsFloat();
//            }
            final byte multipliedChance = (byte) IntFromFloatPlusOne.getIntFromDouble(
                    basicChance * Multipliers.getMultiplierFromJsonRule(
                            featuresConfig.get("Riding").getAsJsonObject(), "chance_basic", livingentity
                    )
            );

//            features.riding = new CustomRiding(horseType, basicChance, difficultyTarget, difficultyMin, difficultyMax);
            features.riding = new CustomRiding(horseType, basicChance, multipliedChance);
        }

        if (featuresConfig.has("ThrowWeb")
//                && livingentity instanceof EntitySpider) { // TODO
                ) { // TODO
//            System.out.println("ThrowWeb");
            byte chance = THROW_WEB_CHANDE;
            try {
                chance = featuresConfig.get("ThrowWeb").getAsJsonObject().get("chance").getAsByte();
            } catch (Exception e) { }

            short maxDistanceToThrow = MAX_DISTANCE_TO_THROW;
            try {
                maxDistanceToThrow = featuresConfig.get("ThrowWeb").getAsJsonObject().get("maxDistanceToThrow").getAsShort();
            } catch (Exception e) { }

            float velocity = VELOCITY;
            try {
                velocity = featuresConfig.get("ThrowWeb").getAsJsonObject().get("velocity").getAsFloat();
            } catch (Exception e) { }

            float inaccuracy = INACCURACY;
            try {
                inaccuracy = featuresConfig.get("ThrowWeb").getAsJsonObject().get("inaccuracy").getAsFloat();
            } catch (Exception e) { }

//            livingentity.tasks.addTask(3, new ThrowWeb(((EntitySpider) livingentity), livingentity.world, chance, maxDistanceToThrow, velocity, inaccuracy));
            features.throwWeb = new CustomThrowWeb(chance, maxDistanceToThrow, velocity, inaccuracy);
        }

        if (featuresConfig.has("WebOnAttack_Attacker")
//                && livingentity instanceof EntitySpider) {
                ) {
//            System.out.println("WebOnAttack_Attacker");

            if (featuresConfig.get("WebOnAttack_Attacker").getAsBoolean()) {
//                livingentity.getEntityData().setBoolean("WebOnAttack_Attacker", true);
                features.webOnAttack_attacker = true;
            }
        }

        if (featuresConfig.has("WebOnAttack_Victim")
//                && livingentity instanceof EntitySpider) {
                ) {
//            System.out.println("WebOnAttack_Victim");

            if (featuresConfig.get("WebOnAttack_Victim").getAsBoolean()) {
//                livingentity.getEntityData().setBoolean("WebOnAttack_Victim", true);
                features.webOnAttack_victim = true;
            }
        }

        if (featuresConfig.has("TempWebBehind")
//                && livingentity instanceof EntitySpider) {
                ) {
//            System.out.println("TempWebBehind");

            byte webSearchRadius = WEB_SEARCH_RADIUS;
            try {
                webSearchRadius = featuresConfig.get("TempWebBehind").getAsJsonObject().get("WebSearchRadius").getAsByte();
            } catch (Exception e) { }

            int lifeSpan = TMP_WEB_LIFESPAN;
            try {
                lifeSpan = featuresConfig.get("TempWebBehind").getAsJsonObject().get("LifeSpan").getAsInt();
            } catch (Exception e) { }

//            livingentity.tasks.addTask(3, new WebPlacement((EntitySpider) livingentity, webSearchRadius, lifeSpan));
            features.tempWebBehind = new CustomTempWebBehind(webSearchRadius, lifeSpan);
        }

        if (featuresConfig.has("ChargedCreeper")
//                && livingentity instanceof EntityCreeper) {
                ) {
//            System.out.println("ChargedCreeper");

            byte chance = CHARGED_CHANCE_BASIC;
            try {
                chance = featuresConfig.get("ChargedCreeper").getAsJsonObject().get("Chance_basic").getAsByte();

            } catch (Exception e) { }

//            if (featuresConfig.get("ChargedCreeper").getAsJsonObject().has("Difficulty_target")) {
////                double nearbyDifficultyMult = getNearbyDifficulty(livingentity, (byte)4);
//                double nearbyDifficultyMult = getNearbyDifficulty(livingentity, NearbyDifficulty.MODE_FEATURES);
//                double difficultyTarget = featuresConfig.get("ChargedCreeper").getAsJsonObject().get("Difficulty_target").getAsDouble();
//
//                double difficultyMin = featuresConfig.get("ChargedCreeper").getAsJsonObject().get("Difficulty_min").getAsDouble();
//                double difficultyMax = featuresConfig.get("ChargedCreeper").getAsJsonObject().get("Difficulty_max").getAsDouble();
//
//                if (nearbyDifficultyMult < difficultyMin) {
//                    nearbyDifficultyMult = 0;
//                }
//                if (nearbyDifficultyMult > difficultyMax) {
//                    nearbyDifficultyMult = difficultyMax;
//                }
//
//                int temp = (int) (chance * (nearbyDifficultyMult / difficultyTarget) );
//                chance = temp < 100 ? (byte)temp : (byte)100;
//            }

            try {
                chance = (byte) IntFromFloatPlusOne.getIntFromDouble(
                        chance * Multipliers.getMultiplierFromJsonRule(
                                featuresConfig.get("ChargedCreeper").getAsJsonObject(),
                                "Chance_basic",
                                livingentity
                        )
                );

            } catch (Exception e) { }

//            byte rnd = (byte) random.nextInt(100);
//            System.out.println("rnd: " + rnd + " // chance: " + chance);
//            if (rnd <= chance) {
//
//                EntityCreeper creeper = (EntityCreeper) livingentity;
//                NBTTagCompound nbt = new NBTTagCompound();
//                creeper.writeEntityToNBT(nbt);
//                nbt.setBoolean("powered", true);
//                creeper.readEntityFromNBT(nbt);
//                System.out.println("powered!");
//            }
            features.chargeCreeperChance = chance;

        }

        if (featuresConfig.has("FireCrater")) {
            features.fireCrater = featuresConfig.get("FireCrater").getAsBoolean();
        }

        if (featuresConfig.has("Breach")
//                && livingentity instanceof EntityCreeper) {
                ) {
            byte maxDistanceToTarget = BREACH_MAX_DISTANCE;
            try {
                maxDistanceToTarget = featuresConfig.get("Breach").getAsJsonObject().get("MaxDistanceToTarget").getAsByte();
            } catch (Exception e) { }

//            livingentity.tasks.addTask(1, new Breach(livingentity, maxDistanceToTarget));
            features.breach_MaxDistanceToTarget = maxDistanceToTarget;
        }

        if (featuresConfig.has("EnderSwap")
//                && livingentity instanceof EntityEnderman) {
                ) {

            short minDistance = SWAP_MIN_DISTANCE;
            try {
                minDistance = featuresConfig.get("EnderSwap").getAsJsonObject().get("minDistance").getAsShort();
            } catch (Exception e) { }

            short maxDistance = SWAP_MAX_DISTANCE;
            try {
                maxDistance = featuresConfig.get("EnderSwap").getAsJsonObject().get("maxDistance").getAsShort();
            } catch (Exception e) { }

            int cooldown = SWAP_COOLDOWN;
            try {
                cooldown = featuresConfig.get("EnderSwap").getAsJsonObject().get("Cooldown").getAsShort();
            } catch (Exception e) { }

            boolean playSound = SWAP_SOUND;
            try {
                playSound = featuresConfig.get("EnderSwap").getAsJsonObject().get("playSound").getAsBoolean();
            } catch (Exception e) { }

            List<PotionEffect> debuffs = new ArrayList<>();
            if (featuresConfig.get("EnderSwap").getAsJsonObject().has("debuffEffects")) {
                for (JsonElement debuffElement : featuresConfig.get("EnderSwap").getAsJsonObject().get("debuffEffects").getAsJsonArray()) {

                    PotionEffect effect;
                    if (debuffElement.getAsJsonArray().size() == 2) {
                        effect = new PotionEffect(
                                Potion.getPotionFromResourceLocation( debuffElement.getAsJsonArray().get(0).getAsString() ),
                                debuffElement.getAsJsonArray().get(1).getAsInt()
                        );
                    } else if (debuffElement.getAsJsonArray().size() == 3) {
                        effect = new PotionEffect(
                                Potion.getPotionFromResourceLocation( debuffElement.getAsJsonArray().get(0).getAsString() ),
                                debuffElement.getAsJsonArray().get(1).getAsInt(),
                                debuffElement.getAsJsonArray().get(2).getAsInt()
                        );
                    } else { effect = null; }
                    if (effect == null) {
                        if (debug) { System.out.println("Error: debuff potion effect from EnderSwap Features config is invalid! It is: " + debuffElement); }
                    }

                    debuffs.add(effect);
                }
            }

//            livingentity.tasks.addTask(3, new AIEnderSwap((EntityEnderman) livingentity, minDistance, maxDistance, cooldown, playSound, debuffs));
            features.enderSwap = new CustomEnderSwap(minDistance, maxDistance, cooldown, playSound, debuffs);
        }

    }

    public static CustomLongLeap parseLongLeap(JsonObject config) {
        short minDistanceToLeap = MIN_DISTANCE_TO_LEAP;
        try {
            minDistanceToLeap = config.get("LongLeap").getAsJsonObject().get("MinDistanceToLeap").getAsShort();
        } catch (Exception e) { }

        double flightTime = FLIGHT_TIME;
        try {
            flightTime = config.get("LongLeap").getAsJsonObject().get("FlightTime").getAsDouble();
        } catch (Exception e) { }

        short focusTimer = FOCUS_TIMER;
        try {
            focusTimer = config.get("LongLeap").getAsJsonObject().get("FocusTimer").getAsShort();
        } catch (Exception e) { }

        short sightAngleToFocus = SIGHT_ANGLE_TO_FOCUS;
        try {
            sightAngleToFocus = config.get("LongLeap").getAsJsonObject().get("SightAngleToFocus").getAsShort();
        } catch (Exception e) { }

        short torsoAngleToFocus = TORSO_ANGLE_TO_FOCUS;
        try {
            torsoAngleToFocus = config.get("LongLeap").getAsJsonObject().get("TorsoAngleToFocus").getAsShort();
        } catch (Exception e) { }

        return new CustomLongLeap(minDistanceToLeap, flightTime, focusTimer, sightAngleToFocus, torsoAngleToFocus);
    }


    public static void applyFeaturesToMob(final EntityLiving mob, final CustomMobFeatures mobFeatures) {

        if (mobFeatures.jumpOverPit != null) {
            final JumpOverPitAI jumpOverPitAI = new JumpOverPitAI(mob, mobFeatures.jumpOverPit);
            mob.tasks.addTask(JumpOverPitAI.TASK_PRIORITY, jumpOverPitAI);

//            CustomLongLeap leapConfig = mobFeatures.jumpOverPit.leapConfig;
//            LongLeapAI longLeapAI = new LongLeapAI(mob,
//                    leapConfig.minDistanceToLeap, leapConfig.flightTime,
//                    leapConfig.focusTimer, leapConfig.sightAngleToFocus, leapConfig.torsoAngleToFocus
//            );
//            longLeapAI.setAsJumpOverPitMode();
//            mob.tasks.addTask(JumpOverPitAI.LEAP_TASK_PRIORITY, longLeapAI);
            LongLeapAI.setLongLeapAIToMob(mob, LongLeapAI.EnumLongLeapMode.FEATURES_JUMP_OVER,
                    mobFeatures.jumpOverPit.leapConfig, jumpOverPitAI
            );

            if (mobFeatures.jumpOverPit.pathShorteningEnabled) {
                mob.tasks.addTask(JumpOverPitShortening.TASK_PRIORITY, new JumpOverPitShortening(mob, mobFeatures.jumpOverPit, jumpOverPitAI));
                LongLeapAI.addMode(mob, LongLeapAI.EnumLongLeapMode.PATH_SHORTENING);
            }
        }

        if (mobFeatures.avoidExplosions) {
//            if (!mob.getEntityData().hasKey("AvoidExplosions")) {
//            }
            mob.getEntityData().setBoolean("AvoidExplosions", true);
            mob.tasks.addTask(EntityAIRunAway.TASK_PRIORITY, new EntityAIRunAway(mob));
        }

        if (mobFeatures.contusion != null) {
            addMobToContusion(
                    EntityList.getKey(mob).toString(),
                    mobFeatures.contusion.durationMultiplier,
                    mobFeatures.contusion.maxDuration,
                    mobFeatures.contusion.maxDistance
            );
        }

        if (mobFeatures.longLeap != null) {
//            boolean applyLeap = true;
//            for (EntityAITasks.EntityAITaskEntry entry : mob.tasks.taskEntries) {
//                if (entry.action instanceof LongLeapAI) {
//                    applyLeap = false;
//                    break;
//                }
//            }
//            if (applyLeap) {
////                mob.tasks.addTask(LeapAI.TASK_PRIORITY, new LeapAI(
////                        mob, mobFeatures.leap.maxFarDistance, mobFeatures.leap.timeToFocus,
////                        mobFeatures.leap.maxSightAngleToFocus, mobFeatures.leap.maxMoveAngleToFocus
////                ));
//                mob.tasks.addTask(LongLeapAI.TASK_PRIORITY, new LongLeapAI(mob,
//                        mobFeatures.longLeap.minDistanceToLeap, mobFeatures.longLeap.flightTime, mobFeatures.longLeap.focusTimer,
//                        mobFeatures.longLeap.sightAngleToFocus, mobFeatures.longLeap.torsoAngleToFocus
//                ));
//            }
            LongLeapAI.setLongLeapAIToMob_NORMAL(mob, LongLeapAI.EnumLongLeapMode.FEATURES_NORMAL, mobFeatures.longLeap);
        }

        if (mobFeatures.shortLeap != null) {
            boolean applyLeap = true;
            for (final EntityAITasks.EntityAITaskEntry entry : mob.tasks.taskEntries) {
                if (entry.action instanceof ShortLeapAI || entry.action instanceof LongLeapAI) {
                    // Если уже есть задача длинного рывка - короткий рывок не нужен
                    applyLeap = false;
                    break;
                }
            }
//            if (applyLeap) {
            // TODO Здесь противоречие. С одной стороны, я не хочу назначать две ИИ задачи рывка одному мобу.
            //  С другой - задача короткого рывка требуется для одного из режимов Достижения (Reaching).
            if (applyLeap || true) {
                final ShortLeapAI shortLeapAI = new ShortLeapAI(mob,
                        mobFeatures.shortLeap.minimumInterval, mobFeatures.shortLeap.maximumInteval, mobFeatures.shortLeap.chancePerSecond,
                        mobFeatures.shortLeap.minimumDistanceToTarget, mobFeatures.shortLeap.leapDistance
                );
                if (applyLeap) {
                    shortLeapAI.markAsRestricted();
                }
                mob.tasks.addTask(ShortLeapAI.TASK_PRIORITY, shortLeapAI);
            }
        }

        if (mobFeatures.riding != null) {
            boolean processRiding = true;
            if (mob.getEntityData().hasKey(RIDING_ALREADY_PROCESSED_NBT_TAG)) {
                processRiding = false;
            }

            if (processRiding) {
                byte chance = mobFeatures.riding.chanceBasic;

//                if (mobFeatures.riding.difficultyTarget != Float.MIN_VALUE) {
//                    double difficultyTarget = mobFeatures.riding.difficultyTarget;
//                    double nearbyDifficultyMult = getNearbyDifficulty(mob, (byte)4);
//
//                    double difficultyMin = mobFeatures.riding.difficultyMin;
//                    double difficultyMax = mobFeatures.riding.difficultyMax;
//
//                    if (nearbyDifficultyMult < difficultyMin) {
//                        nearbyDifficultyMult = 0;
//                    }
//                    if (nearbyDifficultyMult > difficultyMax) {
//                        nearbyDifficultyMult = difficultyMax;
//                    }
//
//                    int temp = (int) (chance * (nearbyDifficultyMult / difficultyTarget) );
//                    chance = temp < 100 ? (byte)temp : (byte)100;
//                }

                if (true) {
                    chance = mobFeatures.riding.chanceMultiplied;
                }

                byte rnd = (byte) random.nextInt(100);
//            System.out.println("Riding rnd: " + rnd + " // Riding chance: " + chance);
                if (rnd <= chance) {
                    AbstractHorse horse = null;
                    String horseConfig = mobFeatures.riding.horseType;
                    if (horseConfig.equals("Zombie")) {
                        horse = new EntityZombieHorse(mob.world); }
                    if (horseConfig.equals("Skeleton")) {
                        horse = new EntitySkeletonHorse(mob.world); }
                    if (horseConfig.equals("Living")) {
                        horse = new EntityHorse(mob.world); }

                    if (horse != null) {
                        spawnRider(mob, horse);
                    } else {
                        if (debug) { System.out.println("Horse type is invalid. It is: " + mobFeatures.riding.horseType); }
                    }
                }

                mob.getEntityData().setBoolean(RIDING_ALREADY_PROCESSED_NBT_TAG, true);
            }
        }

        if (isEntityASpider(mob)) {
            if (mobFeatures.throwWeb != null) {
//                mob.tasks.addTask(3, new ThrowWeb(((EntitySpider) mob), mob.world, // java.lang.ClassCastException:
//                class tcb.spiderstpo.common.entity.mob.BetterSpiderEntity cannot be cast to class
//                net.minecraft.entity.monster.EntitySpider
//                (tcb.spiderstpo.common.entity.mob.BetterSpiderEntity and net.minecraft.entity.monster.EntitySpider
//                are in unnamed module of loader net.minecraft.launchwrapper.LaunchClassLoader @302f7971)
                mob.tasks.addTask(3, new ThrowWeb(mob,
                        mobFeatures.throwWeb.chance,
                        mobFeatures.throwWeb.maxDistanceToThrow,
                        mobFeatures.throwWeb.velocity,
                        mobFeatures.throwWeb.inaccuracy
                ));
            }

            if (mobFeatures.webOnAttack_attacker) {
                if (!mob.getEntityData().hasKey("WebOnAttack_Attacker")) {
                    mob.getEntityData().setBoolean("WebOnAttack_Attacker", true);
                }
            }

            if (mobFeatures.webOnAttack_victim) {
                if (!mob.getEntityData().hasKey("WebOnAttack_Victim")) {
                    mob.getEntityData().setBoolean("WebOnAttack_Victim", true);
                }
            }

            if (mobFeatures.tempWebBehind != null) {
                mob.tasks.addTask(3, new WebPlacement(
//                        (EntitySpider) mob, // java.lang.ClassCastException
                        mob,
                        (byte) mobFeatures.tempWebBehind.webSearchRadius,
                        mobFeatures.tempWebBehind.lifeSpan
                ));
            }
        }

        if (isEntityACreeper(mob)) {
            if (mobFeatures.chargeCreeperChance != Byte.MIN_VALUE) {
                byte rnd = (byte) random.nextInt(100);
//            System.out.println("rnd: " + rnd + " // chance: " + chance);
                if (rnd <= mobFeatures.chargeCreeperChance) {

                    EntityCreeper creeper = (EntityCreeper) mob;
                    NBTTagCompound nbt = new NBTTagCompound();
                    creeper.writeEntityToNBT(nbt);
                    nbt.setBoolean("powered", true);
                    creeper.readEntityFromNBT(nbt);
//                    System.out.println("powered!");
                }
            }
            if (!mob.getEntityData().hasKey(POWERED_CREEPER_ALREADY_PROCESSED_NBT_TAG)) {
                mob.getEntityData().setBoolean(POWERED_CREEPER_ALREADY_PROCESSED_NBT_TAG, true);
            }

            if (mobFeatures.breach_MaxDistanceToTarget != Byte.MIN_VALUE) {
                mob.tasks.addTask(1, new Breach(mob, mobFeatures.breach_MaxDistanceToTarget));
            }

            if (mobFeatures.fireCrater) {
                if (!mob.getEntityData().hasKey(FIRE_CRATER_ENABLED_NBT_TAG)) {
                    mob.getEntityData().setBoolean(FIRE_CRATER_ENABLED_NBT_TAG, true);
                }
            }
        }

        if (isEntityAEnderman(mob).isEnderman()) {
            if (mobFeatures.enderSwap != null) {
                mob.tasks.addTask(3, new AIEnderSwap(
                        (EntityEnderman) mob, // TODO другие классы из других модов, где есть мобы подобные ендерману???
                        mobFeatures.enderSwap.minDistance, mobFeatures.enderSwap.maxDistance,
                        mobFeatures.enderSwap.cooldown,
                        mobFeatures.enderSwap.playSound,
                        mobFeatures.enderSwap.effects
                ));
            }
        }
    }

}
