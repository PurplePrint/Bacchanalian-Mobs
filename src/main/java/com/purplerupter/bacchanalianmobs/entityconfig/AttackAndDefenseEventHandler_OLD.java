package com.purplerupter.bacchanalianmobs.entityconfig;

import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.utils.access.GetDifficultyPoints;
import com.purplerupter.bacchanalianmobs.entityconfig.objects.EffectEntry;
import com.purplerupter.bacchanalianmobs.entityconfig.objects.OffenseDefensePreApply;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.OverrideMode;
import it.unimi.dsi.fastutil.floats.FloatOpenHashSet;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.entityconfig.AttackAndDefenseConfig_OLD.getMultipliersForRule;
import static com.purplerupter.bacchanalianmobs.entityconfig.etc.IsConditionsForThisRule.isConditionsForThisRule;
import static com.purplerupter.bacchanalianmobs.entityconfig.etc.IsConditionsForThisRule.processRuleName;
import static com.purplerupter.bacchanalianmobs.etc.utils.srp.GetEvolutionPhase.getCurrentPhase;
import static com.purplerupter.bacchanalianmobs.aaalib.config.util.EmptyConfigChecker.isEmptyConfig;

public class AttackAndDefenseEventHandler_OLD {

    private AttackAndDefenseConfig_OLD config;

    private static List<String> processedRulesDefense = new ArrayList<>();
    private static List<String> processedRulesAttack = new ArrayList<>();

    private static boolean isConfigAttackEmpty = false;
    private static boolean configAttackChecked = false;

    private static boolean isConfigDefenseEmpty = false;
    private static boolean configDefenseChecked = false;

    public AttackAndDefenseEventHandler_OLD(AttackAndDefenseConfig_OLD config) {
        this.config = config;
        if (debug) { System.out.println("AttackAndDefenseConfig loaded into EntityEventHandler"); }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST) // https://github.com/pWn3d1337/Techguns2/blob/master/src/main/java/techguns/events/TGEventHandler.java#L344
    public void onLivingAttack(LivingAttackEvent event) {
        if (event.getEntity().getEntityWorld().isRemote) {
            return;
        }

        Entity target = event.getEntity();
        Entity source = event.getSource().getTrueSource();

        if (target == null) {
            return; }
        if (source == null) {
            return; }

        if (debug) { System.out.println("onLivingAttack event. The target is: " + target + " // The source is: " + source); }

        // TODO И что делать дальше?
        if (target.equals(source)) {
            if (debug) { System.out.println("Target and source are the same."); }
            return;
        }

        if (source instanceof EntityPlayer) {
//            if (debug) { System.out.println("handleDefense " + source + " // " + target); }
            handleDefense((EntityPlayer) source, target);
        } else if (target instanceof EntityPlayer) {
//            if (debug) { System.out.println("handleAttack " + source + " // " + target); }
            handleAttack((EntityPlayer) target, source);
        }
    }

    private void handleDefense(EntityPlayer player, Entity target) {
//        if (debug) { System.out.println("handleDefense started!"); }
        byte phaseIndex = (byte) (getCurrentPhase(target) + 2);

        String mobId = null;
        try {
            mobId = EntityList.getKey(target).toString();
        } catch (Exception e) {
            System.out.println("Cannot get mob ID for " + target + " entity!");
            e.printStackTrace();
        }
//        if (debug) { System.out.println("Mob name is: " + mobId); }

        if (mobId != null) {
//            List<JsonObject> raidRulesRaw = new ArrayList<>();
            List<String> raidRuleNames = new ArrayList<>();
            OverrideMode overrideMode = OverrideMode.NATURAL_ONLY;
            boolean alsoRaidRules = target.getEntityData().hasKey("DefenseRules");
            if (alsoRaidRules) {
                overrideMode = OverrideMode.enumFromByte(target.getEntityData().getByte("DefenseOverride"));
            }

            List<OffenseDefensePreApply> rules = new ArrayList<>();
            List<OffenseDefensePreApply> raidRules = new ArrayList<>();
            List<String> raidRulesWithConditions = new ArrayList<>();

            if (alsoRaidRules) {
                NBTTagCompound list = target.getEntityData().getCompoundTag("DefenseRules");
                for (String key : list.getKeySet()) {
                    String ruleName = list.getString(key);
                    if (isConditionsForThisRule(ruleName)) {
                        ruleName = processRuleName(ruleName);
                        raidRulesWithConditions.add(ruleName);
                    }
//                    if (!raidRuleNames.contains(ruleName)) {
//                        raidRuleNames.add(ruleName);
//                    }

                    JsonObject rule = config.getSpecificRule("MobDefense", ruleName, phaseIndex, target, raidRulesWithConditions.contains(ruleName));
                    if (rule != null) {
//                        if (!raidRulesRaw.contains(rule)) {
//                            raidRulesRaw.add(rule);
//                        }

                        float currentDifficulty = (float) GetDifficultyPoints.getDifficultyPoints(player);
//                        List<Float> multipliers = getMultipliersForRule(rule, currentDifficulty, phaseIndex);
                        final FloatOpenHashSet multipliers = getMultipliersForRule(rule, currentDifficulty, phaseIndex);;

                        OffenseDefensePreApply preApply = OffenseDefensePreApply.preApplyFromConfig(
                                ruleName,
                                rule.getAsJsonObject("Damage"),
                                rule.getAsJsonObject("Effects"),
                                multipliers,
                                player, target
                        );
//                        raidRules.add(preApply);
                        if (!raidRuleNames.contains(preApply.ruleName)) {
                            raidRules.add(preApply);
                            raidRuleNames.add(ruleName);
                        }

                    } else {
//                        if (debug) { System.out.println("WARNING: raid-specific 'MobDefense' rule with name " + ruleName + " is null!"); }
                    }
                }
            }

            boolean endLoopDefense;
            if (!configDefenseChecked) {
                isConfigDefenseEmpty = isEmptyConfig(config.getAllConfigDefense());
                configDefenseChecked = true;
            }
            endLoopDefense = isConfigDefenseEmpty;
            while (!endLoopDefense) {

                JsonObject defenseRule = config.getMobDefenseRule(processedRulesDefense, mobId, target, phaseIndex);
                if (defenseRule != null) {

                    if (defenseRule.has("Last rule EMPTY")) {
//                        if (debug) { System.out.println("This is the last rule, and it's not match"); }
                        break;
                    }
                    if (defenseRule.has("Last rule")) {
//                        if (debug) { System.out.println("This is the last defense rule"); }
                        endLoopDefense = true;
                    }

                    processedRulesDefense.add(defenseRule.get("Rule name").getAsString());

                    // TODO стоит ли?
//                    if (raidRuleNames.contains( defenseRule.get("Rule name").getAsString() )) {
//                        if (debug) { System.out.println("Raid rules already contains this one. Skip!"); }
//                        continue;
//                    }

//                    List<DamageMultiplier> multipliers = new ArrayList<>();
                    float currentDifficulty = (float) GetDifficultyPoints.getDifficultyPoints(player);
//                    List<Float> multipliers = getMultipliersForRule(defenseRule, currentDifficulty, phaseIndex);
                    final FloatOpenHashSet multipliers = getMultipliersForRule(defenseRule, currentDifficulty, phaseIndex);

//                    applyEffectsAndDamage(defenseRule.getAsJsonObject("Damage"), defenseRule.getAsJsonObject("Effects"), player, target);
                    OffenseDefensePreApply preApply = OffenseDefensePreApply.preApplyFromConfig(
                            defenseRule.get("Rule name").getAsString(),
                            defenseRule.getAsJsonObject("Damage"),
                            defenseRule.getAsJsonObject("Effects"),
                            multipliers,
                            player, target
                    );
//                    if (!raidRuleNames.contains(preApply.ruleName)) {
//                        rules.add(preApply);
//                    }
                    if (!raidRuleNames.contains(preApply.ruleName)) {
                        rules.add(preApply);
                    }

//                    processedRulesDefense.add(defenseRule.get("Rule name").getAsString());

                } else { if (debug) { System.out.println("Defense rule is null!!!"); } }
            }
            processedRulesDefense.clear();

            if (overrideMode == OverrideMode.NATURAL_ONLY) {
                for (OffenseDefensePreApply preApply : rules) {
                    applyRule(preApply, player, target);
                }

            } else if (overrideMode == OverrideMode.RAID_ONLY) {
                for (OffenseDefensePreApply preApply : raidRules) {
                    applyRule(preApply, player, target);
                }

//            } else {
//                if (overrideMode == OverrideMode.MIX_PREFER_RAID) {
//
//                } else if (overrideMode == OverrideMode.MIX_PREFER_NATURAL) {
//
//                }
//            }
            } else if (overrideMode == OverrideMode.MIX) {
                List<String> alreadyProcessedRules = new ArrayList<>();
                for (OffenseDefensePreApply preApply : raidRules) {
                    applyRule(preApply, player, target);
                    alreadyProcessedRules.add(preApply.ruleName);
                }
                for (OffenseDefensePreApply preApply : rules) {
                    if (alreadyProcessedRules.contains(preApply.ruleName)) {
                        continue;
                    }
                    applyRule(preApply, player, target);
                }

            } else {
                if (debug) { System.out.println("WARNING, " + OverrideMode.class.getSimpleName() + " is invalid!"); }
            }
        }
    }

//    private void handleAttack(EntityPlayer player, Entity source) {
//        if (debug) { System.out.println("handleAttack started!"); }
//        byte index = (byte)(getCurrentPhase(source) + 2);
//        String mobId = EntityList.getKey(source).toString();
//        if (debug) { System.out.println("Index (phase) is: " + index); }
//        if (debug) { System.out.println("Mob name is: " + mobId); }
//
//        boolean endLoopAttack = false;
//        while (!endLoopAttack) {
//
//            JsonObject offenseRule = config.getMobOffenseRule(processedRulesAttack, mobId, source, index);
//            if (offenseRule != null) {
//
//                if (offenseRule.has("Last rule EMPTY")) {
//                    if (debug) { System.out.println("This is the last rule, and it's not match"); }
//                    break;
//                }
//                if (offenseRule.has("Last rule")) {
//                    if (debug) { System.out.println("This is the last rule"); }
//                    endLoopAttack = true;
//                }
//
//                applyEffectsAndDamage(offenseRule.getAsJsonObject("Damage"), offenseRule.getAsJsonObject("Effects"), player, source);
//
//                processedRulesAttack.add(offenseRule.get("Rule name").getAsString());
//
//            } else { if (debug) { System.out.println("Offense rule is null!!!"); } }
//        }
//        processedRulesAttack.clear();
//    }

    private void handleAttack(EntityPlayer player, Entity source) {
        //        if (debug) { System.out.println("handleOffense started!"); }
        byte phaseIndex = (byte) (getCurrentPhase(source) + 2);

        String mobId = null;
        try {
            mobId = EntityList.getKey(source).toString();
        } catch (Exception e) {
            System.out.println("Cannot get mob ID for " + source + " entity!");
            e.printStackTrace();
        }
//        if (debug) { System.out.println("Mob name is: " + mobId); }

        if (mobId != null) {
            List<JsonObject> raidRulesRaw = new ArrayList<>();
            List<String> raidRuleNames = new ArrayList<>();
            OverrideMode overrideMode = OverrideMode.NATURAL_ONLY;
            boolean alsoRaidRules = source.getEntityData().hasKey("OffenseRules");
            if (alsoRaidRules) {
                overrideMode = OverrideMode.enumFromByte(source.getEntityData().getByte("OffenseOverride"));
            }

            List<OffenseDefensePreApply> rules = new ArrayList<>();
            List<OffenseDefensePreApply> raidRules = new ArrayList<>();
            List<String> raidRulesWithConditions = new ArrayList<>();

            if (alsoRaidRules) {
                NBTTagCompound list = source.getEntityData().getCompoundTag("OffenseRules");
                for (String key : list.getKeySet()) {
                    String ruleName = list.getString(key);
                    if (isConditionsForThisRule(ruleName)) {
                        ruleName = processRuleName(ruleName);
                        raidRulesWithConditions.add(ruleName);
                    }
//                    if (!raidRuleNames.contains(ruleName)) {
//                        raidRuleNames.add(ruleName);
//                    }

                    JsonObject rule = config.getSpecificRule("MobOffense", ruleName, phaseIndex, source, raidRulesWithConditions.contains(ruleName));
                    if (rule != null) {
//                        if (!raidRulesRaw.contains(rule)) {
//                            raidRulesRaw.add(rule);
//                        }

                        float currentDifficulty = (float) GetDifficultyPoints.getDifficultyPoints(player);
//                        List<Float> multipliers = getMultipliersForRule(rule, currentDifficulty, phaseIndex);
                        final FloatOpenHashSet multipliers = getMultipliersForRule(rule, currentDifficulty, phaseIndex);

                        OffenseDefensePreApply preApply = OffenseDefensePreApply.preApplyFromConfig(
                                ruleName,
                                rule.getAsJsonObject("Damage"),
                                rule.getAsJsonObject("Effects"),
                                multipliers,
                                player, source
                        );
//                        raidRules.add(preApply);
                        if (!raidRuleNames.contains(preApply.ruleName)) {
                            raidRules.add(preApply);
                            raidRuleNames.add(ruleName);
                        }

                    } else {
//                        if (debug) { System.out.println("WARNING: raid-specific 'MobOffense' rule with name " + ruleName + " is null!"); }
                    }
                }
            }

//            boolean endLoopOffense = false;
            boolean endLoopOffense;
            if (!configAttackChecked) {
                isConfigAttackEmpty = isEmptyConfig(config.getAllConfigOffense());
                configAttackChecked = true;
            }
            endLoopOffense = isConfigAttackEmpty;
            while (!endLoopOffense) {

                JsonObject offenseRule = config.getMobOffenseRule(processedRulesAttack, mobId, source, phaseIndex);
                if (offenseRule != null) {

                    if (offenseRule.has("Last rule EMPTY")) {
//                        if (debug) { System.out.println("This is the last rule, and it's not match"); }
                        break;
                    }
                    if (offenseRule.has("Last rule")) {
//                        if (debug) { System.out.println("This is the last offense rule"); }
                        endLoopOffense = true;
                    }

                    processedRulesAttack.add(offenseRule.get("Rule name").getAsString());

                    if (raidRuleNames.contains( offenseRule.get("Rule name").getAsString() )) {
                        if (debug) { System.out.println("Raid rules already contains this one. Skip!"); }
                        continue;
                    }

                    float currentDifficulty = (float) GetDifficultyPoints.getDifficultyPoints(player);
//                    List<Float> multipliers = getMultipliersForRule(offenseRule, currentDifficulty, phaseIndex);
                    final FloatOpenHashSet multipliers = getMultipliersForRule(offenseRule, currentDifficulty, phaseIndex);

//                    applyEffectsAndDamage(offenseRule.getAsJsonObject("Damage"), offenseRule.getAsJsonObject("Effects"), player, source);
                    OffenseDefensePreApply preApply = OffenseDefensePreApply.preApplyFromConfig(
                            offenseRule.get("Rule name").getAsString(),
                            offenseRule.getAsJsonObject("Damage"),
                            offenseRule.getAsJsonObject("Effects"),
                            multipliers,
                            player, source
                    );
                    if (!raidRuleNames.contains(preApply.ruleName)) {
                        rules.add(preApply);
                    }

//                    processedRulesOffense.add(offenseRule.get("Rule name").getAsString());

                } else { if (debug) { System.out.println("Offense rule is null!!!"); } }
            }
            processedRulesAttack.clear();

            if (overrideMode == OverrideMode.NATURAL_ONLY) {
                for (OffenseDefensePreApply preApply : rules) {
                    applyRule(preApply, player, source);
                }

            } else if (overrideMode == OverrideMode.RAID_ONLY) {
                for (OffenseDefensePreApply preApply : raidRules) {
                    applyRule(preApply, player, source);
                }

//            } else {
//                if (overrideMode == OverrideMode.MIX_PREFER_RAID) {
//
//                } else if (overrideMode == OverrideMode.MIX_PREFER_NATURAL) {
//
//                }
//            }
            } else if (overrideMode == OverrideMode.MIX) {
                for (OffenseDefensePreApply preApply : raidRules) {
                    applyRule(preApply, player, source);
                }
                for (OffenseDefensePreApply preApply : rules) {
                    applyRule(preApply, player, source);
                }

            } else {
                if (debug) { System.out.println("WARNING, " + OverrideMode.class.getSimpleName() + " is invalid!"); }
            }
        }
    }

//    private void applyEffectsAndDamage(JsonObject damage, JsonObject effects, EntityPlayer player, Entity entity) {
////        if (debug) { System.out.println("applyEffectsAndDamage started!"); }
//        if (damage != null) {
//            double amount = damage.get("amount").getAsDouble();
//            String mode = damage.get("mode").getAsString();
//            DamageSource source = new DamageSource(damage.get("source").getAsString());
//            if (debug) { System.out.println("Damage amount is: " + amount + " // Damage mode is: " + mode + " // Damage source is: " + source); }
//
//            if (mode.equals("HP")) {
//                player.attackEntityFrom(source, (float) amount);
//            }
//            if (mode.equals("PERCENT")) {
//                float damageAmount = player.getMaxHealth() / 100 * (float) amount;
//                player.attackEntityFrom(source, damageAmount);
//            } else {
//                if (debug) { System.out.println("Error! The damage mode is not 'HP' and not 'PERCENT'! It's: " + mode); }
//            }
//        }
//
//        if (effects != null) {
//            for (Map.Entry<String, JsonElement> entry : effects.entrySet()) {
//                String effectID = entry.getValue().getAsJsonObject().get("effectID").getAsString();
//                int duration = entry.getValue().getAsJsonObject().get("duration").getAsInt();
//                int level = entry.getValue().getAsJsonObject().get("level").getAsInt();
//                if (debug) { System.out.println(effectID + " // " + level + " // " + duration); }
//
//                if (effectID != null) {
//                    player.addPotionEffect(new PotionEffect(Potion.getPotionFromResourceLocation(effectID), duration, level));
//                } else {
//                    if (debug) { System.out.println("Error! The effectID is null!"); }
//                }
//            }
//        }
//    }

    private void applyRule(final OffenseDefensePreApply rule, final EntityPlayer player, final Entity mob) {
        float amount = rule.damageAmount;
        for (float multiplier : rule.multipliers) {
            amount *= multiplier;
        }

        if (rule.damageMode.passArmor()) {
            rule.damageSource.setDamageBypassesArmor();
        }

        if (rule.damageMode.isAmount()) {
            player.attackEntityFrom(rule.damageSource, amount);
        } else if (rule.damageMode.isPercent()) {
            float amountPercent = player.getMaxHealth() / 100F * amount;
            player.attackEntityFrom(rule.damageSource, amountPercent);
        }

        for (final EffectEntry entry : rule.effects) {
//            final String effectID = entry.effectId;
//            final int duration = entry.duration;
//            final short level = entry.level;
//            final byte chance = entry.chanceToApply;
            if (debug) { System.out.println(entry.effectId + " // " + entry.level + " // " + entry.duration
                    + (entry.chanceToApply < 100 ? " // chance to apply " + entry.chanceToApply : "")); } // TODO debug spam

            final boolean passed = player.getEntityWorld().rand.nextInt(100) < entry.chanceToApply;
            if (!passed) {
                if (debug) { System.out.println("Chance is not passed"); }
                continue;
            }

            if (entry.effectId != null) {
                player.addPotionEffect(new PotionEffect(Potion.getPotionFromResourceLocation(entry.effectId), entry.duration, entry.level));
            } else {
                if (debug) { System.out.println("Error! The effectID is null!"); }
            }
        }
    }

}
