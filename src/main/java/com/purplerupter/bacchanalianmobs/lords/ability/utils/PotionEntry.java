package com.purplerupter.bacchanalianmobs.lords.ability.utils;

import net.minecraft.potion.Potion;

import static net.minecraft.potion.Potion.getPotionFromResourceLocation;

// TODO дубликат другого объекта хранящего данные об эффектах зелий
public class PotionEntry {
    public final Potion potion;
    public final short level;
    public final int duration;

    public PotionEntry(String potionId, short level, int duration) {
        this.potion = getPotionFromResourceLocation(potionId);
        this.level = level;
        this.duration = duration;
    }

    @Override
    public String toString() {
        return "PotionEntry: " + this.potion.toString() + " with level " + this.level + " and duration " + this.duration;
    }
}
