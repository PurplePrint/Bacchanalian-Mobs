package com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.newimpl.storage;

import com.purplerupter.bacchanalianmobs.aaalib.blockpos.AsyncBlockPosPool;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.aaalib.provider.world.WorldDataProvider;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.ChunkProviderServer;

import javax.annotation.Nonnull;

public class NavDataStorage {
    public static final Int2ObjectOpenHashMap<Long2ObjectMap<NavDataChunk>> NAV_DATA_PER_DIM = new Int2ObjectOpenHashMap<>();

    public static void initNavDataFor(World worldFor) {
        if (worldFor.isRemote)
            return;

        int dimension = worldFor.provider.getDimension();

//        Long2ObjectMap<NavDataChunk> navChunks;
//        if (NAV_DATA_PER_DIM.containsKey(dimension)) {
//            navChunks = NAV_DATA_PER_DIM.get(dimension);
//        } else {
//            navChunks = new Long2ObjectOpenHashMap<>();
//            NAV_DATA_PER_DIM.put(dimension, navChunks);
//        }
        Long2ObjectMap<NavDataChunk> navChunks = getNavChunks(dimension);

//        @Nonnull ChunkProviderServer chunkProvider;
//        if (worldFor.getChunkProvider() instanceof ChunkProviderServer) {
//            chunkProvider = (ChunkProviderServer) worldFor.getChunkProvider();
//        } else {
//            System.err.println(
//                    "Unable to init navigation data for world in dimension " + dimension
//                            + ": " + ChunkProviderServer.class.getSimpleName() + " is invalid!"
//            );
//            Crash.crashGameIfAllowed();
//            return;
//        }
        @Nonnull ChunkProviderServer chunkProvider = getChunkProvider(worldFor);
        if (chunkProvider == null)
            return;

        for (long chunkIndex : chunkProvider.loadedChunks.keySet()) {
            Chunk loadedChunk = chunkProvider.loadedChunks.get(chunkIndex);
            if (loadedChunk == null)
                continue;

            // Если чанк уже есть в хранилище - значит он был загружен раньше, ничего не делать
            if (navChunks.containsKey(chunkIndex))
                continue;

            // Такого нав-чанка ещё нет - создать впервые
            navChunks.put(
                    chunkIndex,
                    new NavDataChunk(
                            WorldDataProvider.getProvider(worldFor),
                            loadedChunk
                    )
            );
        }
    }

    public static void initNavDataFor(Chunk chunkFor, World world) {
        if (world.isRemote)
            return;

        int dimension = world.provider.getDimension();

        Long2ObjectMap<NavDataChunk> navChunks = getNavChunks(dimension);

        @Nonnull ChunkProviderServer chunkProvider = getChunkProvider(world);
        if (chunkProvider == null)
            return;

        long chunkIndex = ChunkPos.asLong(chunkFor.x, chunkFor.z);
        // Не нужно обрабатывать чанки, которые уже были обработаны раньше
        if (navChunks.containsKey(chunkIndex))
            return;

        navChunks.put(
                chunkIndex,
                new NavDataChunk(
                        WorldDataProvider.getProvider(world),
                        chunkFor
                )
        );
    }

    private static Long2ObjectMap<NavDataChunk> getNavChunks(int dimensionID) {
        Long2ObjectMap<NavDataChunk> navChunks;
        if (NAV_DATA_PER_DIM.containsKey(dimensionID)) {
            navChunks = NAV_DATA_PER_DIM.get(dimensionID);
        } else {
            navChunks = new Long2ObjectOpenHashMap<>();
            NAV_DATA_PER_DIM.put(dimensionID, navChunks);
        }
        return navChunks;
    }

    private static ChunkProviderServer getChunkProvider(World world) {
        if (world.getChunkProvider() instanceof ChunkProviderServer) {
            return (ChunkProviderServer) world.getChunkProvider();
        } else {
            System.err.println(
                    "Unable to init navigation data for world in dimension " + world.provider.getDimension()
                            + ": " + ChunkProviderServer.class.getSimpleName() + " is invalid!"
            );
            Crash.crashGameIfAllowed();
            return null;
        }
    }


    public static NavDataChunk getNavDataChunk(World world, BlockPos pos) {
        return getNavDataChunk(world, pos.getX() >> 4, pos.getZ() >> 4);
    }

    public static NavDataChunk getNavDataChunk(World world, int x, int z) {
//        int dimension = world.provider.getDimension();
//
//        if (NAV_DATA_PER_DIM.containsKey(dimension)) {
//            Long2ObjectMap<NavDataChunk> navChunks = NAV_DATA_PER_DIM.get(dimension);
//            if (navChunks == null) {
////                if (debug) { System.err.println("null-01"); }
//                return null;
//            }
//
//            return navChunks.get(ChunkPos.asLong(x, z));
//
//        } else {
////            if (debug) { System.err.println("null-02"); }
//            return null;
//        }

        return getNavDataChunk(world, ChunkPos.asLong(x, z));
    }

    public static NavDataChunk getNavDataChunk(World world, long chunkPos) {
        int dimension = world.provider.getDimension();

        if (NAV_DATA_PER_DIM.containsKey(dimension)) {
            Long2ObjectMap<NavDataChunk> navChunks = NAV_DATA_PER_DIM.get(dimension);
            if (navChunks == null) {
//                if (debug) { System.err.println("null-01"); }
                return null;
            }

//            return navChunks.get(ChunkPos.asLong(x, z));
            return navChunks.get(chunkPos);

        } else {
//            if (debug) { System.err.println("null-02"); }
            return null;
        }
    }
}