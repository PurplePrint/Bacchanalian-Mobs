package com.purplerupter.bacchanalianmobs.aaalib.cache.update;

import com.purplerupter.bacchanalianmobs.aaalib.event.WorldLoadEventHandler;

public enum EnumSnapshotRateMode {
    DEFAULT,
    NORMAL,
    SOFT_INCREASE,
    HARD_INCREASE,
    SOFT_DECREASE,
    HARD_DECREASE
    ;

    public static EnumSnapshotRateMode getActualMode(final int currentMSPT) {
        if (currentMSPT >= WorldLoadEventHandler.DANGER_MSPT) {
            return HARD_DECREASE;
        }
        if (currentMSPT >= WorldLoadEventHandler.MAXIMUM_MSPT) {
            return SOFT_DECREASE;
        }
        if (currentMSPT <= WorldLoadEventHandler.LOW_ENOUGH_MPST) {
            return HARD_INCREASE;
        }
//        if (currentMSPT <= WorldLoadEventHandler.TARGET_MSPT && currentMSPT > WorldLoadEventHandler.LOW_ENOUGH_MPST) {
        if (currentMSPT <= WorldLoadEventHandler.TARGET_MSPT) {
            return SOFT_INCREASE;
        }

        return NORMAL;
    }

    public static EnumSnapshotRateMode getDefaultMode() {
        return NORMAL;
    }
}