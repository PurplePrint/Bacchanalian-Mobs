package com.purplerupter.bacchanalianmobs.aiutils.mutex;

import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.SerializableEnum;

public enum EnumAIActionType implements SerializableEnum {
    MOVE,
    MOVE_SPECIAL,
    MOVE_IDLE,
    ATTACK,
    ATTACK_MELEE,
    ATTACK_RANGE,
    ATTACK_SPECIAL,
    ATTACK_MOVE,
    SCAPE_AND_SURVIVE,
    AVOID,
    SWIM,
    ;
}