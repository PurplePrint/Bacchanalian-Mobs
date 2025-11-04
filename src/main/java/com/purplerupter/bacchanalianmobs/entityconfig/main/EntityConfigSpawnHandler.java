package com.purplerupter.bacchanalianmobs.entityconfig.main;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.entityconfig.PotionEffectsConfig;
import com.purplerupter.bacchanalianmobs.entityconfig.ScalingPropsConfig;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobEffect;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobHealth;
import net.minecraft.entity.EntityLiving;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.aaalib.config.util.EmptyConfigChecker.isEmptyConfig;
import static com.purplerupter.bacchanalianmobs.aaalib.systems.conditions.NearbyPlayers_old.getNearbyPlayer;
import static com.purplerupter.bacchanalianmobs.aaalib.util.potion.GetMaxValue.getMaxPotionDuration;
import static com.purplerupter.bacchanalianmobs.entityconfig.PotionEffectsConfig.getEffectsRule;
import static com.purplerupter.bacchanalianmobs.etc.utils.srp.GetEvolutionPhase.getCurrentPhase;

public class EntityConfigSpawnHandler {

    private static ArrayList<String> processedRulesEffects = new ArrayList<>();
    private static final String TAG_EFFECTS_PROCESSED = "EffectsProcessed";

//    private static ArrayList<String> processedRulesScalingProps = new ArrayList<>();
    private static List<String> processedRulesScalingProps = new ArrayList<>();

    private static boolean isConfigHealthEmpty = false;
    private static boolean configHealthChecked = false;

    private static boolean isConfigEffectEmpty = false;
    private static boolean configEffectChecked = false;

    public static void processEntityConfig(EntityLiving livingEntity, boolean restoreMode, List<CustomMobEffect> effects) {

//        if (restoreMode) {
//            return;
//        }

        boolean endLoopEffect;
        if (!configEffectChecked) {
            isConfigEffectEmpty = isEmptyConfig(PotionEffectsConfig.getAllConfig());
            configEffectChecked = true;
        }
        endLoopEffect = isConfigEffectEmpty;
        while (!endLoopEffect) {

            JsonObject effectsRule = getEffectsRule(processedRulesEffects, livingEntity);
            if (effectsRule != null) {

                if (effectsRule.has("Last rule EMPTY")) {
                    if (debug) { System.out.println("This is the last rule, and it's not match"); }
                    break;
                }
                if (effectsRule.has("Last rule")) {
                    if (debug) { System.out.println("This is the last effects rule"); }
                    endLoopEffect = true;
                }

                if (debug) { System.out.println("Effects rule is: " + effectsRule); }
                for (Map.Entry<String, JsonElement> entry : effectsRule.entrySet()) {
                    if (debug) { System.out.println("Entry is: " + entry); }

                    if (entry.getKey().equals("Rule name")) {
                        continue;
                    }

                    CustomMobEffect effect;

                    byte level = 0;
                    boolean infinite = false;
                    int duration = 60;
                    boolean particles = true;
//                    String effectID = null;
                    if (entry.getValue().isJsonObject()) {

                        if (entry.getValue().getAsJsonObject().has("Particles")) {
                            particles = entry.getValue().getAsJsonObject().get("Particles").getAsBoolean();
                        }

                        if (entry.getValue().getAsJsonObject().has("Level")) {
                            level = entry.getValue().getAsJsonObject().get("Level").getAsByte();
                            level -= 1; // amplifier = level - 1
                        }

                        if (entry.getValue().getAsJsonObject().has("Infinite")) {
                            infinite = entry.getValue().getAsJsonObject().get("Infinite").getAsBoolean();
                        }
                        if (infinite) {
//                                        duration = 1_000_000; // Not infinite but enough. After restarting the server the number will be '1_000_000' again
                            duration = getMaxPotionDuration();
                        } else { if (entry.getValue().getAsJsonObject().has("Duration")) {
//                            duration = entry.getValue().getAsJsonObject().get("Duration").getAsInt();
                            duration = entry.getValue().getAsJsonObject().get("Duration").getAsInt() * 20;
                        } }
                    }

                    if (restoreMode && duration == getMaxPotionDuration()) {
                        PotionEffect apply = new PotionEffect(Potion.getPotionFromResourceLocation(entry.getKey()), duration, level);
                        if (debug) { System.out.println("Applying this infinite PotionEffect: " + apply.toString()); }
                        livingEntity.addPotionEffect(apply);
                    }

                    // TODO нужен ли TAG_EFFECTS_PROCESSED?
                    if (!livingEntity.getEntityData().hasKey(TAG_EFFECTS_PROCESSED)
                            || !livingEntity.getEntityData().getBoolean(TAG_EFFECTS_PROCESSED)
//                                        || duration == 1_000_000) {
//                            || duration == getMaxPotionDuration()) { // Повторно применить эффект с большой длительностью, чтобы было действительно "бесконечно"
                    ) {

////                        PotionEffect apply = new PotionEffect(Potion.getPotionFromResourceLocation(entry.getKey()), getMaxPotionDuration(), amplifier);
//                        PotionEffect apply = new PotionEffect(Potion.getPotionFromResourceLocation(entry.getKey()), duration, amplifier);
//                        if (debug) { System.out.println("Applying this PotionEffect: " + apply.toString()); }
//                        livingEntity.addPotionEffect(apply);

//                        effect = new CustomMobEffect(new ResourceLocation(entry.getKey()), amplifier, duration, particles);
                        effect = new CustomMobEffect(entry.getKey(), level, duration, particles);

                        // TODO
//                        effect = new CustomMobEffect(new ResourceLocation(effectID), amplifier, duration, particles);
                        effects.add(effect);
                        if (debug) { System.out.println("PotionEffect: " + effect.toString()); }
                    }

                }
                livingEntity.getEntityData().setBoolean(TAG_EFFECTS_PROCESSED, true);

                processedRulesEffects.add(effectsRule.get("Rule name").getAsString());

            } else if (debug) { System.out.println("Effects rule is null!!!"); }

            if (debug) {
                System.out.println("List of potion effects on this entity: ");
                for (PotionEffect potionEffect : livingEntity.getActivePotionEffects()) {
                    System.out.println(potionEffect.toString());
                }
            }
        }
        processedRulesEffects.clear();
    }

    public static CustomMobHealth processScalingProps(EntityLiving livingEntity, String entityID, ScalingPropsConfig config, float defaultHealth, boolean restoreMode) {

        if (restoreMode) {
            return null;
        }

        CustomMobHealth customMobHealth = null;
        float customHealth = defaultHealth;

        //                    System.out.println("Scaling Props started");
        byte phase = getCurrentPhase(livingEntity);
        byte phaseIndex = (byte)(phase + 2); // +2 because SRP phases is from -2 to 10, but multipliers for phases is from 0 to 12
        if (debug) { System.out.println("The phase is: " + phase); }

        if (!ScalingPropsConfig.configData.has("Rules")) {
            return null;
        }
        if (ScalingPropsConfig.configData.get("Rules").getAsJsonObject().entrySet().isEmpty()) {
            return null;
        }

        boolean anyChange = false;
        boolean endLoopScaleHealth;
        if (!configHealthChecked) {
            isConfigHealthEmpty = isEmptyConfig(ScalingPropsConfig.configData);
            configHealthChecked = true;
        }
        endLoopScaleHealth = isConfigHealthEmpty;
        while (!endLoopScaleHealth) {

//            JsonObject rule = config.getRuleForMob(entityID, livingEntity, phaseIndex, processedRulesScalingProps);
            final JsonObject rule = config.getRuleForMob(entityID, livingEntity, processedRulesScalingProps);
//            if (debug) { System.out.println("The config rule is: " + rule); }

            if (rule != null) {
//                if (debug) { System.out.println("The rule is not null"); }

                if (rule.has("Last rule EMPTY")) {
//                    if (debug) { System.out.println("This is the last rule, and it's not match"); }
                    break;
                }
                if (rule.has("Last rule")) {
//                    if (debug) { System.out.println("This is the last rule"); }
                    endLoopScaleHealth = true;
                }

                double scalingFactor = 1;

                // TODO Что за странная проверка - зачем проверять, есть ли хоть один ближайший игрок (!= null)???
                if (rule.has("Simple scale")) {
                    // TODO проверить и удалить этот комментарий
                    // По какой-то причине, множители 'Simple scale' повторно применяются при перезаходе в мир.
                    // Это не влияет на множители по времени и сложности. Как показала отладка - множитель сложности находит '0' несмотря на наличие игрока со сложностью выше нуля поблизости.
                    if (getNearbyPlayer(livingEntity) != null) {
                        float simpleScale = rule.get("Simple scale").getAsFloat();
//                        if (debug) { System.out.println("This rule has simple scale. It is: " + simpleScale); }
                        anyChange = true;
                        scalingFactor *= simpleScale;
                    }
                }

//                if (rule.has("ChangeByDifficulty")) {
////                    if (debug) { System.out.println("ChangeByDifficulty..."); }
//                    JsonObject changeByDifficulty = rule.getAsJsonObject("ChangeByDifficulty");
////                    if (debug) { System.out.println("That rule is: "); System.out.println(changeByDifficulty); }
//
//                    double minDiff = changeByDifficulty.get("DifficultyMin").getAsDouble();
//                    double maxDiff = changeByDifficulty.get("DifficultyMax").getAsDouble();
//                    double targetDiff = changeByDifficulty.get("TargetDifficulty").getAsDouble();
//                    float targetMultiplier = getTargetMultiplier(changeByDifficulty, phaseIndex);
//                    if (debug) { System.out.println("Parsed: ");
//                        System.out.println(minDiff + " // " + maxDiff + " // " + targetDiff + " // " + targetMultiplier); }
//
//                    double nearbyDifficulty = getNearbyDifficulty(livingEntity, (byte)2);
//                    if (debug) { System.out.println("The nearby difficulty is: " + nearbyDifficulty); }
//
//                    if (nearbyDifficulty >= minDiff) {
////                        if (debug) { System.out.println("The nearby difficulty is more than 'minDiff' (" + minDiff + ")"); }
//
//                        if (nearbyDifficulty > maxDiff) {
////                            if (debug) { System.out.println("The nearby difficulty is more than 'maxDiff' (" + maxDiff + ")"); }
//                            nearbyDifficulty = maxDiff;
//                        }
//
//                        if (debug) { System.out.println("Changing scalingFactor..."); }
//                        scalingFactor = (nearbyDifficulty / targetDiff) * targetMultiplier;
//                        anyChange = true;
//                        if (debug) { System.out.println("scalingFactor is: " + scalingFactor); }
//
//                    } else {
////                        if (debug) { System.out.println("The nearby difficulty is less than 'minDiff' (" + minDiff + ")"); }
//                    }
//
//                } else {
////                    if (debug) { System.out.println("This rule has no ChangeByDifficulty"); }
//                }

                if (rule.has(ScalingPropsConfig.HEALTH_MULTIPLIER)) {
                    scalingFactor *= rule.get(ScalingPropsConfig.HEALTH_MULTIPLIER).getAsDouble();
                }

//                if (rule.has("ChangeByTime")) {
//                    JsonObject changeByTime = rule.getAsJsonObject("ChangeByTime");
////                    if (debug) { System.out.println("That rule is: "); System.out.println(changeByTime); }
//
//                    long minTime = changeByTime.get("TimeMin").getAsLong();
//                    long maxTime = getTimeMax(changeByTime);
//                    long targetTime = changeByTime.get("TargetTime").getAsLong();
//                    float targetMultiplier = getTargetMultiplier(changeByTime, phaseIndex);
////                    if (debug) { System.out.println("Parsed: ");
////                        System.out.println(minTime + " // " + maxTime + " // " + targetTime + " // " + targetMultiplier); }
//
////                    long nearbyTime = getNearbyTime(livingEntity, NearbyDifficulty.MODE_SCALING_PROPS);
//                    long nearbyTime = getNearbyTime(EntityLivingDataProvider.getProvider(livingEntity), NearbyDifficulty.MODE_SCALING_PROPS);
//
//                    if (nearbyTime >= minTime) {
////                        if (debug) { System.out.println("The time is more than 'minTime' (" + minTime + ")"); }
//
//                        if (nearbyTime > maxTime) {
////                            if (debug) { System.out.println("The time is more than 'maxTime' (" + maxTime + ")"); }
//                            nearbyTime = maxTime;
//                        }
//
//                        if (debug) { System.out.println("nearbyTime: " + nearbyTime + " // targetTime: "
//                                + targetTime + " // targetMultiplier: " + targetMultiplier); } // TODO remove
//                        float scale = ( ( ((float)nearbyTime) / ((float)targetTime) ) * targetMultiplier );
//                        if (debug) { System.out.println("That ChangeByTime rule scale the scalingFactor of entity's health by: " + scale); }
//                        scalingFactor *= scale;
//                        anyChange = true;
//
//                    } else {
////                        if (debug) { System.out.println("The time is less than 'minTime' (" + minTime + ")"); }
//                    }
//
//                } else {
////                    if (debug) { System.out.println("This rule has no ChangeByTime"); }
//                }

//                if (debug) { System.out.println("Calling scaleHealth method..."); System.out.println("The scaling factor is: " + scalingFactor); }
//                scaleHealth(livingEntity, scalingFactor);
                if (debug) { System.out.println("The scaling factor is: " + scalingFactor); }
                customHealth *= (float) scalingFactor;

                processedRulesScalingProps.add(rule.get("Rule name").getAsString());
//                if (debug) { System.out.println("The list of all processed rules is: " + processedRulesScalingProps); }

            } else {
//                if (debug) { System.out.println("The rule is null or conditions not passed!"); }
            }

        }
        processedRulesScalingProps.clear();
//        if (debug) { System.out.println("Processed rules list has been cleared. Now it is: " + processedRulesScalingProps); }

        if (!anyChange) {
            return null;
        }

        if (debug) { System.out.println("Custom health now is: " + customHealth); }
        customMobHealth = new CustomMobHealth(defaultHealth, customHealth);
        return customMobHealth;
    }

}