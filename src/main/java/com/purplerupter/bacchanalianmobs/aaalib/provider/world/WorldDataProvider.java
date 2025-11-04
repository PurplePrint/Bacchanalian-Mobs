package com.purplerupter.bacchanalianmobs.aaalib.provider.world;

import com.purplerupter.bacchanalianmobs.aaalib.cache.data.world.WorldImitation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;

public interface WorldDataProvider {

    static WorldDataProvider getProvider(final World world) {
        if (world == null) {
            throw new NullPointerException(World.class.getSimpleName() + " object is null");
        }

        // pointless check
//        final Class<? extends World> targetClass = World.class;
//        if (!targetClass.isAssignableFrom(world.getClass())) {
//            throw new ClassCastException("World class: " + world.getClass().getSimpleName()
//                    + " is not assignable from the target class for this DataProvider: " + targetClass);
//        }

        return (WorldDataProvider) world;
    }

    static WorldDataProvider getProvider(final WorldImitation worldImitation) {
        if (worldImitation == null) {
            throw new NullPointerException(WorldImitation.class.getSimpleName() + " object is null");
        }

        return (WorldDataProvider) worldImitation;
    }

    boolean collidesWithAnyBlock_Actual(final AxisAlignedBB bbox);
}