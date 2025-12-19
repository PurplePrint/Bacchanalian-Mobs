package com.purplerupter.bacchanalianmobs.pathfinding;

import com.purplerupter.bacchanalianmobs.aaalib.exec.AsyncCallIsPossible;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingBaseDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingDataProvider;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;

import javax.annotation.Nullable;

public interface IPathFinder {

    /*
    Objects
     */

    INodeProcessor getActualNodeProcessor();

    /*
    Path finding
     */

    @Nullable
    @AsyncCallIsPossible
    default ExtendedPath findPath(
            final IBlockAccess worldIn, final EntityLivingDataProvider entitylivingIn, final @Nullable Entity targetEntity, final float maxDistance,
            final ExtendedPath currentPath
    ) {
        if (targetEntity == null)
            return null;

        return this.findPath(
                worldIn, entitylivingIn,
                MathHelper.floor(targetEntity.posX), MathHelper.floor(targetEntity.posY), MathHelper.floor(targetEntity.posZ),
                maxDistance, currentPath
        );
    }

    @Nullable
    @AsyncCallIsPossible
    default ExtendedPath findPath(
            final IBlockAccess worldIn, final EntityLivingDataProvider entitylivingIn, final BlockPos targetPos, final float maxDistance,
            final ExtendedPath currentPath
    ) {
        if (targetPos == null)
            return null;

        return this.findPath(worldIn, entitylivingIn, targetPos.getX(), targetPos.getY(), targetPos.getZ(), maxDistance, currentPath);
    }

    @Nullable
    @AsyncCallIsPossible
    ExtendedPath findPath(
            final IBlockAccess worldIn, final EntityLivingDataProvider entitylivingIn,
            final double x, final double y, final double z, final float maxDistance,
            ExtendedPath currentPath
    );

    /*
    Util
     */

    @AsyncCallIsPossible
    boolean useCurrentPathCondition(
            ExtendedPath currentPath, EntityLivingDataProvider entity, EntityLivingBaseDataProvider target
    );

    @AsyncCallIsPossible
    ExtendedPath createPath(final ExtendedPathPoint start, final ExtendedPathPoint end);
}