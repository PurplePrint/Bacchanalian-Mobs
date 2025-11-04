package com.purplerupter.bacchanalianmobs.lords.buff.main;

import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.SerializableEnum;

public enum EnumBuffType implements SerializableEnum {
    HEALTH,
    REGENERATION,
    ENVIRONMENT_DAMAGE,

    ATTACK_DAMAGE,
    MOVEMENT_SPEED,
    SIGHT
    ;

    public static boolean updateEveryTick(EnumBuffType type) {
        return (type == REGENERATION);
    }
}
