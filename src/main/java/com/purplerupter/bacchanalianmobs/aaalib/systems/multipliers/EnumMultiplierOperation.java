package com.purplerupter.bacchanalianmobs.aaalib.systems.multipliers;

import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.NamedEnum;

public enum EnumMultiplierOperation implements NamedEnum {
    MULTIPLICATION("*"),
    DIVISION("/"),
    ;

    private final String operationChar;

    EnumMultiplierOperation(final String operationChar) {
        this.operationChar = operationChar;
    }

    public static EnumMultiplierOperation defaultOperation() {
        return MULTIPLICATION;
    }

    public static EnumMultiplierOperation getOperationFromChar(final char charFirst) {
        for (final EnumMultiplierOperation operation : EnumMultiplierOperation.values()) {
            if (operation.getActualName_Char() == charFirst) {
                return operation;
            }
        }

        return defaultOperation();
    }

    @Override
    public String getActualName() {
        return this.operationChar;
    }

    public double process(final double source, final double mult) {
        if (this == MULTIPLICATION) {
            return source * mult;

        } else if (this == DIVISION) {
            return source / mult;

        } else {
            return source;
        }
    }

}