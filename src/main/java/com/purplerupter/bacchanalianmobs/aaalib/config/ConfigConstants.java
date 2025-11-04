package com.purplerupter.bacchanalianmobs.aaalib.config;

import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;

public class ConfigConstants {
    public static final String LAST_RULE_EMPTY = "Last rule EMPTY";
    public static final String LAST_RULE = "Last rule";
    public static final String RULE_NAME = "Rule name";

    public static final String RULES = "Rules";
    public static final String MOB_LIST = "Mob list";
    public static final String CONDITIONS = "Conditions";
    public static final String CONDITIONS_FORCE = "Conditions To Force";
    @Deprecated
    public static final String MULTIPLIERS_REDUNDANT = "Multipliers";
//    public static final String MULTIPLIERS_PREFIX = "Multipliers - ";

    public static final String ERROR_CODE = "Error code";

    private static final String EMPTY_CONFIG_ERROR = "ACHTUNG: Empty config error!";
    public static final int emptyConfigError_getNumber() {
        try {
//            return Integer.parseInt(EMPTY_CONFIG_ERROR);
            return EMPTY_CONFIG_ERROR.hashCode();

        } catch (Exception e) {
            Crash.crashGame();
            return Integer.MIN_VALUE;
        }
    }

    public static final String DIFFICULTY_MULTIPLIER = "Difficulty Multiplier";
    public static final String DIFFICULTY_MIN = "Difficulty Min";
    public static final String DIFFICULTY_MAX = "Difficulty Max";
    public static final String TARGET_DIFFICULTY = "Target Difficulty";
    public static final String TARGET_AMOUNT = "Target Amount";

    public static final String TIME_MIN = "Time Min";
    public static final String TIME_MAX = "Time Max";
    public static final String TARGET_TIME = "Target Time";

    public static final String RAID_NUMBER_MIN = "Raid Number Min";
    public static final String RAID_NUMBER_MAX = "Raid Number Max";
    public static final String TARGET_RAID_NUMBER = "Target Raid Number";

    public static final String VICTIM_LIST = "Victim list";
    public static final String ATTACKER_LIST = "Attacker list";

    public static final String DEFENSE = "Defense";
    public static final String OFFENSE = "Offense";

    public static final String DEFENSE_RAID_RULES = "DefenseRules";
    public static final String OFFENSE_RAID_RULES = "OffenseRules";

    public static final String MUST_HAVE_PREFIX_UNIVERSAL = "+";
    public static final String MUST_HAVE_NOT_PREFIX_UNIVERSAL = "-";

    public static final class Multiplier {
        public static final String MULTIPLIERS_PREFIX = "Multipliers - ";

        public static final String MULTIPLIER = "Multiplier";

        public static final String SIMPLE = "Simple";
        public static final String SEQUENCE = "Sequence";
        public static final String SCALE_BY_DIFFICULTY = "Scale by Difficulty";
        public static final String SCALE_BY_TIME = "Scale by Time";
        public static final String SCALE_BY_RAID_NUMBER = "Scale by Raid Number";

        public static final String SCALE_MIN = "Min";
        public static final String SCALE_MAX = "Max";
    }

    public static final class Sequences {
        public static final String STAGES = "Stages";
        public static final String SRP_EVO_PHASES = "SRParasites evolution phases";
        public static final String SEQUENCE_TYPE = "Sequence type - ";
        public static final String SEQUENCE_NAME = "Sequence name - ";
        public static final String SEQUENCE_PREFIX = "Sequence - ";
//        public static final String DEFAULT_VALUE = "Sequence - Default value";
        public static final String DEFAULT_VALUE = "Default Sequence value - ";
        public static final String MUST_HAVE_PREFIX = MUST_HAVE_PREFIX_UNIVERSAL;
        public static final String MUST_HAVE_NOT_PREFIX = MUST_HAVE_NOT_PREFIX_UNIVERSAL;
    }

    public static final class Lords {
        public static final String BUFFS = "Buffs";
        public static final String NATURAL_SPAWN = "Natural spawn";
        public static final String SPAWN_TYPE = "Spawn type";
        public static final String SPAWN_TYPE_RULE = "Spawn Rule";
        public static final String COMPRESSION_SPAWN_TYPE = "COMPRESSION";
        public static final int COMPRESSION_DEFAULT_CANCELED_MOBS_COUNT = 4;
        public static final String CANCELED_MOBS_PARAMETER_NAME = "Canceled mobs before lord";
        public static final String LEVEL_MODE = "Level mode";
        public static final String LEVEL_MODE_RULE = "Level Rule";
        public static final String LEVEL_SELECTION = "Level selection";
        public static final String MODE_CHOSEN_CHANCE = "Chance";
        public static final String MODE_LINEAR_BASIC_VALUE = "Basic value";
        public static final String RANDOM_SCALED_MULTIPLIERS_ALL_LEVELS = "All levels";
        public static final String HIDE_LORD_DATA = "Hide Lord data";
        public static final String SHOW_PARTICLES_WHEN_HIDDEN = "Show particles when Lord data hidden";
    }

    public static final class Effects {
        public static final String EFFECT_ID = "EffectID";
        public static final String LEVEL = "Level";
        public static final String DURATION = "Duration";
        public static final String INFINITE = "Infinite";
    }

    public static final class EffectsIngameData {
        public static final int DEFAULT_DURATION = 60;
        public static final int DEFAULT_AMPLIFIER = 0;
    }

    public static final class PointsForEffects {
        public static final String EFFECT_COST = "Effect cost";
        public static final String EFFECT_IDS = "Effect IDs";
        public static final String DURATION = "Duration";
        public static final String LEVEL = "Level";
//        private static final String COST_FOR = "Cost for";
        public static final String COST_FOR = "Cost for ";
        public static final String COST_FOR_DURATION = COST_FOR + DURATION;
        public static final String COST_FOR_LEVEL = COST_FOR + LEVEL;
    }

    public static final class PointsForItems {
        public static final String COST = "Cost";
        public static final String AMOUNT = "amount";
        public static final String OPERATION = "operation";
    }

    public static final class RaidProfile {
        public static final String HEALTH_MULTIPLIER = "Health multiplier";
    }
}