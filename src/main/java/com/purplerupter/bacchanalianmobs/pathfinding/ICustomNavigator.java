package com.purplerupter.bacchanalianmobs.pathfinding;

import com.purplerupter.bacchanalianmobs.aaalib.util.async.PathResultCallback;
import net.minecraft.entity.EntityLivingBase;

public interface ICustomNavigator {
    void disableDiggingMode();

    void enableDiggingMode();

    void updatePathAfterDiggingPermission();

    void callPathToEntity_ReachingNormal(
            final EntityLivingBase entity,
            final PathResultCallback callback, final PathResultCallback callbackFallback
    );
}