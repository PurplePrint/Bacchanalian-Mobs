package com.purplerupter.bacchanalianmobs.etc.mixin.early;

import com.purplerupter.bacchanalianmobs.aaalib.provider.world.ChunkDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.world.WorldDataProvider;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import javax.annotation.Nullable;
import java.util.List;

@Mixin(value = World.class, priority = 2000)
public abstract class WorldMixin$DataProvider implements WorldDataProvider {

    private World getWorldObj() {
//        if (this == null) {
//            throw new NullPointerException(WorldMixin$DataProvider.class.getSimpleName() + " is null!");
//        }
//        if (!( getObj() instanceof World )) {
//            throw new ClassCastException(getObj().getClass().getSimpleName() + " is not instance of " + World.class.getSimpleName() + "!");
//        }
        return ((World) getObj());
    }

    private Object getObj() {
        return ((Object) this);
    }


    @Override
    public World getActualWorldObj() {
        return this.getWorldObj();
    }

    @Override
    public ChunkDataProvider getChunk_Actual(int chunkX, int chunkZ) {
        return (ChunkDataProvider) this.getWorldObj().getChunk(chunkX, chunkZ);
    }


    @Nullable
    @Override
    @Shadow
    public abstract TileEntity getTileEntity(BlockPos pos);

    @Override
    @Shadow
    public abstract int getCombinedLight(BlockPos pos, int lightValue);

    @Override
    @Shadow
    public abstract IBlockState getBlockState(BlockPos pos);

    @Override
    @Shadow
    public abstract boolean isAirBlock(BlockPos pos);

    @Override
    @Shadow
    public abstract Biome getBiome(BlockPos pos);

    @Override
    @Shadow
    public abstract int getStrongPower(BlockPos pos, EnumFacing direction);

    @Override
    @Shadow
    public abstract WorldType getWorldType();

    @Override
    @Shadow
    public abstract boolean isSideSolid(BlockPos pos, EnumFacing side, boolean _default);


    @Override
    public boolean collidesWithAnyBlock_Actual(final AxisAlignedBB bbox) {
        return getWorldObj().collidesWithAnyBlock(bbox);
    }

//    @Override
//    @Shadow
//    public boolean collidesWithAnyBlock(AxisAlignedBB bbox) {
//        return getWorldObj().collidesWithAnyBlock(bbox);
//    }

    @Override
    public void addCollisionBoxToList(final IBlockState state, final BlockPos pos, final AxisAlignedBB aabb, final List<AxisAlignedBB> collidingBoxes) {
//        state.getBlock().addCollisionBoxToList(pos, aabb, collidingBoxes, state.getCollisionBoundingBox(this, pos));
        Block.addCollisionBoxToList(pos, aabb, collidingBoxes, state.getCollisionBoundingBox(this, pos));
    }

    @Override
    public int getHeight_Actual(int x, int z) {
        return getWorldObj().getHeight(x, z);
    }

    @Override
    public int getHeight_Actual() {
        return getWorldObj().getHeight();
    }
}