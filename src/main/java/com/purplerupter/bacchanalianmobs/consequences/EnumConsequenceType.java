package com.purplerupter.bacchanalianmobs.consequences;

import com.purplerupter.bacchanalianmobs.aaalib.config.ConfigConstants;
import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.NamedEnum;

public enum EnumConsequenceType implements NamedEnum {
    DEFENSE(ConfigConstants.DEFENSE),
    OFFENSE(ConfigConstants.OFFENSE),
    ;

    private final String configSection;

    EnumConsequenceType(final String configSection) {
        this.configSection = configSection;
    }

    @Override
    public String getActualName() {
        return this.configSection;
    }
}