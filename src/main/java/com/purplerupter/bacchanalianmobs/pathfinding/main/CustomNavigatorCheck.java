package com.purplerupter.bacchanalianmobs.pathfinding.main;

import com.purplerupter.bacchanalianmobs.pathfinding.ICustomNavigator;
import com.purplerupter.bacchanalianmobs.pathfinding.newattempt.PurpleNavigateGround;
import net.minecraft.pathfinding.PathNavigate;

public class CustomNavigatorCheck {
    public static boolean isDiggingAllowed(final PathNavigate navigator) {
        if (navigator instanceof PurpleNavigateGround) {
            if (((PurpleNavigateGround) navigator).isDiggingEnabled()) {
                return true;
            }
        }

        return false;
    }

    public static boolean isCustomNavigator(final PathNavigate navigator) {
        return navigator instanceof ICustomNavigator;
    }
}