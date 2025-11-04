package com.purplerupter.bacchanalianmobs.aaalib.util;

import com.purplerupter.bacchanalianmobs.BMobsConstants;
import com.purplerupter.bacchanalianmobs.aaalib.blockpos.AsyncBlockPosPool;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedEntityData;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.DimensionManager;

public class GetBiomeID {
    public static String getBiomeID(final Entity entity) {
        return getBiomeID(
                entity.getEntityWorld(),
                (int) entity.posX, (int) entity.posY, (int) entity.posZ
        );
    }

    public static String getBiomeID(final CachedEntityData entity) {
        return getBiomeID(
                DimensionManager.getWorld(entity.dimensionID),
                entity.position.getX(), entity.position.getY(), entity.position.getZ()
        );
    }

    private static String getBiomeID(final World world, final int posX, final int posY, final int posZ) {
        AsyncBlockPosPool.AnotherPooledMutableBlockPos blockPos = AsyncBlockPosPool.retain(posX, posY, posZ);
        final Biome biome = world.getBiome(blockPos);
        AsyncBlockPosPool.release(blockPos);

//        return biome.getRegistryName().toString();
        final ResourceLocation resourceLocation = biome.getRegistryName();
        return resourceLocation != null ? resourceLocation.toString() : BMobsConstants.UNKNOWN_ID;
    }
}