package com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils;

import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.*;

import java.lang.reflect.Field;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public abstract class ModifierBase {
    private static int modifierIndexIncrement = 0;
    private final int modifierIndex;

    public OverrideMode overrideMode;

    public ModifierBase(final String overrideModeJsonString) {
        this.modifierIndex = modifierIndexIncrement++;

        this.overrideMode = fromJson(overrideModeJsonString);
        this.overrideMode = processInvalidValue(this.overrideMode, this);
    }

    public static OverrideMode fromJson(String string) {
        for (OverrideMode mode : OverrideMode.values()) {
            if (mode.name().equals(string)) {
                return mode;
            }
        }
        throw new IllegalArgumentException("Unexpected value: " + string);
    }

    public static OverrideMode processInvalidValue(OverrideMode rawValue, ModifierBase modifier) {
        if (debug) { System.out.println("processInvalidValue for " + modifier.getClass() + " modifier."); }

        if (modifier instanceof SpawnModHealthBoost) {
            if (rawValue == OverrideMode.MIX_PREFER_NATURAL
                    || rawValue == OverrideMode.MIX_PREFER_RAID) {
                if (debug) { System.out.println("Invalid override mode value: cannot " + rawValue +
                        " for Health Boost modifier - only 'MIX' is the valid mix mode."); }
                return OverrideMode.MIX;
            }
        }

        if (modifier instanceof SpawnModEffects
                || modifier instanceof SpawnModEquipment
                || modifier instanceof SpawnModFeatures
                || modifier instanceof SpawnModBreakBlocks
                || modifier instanceof SpawnModPillaring
                || modifier instanceof SpawnModTransport
                || modifier instanceof SpawnModLords
        ) {
            if (rawValue == OverrideMode.MIX) {
                if (debug) { System.out.println("Invalid override mode value: cannot " + OverrideMode.MIX +
                        " for not-Health Boost modifier: you should use "
                        + OverrideMode.MIX_PREFER_RAID + " or " + OverrideMode.MIX_PREFER_NATURAL + " instead."); }
                return OverrideMode.fallbackFromMix();
            }
        }

//        if (modifier instanceof SpawnModLords) {
//            if (rawValue == OverrideMode.MIX_PREFER_RAID
//                    || rawValue == OverrideMode.MIX_PREFER_NATURAL) {
//                if (debug) { System.out.println("Invalid override mode value: cannot " + rawValue + " for Lords modifier." +
//                        "Use " + OverrideMode.RAID_ONLY + " or " + OverrideMode.NATURAL_ONLY + " instead." ); }
//                return OverrideMode.fallbackFromMixPrefer();
//            }
//        }

        return rawValue;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName()).append("{");

        // Получаем все поля текущего класса и его родительских классов
        Field[] fields = this.getClass().getDeclaredFields();

        // Делаем поля доступными для рефлексии
        for (Field field : fields) {
            field.setAccessible(true);  // Даем доступ к приватным полям
            try {
                // Добавляем имя поля и его значение
                sb.append(field.getName())
                        .append("=")
                        .append(field.get(this))
                        .append(", ");
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        }

        // Убираем лишнюю запятую и пробел в конце
        if (sb.length() > 2) {
            sb.setLength(sb.length() - 2); // Убираем последнюю ", "
        }

        sb.append("}");
        return sb.toString();
    }

    @Override
    public int hashCode() {
        return this.modifierIndex;
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        final ModifierBase that = (ModifierBase) obj;
        return this.overrideMode == that.overrideMode;
    }
}