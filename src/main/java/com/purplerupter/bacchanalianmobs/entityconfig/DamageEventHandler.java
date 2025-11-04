package com.purplerupter.bacchanalianmobs.entityconfig;

import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingBaseDataProvider;
import com.purplerupter.bacchanalianmobs.entityconfig.objects.DamageSourcePreApply;
import com.purplerupter.bacchanalianmobs.entityconfig.objects.EntityDamagePreApply;
import com.purplerupter.bacchanalianmobs.etc.proxy.CommonProxy;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.OverrideMode;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.entityconfig.etc.IsConditionsForThisRule.isConditionsForThisRule;
import static com.purplerupter.bacchanalianmobs.entityconfig.etc.IsConditionsForThisRule.processRuleName;
import static com.purplerupter.bacchanalianmobs.etc.utils.srp.GetEvolutionPhase.getCurrentPhase;
import static com.purplerupter.bacchanalianmobs.aaalib.config.util.EmptyConfigChecker.isEmptyConfig;

public class DamageEventHandler {

    private static final List<String> processedRulesSource = new ArrayList<>();
    private static final List<String> processedRulesEntity = new ArrayList<>();

    private static boolean isConfigSourceEmpty = false;
    private static boolean configSourceChecked = false;

    private static boolean isConfigEntityEmpty = false;
    private static boolean configEntityChecked = false;

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        Entity attacker = event.getSource().getTrueSource();
        String mobID;
        if (entity instanceof EntityPlayer) {
            mobID = "minecraft:player";
        } else {
            mobID = EntityList.getKey(entity).toString();
        }

        byte currentPhase = getCurrentPhase(entity);

        String damageSource = event.getSource().damageType;
        float multiplier = 1F;

        List<String> damageSourceRaidRuleNames = new ArrayList<>();
        OverrideMode damageSourceOverrideMode = OverrideMode.NATURAL_ONLY;
        boolean alsoRaidRules = entity.getEntityData().hasKey("DamageSourceMultRules");
        if (alsoRaidRules) {
            damageSourceOverrideMode = OverrideMode.enumFromByte(entity.getEntityData().getByte("DamageSourceMultOverride"));
        }

        List<DamageSourcePreApply> damageSourceRules = new ArrayList<>();
        List<DamageSourcePreApply> damageSourceRaidRules = new ArrayList<>();
        List<String> damageSourceRaidRulesWithConditions = new ArrayList<>();

        if (alsoRaidRules) {
            NBTTagCompound list = entity.getEntityData().getCompoundTag("DamageSourceMultRules");
            for (String key : list.getKeySet()) {
                String ruleName = list.getString(key);
                if (isConditionsForThisRule(ruleName)) {
                    ruleName = processRuleName(ruleName);
                    damageSourceRaidRulesWithConditions.add(ruleName);
                }
                if (!damageSourceRaidRuleNames.contains(ruleName)) {
                    damageSourceRaidRuleNames.add(ruleName);
                }

                JsonObject rule = CommonProxy.damageConfig.getSpecificDamageSourceRule(ruleName, entity, damageSource,
                        currentPhase, damageSourceRaidRulesWithConditions.contains(ruleName));
                if (rule != null) {

                    DamageSourcePreApply preApply = DamageSourcePreApply.getFromConfig(ruleName, rule);
                    damageSourceRaidRules.add(preApply);

                } else {
//                    if (debug) { System.out.println("WARNING: raid-specific 'DamageSourceMult' rule with name " + ruleName + " is null!"); }
                }
            }
        }

//        boolean endLoopSource = false;
        boolean endLoopSource;
        if (!configSourceChecked) {
            isConfigSourceEmpty = isEmptyConfig(CommonProxy.damageConfig.getAllConfigForSource());
            configSourceChecked = true;
        }
        endLoopSource = isConfigSourceEmpty;
        while (!endLoopSource) {

//            JsonObject damageSourceRule = CommonProxy.damageConfig.getDamageSourceRule(processedRulesSource, mobID, entity, damageSource, (byte) 0);
            JsonObject damageSourceRule = CommonProxy.damageConfig.getDamageSourceRule(processedRulesSource, mobID, entity, damageSource, currentPhase);
            if (damageSourceRule != null) {

                if (damageSourceRule.has("Last rule EMPTY")) {
                    if (debug) { System.out.println("This is the last rule, and it's not match"); }
                    break;
                }
                if (damageSourceRule.has("Last rule")) {
                    if (debug) { System.out.println("This is the last rule"); }
                    endLoopSource = true;
                }

                if (damageSource.equals("mob") || damageSource.equals("player")) {
                    // TODO стоит ли оставить этот запрет обрабатывать урон мобов в источниках?
                    if (debug) { System.out.println("damageSource is a 'mob' or a 'player': Change damage by source is cancel!"); }

                } else {
//                    multiplier *= damageSourceRule.getAsJsonObject("DamageChanges").get(damageSource).getAsFloat();
//                    if (debug) { System.out.println("Multiplier updated - now:" + multiplier); }
                    DamageSourcePreApply preApply = DamageSourcePreApply.getFromConfig(
                            damageSourceRule.get("Rule name").getAsString(),
                            damageSourceRule
                    );
                    damageSourceRules.add(preApply);
                }

                processedRulesSource.add(damageSourceRule.get("Rule name").getAsString());

            } else { if (debug) { System.out.println("damageSourceRule is null! MobID is: " + mobID); break; } }
        }
        processedRulesSource.clear();

        float defaultAmount = event.getAmount();

        if (damageSourceOverrideMode == OverrideMode.NATURAL_ONLY) {
            for (DamageSourcePreApply preApply : damageSourceRules) {
                float mult = preApply.sourceMultipliers.get(damageSource);
                if (mult != 0) {
                    multiplier *= preApply.sourceMultipliers.get(damageSource);
                }
            }

        } else if (damageSourceOverrideMode == OverrideMode.RAID_ONLY) {
            for (DamageSourcePreApply preApply : damageSourceRaidRules) {
                float mult = preApply.sourceMultipliers.get(damageSource);
                if (mult != 0) {
                    multiplier *= preApply.sourceMultipliers.get(damageSource);
                }
            }

        } else if (damageSourceOverrideMode == OverrideMode.MIX) {
            List<String> alreadyProcessedRules = new ArrayList<>();
            for (DamageSourcePreApply preApply : damageSourceRaidRules) {
                float mult = preApply.sourceMultipliers.get(damageSource);
                if (mult != 0) {
                    multiplier *= preApply.sourceMultipliers.get(damageSource);
                }
                alreadyProcessedRules.add(preApply.ruleName);
            }
            for (DamageSourcePreApply preApply : damageSourceRules) {
                if (alreadyProcessedRules.contains(preApply.ruleName)) {
                    continue;
                }
                float mult = preApply.sourceMultipliers.get(damageSource);
                if (mult != 0) {
                    multiplier *= preApply.sourceMultipliers.get(damageSource);
                }
            }
        }

        event.setAmount(defaultAmount * multiplier);
        if (debug) { System.out.println("Event damage has changed: " + event.getAmount()); }


        // Entity Damage

        if (attacker != null) {

            String attackerID;
            if (attacker instanceof EntityPlayer) {
                attackerID = "minecraft:player";
            } else {
                attackerID = EntityList.getKey(attacker).toString();
            }

            float mult = 1F;

            List<String> entityDamageRaidRuleNames = new ArrayList<>();
            OverrideMode entityDamageOverrideMode = OverrideMode.NATURAL_ONLY;
            boolean entityDamageAlsoRaidRules = entity.getEntityData().hasKey("EntityDamageMult");
            if (entityDamageAlsoRaidRules) {
                entityDamageOverrideMode = OverrideMode.enumFromByte(entity.getEntityData().getByte("EntityDamageMultOverride"));
            }

            List<EntityDamagePreApply> entityDamageRules = new ArrayList<>();
            List<EntityDamagePreApply> entityDamageRaidRules = new ArrayList<>();
            List<String> entityDamageRaidRulesWithConditions = new ArrayList<>();

            if (entityDamageAlsoRaidRules) {
                NBTTagCompound list = entity.getEntityData().getCompoundTag("EntityDamageMult");
                for (String key : list.getKeySet()) {
                    String ruleName = list.getString(key);
                    if (isConditionsForThisRule(ruleName)) {
                        ruleName = processRuleName(ruleName);
                        entityDamageRaidRulesWithConditions.add(ruleName);
                    }
                    if (!entityDamageRaidRuleNames.contains(ruleName)) {
                        entityDamageRaidRuleNames.add(ruleName);
                    }

                    JsonObject rule = CommonProxy.damageConfig.getSpecificEntityDamageRule(ruleName, entity,
                            attackerID, mobID, currentPhase, entityDamageRaidRulesWithConditions.contains(ruleName)
                    );
                    if (rule != null) {

                        EntityDamagePreApply preApply = EntityDamagePreApply.getFromConfig(ruleName, rule);
                        entityDamageRaidRules.add(preApply);

                    } else {

                    }
                }
            }

            boolean endLoopEntity;
            if (!configEntityChecked) {
                isConfigEntityEmpty = isEmptyConfig(CommonProxy.damageConfig.getAllConfigForEntity());
                configEntityChecked = true;
            }
            endLoopEntity = isConfigEntityEmpty;
            while (!endLoopEntity) {

//                JsonObject entityDamageRule = CommonProxy.damageConfig.getEntityDamageRule(processedRulesEntity, attackerID, mobID, entity, getCurrentPhase(entity));
                final EntityLivingBaseDataProvider provider = EntityLivingBaseDataProvider.getProvider(entity);
                final JsonObject entityDamageRule = CommonProxy.damageConfig.getEntityDamageRule(processedRulesEntity, attackerID, mobID, provider);
                if (entityDamageRule != null) {
//                    if (debug) { System.out.println("entityDamageRule is not null"); }

                    if (entityDamageRule.has("Last rule EMPTY")) {
                        if (debug) { System.out.println("This is the last rule, and it's not match"); }
                        break;
                    }
                    if (entityDamageRule.has("Last rule")) {
                        if (debug) { System.out.println("This is the last rule"); }
                        endLoopEntity = true;
                    }

//                    mult *= entityDamageRule.get("multiplier").getAsFloat();
//                    if (debug) { System.out.println("The multiplier is: " + mult); }
//                    float newAmount = event.getAmount() * mult;
//                    if (debug) { System.out.println("New amount: " + newAmount); }
//                    event.setAmount(newAmount);

                    EntityDamagePreApply preApply = EntityDamagePreApply.getFromConfig(
                            entityDamageRule.get("Rule name").getAsString(),
                            entityDamageRule
                    );
                    entityDamageRules.add(preApply);

                    processedRulesEntity.add(entityDamageRule.get("Rule name").getAsString());
                }
                else {
//                    if (debug) { System.out.println("entityDamageRule is null"); }
                    break;
                }
            }
            processedRulesEntity.clear();

            // TODO применить
            if (entityDamageOverrideMode == OverrideMode.NATURAL_ONLY) {
                for (EntityDamagePreApply preApply : entityDamageRules) {
                    mult *= preApply.multiplier;
                }

            } else if (entityDamageOverrideMode == OverrideMode.RAID_ONLY) {
                for (EntityDamagePreApply preApply : entityDamageRaidRules) {
                    mult *= preApply.multiplier;
                }

            } else if (entityDamageOverrideMode == OverrideMode.MIX) {
                for (EntityDamagePreApply preApply : entityDamageRaidRules) {
                    mult *= preApply.multiplier;
                }
                for (EntityDamagePreApply preApply : entityDamageRules) {
                    if (entityDamageRaidRuleNames.contains(preApply.ruleName)) {
                        continue;
                    }
                    mult *= preApply.multiplier;
                }
            }

            float newAmount = event.getAmount() * mult;
            if (debug) { System.out.println("New amount: " + newAmount); }
            event.setAmount(newAmount);

        }
    }
}
