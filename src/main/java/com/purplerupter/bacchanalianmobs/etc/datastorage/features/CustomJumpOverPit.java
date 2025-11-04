package com.purplerupter.bacchanalianmobs.etc.datastorage.features;

public class CustomJumpOverPit {
    public CustomLongLeap leapConfig;

    public final boolean fallSafetyCheckEnabled;

    public final boolean pathShorteningEnabled;
    public final int pathLengthThreshold;

    // TODO
    public CustomJumpOverPit(final CustomLongLeap leapConfig, final boolean fallSafetyCheckEnabled) {
        this(leapConfig, fallSafetyCheckEnabled, true, 30);
    }

    public CustomJumpOverPit(final CustomLongLeap leapConfig, final boolean fallSafetyCheckEnabled, final boolean pathShorteningEnabled, final int pathLengthThreshold) {
        this.leapConfig = leapConfig;

        this.fallSafetyCheckEnabled = fallSafetyCheckEnabled;
        this.pathShorteningEnabled = pathShorteningEnabled;
        this.pathLengthThreshold = pathLengthThreshold;
    }

}