package com.purplerupter.bacchanalianmobs.innovationai.pathfinding.util;

import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.SerializableEnum;

// TODO добавить другие контексты
public enum EnumNavigatorCallContext implements SerializableEnum {
    UNDEFINED,

    FALLBACK_AI_ATTACK_MELEE,
    FALLBACK_COMMON,

    ATTACK_MELEE,
    PATROLLING
    ,
}