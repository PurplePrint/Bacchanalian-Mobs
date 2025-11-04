package com.purplerupter.bacchanalianmobs.sight.tracking;

import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.SerializableEnum;

public enum EnumXRayTracking implements SerializableEnum {
    DEFAULT,
    NONE,
    SHOW,
    HIDE
    ;

    public boolean isValid() {
        return this == SHOW || this == HIDE;
    }

    public boolean getVisibilityState() {
        if (this == SHOW) {
            return true;
        } else {
            return false;
        }
    }

    public static EnumXRayTracking getFromBoolean(boolean state) {
        if (state) {
            return SHOW;
        } else {
            return HIDE;
        }
    }
}
