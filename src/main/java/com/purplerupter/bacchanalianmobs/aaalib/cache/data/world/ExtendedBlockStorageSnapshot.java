package com.purplerupter.bacchanalianmobs.aaalib.cache.data.world;

import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedEntityData;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.world.main.ICustomWorldClass;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.world.main.LocalSnapshotRelatedData;
import com.purplerupter.bacchanalianmobs.aaalib.provider.world.EBSDataProvider;
import net.minecraft.block.state.IBlockState;
import net.minecraft.world.chunk.BlockStateContainer;
import net.minecraft.world.chunk.NibbleArray;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

import java.util.Set;

public class ExtendedBlockStorageSnapshot extends LocalSnapshotRelatedData implements ICustomWorldClass, EBSDataProvider {

    /** Contains the bottom-most Y block represented by this ExtendedBlockStorage. Typically a multiple of 16. */
    private final int yBase;
    private final BlockStateContainer data;
    /** The NibbleArray containing a block of Block-light data. */
    private NibbleArray blockLight;
    /**
     * The NibbleArray containing skylight data.
     *
     * Will be null if the provider for the world the chunk containing this block storage does not {@linkplain
     *
     */
    private NibbleArray skyLight;

//    public ExtendedBlockStorageSnapshot(int y, boolean storeSkylight) {
//        this.yBase = y;
//        this.data = new BlockStateContainer();
//        this.blockLight = new NibbleArray();
//
//        if (storeSkylight)
//        {
//            this.skyLight = new NibbleArray();
//        }
//    }

    public ExtendedBlockStorageSnapshot(final ExtendedBlockStorage actualStorage) {
        this.yBase = actualStorage.getYLocation();
        this.data = actualStorage.getData();
        this.blockLight = actualStorage.getBlockLight();

        this.skyLight = actualStorage.getSkyLight();
    }

    public Class getOriginalClass() {
        return ExtendedBlockStorage.class;
    }


    public void addEntitiesCollision(final Set<CachedEntityData> entities) {
        this.entitiesByCollision.addAll(entities);
    }

    public void addEntitiesPosition(final Set<CachedEntityData> entities) {
        this.entitiesByPosition.addAll(entities);
    }

    public IBlockState get(int x, int y, int z)
    {
        return this.data.get(x, y, z);
    }

    /**
     * Sets the saved Sky-light value in the extended block storage structure.
     */
    public void setSkyLight(int x, int y, int z, int value)
    {
        this.skyLight.set(x, y, z, value);
    }

    /**
     * Gets the saved Sky-light value in the extended block storage structure.
     */
    public int getSkyLight(int x, int y, int z)
    {
        return this.skyLight.get(x, y, z);
    }

    /**
     * Sets the saved Block-light value in the extended block storage structure.
     */
    public void setBlockLight(int x, int y, int z, int value)
    {
        this.blockLight.set(x, y, z, value);
    }

    /**
     * Gets the saved Block-light value in the extended block storage structure.
     */
    public int getBlockLight(int x, int y, int z)
    {
        return this.blockLight.get(x, y, z);
    }

    @Override
    public BlockStateContainer getData_Actual() {
        return this.data;
    }

    @Override
    public IBlockState get_Actual(int x, int y, int z) {
        return this.get(x, y, z);
    }


//    public static boolean areStoragesIdentical(final ExtendedBlockStorage original, final ExtendedBlockStorageSnapshot snapshot) {
//        if (original == null || snapshot == null)
//            return false;
//        if (original.getYLocation() != snapshot.yBase)
//            return false;
//
//        // Сравнение block light
//        if (!compareNibbleArrays(original.getBlockLight(), snapshot.blockLight)) return false;
//
//        // Сравнение sky light (если есть)
//        NibbleArray origSky = original.getSkyLight();
//        if (origSky != null || snapshot.skyLight != null) {
//            if (origSky == null || snapshot.skyLight == null) return false;
//            if (!compareNibbleArrays(origSky, snapshot.skyLight)) return false;
//        }
//
//        // Сравнение блоков (BlockStateContainer)
//        if (!compareBlockStateContainers(original.getData(), snapshot.data)) return false;
//
//        return true;
//    }
//
//    private static boolean compareNibbleArrays(final NibbleArray a, final NibbleArray b) {
//        if (a == b)
//            return true;
//        if (a == null || b == null)
//            return false;
//
//        byte[] dataA = a.getData();
//        byte[] dataB = b.getData();
//        if (dataA.length != dataB.length)
//            return false;
//
//        for (int i = 0; i < dataA.length; i++) {
//            if (dataA[i] != dataB[i]) return false;
//        }
//        return true;
//    }
//
//    private static boolean compareBlockStateContainers(final BlockStateContainer a, final BlockStateContainer b) {
//
//    }

//    public boolean isDifferent(final ExtendedBlockStorage originalStorage) {
//
//    }

}