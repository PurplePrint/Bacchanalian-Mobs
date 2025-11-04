package com.purplerupter.bacchanalianmobs.aaalib.util.i18n;

public enum TranslationType {
    ABILITIES("ability.");


    private final String actualValue;

    TranslationType(final String actualValue) {
        this.actualValue = actualValue;
    }

    public String getValue() {
        return this.actualValue;
    }

    @Override
    public String toString() {
        return this.getValue();
    }
}