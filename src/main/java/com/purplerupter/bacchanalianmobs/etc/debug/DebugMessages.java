package com.purplerupter.bacchanalianmobs.etc.debug;

import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityPlayerDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.etc.datastorage.features.CustomJumpOverPit;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;

import javax.annotation.Nullable;
import java.lang.reflect.Field;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class DebugMessages {

    public static void mobOrTargetIsNull(@Nullable EntityLiving mob, @Nullable EntityLivingBase target) {
        if (debug) {
            System.err.println("WARNING: an entity is null!");
            System.err.println("This is unintended behavior, probably caused by non-standard behavior from other mods.");
            System.err.println("Mob: " + mob);
            System.err.println("Target: " + target);
        }

        if (CommonConfig.debugCrashGame) {
            Crash.crashGame();
        }
    }

    public static void mobOrTargetIsNull(@Nullable EntityLiving mob) {
        mobOrTargetIsNull(mob, mob != null ? mob.getAttackTarget() : null);
    }

    public static void dataObjectIsNull(EntityLiving mob, @Nullable Object object, String objectClassName) {
        dataObjectIsNull(mob, object, objectClassName, true);
    }

    public static void dataObjectIsNull(EntityLiving mob, @Nullable Object object, String objectClassName, boolean needToCrash) {
        try {
            if (debug) {
                System.err.println("WARNING: important data object is null!");
                System.err.println("Affected mob: " + mob);
                System.err.println("Object class: " + objectClassName);
                System.err.println("Object: " + object);

                if (object != null) {

                    if (object instanceof CustomJumpOverPit) {
                        System.err.println(CustomJumpOverPit.class.getSimpleName() + ": One of the nested objects is null");
                        CustomJumpOverPit customJumpOverPit = ((CustomJumpOverPit) object);
                        for (Field field : CustomJumpOverPit.class.getDeclaredFields()) {
                            if (field.get(customJumpOverPit) == null) {
                                System.err.println(field.getName() + " contains null");
                            }
                        }
                    }

                }
            }

            if (needToCrash) {
                if (CommonConfig.debugCrashGame) {
                    Crash.crashGame();
                }
            }

        } catch (IllegalAccessException illegalAccessException) {
            if (debug) { System.err.println("Unable to print this debug message because an " + IllegalAccessException.class.getSimpleName() + " occurred:"); }
            illegalAccessException.printStackTrace();
        }
    }

//    public static void cachedDataIsNotPlayer(final CachedEntityData entityData) {
    public static void cachedDataIsNotPlayer(final EntityDataProvider entityData) {
        if (debug) {
            System.err.println("This " + entityData.getClass().getSimpleName() + " is not an instance of " + EntityPlayerDataProvider.class.getSimpleName());
        }

//        if (CommonConfig.debugCrashGame) {
//            Crash.crashGame();
//        }
        Crash.crashGame();
    }

}