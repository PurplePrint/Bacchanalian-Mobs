package com.purplerupter.bacchanalianmobs.consequences;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.aaalib.config.PurpleConfigHandler;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;

import javax.annotation.Nullable;
import java.io.File;
import java.util.Map;
import java.util.Set;

public class ConsequencesConfigHandler extends PurpleConfigHandler {

    private static ConsequencesConfigHandler HANDLER = null;

    public static final String fileName = "consequences.json";

    public static final String DAMAGE_AMOUNT = "Amount";
    public static final String DAMAGE_SOURCE = "Source";

    public static final String EFFECT_ID = "Effect";
    public static final String EFFECT_LEVEL = "Level";
    public static final String EFFECT_DURATION = "Duration";
    public static final String EFFECT_PARTICLES = "Show particles?";

    public ConsequencesConfigHandler(final File configDir) {
        super(configDir, fileName);
    }

    public static void setInstance(final File configDir) {
        setInstance(new ConsequencesConfigHandler(configDir));
    }

    public static void setInstance(final ConsequencesConfigHandler handler) {
        HANDLER = handler;
    }

//    @Nullable
//    public static JsonObject getOffenseRule(final Set<String> processedRules, final EntityLivingBase entity) {
//        return getRule(EnumConsequenceType.OFFENSE, processedRules, entity);
//    }
//
//    @Nullable
//    public static JsonObject getDefenseRule(final Set<String> processedRules, final EntityLivingBase entity) {
//        return getRule(EnumConsequenceType.DEFENSE, processedRules, entity);
//    }

    @Nullable
    public static JsonObject getRule(final EnumConsequenceType type, final Set<String> processedRules, final EntityLivingBase entity) {
        for (final Map.Entry<String, JsonElement> ruleEntry : HANDLER.getRulesFromSection(type)) {
            if (processedRules.contains(ruleEntry.getKey())) {
                continue;
            }

            final JsonObject rule = ruleEntry.getValue().getAsJsonObject();
            if (HANDLER.ruleAppliesToMob(rule, entity)) {
                return HANDLER.processRule(rule, ruleEntry.getKey(), processedRules, type.getActualName());

            } else {
                return null;
            }
        }

        // TODO
//        return null;
        return HANDLER.returnEmptyConfigError();
    }

    public static String getDefaultDamageSourceType() {
        return DamageSource.MAGIC.getDamageType();
    }
}