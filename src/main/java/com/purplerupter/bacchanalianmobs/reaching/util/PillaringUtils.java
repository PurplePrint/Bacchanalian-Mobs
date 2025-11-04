package com.purplerupter.bacchanalianmobs.reaching.util;

import com.purplerupter.bacchanalianmobs.etc.debug.DebugMessages;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;

public class PillaringUtils {
    public static boolean isTargetOnPillar(EntityLiving mob, EntityLivingBase target) {
        if (mob == null || target == null) {
            DebugMessages.mobOrTargetIsNull(mob, target);
            return false;
        }

        int maxDifferenceToPillar = (int) (mob.height); // TODO конфиг, или не нужен?
        int differenceByYAxis = ( ((int) (target.posY)) - 1 ) - ( ((int) (mob.posY)) - 1 );
        boolean byDifferenceInHeight = differenceByYAxis >= maxDifferenceToPillar;

        boolean byNoPath =
                mob.getNavigator().getPathToEntityLiving(target) == null ||
                mob.getNavigator().noPath(); // TODO pointless?

        return byDifferenceInHeight && byNoPath;
    }
}
