package com.purplerupter.bacchanalianmobs.aaalib.provider.world;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.List;

public interface WorldDataProvider extends IBlockAccess {

    static WorldDataProvider getProvider(final World world) {
//        if (world == null) {
//            throw new NullPointerException(World.class.getSimpleName() + " object is null");
//        }

        // pointless check
//        final Class<? extends World> targetClass = World.class;
//        if (!targetClass.isAssignableFrom(world.getClass())) {
//            throw new ClassCastException("World class: " + world.getClass().getSimpleName()
//                    + " is not assignable from the target class for this DataProvider: " + targetClass);
//        }

        return (WorldDataProvider) world;
    }

    World getActualWorldObj();

//    @Deprecated
//    static WorldDataProvider getProvider(final WorldImitation worldImitation) {
//        if (worldImitation == null) {
//            throw new NullPointerException(WorldImitation.class.getSimpleName() + " object is null");
//        }
//
//        return (WorldDataProvider) worldImitation;
//    }

    ChunkDataProvider getChunk_Actual(int chunkX, int chunkZ);

    boolean collidesWithAnyBlock_Actual(final AxisAlignedBB bbox);

//    boolean collidesWithAnyBlock(AxisAlignedBB bbox);

    void addCollisionBoxToList(final IBlockState state, final BlockPos pos, final AxisAlignedBB aabb, final List<AxisAlignedBB> collidingBoxes);

    default BlockPos getHeight_Actual(BlockPos pos) {
        return new BlockPos(pos.getX(), this.getHeight_Actual(pos.getX(), pos.getZ()), pos.getZ());
    }

    int getHeight_Actual(int x, int z);

    int getHeight_Actual();
}