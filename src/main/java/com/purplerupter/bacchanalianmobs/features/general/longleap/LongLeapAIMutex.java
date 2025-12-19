package com.purplerupter.bacchanalianmobs.features.general.longleap;

import com.purplerupter.bacchanalianmobs.reaching.main.EnumReachTargetAI;
import net.minecraft.entity.EntityLiving;

public class LongLeapAIMutex extends LongLeapAI {

    public static final int LEAP_MUTEX_BITS = (1 | 2 | 3 | 4 | 5); // TODO нормальный mutex bits, а не все числа сразу!

    public LongLeapAIMutex(
            final EntityLiving entity,
            final short minDistanceToLeap, final double flightTime,
            final short timeToFocus, final short sightAngleToFocus, final short torsoAngleToFocus
    ) {
        super(entity, LEAP_MUTEX_BITS, minDistanceToLeap, flightTime, timeToFocus, sightAngleToFocus, torsoAngleToFocus);
    }

    @Override
    public EnumReachTargetAI getVariant() {
        return EnumReachTargetAI.JUMP_OVER_PIT;
    }
}