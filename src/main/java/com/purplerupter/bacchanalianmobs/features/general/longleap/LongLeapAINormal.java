package com.purplerupter.bacchanalianmobs.features.general.longleap;

import com.purplerupter.bacchanalianmobs.reaching.main.EnumReachTargetAI;
import net.minecraft.entity.EntityLiving;

public class LongLeapAINormal extends LongLeapAI {
    public LongLeapAINormal(
            final EntityLiving entity,
            final short minDistanceToLeap,
            final double flightTime, final short timeToFocus, final short sightAngleToFocus, final short torsoAngleToFocus
    ) {
        super(entity, Integer.MIN_VALUE, minDistanceToLeap, flightTime, timeToFocus, sightAngleToFocus, torsoAngleToFocus);
    }

    @Override
    public EnumReachTargetAI getVariant() {
        // Эта ИИ задача не должна использоваться в системе Reaching, значит и ответа здесь быть не должно.
        return null;
    }
}