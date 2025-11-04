package com.purplerupter.bacchanalianmobs.etc.satellite;

import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.SerializableEnum;

public enum SatelliteType implements SerializableEnum {
    DEFAULT,
    NOT_SATELLITE,
    RIDING_HORSE,
    MINIONS_MINION,
    HYDRA_CLONE,
    OVERHEAT_CONVERTED_MAGMACUBE
    ;

    public boolean isSatellite() {
        return this != NOT_SATELLITE && this != DEFAULT;
    }

    public boolean isWeakenedSatellite() {
        return this.isSatellite();
    }
}