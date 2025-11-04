package com.purplerupter.bacchanalianmobs.aaalib.config;

import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.NamedEnum;
import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.SerializableEnum;

public enum EnumSequenceType implements SerializableEnum, NamedEnum {
    SRP_EVO_PHASES("SRParasites evolution phases"),
    GAME_STAGES("Stages"),
    MOON_PHASES("Moon phases"),
    NYX_SPECIAL_MOON("Nyx moons"),
    DAY_NUMBER("Day number"),
    DAYS_MULTIPLE_OF("Days multiple of"),
    LIGHT_LEVEL("Light level"),
    SKILL_SYSTEM("Skill system (Reskillable)"),
    DYNAMIC_STEALTH_HMMM("Dynamic Stealth HMMMMM"), // TODO Точное название механики! Имею в виду - уровень обнаружения для игрока
    ;

    private final String sectionName;

    EnumSequenceType(final String sectionName) {
        this.sectionName = sectionName;
    }

    @Override
    public String getActualName() {
        return this.sectionName;
    }
}