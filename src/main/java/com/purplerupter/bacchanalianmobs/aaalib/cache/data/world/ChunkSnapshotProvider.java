package com.purplerupter.bacchanalianmobs.aaalib.cache.data.world;

import com.purplerupter.bacchanalianmobs.aaalib.cache.data.world.main.ICustomWorldClass;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.IChunkLoader;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.common.ForgeChunkManager;

import javax.annotation.Nullable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class ChunkSnapshotProvider implements ICustomWorldClass {

    private final WorldImitation worldImitation;

    public final Long2ObjectMap<ChunkSnapshot> loadedChunks = new Long2ObjectOpenHashMap<ChunkSnapshot>(8192);

    public ChunkSnapshotProvider(WorldImitation worldObjIn, @Nullable IChunkLoader chunkLoaderIn, @Nullable IChunkGenerator chunkGeneratorIn) {
        this.worldImitation = worldObjIn;
    }

    @Override
    public Class getOriginalClass() {
        return ChunkProviderServer.class;
    }


    public Long2ObjectMap<ChunkSnapshot> getLoadedChunks() {
//        synchronized (this.loadedChunks) {
//            return this.loadedChunks;
//        }

        return this.loadedChunks;
    }

    /**
     * Checks to see if a chunk exists at x, z
     */
    public boolean chunkExists(int x, int z)
    {
////        return this.loadedChunks.containsKey(ChunkPos.asLong(x, z));
//        synchronized (this.loadedChunks) {
//            return this.loadedChunks.containsKey(ChunkPos.asLong(x, z));
//        }

        return this.loadedChunks.containsKey(ChunkPos.asLong(x, z));
    }

    public void addChunk(final ChunkSnapshot chunkSnapshot) {
//        synchronized (this.loadedChunks) {
//            this.loadedChunks.put(ChunkPos.asLong(chunkSnapshot.x, chunkSnapshot.z), chunkSnapshot);
//        }
        this.loadedChunks.put(ChunkPos.asLong(chunkSnapshot.x, chunkSnapshot.z), chunkSnapshot);
        synchronized (this.worldImitation.CHUNK_COUNT_WITH_EACH_UPDATE_MODE) {
            this.worldImitation.CHUNK_COUNT_WITH_EACH_UPDATE_MODE.put(
                    chunkSnapshot.updateFrequency.getByteValue(),
                    this.worldImitation.CHUNK_COUNT_WITH_EACH_UPDATE_MODE.computeIfAbsent(
                            chunkSnapshot.updateFrequency.getByteValue(),
                            k -> 0
                    ) + 1
            );
        }
    }

    @Nullable
    public ChunkSnapshot getLoadedChunk(int x, int z)
    {
        long i = ChunkPos.asLong(x, z);

//        if (chunk != null)
//        {
//            chunk.unloadQueued = false;
//        }

//        return this.loadedChunks.get(i);
//        synchronized (this.loadedChunks) {
//            return this.loadedChunks.get(i);
//        }
        return this.loadedChunks.get(i);
    }

    @Nullable
    public ChunkSnapshot getLoadedChunkNoSync(int x, int z) {
        long i = ChunkPos.asLong(x, z);
        return this.loadedChunks.get(i);
    }

//    @Override
    public ChunkSnapshot provideChunk(int x, int z) {
        return provideChunk(x, z, null);
    }

    public ChunkSnapshot provideChunk(int x, int z, final @Nullable EntityLivingBase recursionEntity) {
        // Чанк был загружен ранее - получить его
        ChunkSnapshot chunkSnapshot = this.getLoadedChunk(x, z);

        // Чанк не был загружен ранее - загрузить его сейчас
        if (chunkSnapshot == null) {

            if (recursionEntity == null) {
                // Сначала загрузить настоящий Chunk (не снимок)...
                final Chunk normalChunk;
                try {
                    // Из асинхронного потока (весь код, работающий внутри снимков) добавить задачу в основной серверный
                    // Асинхронный поток будет заблокирован до получения результата!
                    // TODO полное зависание, если работа внутри снимков из основного потока (непредвиденное поведение)
                    normalChunk = loadChunkFromMainThread(x, z).get();

                } catch (InterruptedException | ExecutionException e) {
                    throw new RuntimeException(e);
                }

                if (normalChunk == null) {
//                    System.err.println("Unable to provide chunk at coordinates: " + x + ", " + z);
                    if (debug) { System.err.println("Unable to provide chunk at coordinates: " + x + ", " + z); }
                    Crash.crashGameIfAllowed();
                    return null;
                }

                // ... Потом преобразовать его в снимок (так же - добавить Entity, и добавить в список загруженных чанков здесь)
                chunkSnapshot = ChunkSnapshot.getSnapshotFromChunk(normalChunk, this.worldImitation);
                this.addChunk(chunkSnapshot);
                return chunkSnapshot;

            } else {
                // Если вызов этого метода совершён, чтобы найти уже существующий CachedEntityBaseData для сущности,
                // значит, не нужно пытаться загрузить новый чанк с диска и создать для него снимок -
                // это вызовет рекурсию и StackOverflow, да и не даст результата
                // (потому что для нового чанка будет новый кэш сущности,
                // а значит старый CachedEntityBaseData в принципе не может быть найден)
            }
        }

        return chunkSnapshot;
    }

    /**
     * Добавить в очередь основного потока задачу, загружающую реальный (не кэшированный) Chunk либо из 'dormant', либо с диска
     */
    public CompletableFuture<Chunk> loadChunkFromMainThread(final int x, final int z) {
        CompletableFuture<Chunk> future = new CompletableFuture<>();
        final WorldServer world = this.worldImitation.getActualWorld();
        final MinecraftServer server = world.getMinecraftServer();

        server.addScheduledTask(() -> {
            long pos = ChunkPos.asLong(x, z);
            Chunk chunk = ForgeChunkManager.fetchDormantChunk(pos, world);

            if (chunk == null) {
                final ChunkProviderServer chunkProvider = world.getChunkProvider();
                chunk = chunkProvider.loadChunk(x, z);
            }

            future.complete(chunk);
        });

        return future;
    }

//    @Override
//    public boolean isChunkGeneratedAt(int x, int z) {
//        return false;
//    }

    public int syncGetSize() {
//        synchronized (this.loadedChunks) {
//            return this.loadedChunks.size();
//        }
        return this.loadedChunks.size();
    }
}