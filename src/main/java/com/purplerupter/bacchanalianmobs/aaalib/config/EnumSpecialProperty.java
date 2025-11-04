package com.purplerupter.bacchanalianmobs.aaalib.config;

import com.purplerupter.bacchanalianmobs.BMobsConstants;

public enum EnumSpecialProperty {

    TWO_MOB_LISTS(),
    MULTIPLE_RULE_SETS(),
    ;

    private final int mask;

    EnumSpecialProperty() {
        if (this.ordinal() >= BMobsConstants.BITS_IN_INTEGER) {
            throw new IndexOutOfBoundsException("Too many " + this.getClass().getSimpleName() + " enums");
        }
        this.mask = 1 << this.ordinal();
    }

    public final int getMask() {
        return this.mask;
    }
}