package com.purplerupter.bacchanalianmobs.etc.tweaks;

import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

public class MaxHealthLimit {
    public static void changeMaxHealthLimit(int newLimit) {
        if (SharedMonsterAttributes.MAX_HEALTH.clampValue(Integer.MAX_VALUE) <= newLimit) {
            try {
                Field f = ObfuscationReflectionHelper.findField(RangedAttribute.class, "field_111118_b");
                Field modifiersField = Field.class.getDeclaredField("modifiers");
                modifiersField.setAccessible(true);
                modifiersField.setInt(f, f.getModifiers() & ~Modifier.FINAL);
                f.set(SharedMonsterAttributes.MAX_HEALTH, newLimit);

            } catch (Exception e) {
                e.printStackTrace();
                Crash.crashGame();
            }
        }
    }
}
