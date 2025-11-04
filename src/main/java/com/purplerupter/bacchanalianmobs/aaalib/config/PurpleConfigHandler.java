package com.purplerupter.bacchanalianmobs.aaalib.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.purplerupter.bacchanalianmobs.BMobsConstants;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedPlayerData;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingBaseDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.systems.conditions.Conditions;
import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.NamedEnum;
import com.purplerupter.bacchanalianmobs.consequences.ConsequencesConfigHandler;
import com.purplerupter.bacchanalianmobs.equipment.EquipmentConfigHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

import javax.annotation.Nullable;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.aaalib.config.util.defaultconfig.DefaultConfigCreator.createDefaultConfig;
import static com.purplerupter.bacchanalianmobs.etc.MobList.isMobInList;
import static com.purplerupter.bacchanalianmobs.etc.events.EntityJoin.TAG_PROCESSED;

public abstract class PurpleConfigHandler {

//    protected PurpleConfigHandler instance;

    protected final String configFileName;
    protected final File configPath;
    protected final JsonObject configData;
    protected final SpecialConfig specialConfig;

    protected final boolean allowConfigDebug;

    protected PurpleConfigHandler(final File configDir, final String configFileName) {
//        this(configDir, configFileName, false);
        this(configDir, configFileName, debug);
    }

    protected PurpleConfigHandler(final File configDir, final String configFileName, final boolean allowConfigDebug) {
        this.configFileName = configFileName;
        this.configPath = new File(configDir, this.configFileName);
        if (!this.configPath.exists()) {
            createDefault();
        }

        this.configData = loadConfig();
        this.allowConfigDebug = allowConfigDebug;

        this.specialConfig = getSpecialConfig();
    }

    public boolean debug() {
//        if (true) {
//            return true;
//        }
        return this.allowConfigDebug;
    }

    private void createDefault() {
        createDefault(this.configFileName, this.configPath);
    }

    private static void createDefault(final String configFileName, final File configPath) {
        createDefaultConfig(configFileName, configPath);
    }

    private JsonObject loadConfig() {
        return loadConfig(this.configPath);
    }

    private static JsonObject loadConfig(final File configPath) {
        final JsonObject configData;

        try (FileReader reader = new FileReader(configPath)) {
            configData = new JsonParser().parse(reader).getAsJsonObject();
            if (debug) { System.out.println("Config was loaded"); }
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Unable to load config " + configPath);
        }

        return configData;
    }

    private SpecialConfig getSpecialConfig() {
        final SpecialConfig config = new SpecialConfig();

        switch (this.configFileName) {

            case EquipmentConfigHandler.fileName:
//                return SpecialConfig.MULTIPLE_RULES_SETS;
                config.add(EnumSpecialProperty.MULTIPLE_RULE_SETS);
                break;

            case ConsequencesConfigHandler.fileName:
                break;

            default:
//                return SpecialConfig.NONE;
                break;
        }

        return config;
    }

//    private void addHandlerToList() {
//        addHandlerToList(this);
//    }
//
//    private static void addHandlerToList(final BMobsConfigHandler handler) {
//        ALL_CONFIG_HANDLERS.add(handler);
//    }
//
//    private static int getNewIndex() {
//        globalHandlerIndex++;
//        return globalHandlerIndex;
//    }


//    @Override
//    public boolean equals(Object obj) {
//        if (this == obj) return true;
//        if (!(obj instanceof BMobsConfigHandler)) return false;
//        return this.configFileName.equals( ((BMobsConfigHandler) obj).configFileName );
//    }
//
//    @Override
//    public int hashCode() {
//        return this.handlerIndex;
//    }


//    public <T extends PurpleConfigHandler> PurpleConfigHandler getInstance() {
//        return (T) this.instance;
//    }


    public boolean isAnyRuleForMob(final String mobID) {
        return isAnyRuleForMob(mobID, null);
    }

    // TODO заполнить при необходимости
    public boolean isAnyRuleForMob_class(final String mobID, final PurpleConfigHandler configHandler) {
        final String sectionName;
        switch (configHandler.configFileName) {
            case EquipmentConfigHandler.fileName:
                sectionName = "";
                break;
            case "huy":
                break;
            default:
                sectionName = null;
                break;
        }

        return false; // TODO
    }

    public boolean isAnyRuleForMob(final String mobID, final @Nullable String sectionName) {
        return isAnyRuleForMob(
                mobID, this.configData,
                (sectionName == null ? ConfigConstants.RULES : sectionName),
                this.debug()
        );
    }

    public static boolean isAnyRuleForMob(final String mobID, final JsonObject configData, final String sectionName, final boolean configDebug) {
        for (final Map.Entry<String, JsonElement> entry : configData.getAsJsonObject(sectionName).entrySet()) {
            if (isMobInList(mobID, entry.getValue().getAsJsonObject().get(ConfigConstants.MOB_LIST).getAsString())) {
                if (configDebug) { System.out.println("Rule for mob is true"); }
                return true;
            }
        }

        if (configDebug) { System.out.println("Rule for mob is false"); }
        return false;
    }

    public Set<JsonObject> getMatchingRules(
            final EntityLiving entity, final String mobID, final @Nullable CachedPlayerData targetPlayer
    ) {
        return getMatchingRules(
                ConfigConstants.RULES,
                entity, mobID, targetPlayer
        );
    }

    public Set<JsonObject> getMatchingRules(
            final String rulesSectionName,
            final EntityLiving entity, final String mobID, final @Nullable CachedPlayerData targetPlayer
    ) {
        return getMatchingRules(rulesSectionName, 1, entity, mobID, targetPlayer);
    }

    public Set<JsonObject> getMatchingRules(
            final String rulesSectionName, final int maxMatchingRules,
            final EntityLiving entity, final String mobID, final @Nullable CachedPlayerData targetPlayer
    ) {
        return getMatchingRules(
                rulesSectionName, getConfigData(), maxMatchingRules,
                entity, mobID, targetPlayer, null
        );
    }

    public Set<JsonObject> getMatchingRules(
            final String rulesSectionName, final JsonObject configSection, final int maxMatchingRules,
            final EntityLiving entity, final String mobID, final @Nullable CachedPlayerData targetPlayer,
            final @Nullable String secondMobID
    ) {
        if (invalidConfigSection(
                configSection, rulesSectionName
        )) {
            return null;
        }

        return getMatchingRules(
                getConfigData().getAsJsonObject(rulesSectionName),
                (maxMatchingRules <= 0 ? Integer.MAX_VALUE : maxMatchingRules),
                entity, mobID, targetPlayer,
                null, secondMobID
        );
    }

//    public Set<JsonObject> getMatchingRules(
//            final String rulesSectionName,
//            final EntityLiving entity, final String mobID, final @Nullable CachedPlayerData targetPlayer,
//            final Set<EquipmentConfigHandler.EnumSlotType> slotTypes
//    ) {
//        if (invalidConfigSection(rulesSectionName)) {
//            return null;
//        }
//
//        return getMatchingRules(
//                getConfigData().getAsJsonObject(rulesSectionName),
//                -1,
//                entity, mobID, targetPlayer,
//                slotTypes, null
//        );
//    }

    public Set<JsonObject> getMatchingRules(
            final JsonObject potentialRules, final int maxMatchingRules,
            final EntityLiving entity, final String mobID, final @Nullable CachedPlayerData targetPlayer,
            final @Nullable Set<EquipmentConfigHandler.EnumSlotType> slotTypes,
            final @Nullable String secondMobID
    ) {
        final Set<JsonObject> matchedRules = new HashSet<>();

//        if (entity == null || mobID == null || potentialRules == null || maxMatchingRules < 1) {
        if (entity == null || mobID == null || potentialRules == null) {
            throw new IllegalArgumentException("Invalid argument(s) in 'getMatchingRules'!");
        }
//        if (this.specialConfig.twoMobLists() && secondMobID == null) {
        if (this.specialConfig.has(EnumSpecialProperty.TWO_MOB_LISTS) && secondMobID == null) {
            throw new IllegalArgumentException("Second mobID is required, but it is null!");
        }

//        if (this.allowConfigDebug) { System.out.println(); } // TODO add debug

        for (Map.Entry<String, JsonElement> entry : potentialRules.entrySet()) {
            final JsonObject rule = entry.getValue().getAsJsonObject();

//            if (ruleAppliesToMob(rule, entity, targetPlayer, mobID, secondMobID)) {
            if (ruleAppliesToMob(rule, EntityLivingBaseDataProvider.getProvider(entity), targetPlayer, mobID, secondMobID)) {
                matchedRules.add(rule);

                if (matchedRules.size() >= maxMatchingRules) {
                    break;
                }
            }
        }

//        if (slotTypes == null) {
//            getMatchingRules_NormalMode(
//                    potentialRules, maxMatchingRules,
//                    entity, mobID, targetPlayer,
//                    secondMobID,
//                    matchedRules
//            );
//
//        } else {
//            getMatchingRules_SetToFillMode(
//                    potentialRules, slotTypes,
//                    entity, mobID, targetPlayer,
//                    matchedRules
//            );
//        }

        return matchedRules;
    }

//    private void getMatchingRules_NormalMode(
//            final JsonObject potentialRules, final int maxMatchingRules,
//            final EntityLiving entity, final String mobID, final @Nullable CachedPlayerData targetPlayer,
//            final @Nullable String secondMobID,
//            final Set<JsonObject> matchedRules
//    ) {
//        for (final Map.Entry<String, JsonElement> entry : potentialRules.entrySet()) {
//            final JsonObject rule = entry.getValue().getAsJsonObject();
//
//            if (ruleAppliesToMob(rule, entity, targetPlayer, mobID, secondMobID)) {
//                matchedRules.add(rule);
//
//                if (matchedRules.size() >= maxMatchingRules) {
//                    break;
//                }
//            }
//        }
//    }
//
//    private void getMatchingRules_SetToFillMode(
//            final JsonObject potentialRules, final Set<EquipmentConfigHandler.EnumSlotType> slotTypes,
//            final EntityLiving entity, final String mobID, final @Nullable CachedPlayerData targetPlayer,
//            final Set<JsonObject> matchedRules
//    ) {
//        // TODO code copypaste
//        for (final Map.Entry<String, JsonElement> entry : potentialRules.entrySet()) {
//            final JsonObject rule = entry.getValue().getAsJsonObject();
//
//            if (ruleAppliesToMob(rule, entity, targetPlayer, mobID, null)) {
////                matchedRules.add(rule);
//
//                slotTypes.add();
//
////                if (matchedRules.size() >= maxMatchingRules) {
//                if (slotTypes.size() >= 6) {
//                    break;
//                }
//            }
//        }
//    }

    public boolean ruleAppliesToMob(final JsonObject rule, final EntityLivingBase entity) {
        return ruleAppliesToMob(rule, EntityLivingBaseDataProvider.getProvider(entity));
    }

//    public boolean ruleAppliesToMob(final JsonObject rule, final EntityLivingBase entity) {
    public boolean ruleAppliesToMob(final JsonObject rule, final EntityLivingBaseDataProvider entity) {
//        return ruleAppliesToMob(rule, entity, null, getEntityID(entity), null);
        return ruleAppliesToMob(rule, entity, null, entity.getRegistryName(), null);
    }

//    public boolean ruleAppliesToMob(
//            final JsonObject rule,
//            final EntityLivingBase entity, final @Nullable CachedPlayerData targetPlayer,
//            final @Nullable String attackerID
//    ) {
//        return ruleAppliesToMob(rule, entity, targetPlayer, getEntityID(entity), null);
//    }

    private static String getEntityID(final Entity entity) {
//        System.out.println("Entity is: " + entity);
        if (entity == null) {
//            for (StackTraceElement element : Thread.currentThread().getStackTrace()) {
//                System.out.println(element);
//            }
        }
//        return EntityList.getKey(entity).toString();
        if (entity instanceof EntityPlayer) {
            return BMobsConstants.PLAYER_REGISTRY_NAME;
        } else {
            return EntityList.getKey(entity).toString();
        }
    }

    public JsonObject processRule(final JsonObject rule, final String ruleName, final Set<String> processedRules) {
        return processRule(rule, ruleName, processedRules, null);
    }

//    public JsonObject processRule(final JsonObject rule, final String ruleName, final Set<String> processedRules, final String sectionName) {
    public JsonObject processRule(final JsonObject rule, final String ruleName, final Set<String> processedRules, final @Nullable String sectionName) {
        rule.addProperty(ConfigConstants.RULE_NAME, ruleName);

//        final int rulesCount = this.getConfigData().get(sectionName).getAsJsonObject().entrySet().size();
        final int rulesCount;
        if (sectionName != null) {
            rulesCount = this.getConfigData().get(sectionName).getAsJsonObject().entrySet().size();
        } else {
            rulesCount = this.getConfigData().entrySet().size();
        }
        final boolean lastRule = processedRules.size() >= (rulesCount - 1);

        if (lastRule) {
            rule.addProperty(ConfigConstants.LAST_RULE, true);
        }

//        if (lastRule) {
//            final boolean empty = ; // TODO Но нужно ли оно вообще?
//        }

        return rule;
    }

    public boolean ruleAppliesToMob(
            final JsonObject rule,
//            final EntityLivingBase entity, final @Nullable CachedPlayerData targetPlayer, final String mobID,
            final EntityLivingBaseDataProvider entity, final @Nullable CachedPlayerData targetPlayer, final String mobID,
            final @Nullable String attackerID
    ) {
        if (!appliedByMobList(rule, mobID, attackerID)) {
            if (debug()) { System.out.println("This mob is not in the list"); }
            return false;
        }
        debugMessage_MobListPassed();

        if (!appliedByConditions(rule, mobID, entity, targetPlayer)) {
            if (debug()) { System.out.println("Conditions check failed"); }
            return false;
        }
        debugMessage_ConditionsPassed();

        return true;
    }

    private boolean appliedByMobList(
            final JsonObject rule, final String mobID,
            final @Nullable String attackerID
    ) {
//        if (this.specialConfig.twoMobLists()) {
        if (this.specialConfig.has(EnumSpecialProperty.TWO_MOB_LISTS)) {
            if (!rule.has(ConfigConstants.VICTIM_LIST) || !rule.has(ConfigConstants.ATTACKER_LIST)) {
                return false;
            }

        } else {
            if (!rule.has(ConfigConstants.MOB_LIST)) {
                return false;
            }
        }

        if (!isMobInList(
                mobID,
//                rule.get(ConfigConstants.MOB_LIST).getAsString()
//                rule.get((this.specialConfig.twoMobLists() ? ConfigConstants.VICTIM_LIST : ConfigConstants.MOB_LIST)).getAsString()
                rule.get(
                        (this.specialConfig.has(EnumSpecialProperty.TWO_MOB_LISTS)
                                ? ConfigConstants.VICTIM_LIST
                                : ConfigConstants.MOB_LIST)
                ).getAsString()
        )) {
            return false;
        }

        // && this.specialConfig.twoMobLists()
        if (attackerID != null) {
            if (!isMobInList(
                    attackerID,
                    rule.get(ConfigConstants.ATTACKER_LIST).getAsString()
            )) {
                return false;
            }
        }

        return true;
    }

    private void debugMessage_MobListPassed() {
        if (this.debug()) { System.out.println("Mob list passed"); }
    }

    public boolean appliedByConditions(final JsonObject rule, final EntityLivingBase entity) {
//        return appliedByConditions(rule, EntityList.getKey(entity).toString(), entity, null, false);
        return appliedByConditions(rule, getEntityID(entity), entity, null, false);
    }

//    public boolean appliedByConditions(final JsonObject rule, final CachedEntityData entity) {
    public boolean appliedByConditions(final JsonObject rule, final EntityDataProvider entity) {
        return appliedByConditions(rule, entity.getRegistryName(), entity, null, false);
    }

    public boolean appliedByConditions(
            final JsonObject rule,
            final String mobID, final EntityLivingBase entity, final @Nullable CachedPlayerData targetPlayer
    ) {
        return appliedByConditions(rule, mobID, EntityLivingBaseDataProvider.getProvider(entity), targetPlayer);
    }

    public boolean appliedByConditions(
            final JsonObject rule,
//            final String mobID, final EntityLivingBase entity, final @Nullable CachedPlayerData targetPlayer
            final String mobID, final EntityLivingBaseDataProvider entity, final @Nullable CachedPlayerData targetPlayer
    ) {
        return appliedByConditions(rule, mobID, entity, targetPlayer, false);
    }

    public boolean appliedByConditions(
            final JsonObject rule,
            final String mobID, final EntityLivingBase entity, final @Nullable CachedPlayerData targetPlayer,
            final boolean forceMode
    ) {
        if (invalidConditions(rule, forceMode)) {
            debugMessage_InvalidConditions();
//            return true;
            return !forceMode;
        }

        final JsonObject conditionsJson = rule.getAsJsonObject(getConditionsString(forceMode));

        if (targetPlayer != null) {
            return Conditions.checkConditions(
                    conditionsJson,
                    entity, targetPlayer, false
            );

        } else {
            // Найти целевого игрока автоматически на стороне кода проверки Условий
            return Conditions.checkConditions(conditionsJson, entity);
        }
    }

    // TODO code copy-paste
    public boolean appliedByConditions(
            final JsonObject rule,
//            final String mobID, final CachedEntityData entity, final @Nullable CachedPlayerData targetPlayer,
            final String mobID, final EntityDataProvider entity, final @Nullable CachedPlayerData targetPlayer,
            final boolean forceMode
    ) {
        if (invalidConditions(rule, forceMode)) {
            debugMessage_InvalidConditions();
//            return true;
            return !forceMode;
        }

        final JsonObject conditionsJson = rule.getAsJsonObject(getConditionsString(forceMode));

        if (targetPlayer != null) {
            return Conditions.checkConditions(
                    conditionsJson,
                    entity, targetPlayer, false
            );

        } else {
            // Найти целевого игрока автоматически на стороне кода проверки Условий
            return Conditions.checkConditions(conditionsJson, entity);
        }
    }

    private boolean invalidConditions(final JsonObject rule) {
        return invalidConditions(rule, false);
    }

    private boolean invalidConditions(final JsonObject rule, final boolean forceMode) {
        if (invalidConfigSection(rule, getConditionsString(forceMode))) {
            return true;
        }

        return false;
    }

    public static String getConditionsString(final boolean forceMode) {
        if (forceMode) {
            return ConfigConstants.CONDITIONS_FORCE;
        } else {
            return ConfigConstants.CONDITIONS;
        }
    }

    private void debugMessage_InvalidConditions() {
        if (this.debug()) { System.out.println("Condition check failed because condition config is invalid"); }
    }

    private void debugMessage_ConditionsPassed() {
        if (this.debug()) { System.out.println("Conditions passed"); }
    }

    public boolean invalidConfigSection(final String ruleSectionName) {
        return invalidConfigSection(getConfigData(), ruleSectionName);
    }

    public boolean invalidConfigSection(final JsonObject source, final String sectionName) {
        return invalidConfigSection(source, sectionName, false);
    }

    public boolean invalidConfigSection(final JsonObject source, final String sectionName, final boolean allowArrays) {
        if (!source.has(sectionName)) {
            return true;
        }
        if (!source.get(sectionName).isJsonObject()) {
            if (allowArrays && source.get(sectionName).isJsonArray()) {

            } else {
                return true;
            }
        }
//        if (source.get(sectionName).getAsJsonObject().entrySet().isEmpty()) {
        if (allowArrays) {
            if (source.getAsJsonArray(sectionName).size() <= 0) {
                return true;
            }
        } else {
            if (source.getAsJsonObject(sectionName).entrySet().isEmpty()) {
                return true;
            }
        }

        return false;
    }

    public boolean invalidContent(final JsonObject source, final String contentName, final JsonContentType contentType) {
        if (!source.has(contentName)) {
            return true;
        }
        if (!source.get(contentName).isJsonPrimitive()) {
            return true;
        }

        switch (contentType) {
            case INT:
            case BYTE:
                try {
                    source.get(contentName).getAsInt();
                } catch (Exception e) {
                    return true;
                }
                break;
            case FLOAT:
            case DOUBLE:
                try {
                    source.get(contentName).getAsFloat();
                } catch (Exception e) {
                    return true;
                }
                break;
            case STRING:
                try {
                    source.get(contentName).getAsString();
                } catch (Exception e) {
                    return true;
                }
                break;
            case BOOLEAN:
                try {
                    source.get(contentName).getAsBoolean();
                } catch (Exception e) {
                    return true;
                }
                break;
        }

        return false;
    }

    public enum JsonContentType {
        INT,
        BYTE,
        FLOAT,
        DOUBLE,
        STRING,
        BOOLEAN,

        NONE
        ;
    }


    public JsonObject getConfigData() {
        if (this.configData == null) {
            throw new NullPointerException("Config data is null");
        }
        return this.configData;
    }

    public boolean skipThisMob(final EntityLiving mob, final String entityID) {
        return mob.getEntityData().hasKey(TAG_PROCESSED) || !isAnyRuleForMob(entityID);
    }


    public boolean getBooleanFromJson(final String parameterName) {
        if (this.getConfigData().has(parameterName)) {
            try {
                return this.getConfigData().get(parameterName).getAsBoolean();
            } catch (Exception e) {
//                if (debug()) { System.err.println("Parameter '" + parameterName + "' is not Boolean!"); }
//                Crash.crashGameIfAllowed();
                throw new JsonParseException("Parameter '" + parameterName + "' is not Boolean!");
            }
        }
        return false;
    }

    public int getIntegerFromJson(final String parameterName) {
        if (this.getConfigData().has(parameterName)) {
            try {
                 return this.getConfigData().get(parameterName).getAsInt();
            } catch (Exception e) {
//                if (debug()) { System.err.println("Parameter '" + parameterName + "' is not Integer!"); }
//                Crash.crashGameIfAllowed();
                throw new JsonParseException("Parameter '" + parameterName + "' is not Integer!");
            }
        }
        throw new JsonParseException("There is no parameter '" + parameterName + "'");
    }

    public Set<Map.Entry<String, JsonElement>> getRulesFromSection(final NamedEnum namedEnum) {
        return this.getRulesFromSection(namedEnum.getActualName());
    }

    public Set<Map.Entry<String, JsonElement>> getRulesFromSection(final String sectionName) {
        return this.getConfigData()
                .get(sectionName).getAsJsonObject()
                .entrySet();
    }

    public Set<Map.Entry<String, JsonElement>> getAllRules() {
        return this.getConfigData().entrySet();
    }

    public JsonObject returnEmptyConfigError() {
        final JsonObject json = new JsonObject();
//        json.addProperty(ConfigConstants.emptyConfigError_getNumber(), true);
        json.addProperty(ConfigConstants.ERROR_CODE, ConfigConstants.emptyConfigError_getNumber());
        return json;
    }

//    public static double getMultiplier(final String parameterName, final JsonObject rule) {
//        final String multipliersParameterName = Multipliers.getMultipliersParameterName(parameterName);
//        if (rule.has(multipliersParameterName)) {
//            if (rule.get(multipliersParameterName).isJsonArray()) {
//
//                final JsonArray multiplierNames = rule.get(multipliersParameterName).getAsJsonArray();
//                return Multipliers.getMultiplierFromJsonRule();
//
//            }
//        }
//
//        return Multipliers.DEFAULT_MULTIPLIER;
//    }
}