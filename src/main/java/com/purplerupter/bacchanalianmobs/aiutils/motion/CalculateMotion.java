package com.purplerupter.bacchanalianmobs.aiutils.motion;

import com.purplerupter.bacchanalianmobs.aiutils.main.AIConstants;

public class CalculateMotion {

//    public static final double MINECRAFT_GRAVITY = 0.08D;

    public static double calculateMotionYForHeight(double height) {
        return Math.sqrt(2 * AIConstants.MINECRAFT_GRAVITY_DOUBLE * height);
    }

}
