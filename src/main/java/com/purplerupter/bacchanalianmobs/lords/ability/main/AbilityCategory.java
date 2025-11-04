package com.purplerupter.bacchanalianmobs.lords.ability.main;

import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.SerializableEnum;

public enum AbilityCategory implements SerializableEnum {
    DEFAULT,
    AI_REQUIRED, // Назначает ИИ задачу, или Меняет поведение моба, как если бы он имел ИИ задачу
    PASSIVE,
    ACTIVE,
    PLAYER_AFFECT,
    OFFENSE,
    DEFENSE,
    ANTI_ABUSE,
    OVERPOWERED,
    THEFT_AND_SPOIL,
    AWARENESS,
    IMMUNE_AND_SENSITIVE,
    BUFF_AND_DEBUFF,
    ENVIRONMENT,
    PEACEFUL,
    MOVE_MOB,
    MOVE_PLAYER,
    SHOOTING,
    SUMMON,
    BUILD_AND_BREAK,
    BEHAVIOR_MANIPULATION,
    JAIL,
    SIGHT_BASED,
    SPECIAL_LOOT
    ;
}
