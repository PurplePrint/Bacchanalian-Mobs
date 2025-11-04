package com.purplerupter.bacchanalianmobs.consequences;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.aaalib.config.ConfigConstants;
import com.purplerupter.bacchanalianmobs.aaalib.systems.conditions.Conditions;
import com.purplerupter.bacchanalianmobs.aaalib.systems.multipliers.Multipliers;
import com.purplerupter.bacchanalianmobs.aaalib.util.math.IntFromFloatPlusOne;
import com.purplerupter.bacchanalianmobs.aaalib.util.potion.PotionAmplifierConverter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class ConsequenceEventHandler {
    private static ConsequencesConfigHandler configHandler;

    private static boolean configOffenseChecked;
    private static boolean configOffenseEmpty;
    private static boolean configDefenseChecked;
    private static boolean configDefenseEmpty;

    public static final int DEFAULT_CONSEQUENCE_EFFECT_DURATION = 60;
    public static final boolean AMBIENT_STATUS_FOR_CONSEQUENCE_EFFECT = false;

    public ConsequenceEventHandler(final ConsequencesConfigHandler configHandler1) {
        configHandler = configHandler1;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST) // https://github.com/pWn3d1337/Techguns2/blob/master/src/main/java/techguns/events/TGEventHandler.java#L344
    public void onLivingAttack(LivingAttackEvent event) {
//        System.out.println("Event - 01"); // TODO remove debug
        if (event.getEntity() == null)
            return;
        if (event.getEntity().getEntityWorld().isRemote)
            return;

        final Entity attackTarget = event.getEntity();

        final DamageSource damageSource = event.getSource();
        final @Nullable Entity attackSource = damageSource.getTrueSource();

        if (attackSource == null)
            return;

        if (!(attackSource instanceof EntityLivingBase) || !(attackTarget instanceof EntityLivingBase))
            return;

//        System.out.println("Event - 02"); // TODO remove debug

        handleDefense((EntityLivingBase) attackTarget, (EntityLivingBase) attackSource);

        handleOffense((EntityLivingBase) attackSource, (EntityLivingBase) attackTarget);
    }

    private void handleDefense(final EntityLivingBase victim, final EntityLivingBase attacker) {
        perform(victim, attacker, EnumConsequenceType.DEFENSE);
    }

    private void handleOffense(final EntityLivingBase attacker, final EntityLivingBase victim) {
        perform(victim, attacker, EnumConsequenceType.OFFENSE);
    }

    private void perform(final EntityLivingBase victim, final EntityLivingBase attacker, final EnumConsequenceType type) {
//        System.out.println("Perform - 01"); // TODO remove debug

        final Set<String> processedRules = new HashSet<>();
        int rulesCount = configHandler.getRulesFromSection(type).size();
        boolean endLoop = false;
        while (!endLoop) {

            rulesCount--;
            if (rulesCount <= 0) {
                endLoop = true;
            }

//            final @Nullable JsonObject rule = ConsequencesConfigHandler.getRule(type, processedRules, victim);
            final @Nullable JsonObject rule = ConsequencesConfigHandler.getRule(
                    type,
                    processedRules,
                    type == EnumConsequenceType.DEFENSE ? victim : attacker
            );
            if (rule == null) {
//                System.out.println("Perform - 02"); // TODO remove debug
                // Правило не подходит для моба
                // TODO можно использовать не 'null', а фальшивий Json объект, как я делаю ниже для 'ERROR_CODE'.
                //  В таком случае, код станет более упорядоченным и читаемым,
                //  но это лишняя нагрузка на аллокацию, память и GC без особого профита.
                continue;
            }
            if (rule.has(ConfigConstants.ERROR_CODE)) {
//                System.out.println("Perform - 03"); // TODO remove debug
                // (Предполагаемая ошибка - что конфиг пустой, но могут быть и другие ошибки)
                // Конфиг пустой, нет смысла продолжать цикл, иначе это приведёт к зависанию
                break;
            }
            if (rule.has(ConfigConstants.LAST_RULE_EMPTY)) {
//                System.out.println("Perform - 04"); // TODO remove debug
                break;
            }
            if (rule.has(ConfigConstants.LAST_RULE)) {
                endLoop = true;
            }

//            System.out.println("Perform - 05"); // TODO remove debug

            processedRules.add(rule.get(ConfigConstants.RULE_NAME).getAsString());

//            applyConsequenceRule(configHandler, rule, attacker, type);
            if (type == EnumConsequenceType.DEFENSE) {
                applyConsequenceRule(configHandler, rule, type, victim, attacker);

            } else if (type == EnumConsequenceType.OFFENSE) {
                applyConsequenceRule(configHandler, rule, type, attacker, victim);
            }
        }
    }


    private static void applyConsequenceRule(
            final ConsequencesConfigHandler configHandler, final JsonObject rule, final EnumConsequenceType type,
            final EntityLivingBase entityConsequenceSource, final EntityLivingBase entityConsequenceTarget
    ) {
        if (debug) { System.out.println("Apply a " + type.toString() + " consequence rule to the mob " + entityConsequenceTarget); }

        if (rule.has(EnumConsequenceAction.DAMAGE.getActualName())) {
            applyDamageRule(rule, EnumConsequenceAction.DAMAGE, entityConsequenceSource, entityConsequenceTarget);
        }

        if (rule.has(EnumConsequenceAction.DAMAGE_BYPASS_ARMOR.getActualName())) {
            applyDamageRule(rule, EnumConsequenceAction.DAMAGE_BYPASS_ARMOR, entityConsequenceSource, entityConsequenceTarget);
        }

        if (rule.has(EnumConsequenceAction.EFFECT.getActualName())) {
            applyEffectRule(rule, EnumConsequenceAction.EFFECT, entityConsequenceSource, entityConsequenceTarget);
        }
    }

    private static void applyDamageRule(
            final JsonObject rule, final EnumConsequenceAction damageAction,
            final EntityLivingBase entityConsequenceSource, final EntityLivingBase entityConsequenceTarget
    ) {
        for (final Map.Entry<String, JsonElement> entry : rule.get(damageAction.getActualName()).getAsJsonObject().entrySet()) {
            final JsonObject damageRule = entry.getValue().getAsJsonObject();
            if (damageRule == null || damageRule.entrySet().isEmpty()) {
                continue;
            }
            if (!damageRule.has(ConsequencesConfigHandler.DAMAGE_AMOUNT)) {
                continue;
            }
            if (!Conditions.checkConditions(damageRule, entityConsequenceSource)) {
                continue;
            }

            final String damageSourceName = damageRule.has(ConsequencesConfigHandler.DAMAGE_SOURCE)
                    ? rule.get(ConsequencesConfigHandler.DAMAGE_SOURCE).getAsString()
                    : ConsequencesConfigHandler.getDefaultDamageSourceType();
            final DamageSource damageSource = new DamageSource(damageSourceName);
            if (damageAction == EnumConsequenceAction.DAMAGE_BYPASS_ARMOR) {
                damageSource.setDamageBypassesArmor();
            }
            final float amountRaw = damageRule.get(ConsequencesConfigHandler.DAMAGE_AMOUNT).getAsFloat();

            final double allMultipliers = Multipliers.getMultiplierFromJsonRule(rule, ConsequencesConfigHandler.DAMAGE_AMOUNT, entityConsequenceSource);
            final double amountProcessed = amountRaw * allMultipliers;

//            if (rule.has(ConfigConstants.MULTIPLIERS_REDUNDANT) && rule.get(ConfigConstants.MULTIPLIERS_REDUNDANT).isJsonArray()) {
//                final double allMultipliers = Multipliers.getMultiplierFromJsonRule(
//                        rule.get(ConfigConstants.MULTIPLIERS_REDUNDANT).getAsJsonArray(), entityConsequenceSource
//                );
//                amountProcessed = amountRaw * allMultipliers;
//            } else {
//                amountProcessed = amountRaw;
//            }

            entityConsequenceTarget.attackEntityFrom(damageSource, (float) amountProcessed);
        }
    }

    private static void applyEffectRule(
            final JsonObject rule, final EnumConsequenceAction action,
            final EntityLivingBase entityConsequenceSource, final EntityLivingBase entityConsequenceTarget
    ) {
        // TODO

        if (rule == null || rule.entrySet().isEmpty()) {
//            System.out.println("01"); // TODO remove debug
            return;
        }

        for (final Map.Entry<String, JsonElement> effectEntry : rule.get(action.getActualName()).getAsJsonObject().entrySet()) {
            final JsonObject effectRule = effectEntry.getValue().getAsJsonObject();
//            System.out.println(effectRule); // TODO remove debug
            if (effectRule == null || effectRule.entrySet().isEmpty()) {
//                System.out.println("02"); // TODO remove debug
                continue;
            }
            if (!effectRule.has(ConsequencesConfigHandler.EFFECT_ID)) {
//                System.out.println("03"); // TODO remove debug
                continue;
            }
            if (!Conditions.checkConditions(effectRule, entityConsequenceSource)) {
//                System.out.println("04"); // TODO remove debug
                continue;
            }

//            System.out.println("05"); // TODO remove debug

            final String effectID = effectRule.get(ConsequencesConfigHandler.EFFECT_ID).getAsString();
//            int amplifier = (int) Math.floor(
            final int amplifier = IntFromFloatPlusOne.getIntFromDouble(
                    (effectRule.has(ConsequencesConfigHandler.EFFECT_LEVEL)
                            ? PotionAmplifierConverter.getAmplifierFromLevel(effectRule.get(ConsequencesConfigHandler.EFFECT_LEVEL).getAsInt())
                            : PotionAmplifierConverter.DEFAULT_AMPLIFIER
                    ) * Multipliers.getMultiplierFromJsonRule(
                            effectRule,
                            ConsequencesConfigHandler.EFFECT_LEVEL,
                            entityConsequenceSource
                    )
            );
            final int duration = IntFromFloatPlusOne.getIntFromDouble(
                    (effectRule.has(ConsequencesConfigHandler.EFFECT_DURATION)
                            ? effectRule.get(ConsequencesConfigHandler.EFFECT_DURATION).getAsInt()
                            : DEFAULT_CONSEQUENCE_EFFECT_DURATION
                    ) * Multipliers.getMultiplierFromJsonRule(
                            effectRule,
                            ConsequencesConfigHandler.EFFECT_DURATION,
                            entityConsequenceSource
                    )
            );
            final boolean showParticles = effectRule.has(ConsequencesConfigHandler.EFFECT_PARTICLES)
                    ? effectRule.get(ConsequencesConfigHandler.EFFECT_PARTICLES).getAsBoolean()
                    : true;

//            System.out.println("Effect: " + effectID + " // Duration: " + duration + " // Amplifier: " + amplifier); // TODO remove debug
//            System.out.println("Target: " + entityConsequenceTarget); // TODO remove debug

            final Potion potion = Potion.getPotionFromResourceLocation(effectID);
            if (potion == null) {
                continue;
            }
            final PotionEffect effect = new PotionEffect(
                    potion,
                    duration,
                    amplifier,
                    AMBIENT_STATUS_FOR_CONSEQUENCE_EFFECT,
                    showParticles
            );

            entityConsequenceTarget.addPotionEffect(effect);
        }
    }
}