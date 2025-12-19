package com.purplerupter.bacchanalianmobs.aaalib.cache.data.world;

import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedEntityData;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedPlayerData;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.world.main.ICustomWorldClass;
import com.purplerupter.bacchanalianmobs.aaalib.provider.world.ChunkDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.world.EBSDataProvider;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.world.main.LocalSnapshotRelatedData;
import com.purplerupter.bacchanalianmobs.aaalib.cache.manager.main.EnumUpdateFrequencyMode;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import net.minecraft.block.state.IBlockState;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.crash.ICrashReportDetail;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

import static com.purplerupter.bacchanalianmobs.aaalib.util.nbt.PlayerTag.getPersistent;

public class ChunkSnapshot extends LocalSnapshotRelatedData implements ICustomWorldClass, ChunkDataProvider {

//    private static final Logger LOGGER = LogManager.getLogger();
    public static final ExtendedBlockStorageSnapshot NULL_BLOCK_STORAGE = null;
    /**
     * Used to store block IDs, block MSBs, Sky-light maps, Block-light maps, and metadata. Each entry corresponds to a
     * logical segment of 16x16x16 blocks, stacked vertically.
     */
    private final ExtendedBlockStorageSnapshot[] storageArrays;
    /** Contains a 16x16 mapping on the X/Z plane of the biome ID to which each colum belongs. */
    private final byte[] blockBiomeArray;
//    private byte[] blockBiomeArray;
    /** Reference to the World object. */
    private final WorldImitation world;
    private final int[] heightMap;
//    private int[] heightMap;
    /** The x coordinate of the chunk. */
    public final int x;
    /** The z coordinate of the chunk. */
    public final int z;

    public ChunkSnapshot(final WorldImitation worldIn, final Chunk actualChunk) {
        this.storageArrays = new ExtendedBlockStorageSnapshot[16];
//        this.blockBiomeArray = new byte[256];
        this.world = worldIn;
        this.x = actualChunk.x;
        this.z = actualChunk.z;

        for (int verticalIndex = 0; verticalIndex < 16; ++verticalIndex) {
            final ExtendedBlockStorage actualStorage = actualChunk.getBlockStorageArray()[verticalIndex];

            if (actualStorage != Chunk.NULL_BLOCK_STORAGE) {
                this.storageArrays[verticalIndex] = new ExtendedBlockStorageSnapshot(actualStorage);
            }
        }

//        Arrays.fill(this.blockBiomeArray, (byte) - 1);
        this.blockBiomeArray = actualChunk.getBiomeArray();
        this.heightMap = actualChunk.getHeightMap();

        this.updateFrequency = EnumUpdateFrequencyMode.defaultModeForChunkSnapshot();
    }

    @Override
    public Class getOriginalClass() {
        return Chunk.class;
    }

    public static ChunkSnapshot getSnapshotFromChunk(
            final Chunk chunkIn, final WorldImitation worldImitation
    ) {
        return getSnapshotFromChunk(chunkIn, worldImitation, null);
    }

    public static ChunkSnapshot getSnapshotFromChunk(
            final Chunk chunkIn, final WorldImitation worldImitation,
            final @Nullable EntityLivingBase recursionEntity
    ) {
        return getSnapshotFromChunk(
                chunkIn, worldImitation,
                worldImitation.getActualWorld().getMinecraftServer().isCallingFromMinecraftThread(),
                recursionEntity
        );
    }

    /**
     * Полноценное преобразование реального Chunk в снимок,
     * с заполнением списков Entity (и игроков отдельно), присутствующих в реальном мире на месте этого чанка
     */
    public static ChunkSnapshot getSnapshotFromChunk(
            final Chunk chunkIn, final WorldImitation worldImitation,
            final boolean mainThread, final @Nullable EntityLivingBase recursionEntity
    ) {
        if (chunkIn == null) {
            System.err.println("Input chunk is null!");
            Crash.crashGameIfAllowed();
            return null;
        }

        final ChunkSnapshot snapshot = new ChunkSnapshot(worldImitation, chunkIn);

        MinecraftServer server = worldImitation.getActualWorld().getMinecraftServer();
        if (server == null) {
            System.err.println("Server is null!");
            Crash.crashGameIfAllowed();
            return snapshot;
        }

        /**
         * Add entities (cached) to this chunk
         */
        final Set<CachedEntityData> entities;
        final Set<CachedPlayerData> players = new HashSet<>();
        try {
            // Если хитбокс моба сразу в нескольких чанках - для него не будет создано несколько объектов кэша
            // TODO alreadyProcessedEntities нигде не заполняется, исправить!
            final Set<Integer> alreadyProcessedEntities = new HashSet<>();

            if (mainThread) {
                // Этот вызов происходит из основного потока - получение Entity напрямую
                entities = collectEntitiesInChunk(worldImitation.getActualWorld(), chunkIn, snapshot, players, alreadyProcessedEntities, worldImitation, recursionEntity);

            } else {
                // Из асинхронного потока (весь код, работающий внутри снимков) в основной серверный
                // Асинхронный поток будет заблокирован до получения результата!
                entities = getEntitiesForChunk(
                        server, worldImitation.getActualWorld(), chunkIn, snapshot, players, alreadyProcessedEntities, worldImitation, recursionEntity
                ).get();
            }

        } catch (ExecutionException | InterruptedException e) {
            throw new RuntimeException(e);
        }

        snapshot.addCachedEntityData(entities);
        worldImitation.addPlayersToList(players);

        return snapshot;
    }

    public ExtendedBlockStorageSnapshot[] getBlockStorageArray()
    {
        // TODO зачем замок???
//        synchronized (this.storageArrays) {
//            return this.storageArrays;
//        }
        return this.storageArrays;
    }

    public void updateChunkSnapshot(final Chunk original) {
        synchronized (this.heightMap) {
//            this.heightMap = original.getHeightMap();
            for (int index = 0; index < original.getHeightMap().length; index++) {
                this.heightMap[index] = original.getHeightMap()[index];
            }
        }
        synchronized (this.blockBiomeArray) {
//            this.blockBiomeArray = original.getBiomeArray();
            for (int index = 0; index < original.getBiomeArray().length; index++) {
                this.blockBiomeArray[index] = original.getBiomeArray()[index];
            }
        }
    }

    public void updateEntitiesInChunk(final Chunk original) {
//        final World originalWorld = original.getWorld();
//        for (final CachedEntityBaseData cachedEntity : this.entitiesByCollision) {
//
//        }
    }

    public void updateExtendedBlockStorage(final ExtendedBlockStorage storage, final int index) {
        if (storage != null) {
            synchronized (this.storageArrays) {
                this.storageArrays[index] = new ExtendedBlockStorageSnapshot(storage);
            }
        }
    }

    /**
     * Добавить в очередь основного потока задачу, получающую список EntityLivingBase для этого чанка
     */
    public static CompletableFuture<Set<CachedEntityData>> getEntitiesForChunk(
            final MinecraftServer server, final WorldServer worldServer, final Chunk chunk, final ChunkSnapshot chunkSnapshot,
            final Set<CachedPlayerData> players,
            final Set<Integer> alreadyProcessedEntities, final WorldImitation worldImitation,
            final @Nullable EntityLivingBase recursionEntity
    ) {
        CompletableFuture<Set<CachedEntityData>> future = new CompletableFuture<>();

        server.addScheduledTask(() -> {
            final Set<CachedEntityData> cachedEntities = collectEntitiesInChunk(worldServer, chunk, chunkSnapshot, players, alreadyProcessedEntities, worldImitation, recursionEntity);
            future.complete(cachedEntities);
        });

        return future;
    }

    // TODO дублирующиеся CachedEntityBaseData для мобов, стоящих на границе нескольких чанков
    public static Set<CachedEntityData> collectEntitiesInChunk(
            final World world, final Chunk chunk, final ChunkSnapshot chunkSnapshot, final Set<CachedPlayerData> players,
            final Set<Integer> alreadyProcessedEntities, final WorldImitation worldImitation,
            final @Nullable EntityLivingBase recursionEntity
    ) {
        final Set<CachedEntityData> cachedEntities = new HashSet<>();

        // Получить список сущностей из реального чанка.
        // По совпадению хитбоксов, а не по "официальному" зачислению в чанк.
        // То есть - если задет краешек, то всё ещё считается.
        final List<EntityLivingBase> entitiesInChunk = world.getEntitiesWithinAABB(
                EntityLivingBase.class,
                getChunkAABB(chunk)
        );

        for (final EntityLivingBase entity : entitiesInChunk) {

//            // TODO alreadyProcessedEntities нигде не заполняется, исправить!
////            if (alreadyProcessedEntities.contains(entity.getEntityId())) {
//            if (chunkSnapshot.getWorld().entityCacheAlreadyExist(entity)) { // TODO Этот метод слишком тяжёлый. Код ниже - быстрее и может его заменить
//                // Кэширующий объект для сущности уже был создан во время обработки другого чанка, где также есть её хитбокс.
//                // Использовать уже созданный объект, а не создавать новый.
//                CachedEntityBaseData existedCache = null;
//
//                final Set<ChunkPos> chunksWithHitbox = chunksWithEntityHitbox(entity);
//                for (final ChunkPos pos : chunksWithHitbox) {
//                    existedCache = worldImitation.chunkProvider.provideChunk(pos.x, pos.z).entitiesByCollision
//                            .stream().filter(e -> e.entityID == entity.getEntityId())
//                            .findFirst().orElse(null);
//                    if (existedCache != null)
//                        break;
//                }
//
//                if (existedCache == null) {
//                    System.err.println("Unexpected error! Entity " + entity.toString() + " already has a "
//                            + CachedEntityBaseData.class.getSimpleName() + " object, " + "but nearby chunksWithHitbox ("
////                            + chunksWithHitbox + ") do not contain this object. Set of duplicate entities: " + alreadyProcessedEntities + ".");
//                            + chunksWithHitbox + ") do not contain this object.");
//                    if (CommonConfig.debugCrashGame) {
//                        Crash.crashGame();
//                    }
//                    return null;
//                }
//
//                saveEntityCacheLink(entity, existedCache); // Создать или перезаписать
//
//                // Если это игрок - дополнительных действий не требуется, поскольку список игроков - это хранилище мира, а не чанка
//                cachedEntities.add(existedCache);
//
//                // Добавить все затронутые сущностью чанки во внутренний список
////                existedCache.addCollidedChunk(chunkSnapshot);
//                if (existedCache.getCollidedChunks().size() < chunksWithHitbox.size()) {
//                    // Если в снимке сущности нет списка затронутых чанков, или он слишком маленький - перезаписать его новым, актуальным
//                    final Set<ChunkSnapshot> chunkSnapshots = new HashSet<>();
//                    for (final ChunkPos pos : chunksWithHitbox) {
//                        chunkSnapshots.add(
//                                chunkSnapshot.getWorld().getChunk(pos.x, pos.z) // TODO рекурсивная загрузка новых чанков в 'getChunk()'. Или так не будет?
//                        );
//                    }
//                    existedCache.setCollidedChunks(chunkSnapshots);
//                }
//
//                continue;
//            }

            /*
            Попытка найти снимок этого моба в других чанках по его коллизии.
            Если моб находится в нескольких чанках - новый объект уже мог быть создан ранее для другого чанка.
             */
            CachedEntityData existedCache = null;

            final Set<ChunkPos> chunksWithHitbox = chunksWithEntityHitbox(entity);
            for (final ChunkPos pos : chunksWithHitbox) {
//                existedCache = worldImitation.chunkProvider.provideChunk(pos.x, pos.z).entitiesByCollision // TODO рекурсия и StackOverflow
                // Null если снимок чанка не существует в памяти (т.е. там никак не может быть уже существующего снимка Entity)
                final @Nullable ChunkSnapshot snapshotWithExistedCache = worldImitation.chunkProvider.provideChunk(pos.x, pos.z, entity);
                if (snapshotWithExistedCache != null) {
                    existedCache = snapshotWithExistedCache.entitiesByCollision
                            .stream().filter(e -> e.entityID == entity.getEntityId())
                            .findFirst().orElse(null);
                }
                if (existedCache != null)
                    break;
            }

//            // TODO remove debug
//            if (existedCache != null) {
//                System.out.println("Existed cache: " + existedCache);
//            } else {
//                System.out.println("Existed cache is null");
//            }

            if (existedCache != null) {
                saveEntityCacheLink(entity, existedCache); // Создать или перезаписать ссылку

                // Если это игрок - дополнительных действий не требуется, поскольку список игроков - это хранилище мира, а не чанка
                cachedEntities.add(existedCache);

                // TODO а нужно ли оно вообще?
//                // Добавить все затронутые сущностью чанки во внутренний список, если нужно
////                existedCache.addCollidedChunk(chunkSnapshot);
//                if (existedCache.getCollidedChunks().size() < chunksWithHitbox.size()) {
//                    // Если в снимке сущности пустой список затронутых чанков, или он слишком маленький - перезаписать его новым, актуальным
//                    final Set<ChunkSnapshot> chunkSnapshots = new HashSet<>();
//                    for (final ChunkPos pos : chunksWithHitbox) {
//                        chunkSnapshots.add(
////                                chunkSnapshot.getWorld().getChunk(pos.x, pos.z) // TODO рекурсивная загрузка новых чанков в 'getChunk()'. Или нет?
//                                chunkSnapshot.getWorld().
//                        );
//                    }
//                    existedCache.setCollidedChunks(chunkSnapshots);
//                }

                continue;
            }

            // Дополнительный снимок для игрока. Будет сохранён в список внутри WorldImitation.
            if (entity instanceof EntityPlayer) {
                final EntityPlayer player = (EntityPlayer) entity;
                if (player.isCreative() || player.isSpectator())
                    continue;
                players.add(new CachedPlayerData(player));
            }

            if (!(entity instanceof EntityPlayer) && EntityList.getKey(entity) == null) {
                // TODO Один пользователь рапортовал мне об этой проблеме. Почему такое в принципе может быть - загадка
                System.err.println("Error! " + ResourceLocation.class.getSimpleName() + "(\"entity key\") is null for this entity: ");
                System.err.println((entity == null ? "NULL" : entity.toString()));
                Crash.crashGameIfAllowed();
                continue;
            }

//            cachedEntities.add(new CachedEntityBaseData(entity));
            // TODO создание 'new CachedEntityData' приводит к ClassCastException при дальнейшей работе!
            //  Нужно использовать дочерние классы снимков для EntityLivingBase и EntityLiving!
//            final CachedEntityData cachedEntity = new CachedEntityData(entity);
            final CachedEntityData cachedEntity = CachedEntityData.createNewCache(entity);
            saveEntityCacheLink(entity, cachedEntity);
            cachedEntities.add(cachedEntity);
//            cachedEntity.addCollidedChunk(chunkSnapshot); // TODO только один этот чанк добавляется в список.
        }

        return cachedEntities;
    }

    private static void saveEntityCacheLink(final EntityLivingBase entity, final CachedEntityData cache) {
        // Сохранить сведения об объекте кэша этого моба в его NBT.
        // Потому что entityID - ненадёжен, а UUID - долгий (нужно перебирать всех сущностей в мире).
        // Так будет быстрее потом получать ссылку на кэш, имея Entity объект моба.
        if (entity instanceof EntityPlayer) {
//            getPersistent((EntityPlayer) entity).setInteger(CachedEntityData.LINK_TO_ENTITY_CACHE, cache.entityID);
            CachedEntityData.setTagLink(getPersistent((EntityPlayer) entity), cache.entityID);
        } else {
//            entity.getEntityData().setInteger(CachedEntityData.LINK_TO_ENTITY_CACHE, cache.entityID);
            CachedEntityData.setTagLink(entity, cache.entityID);
        }
    }

    private static Set<ChunkPos> chunksWithEntityHitbox(final EntityLivingBase entity) {
        final Set<ChunkPos> result = new HashSet<>();

        // Получаем AABB сущности
        AxisAlignedBB box = entity.getEntityBoundingBox();

        // Добавляем небольшой запас, учитывая MAX_ENTITY_RADIUS (в Minecraft это 2.0 по умолчанию)
        final int minChunkX = MathHelper.floor((box.minX - World.MAX_ENTITY_RADIUS) / 16.0);
        final int maxChunkX = MathHelper.floor((box.maxX + World.MAX_ENTITY_RADIUS) / 16.0);
        final int minChunkZ = MathHelper.floor((box.minZ - World.MAX_ENTITY_RADIUS) / 16.0);
        final int maxChunkZ = MathHelper.floor((box.maxZ + World.MAX_ENTITY_RADIUS) / 16.0);

        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                result.add(new ChunkPos(chunkX, chunkZ));
            }
        }

        return result;
    }


    public void addEntityToChunk(final CachedEntityData entityData) {
        synchronized (this.entitiesByCollision) {

            this.entitiesByCollision.add(entityData);

            // Сущности, которые полностью находятся в чанке, а не только частично (частью хитбокса)
            // TODO pointless?
            if (isEntityWithinTheChunk(entityData, this)) {
                this.entitiesByPosition.add(entityData);
            }

            // TODO сделать
//            // Заполнить списки для каждой вертикальной секции
//            // TODO pointless?
//            for (int sectionIndex = 0; sectionIndex < 16; sectionIndex++) {
//                if (this.storageArrays[sectionIndex] == null)
//                    continue;
//
//                this.storageArrays[sectionIndex].addEntitiesCollision(
//                        getSuitableEntitiesCollisionForSection(this.entitiesByCollision, sectionIndex)
//                );
//                this.storageArrays[sectionIndex].addEntitiesPosition(
//                        getSuitableEntitiesPositionForSection(this.entitiesByPosition, sectionIndex)
//                );
//            }

        }
    }

    public void addCachedEntityData(final Set<CachedEntityData> entities) {
        this.entitiesByCollision.addAll(entities);

        this.world.addEntityCache(entities);

//        // Добавить всех игроков в отдельное хранилище внутри WorldImitation
//        for (final CachedEntityBaseData entityData : entities) {
//            if (entityData instanceof CachedPlayerData) {
//                this.world.addPlayerToList((CachedPlayerData) entityData);
//            }
//        }

        // Сущности, которые полностью находятся в чанке, а не только частично (частью хитбокса)
        // TODO pointless?
        for (final CachedEntityData entityData : entities) {
            if (isEntityWithinTheChunk(entityData, this)) {
                this.entitiesByPosition.add(entityData);
            }
        }

        // Заполнить списки для каждой вертикальной секции
        // TODO pointless?
        for (int sectionIndex = 0; sectionIndex < 16; sectionIndex++) {
            if (this.storageArrays[sectionIndex] == null)
                continue;

            this.storageArrays[sectionIndex].addEntitiesCollision(
                    getSuitableEntitiesCollisionForSection(this.entitiesByCollision, sectionIndex)
            );
            this.storageArrays[sectionIndex].addEntitiesPosition(
                    getSuitableEntitiesPositionForSection(this.entitiesByPosition, sectionIndex)
            );
        }
    }

    public void removeDeadEntityCache(final CachedEntityData entityData) {
        this.removeFromCollisionSet(entityData);
        this.removeFromPositionSet(entityData);
    }

    public static boolean isEntityWithinTheChunk(final CachedEntityData entityData, final ChunkSnapshot chunk) {
        return isWithinCoordinate(entityData.position.getX(), chunk.x) && isWithinCoordinate(entityData.position.getZ(), chunk.z);
    }

    private static boolean isWithinCoordinate(final int entityCoordinate, final int chunkCoordinate) {
        return entityCoordinate >= chunkCoordinate * 16 && entityCoordinate <= (chunkCoordinate * 16) + 16;
    }

//    public static boolean isEntityCollideWithTheChunk(final CachedEntityBaseData entityData, final ChunkSnapshot chunk) {
//
//    }

    private static Set<CachedEntityData> getSuitableEntitiesCollisionForSection(final Set<CachedEntityData> entitiesIn, final int sectionIndex) {
        return entitiesIn.stream().filter(e ->
                getInsideSectionForEntity(e.getHitBox().maxY) == sectionIndex
                        || getInsideSectionForEntity(e.getHitBox().minY) == sectionIndex
        ).collect(Collectors.toSet());
    }

    private static Set<CachedEntityData> getSuitableEntitiesPositionForSection(final Set<CachedEntityData> entitiesIn, final int sectionIndex) {
        return entitiesIn.stream().filter(e ->
                getInsideSectionForEntity(e.position.getY()) == sectionIndex
        ).collect(Collectors.toSet());
    }

    private static int getInsideSectionForEntity(final int entityPosY) {
        return entityPosY >> 4;
    }

    private static int getInsideSectionForEntity(final double entityPosY) {
        return ((int) entityPosY) >> 4;
    }

    private static AxisAlignedBB getChunkAABB(final Chunk chunkIn) {
        return new AxisAlignedBB(
                chunkIn.x * 16, 0, chunkIn.z * 16,
                (chunkIn.x * 16) + 16, 255, (chunkIn.z * 16) + 16
        );
    }

    public IBlockState getBlockState(final BlockPos pos)
    {
        return this.getBlockState(pos.getX(), pos.getY(), pos.getZ());
    }

    public IBlockState getBlockState(final int x, final int y, final int z)
    {
        {
            try
            {
                if (y >= 0 && y >> 4 < this.storageArrays.length)
                {
                    final ExtendedBlockStorageSnapshot extendedblockstorage = this.storageArrays[y >> 4];

                    if (extendedblockstorage != NULL_BLOCK_STORAGE)
                    {
                        return extendedblockstorage.get(x & 15, y & 15, z & 15);
                    }
                }

                return Blocks.AIR.getDefaultState();
            }
            catch (Throwable throwable)
            {
                CrashReport crashreport = CrashReport.makeCrashReport(throwable, "Getting block state");
                CrashReportCategory crashreportcategory = crashreport.makeCategory("Block being got");
                crashreportcategory.addDetail("Location", new ICrashReportDetail<String>()
                {
                    public String call() throws Exception
                    {
                        return CrashReportCategory.getCoordinateInfo(x, y, z);
                    }
                });
                throw new ReportedException(crashreport);
            }
        }
    }

    public boolean isEmpty()
    {
        return false;
    }

    public Biome getBiome(BlockPos pos)
    {
//        int i = pos.getX() & 15;
//        int j = pos.getZ() & 15;
//        int k = this.blockBiomeArray[j << 4 | i] & 255;
//
//        if (k == 255)
//        {
//            // Forge: checking for client ensures that biomes are only generated on integrated server
//            // in singleplayer. Generating biomes on the client may corrupt the biome ID arrays on
//            // the server while they are being generated because IntCache can't be thread safe,
//            // so client and server may end up filling the same array.
//            // This is not necessary in 1.13 and newer versions.
////            Biome biome = world.isRemote ? Biomes.PLAINS : provider.getBiome(pos, Biomes.PLAINS);
//            Biome biome = provider.getBiome(pos, Biomes.PLAINS);
//            k = Biome.getIdForBiome(biome);
//            this.blockBiomeArray[j << 4 | i] = (byte)(k & 255);
//        }
//
//        Biome biome1 = Biome.getBiome(k);
//        return biome1 == null ? Biomes.PLAINS : biome1;

        final int index = (pos.getZ() & 15) * 16 + (pos.getX() & 15);

//        if (index > 255 || index < 0) {
//            System.err.printf("Invalid index: " + index);
//            if (CommonConfig.debugCrashGame) {
//                Crash.crashGame();
//            }
//            return null;
//        }

        final int biomeId = this.blockBiomeArray[index];
        return Biome.getBiome(biomeId);
    }

//    public <T extends Entity> void getEntitiesOfTypeWithinAABB(Class <? extends T > entityClass, AxisAlignedBB aabb, List<T> listToFill, Predicate<? super T > filter)
//    {
//        int i = MathHelper.floor((aabb.minY - World.MAX_ENTITY_RADIUS) / 16.0D);
//        int j = MathHelper.floor((aabb.maxY + World.MAX_ENTITY_RADIUS) / 16.0D);
//        i = MathHelper.clamp(i, 0, this.entitiesByCollision.size() - 1);
//        j = MathHelper.clamp(j, 0, this.entitiesByCollision.size() - 1);
//
//        for (int k = i; k <= j; ++k)
//        {
////            for (T t : this.entityLists[k].getByClass(entityClass))
////            {
////                if (t.getEntityBoundingBox().intersects(aabb) && (filter == null || filter.apply(t)))
////                {
////                    listToFill.add(t);
////                }
////            }
//            for (final CachedEntityBaseData entityData : this.storageArrays[k].entitiesByCollision) {
//                if (entityData.entityClass.isAssignableFrom(entityClass)) {
//
//                }
//            }
//        }
//    }

    public <T extends Entity> Set<CachedEntityData> getEntitiesOfTypeWithinAABB(Class <? extends T > entityClass, AxisAlignedBB aabb)
    {
        final Set<CachedEntityData> cachedEntities = new HashSet<>();

        int i = MathHelper.floor((aabb.minY - World.MAX_ENTITY_RADIUS) / 16.0D);
        int j = MathHelper.floor((aabb.maxY + World.MAX_ENTITY_RADIUS) / 16.0D);
        i = MathHelper.clamp(i, 0, this.storageArrays.length - 1);
        j = MathHelper.clamp(j, 0, this.storageArrays.length - 1);

        for (int k = i; k <= j; ++k)
        {
//            for (T t : this.entityLists[k].getByClass(entityClass))
//            {
//                if (t.getEntityBoundingBox().intersects(aabb) && (filter == null || filter.apply(t)))
//                {
//                    listToFill.add(t);
//                }
//            }
            for (final CachedEntityData entityData : this.storageArrays[k].entitiesByCollision) {

                if (entityData.entityClass.isAssignableFrom(entityClass)) {

                    if (entityData.getHitBox() != null) {
                        if (entityData.getHitBox().intersects(aabb)) {

                            cachedEntities.add(entityData);
                        }
                    }
                }

            }
        }

        return cachedEntities;
    }

    /**
     * Fills the given list of all entities that intersect within the given bounding box that aren't the passed entity.
     */
    public final Set<CachedEntityData> getEntitiesWithinAABBForEntity(@Nullable Entity entityIn, AxisAlignedBB aabb)
    {
        final Set<CachedEntityData> entities = new HashSet<>();

        int i = MathHelper.floor((aabb.minY - World.MAX_ENTITY_RADIUS) / 16.0D);
        int j = MathHelper.floor((aabb.maxY + World.MAX_ENTITY_RADIUS) / 16.0D);
        i = MathHelper.clamp(i, 0, this.storageArrays.length - 1);
        j = MathHelper.clamp(j, 0, this.storageArrays.length - 1);

        for (int k = i; k <= j; ++k)
        {
            if (!this.storageArrays[k].entitiesByCollision.isEmpty())
            {
                for (CachedEntityData entityData : this.storageArrays[k].entitiesByCollision)
                {
                    if (entityData.getHitBox() != null && entityData.getHitBox().intersects(aabb))
                    {
                        if (entityIn != null) {
                            if (entityData.uuid.equals(entityIn.getUniqueID())) {
                                continue;
                            }
                        }

                        entities.add(entityData);

//                        Entity[] aentity = entityData.getParts();
                        CachedEntityData[] aentity = entityData.getParts_Actual();

                        if (aentity != null)
                        {
                            for (CachedEntityData entity1 : aentity)
                            {
                                if (entity1.getHitBox() != null && entity1.getHitBox().intersects(aabb))
                                {
                                    if (entityData.uuid.equals(entity1.uuid)) {
                                        continue;
                                    }

                                    entities.add(entity1);
                                }
                            }
                        }
                    }
                }
            }
        }

        return entities;
    }

    public int getLightSubtracted(BlockPos pos, int amount)
    {
        int i = pos.getX() & 15;
        int j = pos.getY();
        int k = pos.getZ() & 15;
        ExtendedBlockStorageSnapshot extendedblockstorage = this.storageArrays[j >> 4];

        if (extendedblockstorage == NULL_BLOCK_STORAGE)
        {
            return this.world.hasSkyLight() && amount < EnumSkyBlock.SKY.defaultLightValue ? EnumSkyBlock.SKY.defaultLightValue - amount : 0;
        }
        else
        {
            int l = !this.world.hasSkyLight() ? 0 : extendedblockstorage.getSkyLight(i, j & 15, k);
            l = l - amount;
            int i1 = extendedblockstorage.getBlockLight(i, j & 15, k);

            if (i1 > l)
            {
                l = i1;
            }

            return l;
        }
    }

    /**
     * Returns the value in the height map at this x, z coordinate in the chunk
     */
    public int getHeightValue(int x, int z)
    {
        return this.heightMap[z << 4 | x];
    }

    public boolean canSeeSky(BlockPos pos)
    {
        int i = pos.getX() & 15;
        int j = pos.getY();
        int k = pos.getZ() & 15;
        return j >= this.heightMap[k << 4 | i];
    }

    public WorldImitation getWorld() {
        synchronized (this.world) {
            return this.world;
        }
    }


    public boolean updateRequired(final long currentTick) {
        return currentTick - this.getLastUpdateTime() >= EnumUpdateFrequencyMode.INTERVAL_PER_MODES.get(this.updateFrequency.getByteValue());
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof ChunkSnapshot)) return false;
        return this.x == ((ChunkSnapshot) obj).x && this.z == ((ChunkSnapshot) obj).z;
    }

    @Override
    public int hashCode() {
        return uniqueChunkNumber(this);
    }

//    public int uniqueChunkNumber() {
//        return uniqueChunkNumber(this);
//    }

    public static int uniqueChunkNumber(final ChunkSnapshot chunk) {
//        int result = chunk.x;
//        result = 31 * result + chunk.z;
//        return result;
//        return chunk.x * 1664525 ^ chunk.z;
        return uniqueChunkNumber(chunk.x, chunk.z);
    }

    public static int uniqueChunkNumber(final int x, final int z) {
        return x * 1664525 ^ z;
    }

    @Override
    public String toString() {
        // TODO skill issues
//        return String.format(
//                "{} in dimension {}. Pos by X: {}, Pos by Z: {}. Total entities: {}."
//                + this.getClass().getSimpleName(), this.world.dimension, this.x, this.z, this.entitiesByCollision.size()
//        );
        return "{" + this.getClass().getSimpleName() + "} in dimension {" + this.world.dimension + "}. " +
                "Pos by X: {" + this.x + "}, Pos by Z: {" + this.z + "}. " +
                "Total entities: { " + this.entitiesByCollision.size() + " }.";
    }

    @Override
    public EBSDataProvider[] getBlockStorageArray_Actual() {
        return this.getBlockStorageArray();
    }
}