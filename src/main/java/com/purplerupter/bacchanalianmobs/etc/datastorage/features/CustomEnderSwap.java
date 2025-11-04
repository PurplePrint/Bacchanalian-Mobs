package com.purplerupter.bacchanalianmobs.etc.datastorage.features;

import net.minecraft.potion.PotionEffect;

import java.util.List;

public class CustomEnderSwap {
    public final short minDistance;
    public final short maxDistance;
    public final int cooldown;
    public final boolean playSound;
    public final List<PotionEffect> effects;

    public CustomEnderSwap(short minDistance, short maxDistance, int cooldown, boolean playSound, final List<PotionEffect> effects) {
        this.minDistance = minDistance;
        this.maxDistance = maxDistance;
        this.cooldown = cooldown;
        this.playSound = playSound;
        this.effects = effects;
    }
}
