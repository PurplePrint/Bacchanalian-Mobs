package com.purplerupter.bacchanalianmobs.aaalib.event;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.ServerTick;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedPlayerData;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.world.ChunkSnapshot;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.world.WorldImitation;
import com.purplerupter.bacchanalianmobs.aaalib.cache.etc.ChunkStorage;
import com.purplerupter.bacchanalianmobs.aaalib.cache.update.EnumSnapshotRateMode;
import it.unimi.dsi.fastutil.ints.Int2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.HashSet;
import java.util.Set;

public class WorldLoadEventHandler {

//    public static final Map<Integer, WorldImitation> WORLD_SNAPSHOTS = new HashMap<>();
//    //    public static final Map<Integer, Set<ChunkSnapshot>> CHUNKS_TO_CACHE_QUEUE = new HashMap<>();
//    public static final Map<Integer, Set<ChunkStorage>> INTENSIVE_CHUNKS_TO_CACHE_QUEUE = new HashMap<>();
//    public static final Map<Integer, Set<ChunkStorage>> FIRST_URGENT_INTENSIVE_CHUNKS = new HashMap<>();
//    public static final Map<Integer, Set<ChunkStorage>> SECOND_URGENT_INTENSIVE_CHUNKS = new HashMap<>();
//    public static final Map<Integer, Set<ChunkStorage>> THIRD_URGENT_INTENSIVE_CHUNKS = new HashMap<>();
//    public static final Map<Integer, Boolean> INTENSIVE_CHUNK_RATE = new HashMap<>(); // Ключ Integer - ID измерения
//    //    public static long timeAfterReplenishmentChunkQueue = 0;
//    public static Map<Integer, Long> timeAfterReplenishmentChunkQueue = new HashMap<>(); // Ключ Integer - ID измерения
    public static final Int2ObjectOpenHashMap<WorldImitation> WORLD_SNAPSHOTS = new Int2ObjectOpenHashMap<>();
    //    public static final Map<Integer, Set<ChunkSnapshot>> CHUNKS_TO_CACHE_QUEUE = new HashMap<>();
    public static final Int2ObjectOpenHashMap<Set<ChunkStorage>> INTENSIVE_CHUNKS_TO_CACHE_QUEUE = new Int2ObjectOpenHashMap<>();
    public static final Int2ObjectOpenHashMap<Set<ChunkStorage>> FIRST_URGENT_INTENSIVE_CHUNKS = new Int2ObjectOpenHashMap<>();
    public static final Int2ObjectOpenHashMap<Set<ChunkStorage>> SECOND_URGENT_INTENSIVE_CHUNKS = new Int2ObjectOpenHashMap<>();
    public static final Int2ObjectOpenHashMap<Set<ChunkStorage>> THIRD_URGENT_INTENSIVE_CHUNKS = new Int2ObjectOpenHashMap<>();
    public static final Int2BooleanOpenHashMap INTENSIVE_CHUNK_RATE = new Int2BooleanOpenHashMap(); // Ключ Integer - ID измерения
    //    public static long timeAfterReplenishmentChunkQueue = 0;
    public static Int2LongOpenHashMap timeAfterReplenishmentChunkQueue = new Int2LongOpenHashMap(); // Ключ Integer - ID измерения
    public static int CHUNK_ADDING_INTERVAL = 1;

    public static final int MIN_DISTANCE_TO_URGENT_CHUNK_UPDATE = 6;
    public static final int MIN_DISTANCE_TO_SECOND_URGENT_CHUNK_UPDATE = 8;
    public static final int MIN_DISTANCE_TO_THIRD_URGENT_CHUNK_UPDATE = 14;

    public static final float AVERAGE_CHUNK_CACHING_TIME = 0.045F; // Среднее количество миллисекунд на кэширование одного чанка. Моя сборка игры, моё железо и ОС.

    /**
     * Определяет, как много снимков можно обработать за 1 миллисекунду. Параметр будет учтён вместе с MSPT для предыдущего тика сервера, определяя темп обновления снимков в секунду.
     */
//    public static int CHUNK_SNAPSHOTS_PER_1_MILLISECOND = 5;
    public static int CHUNK_SNAPSHOTS_PER_1_MILLISECOND = (int) Math.floor(1F / AVERAGE_CHUNK_CACHING_TIME); // TODO имеет мало общего с реальным быстродействием на отдельно взятой машине. Играю в гадалку.

    /**
     * Темп кэширования чанков будет увеличиваться или уменьшаться в зависимости от нагрузки на сервер
     */
//    public static int SNAPSHOT_RATE_SOFT_INCREMENT_PERCENT = 50;
//    public static int SNAPSHOT_RATE_HARD_INCREMENT_PERCENT = 200;
//    public static int SNAPSHOT_RATE_SOFT_DECREMENT_PERCENT = 35;
//    public static int SNAPSHOT_RATE_HARD_DECREMENT_PERCENT = 60;
    public static int SNAPSHOT_RATE_SOFT_INCREMENT_PERCENT = 120;
    public static int SNAPSHOT_RATE_HARD_INCREMENT_PERCENT = 600;
    public static int SNAPSHOT_RATE_SOFT_DECREMENT_PERCENT = 60;
    public static int SNAPSHOT_RATE_HARD_DECREMENT_PERCENT = 220;

    public static int TICKS_BETWEEN_RATE_CHANGE = 4; // Как часто будет меняться темп кэширования
    public static int MAXIMUM_MSPT = 45; // 20 TPS это <= 50 MSPT. Оставляю запас в несколько миллисекунд. Если MSPT сервера вплотную приблизился к допустимому максимуму - мягко снизить темп.
    public static int DANGER_MSPT = 52; // MSPT > 50 это опасно. Нужно жёстко снизить темп.
    public static int LOW_ENOUGH_MPST = 18; // Если MSPT достаточно низкий - можно жёстко повышать темп кэширования.
    public static int TARGET_MSPT = 35; // Целевой MSPT. "Золотая середина", где не нужны крайности ни в большую ни в меньшую сторону. Можно мягко повышать темп при необходимости.

    /**
     * Итоговое количество снимков за один тик
     */
    public static int currentSnapshotRate = CHUNK_SNAPSHOTS_PER_1_MILLISECOND * (50 - TARGET_MSPT);


    @SubscribeEvent(priority = EventPriority.LOW)
    public void onWorldLoad(WorldEvent.Load event) {
        if (invalidWorldLoadEvent(event)) {
            return;
        }

        final WorldServer world = (WorldServer) event.getWorld();
        final int dimension = world.provider.getDimension();
        final WorldImitation worldSnapshot = new WorldImitation(dimension, world);

        WORLD_SNAPSHOTS.put(dimension, worldSnapshot);

        initEmptyStorages(dimension);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onChunkLoad(ChunkEvent.Load event) {
        if (invalidChunkLoadEvent(event)) {
            return;
        }

        final World world = event.getWorld();
        final int worldDimension = world.provider.getDimension();
        final WorldImitation worldImitation = getOrInitWorldImitation(world, worldDimension);

        addChunkOrWait(worldImitation, event.getChunk(), world.getTotalWorldTime());
    }

    private static WorldImitation getOrInitWorldImitation(final World world, final int worldDimension) {
        // Возможно, во время создания нового мира, чанки загружаются быстрее, чем сам мир
        if (WORLD_SNAPSHOTS.get(worldDimension) == null) {
            final WorldImitation worldImitation = new WorldImitation(worldDimension, (WorldServer) world);
            WORLD_SNAPSHOTS.put(worldDimension, worldImitation);
            return worldImitation;

        } else {
            return WORLD_SNAPSHOTS.get(worldDimension);
        }
    }

    public static void addChunkOrWait(final WorldImitation worldImitation, final Chunk chunk, final long totalWorldTime) {
        final int timeDifference = (int) (totalWorldTime - timeAfterReplenishmentChunkQueue.computeIfAbsent(
                worldImitation.dimension, k -> 0L
        ));
//        if (timeDifference <= CHUNK_ADDING_INTERVAL) {
        if (false) { // TODO remove debug!!!
            // Chunk loading rate is too high - use queue
            INTENSIVE_CHUNK_RATE.put(worldImitation.dimension, true);
            INTENSIVE_CHUNKS_TO_CACHE_QUEUE.computeIfAbsent(worldImitation.dimension, k -> new HashSet<>()).add(
                    new ChunkStorage(chunk, worldImitation.getNearestPlayerForChunk(chunk)) // TODO оптимизировать получение координат ближайшего игрока
            );

        } else {
            // Chunk loading rate is OK - add directly
            long timeBefore = 0;
            if (BacchanalianMobs.performanceDebug) {
                timeBefore = System.nanoTime();
            }
//            ChunkSnapshot.getSnapshotFromChunk(chunk, worldImitation); // Создание ChunkSnapshot, заполнение списков Entity и игроков, добавление в снимок мира
            worldImitation.addChunk(chunk);
            long timeAfter;
            if (BacchanalianMobs.performanceDebug) {
                timeAfter = System.nanoTime();
//                System.out.printf("Chunk %d/%d was processed in %d milliseconds.", chunk.x, chunk.z, (timeAfter - timeBefore));
                System.out.println("Chunk " + chunk.x + "/" + chunk.z + " was processed in "
                        + (timeAfter - timeBefore) / 1_000_000F + " milliseconds. [nanosecond measurement used]");
            }
            timeAfterReplenishmentChunkQueue.put(worldImitation.dimension, totalWorldTime);
        }
    }

    // TODO дублирующийся метод в разных классах
    @Deprecated
    private static boolean invalidWorldLoadEvent(WorldEvent.Load event) {
        if (event.getWorld().isRemote) {
            return true;
        }
        if (!(event.getWorld() instanceof WorldServer)) {
            return true;
        }

        return false;
    }

    public static boolean invalidChunkLoadEvent(ChunkEvent.Load event) {
        if (event.getWorld().isRemote) {
            return true;
        }
        if (!(event.getWorld() instanceof WorldServer)) {
            return true;
        }

        return false;
    }

    private static void initEmptyStorages(final int dimension) {
//        if (!CHUNKS_TO_CACHE_QUEUE.containsKey(dimension)) {
//            CHUNKS_TO_CACHE_QUEUE.put(dimension, new HashSet<>());
//        }
        if (!INTENSIVE_CHUNKS_TO_CACHE_QUEUE.containsKey(dimension)) {
            INTENSIVE_CHUNKS_TO_CACHE_QUEUE.put(dimension, new HashSet<>());
        }
        if (!FIRST_URGENT_INTENSIVE_CHUNKS.containsKey(dimension)) {
            FIRST_URGENT_INTENSIVE_CHUNKS.put(dimension, new HashSet<>());
        }
        if (!SECOND_URGENT_INTENSIVE_CHUNKS.containsKey(dimension)) {
            SECOND_URGENT_INTENSIVE_CHUNKS.put(dimension, new HashSet<>());
        }
        if (!THIRD_URGENT_INTENSIVE_CHUNKS.containsKey(dimension)) {
            THIRD_URGENT_INTENSIVE_CHUNKS.put(dimension, new HashSet<>());
        }
        if (!INTENSIVE_CHUNK_RATE.containsKey(dimension)) {
            INTENSIVE_CHUNK_RATE.put(dimension, false);
        }
        if (!timeAfterReplenishmentChunkQueue.containsKey(dimension)) {
            timeAfterReplenishmentChunkQueue.put(dimension, 0L);
        }
    }

    public static void processWaitingChunks(final int dimension, final WorldImitation worldImitation) {
        currentSnapshotRate = scaleChunksCountToUpdate(ServerTick.rateMode, currentSnapshotRate);

//        final Set<ChunkStorage> URGENT_FIRST = new HashSet<>();
//        final Set<ChunkStorage> URGENT_SECOND = new HashSet<>();
//        final Set<ChunkStorage> URGENT_THIRD = new HashSet<>();

        for (final ChunkStorage chunk : INTENSIVE_CHUNKS_TO_CACHE_QUEUE.get(dimension)) {
            switch (chunk.getUrgentMode()) {
                case FIRST:
                    FIRST_URGENT_INTENSIVE_CHUNKS.get(dimension).add(chunk);
                    continue;
                case SECOND:
                    SECOND_URGENT_INTENSIVE_CHUNKS.get(dimension).add(chunk);
                    continue;
                case THIRD:
                    THIRD_URGENT_INTENSIVE_CHUNKS.get(dimension).add(chunk);
                    continue;
            }
        }

        int remainingChunks = Math.max(0, currentSnapshotRate - FIRST_URGENT_INTENSIVE_CHUNKS.get(dimension).size());

        for (final ChunkStorage chunk : FIRST_URGENT_INTENSIVE_CHUNKS.get(dimension)) {
            // Самые важные чанки (например, в небольшом радиусе вокруг игрока) кэшируются все сразу же, без лимита.
            worldImitation.getChunkProvider().addChunk(
                    ChunkSnapshot.getSnapshotFromChunk(chunk.getChunk(), worldImitation)
            );
        }

        if (remainingChunks > 0) {
//            for (final ChunkStorage chunk : SECOND_URGENT_INTENSIVE_CHUNKS.get(dimension)
//                    .stream().limit(remainingChunks).collect(Collectors.toSet())) {
//                worldImitation.getChunkProvider().addChunk(
//                        ChunkSnapshot.getSnapshotFromChunk(chunk.getChunk(), worldImitation)
//                );
//            }
            int count = 0;
            for (final ChunkStorage chunk : SECOND_URGENT_INTENSIVE_CHUNKS.get(dimension)) {
                if (count++ >= remainingChunks)
                    break;
                worldImitation.getChunkProvider().addChunk(
                        ChunkSnapshot.getSnapshotFromChunk(chunk.getChunk(), worldImitation)
                );
            }
            remainingChunks -= SECOND_URGENT_INTENSIVE_CHUNKS.get(dimension).size();

//            for (final ChunkStorage chunk : THIRD_URGENT_INTENSIVE_CHUNKS.get(dimension)
//                    .stream().limit(remainingChunks).collect(Collectors.toSet())) {
//                worldImitation.getChunkProvider().addChunk(
//                        ChunkSnapshot.getSnapshotFromChunk(chunk.getChunk(), worldImitation)
//                );
//            }
////            remainingChunks -= THIRD_URGENT_INTENSIVE_CHUNKS.get(dimension).size();
            count = 0;
            for (final ChunkStorage chunk : SECOND_URGENT_INTENSIVE_CHUNKS.get(dimension)) {
                if (count++ >= remainingChunks)
                    break;
                worldImitation.getChunkProvider().addChunk(
                        ChunkSnapshot.getSnapshotFromChunk(chunk.getChunk(), worldImitation)
                );
            }
        }
    }

    private static int scaleChunksCountToUpdate(final EnumSnapshotRateMode rateMode, final int currentCount) {
        final float mult;
        switch (rateMode) {
            case HARD_DECREASE:
                mult = getMult(SNAPSHOT_RATE_HARD_DECREMENT_PERCENT);
                break;
            case SOFT_DECREASE:
                mult = getMult(SNAPSHOT_RATE_SOFT_DECREMENT_PERCENT);
                break;
            case HARD_INCREASE:
                mult = getMult(SNAPSHOT_RATE_HARD_INCREMENT_PERCENT);
                break;
            case SOFT_INCREASE:
                mult = getMult(SNAPSHOT_RATE_SOFT_INCREMENT_PERCENT);
                break;
            default:
                mult = 1F;
                break;
        }

        if (mult == 1F) {
            return currentCount;
        }

        return (int) Math.floor(currentCount * mult);
    }

    private static float getMult(final int percent) {
        return 0.01F * percent;
    }

//    private static int getMinDistanceToPlayers(ChunkPos chunkPos, List<EntityPlayer> players) {
//        int min = Integer.MAX_VALUE;
//
//        for (EntityPlayer player : players) {
//            ChunkPos playerChunk = new ChunkPos(player.chunkCoordX, player.chunkCoordZ);
//            int dist = Math.abs(chunkPos.x - playerChunk.x) + Math.abs(chunkPos.z - playerChunk.z); // манхэттенская дистанция
//            if (dist < min) {
//                min = dist;
//            }
//        }
//
//        return min;
//    }

    private static int getMinDistanceToPlayers(final Chunk chunk, final Set<CachedPlayerData> players) {
        int minDistanceSquared = Integer.MAX_VALUE;
        for (CachedPlayerData player : players) {
            int dx = player.position.getX() - chunk.x;
            int dz = player.position.getZ() - chunk.z;
            int distanceSquared = dx * dx + dz * dz;
            if (distanceSquared < minDistanceSquared) {
                minDistanceSquared = distanceSquared;
            }
        }
        return minDistanceSquared;
    }

    // TODO переместить в другой класс
    public static WorldImitation getWorldImitation(final Entity entity) {
        return getWorldImitation(entity.getEntityWorld());
    }

    public static WorldImitation getWorldImitation(final World actualWorld) {
        return getWorldImitation(actualWorld.provider.getDimension(), actualWorld);
    }

    public static WorldImitation getWorldImitation(final int dimension, final World actualWorld) {
        if (WORLD_SNAPSHOTS.containsKey(dimension)) {
            return WORLD_SNAPSHOTS.get(dimension);

        } else {

            if (!(actualWorld instanceof WorldServer)) {
                throw new IllegalStateException("'actualWorld' (" + actualWorld.toString() + ") is not a " + WorldServer.class.getSimpleName());
            }

            final WorldImitation worldImitation = new WorldImitation(dimension, (WorldServer) actualWorld);
            WORLD_SNAPSHOTS.put(dimension, worldImitation);
            return worldImitation;
        }
    }


}