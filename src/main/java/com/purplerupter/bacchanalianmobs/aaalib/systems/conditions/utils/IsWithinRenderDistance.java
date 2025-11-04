package com.purplerupter.bacchanalianmobs.aaalib.systems.conditions.utils;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class IsWithinRenderDistance {
    public static final int RENDER_DISTANCE_BONUS_THRESHOLD = 4;

    public static boolean isWithinRenderDistance(final Entity entity, final EntityPlayer player, final int renderDistance) {
        return isWithinRenderDistance(entity, player, renderDistance, false);
    }

    public static boolean isWithinRenderDistance(final Entity entity, final EntityPlayer player, final int renderDistance, final boolean useThreshold) {
        return isWithinRenderDistance(entity, player, renderDistance, useThreshold ? RENDER_DISTANCE_BONUS_THRESHOLD : 0);
    }

    public static boolean isWithinRenderDistance(final Entity entity, final EntityPlayer player, int renderDistance, final int threshold) {
        renderDistance += threshold;

        int chunkXEntity = MathHelper.floor(entity.posX) >> 4;
        int chunkZEntity = MathHelper.floor(entity.posZ) >> 4;
        if (debug) { System.out.println("Entity coordinates X: " + chunkXEntity); }
        if (debug) { System.out.println("Entity coordinates Z: " + chunkZEntity); }

        int chunkXPlayer = player.chunkCoordX;
        int chunkZPlayer = player.chunkCoordZ;
        if (debug) { System.out.println("Player coordinate X: " + chunkXPlayer); }
        if (debug) { System.out.println("Player coordinate Z: " + chunkZPlayer); }

        boolean result = Math.abs(chunkXEntity - chunkXPlayer) <= renderDistance
                && Math.abs(chunkZEntity - chunkZPlayer) <= renderDistance;
        if (debug) { System.out.println("The result is: " + result); }
        return result;
    }
}
