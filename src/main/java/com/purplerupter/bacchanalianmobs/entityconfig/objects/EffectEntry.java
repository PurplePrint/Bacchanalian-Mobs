package com.purplerupter.bacchanalianmobs.entityconfig.objects;

public class EffectEntry {
    public final String effectId;
    public final int duration;
    public final short level;
    public final byte chanceToApply;

    public EffectEntry(final String effectId, final int duration, final short level) {
        this(effectId, duration, level, (byte) 100);
    }

    public EffectEntry(final String effectId, final int duration, final short level, final byte chanceToApply) {
        this.effectId = effectId;
        this.duration = duration;
        this.level = level;
        this.chanceToApply = chanceToApply;
    }
}
