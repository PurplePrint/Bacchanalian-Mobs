package com.purplerupter.bacchanalianmobs.pathfinding;

import com.purplerupter.bacchanalianmobs.aaalib.exec.AsyncCallIsPossible;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.world.WorldDataProvider;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;

public interface INodeProcessor {

    /*
    Objects
     */

    default IBlockAccess getBlockAccess() {
        return this.getWorldData();
    }

    WorldDataProvider getWorldData();

    EntityLivingDataProvider getEntityData();

    /*
    Life cycle
     */

    void init(IBlockAccess access);
    void updateWorldData(IBlockAccess access);

    /*
    Processing
     */

    // Самый первый метод из всей цепочки перегрузок
    ExtendedPathNodeType getPathNodeType(EntityLivingDataProvider entityLiving, int x, int y, int z);

    ExtendedPathNodeType getPathNodeTypeRaw(int x, int y, int z);

    ExtendedPathNodeType checkNeighborBlocks(final IBlockAccess blockAccess, final int x, final int y, final int z, ExtendedPathNodeType typeIn);

    ExtendedPathNodeType defaultNode(IBlockAccess acc, IBlockState iblockstate, BlockPos blockpos, Block block);

    /*
    Path finding
     */

    @AsyncCallIsPossible
    ExtendedPathPoint getStartPoint();

    @AsyncCallIsPossible
    default ExtendedPathPoint getPathPointToCoords_Actual(final double x, final double y, final double z) {
        return this.getPathPointToCoords_Actual(MathHelper.floor(x), MathHelper.floor(y), MathHelper.floor(z));
    }

    @AsyncCallIsPossible
    ExtendedPathPoint getPathPointToCoords_Actual(final int x, final int y, final int z);

    int findPathOptions(
            final ExtendedPathPoint[] pathOptions,
            final ExtendedPathPoint currentPoint, final ExtendedPathPoint targetPoint, final float maxDistance
    );

    default ExtendedPathPoint getSafePoint(
            int x, int y, int z,
            int stepHeight, double physicalGroundLevel,
            EnumFacing facing
    ) {
        return this.getSafePoint(
                x, y, z, stepHeight, physicalGroundLevel, facing,
                false
        );
    }

    ExtendedPathPoint getSafePoint(
            int x, int y, int z,
            int stepHeight, double physicalGroundLevel,
            EnumFacing facing, boolean diagonalMode
    );

    /*
    Util
     */

    float getPathPriority(final EntityLivingDataProvider entityIn, final ExtendedPathNodeType pathNodeType);

    ExtendedPathPoint openPoint(int x, int y, int z);

    void postProcess_Actual();
}