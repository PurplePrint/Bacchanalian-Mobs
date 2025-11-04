package com.purplerupter.bacchanalianmobs.consequences;

import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.NamedEnum;

public enum EnumConsequenceAction implements NamedEnum {
    DAMAGE("Damage"),
    DAMAGE_BYPASS_ARMOR("Damage bypass armor"),
    EFFECT("Effects"),
    ARSON("Arson"),
    EXPLOSION("Explosion"),
    BREATH("Breath"),
    XP("XP"),
    SATURATION("Saturation"),
    KNOCKBACK("Knockback"),
    VERTICAL_MOVE("Vertical Move"),

    // TODO Zombie Awareness compat!
    ZA_AWARENESS("Zombie Awareness stuff"),

    // TODO Dynamic Stealth compat!
    DS_STEALTH("Dynamic Stealth stuff"),
    ;

    private final String configName;

    EnumConsequenceAction(final String configName) {
        this.configName = configName;
    }

    @Override
    public String getActualName() {
        return this.configName;
    }
}