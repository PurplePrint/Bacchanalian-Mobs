package com.purplerupter.bacchanalianmobs.dynamicdifficulty.objects;

import java.util.HashMap;
import java.util.Map;

public class DifficultyPointsTempStorage {
    public double pointsPerHealth;
    public double pointsPerDPS;
    public double pointsPerArmorDefense;
    public double pointsPerArmorToughness;
    public double pointsPerItems;
    public double pointsForEffectsLevel;
    public double pointsForEffectsDuration;
    public Map<String, Double> itemPointsMap;

    public DifficultyPointsTempStorage() {
        resetPoints();
    }

    public void resetPoints() {
        this.pointsPerHealth = 0D;
        this.pointsPerDPS = 0D;
        this.pointsPerArmorDefense = 0D;
        this.pointsPerArmorToughness = 0D;
        this.pointsPerItems = 0D;
        this.pointsForEffectsLevel = 0D;
        this.pointsForEffectsDuration = 0D;
        this.itemPointsMap = new HashMap<>();
    }
}
