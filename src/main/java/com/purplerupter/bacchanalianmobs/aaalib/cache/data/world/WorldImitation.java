package com.purplerupter.bacchanalianmobs.aaalib.cache.data.world;

import com.google.common.collect.Lists;
import com.purplerupter.bacchanalianmobs.BMobsConstants;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedEntityData;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedPlayerData;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.world.main.GlobalSnapshotRelatedData;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.world.main.ICustomWorldClass;
import com.purplerupter.bacchanalianmobs.aaalib.cache.manager.main.EnumUpdateFrequencyMode;
import com.purplerupter.bacchanalianmobs.aaalib.provider.world.WorldDataProvider;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import it.unimi.dsi.fastutil.bytes.Byte2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.crash.ICrashReportDetail;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Biomes;
import net.minecraft.init.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ReportedException;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.IChunkLoader;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import static net.minecraft.world.World.MAX_ENTITY_RADIUS;

/**
 * Заменяет World, предоставляя все необходимые методы и данные для чтения вне серверного потока.
 * (Почти) Все данные здесь - независимые копии, безопасные для асинхронного доступа.
 */
public class WorldImitation extends GlobalSnapshotRelatedData implements WorldDataProvider, ICustomWorldClass, IBlockAccess {

    public final int dimension;
    public final WorldServer actualWorld;

    public final ChunkSnapshotProvider chunkProvider;
    public final WorldProvider provider;
    public final CachedWorldBorder worldBorder;

    private final Set<CachedPlayerData> players = new HashSet<>();

    /** How much light is subtracted from full daylight */
    private int skylightSubtracted;

    private long worldTime = 0;
    private long totalTime = 0;
    public float prevRainingStrength = 0F;
    public float rainingStrength = 0F;
    public float prevThunderingStrength = 0F;
    public float thunderingStrength = 0F;

    // From WorldProvider
    private boolean hasSkyLight;
    private boolean nether;

    private int seaLevel = 63;

    public static boolean useCollisionEvent = false;

//    public final Map<Byte, Long> LAST_UPDATE_TIME_FOR_MODES = new HashMap<>();
//    public final Map<Byte, Integer> CHUNK_COUNT_WITH_EACH_UPDATE_MODE = new HashMap<>();
    public final Byte2IntOpenHashMap CHUNK_COUNT_WITH_EACH_UPDATE_MODE = new Byte2IntOpenHashMap();

//    private final Set<CachedEntityData> ALL_ENTITIES = new HashSet<>(); // Так же - монитор для ALL_ENTITY_IDS
    private final Int2ObjectOpenHashMap<CachedEntityData> ALL_ENTITIES = new Int2ObjectOpenHashMap<>();
    private final Object allEntitiesMonitor = new Object();
    private final IntOpenHashSet ALL_ENTITY_IDS = new IntOpenHashSet();
//    private final Object allEntityIDsMonitor = new Object();

    private void saveEntityDataToStorage(final CachedEntityData entityData) {
        this.ALL_ENTITIES.put(entityData.getEntityID(), entityData);
    }

    public WorldImitation(final int dimension, final WorldServer actualWorld) {
        this.dimension = dimension;
        this.actualWorld = actualWorld;

        this.chunkProvider = createChunkProvider();
        this.provider = actualWorld.provider;
        this.worldBorder = new CachedWorldBorder(actualWorld.getWorldBorder());

        this.hasSkyLight = actualWorld.provider.hasSkyLight();
        this.nether = actualWorld.provider.isNether();

        this.calculateInitialSkylight();
    }

    public WorldServer getActualWorld() {
        return this.actualWorld;
    }

    @Override
    public Class getOriginalClass() {
        return WorldServer.class;
    }


    public void updateWorldInfo(final World world) {
        this.updateWorldInfo(
                world.getWorldTime(), world.getTotalWorldTime(),
                world.prevRainingStrength, world.rainingStrength,
                world.prevThunderingStrength, world.thunderingStrength
        );
    }

    public void updateWorldInfo(
            final long currentWorldTime, final long currentTotalWorldTime,
            final float currentPrevRainingStrength, final float currentRainingStrength,
            final float currentPrevThunderingStrength, final float currentThunderingStrength
    ) {
        this.worldTime = currentWorldTime;
        this.totalTime = currentTotalWorldTime;
        this.prevRainingStrength = currentPrevRainingStrength;
        this.rainingStrength = currentRainingStrength;
        this.prevThunderingStrength = currentPrevThunderingStrength;
        this.thunderingStrength = currentThunderingStrength;
    }

    public ChunkSnapshotProvider getChunkProvider() {
        synchronized (this.chunkProvider) {
            return this.chunkProvider;
        }
    }

    public boolean isOutsideBuildHeight(BlockPos pos)
    {
        return pos.getY() < 0 || pos.getY() >= BMobsConstants.WORLD_HEIGHT;
    }

    public void addChunk(final Chunk chunkIn) {
        // Создание ChunkSnapshot, заполнение списков Entity и игроков, добавление в снимок мира
        final ChunkSnapshot snapshot = ChunkSnapshot.getSnapshotFromChunk(chunkIn, this);
        this.getChunkProvider().addChunk(snapshot);
    }

    public ChunkSnapshot getChunk(BlockPos pos)
    {
        return this.getChunk_Actual(pos.getX() >> 4, pos.getZ() >> 4);
    }

    /**
     * Gets the chunk at the specified location.
     */
    @Override
    public ChunkSnapshot getChunk_Actual(int chunkX, int chunkZ)
    {
        return this.chunkProvider.provideChunk(chunkX, chunkZ);
    }

    public Long2ObjectMap<ChunkSnapshot> getLoadedChunks() {
//        return this.chunkProvider.loadedChunks;
        synchronized (this.chunkProvider.loadedChunks) {
            return this.chunkProvider.loadedChunks;
        }
    }

//    public void addChunksToCache(final Set<ChunkSnapshot> chunksToAdd) {
//
//    }

    protected ChunkSnapshotProvider createChunkProvider() {
        IChunkLoader ichunkloader = null; // Кэш не может загружать новые чанки сам
        return new ChunkSnapshotProvider(this, ichunkloader, null);
    }

    // TODO добавить код для TileEntity
    @Nullable
    @Override
    public TileEntity getTileEntity(BlockPos pos) {
        // HUUUUUGE amount of spam in this 'sout'
//        System.err.println("[" + this.getClass().getSimpleName() + "] Unable to get tile entity on pos: " + pos + "! Tile entities are not thread-safe.");
        Crash.crashGameIfAllowed();
        return null;
    }

    // Client-side == useless here
    @SideOnly(Side.CLIENT)
    @Override
    public int getCombinedLight(BlockPos pos, int lightValue) {
        return Integer.MIN_VALUE;
    }

//    public IBlockState getBlockState(final BlockPos pos)
//    {
//        if (this.isOutsideBuildHeight(pos))
//        {
//            return Blocks.AIR.getDefaultState();
//        }
//        else
//        {
//            final ChunkSnapshot chunkSnapshot = this.getChunk(pos);
//            return chunkSnapshot.getBlockState(pos);
//        }
//    }

    public IBlockState getBlockState(final BlockPos pos)
    {
        try {
            if (this.isOutsideBuildHeight(pos))
            {
                return Blocks.AIR.getDefaultState();
            }
            else
            {
                final ChunkSnapshot chunkSnapshot = this.getChunk(pos);
                return chunkSnapshot.getBlockState(pos);
            }

            /*
            Доступ к чанкам, которые не загружены
            (скорее всего - потому что они немного дальше разрешенной дальности прорисовки).
            Тесты показали, что источник проблемы в моём кастомном PathNavigate, вероятно - потому что я не использую
            ChunkCache (ограниченный набор чанков по области), а даю World (WorldImitation) напрямую.
            Здесь я копирую оригинальное поведение ChunkCache:
            "Если координата вне диапазона -> вернуть пустышку (воздух)".
             */
        } catch (NullPointerException npe) {
            return Blocks.AIR.getDefaultState();
        }
    }

    @Override
    public boolean isAirBlock(final BlockPos pos) {
        return this.getBlockState(pos).getBlock().isAir(this.getBlockState(pos), this, pos);
    }

    @Override
    public Biome getBiome(final BlockPos pos)
    {
//        return this.provider.getBiomeForCoords(pos);
        return getBiomeForCoordsBody(pos);
    }

    @Override
    public int getStrongPower(BlockPos pos, EnumFacing direction) {
        return this.getBlockState(pos).getStrongPower(this, pos, direction);
    }

    public Biome getBiomeForCoordsBody(final BlockPos pos)
    {
        if (this.isBlockLoaded(pos))
        {
            ChunkSnapshot chunkSnapshot = this.getChunk(pos);

            try
            {
//                return chunkSnapshot.getBiome(pos, this.provider.getBiomeProvider());
                return chunkSnapshot.getBiome(pos);
            }
            catch (Throwable throwable)
            {
                CrashReport crashreport = CrashReport.makeCrashReport(throwable, "Getting biome");
                CrashReportCategory crashreportcategory = crashreport.makeCategory("Coordinates of biome request");
                crashreportcategory.addDetail("Location", new ICrashReportDetail<String>()
                {
                    public String call() throws Exception
                    {
                        return CrashReportCategory.getCoordinateInfo(pos);
                    }
                });
                throw new ReportedException(crashreport);
            }
        }
        else
        {
//            return this.provider.getBiomeProvider().getBiome(pos, Biomes.PLAINS);
            System.err.println("Attempt to get a biome for an unloaded chunk (pos: " + pos.toString() + "). Not possible when working with " + this.getClass().getSimpleName() + ".");
            if (CommonConfig.debugCrashGame) {
                Crash.crashGame();
                return null;
            }
            return Biomes.PLAINS;
        }
    }

    @Override
    public WorldType getWorldType() {
        return null;
    }

    /**
     * Determine if the given block is considered solid on the
     * specified side.  Used by placement logic.
     *
     * @param pos Block Position
     * @param side The Side in question
     * @return True if the side is solid
     */
    public boolean isSideSolid(BlockPos pos, EnumFacing side)
    {
        return isSideSolid(pos, side, false);
    }

    /**
     * Determine if the given block is considered solid on the
     * specified side.  Used by placement logic.
     *
     * @param pos Block Position
     * @param side The Side in question
     * @param _default The default to return if the block doesn't exist.
     * @return True if the side is solid
     */
    @Override
    public boolean isSideSolid(BlockPos pos, EnumFacing side, boolean _default)
    {
        if (!this.isValid(pos)) return _default;

        ChunkSnapshot chunkSnapshot = getChunk(pos);
        if (chunkSnapshot == null || chunkSnapshot.isEmpty()) return _default;
        return getBlockState(pos).isSideSolid(this, pos, side);
    }

    /**
     * Check if the given BlockPos has valid coordinates
     */
    public boolean isValid(BlockPos pos)
    {
        return !this.isOutsideBuildHeight(pos) && pos.getX() >= -30000000 && pos.getZ() >= -30000000 && pos.getX() < 30000000 && pos.getZ() < 30000000;
    }

//    @Override
//    public boolean collidesWithAnyBlock(AxisAlignedBB bbox)
//    {
//        return this.getCollisionBoxes(null, bbox, true, Lists.newArrayList());
//    }

    /**
     * Gets all <strong>block</strong> collision boxes in the given area. Also gets a world border collision box. Does
     * not get entity collision boxes.
     *
     * @return true if any box intersects (i.e. resultList is not empty)
     *
     * @param entityIn The entity to check with. Used for the world border and {@link
     * IBlockState#addCollisionBoxToList}. May be null, in which case the world border is skipped.
     * @param aabb The area to search
     * @param outList A list to store the intersecting AABBs.
     */
    private boolean getCollisionBoxes(@Nullable CachedEntityData entityIn, AxisAlignedBB aabb, boolean p_191504_3_, @Nullable List<AxisAlignedBB> outList)
    {
        int i = MathHelper.floor(aabb.minX) - 1;
        int j = MathHelper.ceil(aabb.maxX) + 1;
        int k = MathHelper.floor(aabb.minY) - 1;
        int l = MathHelper.ceil(aabb.maxY) + 1;
        int i1 = MathHelper.floor(aabb.minZ) - 1;
        int j1 = MathHelper.ceil(aabb.maxZ) + 1;
        CachedWorldBorder cachedWorldBorder = this.getWorldBorder();
        boolean flag = entityIn != null && entityIn.isOutsideBorder_Actual();
        boolean flag1 = entityIn != null && this.isInsideWorldBorder(entityIn);
        IBlockState iblockstate = Blocks.STONE.getDefaultState();
        BlockPos.PooledMutableBlockPos blockpos$pooledmutableblockpos = BlockPos.PooledMutableBlockPos.retain(); // TODO заменить на AnotherPooledMutableBlockPos?

        final Entity actualEntity;
        if (entityIn != null) {
             actualEntity = this.getActualWorld().getEntityFromUuid(entityIn.uuid);
        } else {
            actualEntity = null;
        }

        /**
         * Use Forge event if this is the main thread
         */
        if (p_191504_3_) {
            if (this.getActualWorld().isCallingFromMinecraftThread()) {
                // В главном потоке — вызываем сразу (иначе дедлок)
                if (!net.minecraftforge.event.ForgeEventFactory.gatherCollisionBoxes(this.getActualWorld(), actualEntity, aabb, outList)) {
                    return true;
                }
            }
        }

        /**
         * Sync with the main thread to use Forge event (if allowed)
         */
        if (useCollisionEvent && p_191504_3_) {
            if (collisionEvent(actualEntity, aabb, outList)) {
                return true;
            }
        }

        try
        {
            for (int k1 = i; k1 < j; ++k1)
            {
                for (int l1 = i1; l1 < j1; ++l1)
                {
                    boolean flag2 = k1 == i || k1 == j - 1;
                    boolean flag3 = l1 == i1 || l1 == j1 - 1;

                    if ((!flag2 || !flag3) && this.isBlockLoaded(blockpos$pooledmutableblockpos.setPos(k1, 64, l1)))
                    {
                        for (int i2 = k; i2 < l; ++i2)
                        {
                            if (!flag2 && !flag3 || i2 != l - 1)
                            {
                                if (p_191504_3_)
                                {
                                    if (k1 < -30000000 || k1 >= 30000000 || l1 < -30000000 || l1 >= 30000000)
                                    {
                                        boolean lvt_21_2_ = true;
                                        return lvt_21_2_;
                                    }
                                }
                                else if (entityIn != null && flag == flag1)
                                {
                                    entityIn.setOutsideBorder(!flag1);
                                }

                                blockpos$pooledmutableblockpos.setPos(k1, i2, l1);
                                IBlockState iblockstate1;

                                if (!p_191504_3_ && !cachedWorldBorder.contains(blockpos$pooledmutableblockpos) && flag1)
                                {
                                    iblockstate1 = iblockstate;
                                }
                                else
                                {
                                    iblockstate1 = this.getBlockState(blockpos$pooledmutableblockpos);
                                }

//                                iblockstate1.addCollisionBoxToList(this, blockpos$pooledmutableblockpos, aabb, outList, entityIn, false);
//                                iblockstate1.getBlock().addCollisionBoxToList(blockpos$pooledmutableblockpos, aabb, outList, iblockstate1.getCollisionBoundingBox(this, blockpos$pooledmutableblockpos));
                                addCollisionBoxToList(iblockstate1, blockpos$pooledmutableblockpos, aabb, outList);

                                if (useCollisionEvent) {
//                                    if (p_191504_3_ && !net.minecraftforge.event.ForgeEventFactory.gatherCollisionBoxes(this, entityIn, aabb, outList))
                                    if (p_191504_3_ && collisionEvent(actualEntity, aabb, outList))
                                    {
                                        boolean flag5 = true;
                                        return flag5;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        finally
        {
            blockpos$pooledmutableblockpos.release();
        }

        return !outList.isEmpty();
    }

    /**
     * Обходной путь, чтобы передать в метод addCollisionBoxToList() параметр класса IBlockAccess, коим является кэшированный мир,
     * вместо реального World, который там и не нужен
     */
    @Override
    public void addCollisionBoxToList(final IBlockState state, final BlockPos pos, final AxisAlignedBB aabb, final List<AxisAlignedBB> collidingBoxes) {
//        state.getBlock().addCollisionBoxToList(pos, aabb, collidingBoxes, state.getCollisionBoundingBox(this, pos));
        Block.addCollisionBoxToList(pos, aabb, collidingBoxes, state.getCollisionBoundingBox(this, pos));
    }

    private boolean collisionEvent(@Nullable Entity entityIn, AxisAlignedBB aabb, @Nullable List<AxisAlignedBB> outList) {
        CompletableFuture<Boolean> eventResult = new CompletableFuture<>();

        MinecraftServer server = this.getActualWorld().getMinecraftServer();
        server.addScheduledTask(() -> {
            eventResult.complete(!net.minecraftforge.event.ForgeEventFactory.gatherCollisionBoxes(this.getActualWorld(), entityIn, aabb, outList));
        });

        try {
//            if (eventResult.get().booleanValue()) {
//                return true;
//            }
            return eventResult.get().booleanValue();

        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public CachedWorldBorder getWorldBorder() {
        return this.worldBorder;
    }

    public boolean isInsideWorldBorder(CachedEntityData entityToCheck)
    {
        double d0 = this.worldBorder.minX();
        double d1 = this.worldBorder.minZ();
        double d2 = this.worldBorder.maxX();
        double d3 = this.worldBorder.maxZ();

        if (entityToCheck.isOutsideBorder_Actual())
        {
            ++d0;
            ++d1;
            --d2;
            --d3;
        }
        else
        {
            --d0;
            --d1;
            ++d2;
            ++d3;
        }

        return entityToCheck.positionExact.x > d0 && entityToCheck.positionExact.x < d2 && entityToCheck.positionExact.z > d1 && entityToCheck.positionExact.z < d3;
    }

    public boolean isBlockLoaded(BlockPos pos)
    {
        return this.isBlockLoaded(pos, true);
    }

    public boolean isBlockLoaded(BlockPos pos, boolean allowEmpty)
    {
        return this.isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4, allowEmpty);
    }

    protected boolean isChunkLoaded(int x, int z, boolean allowEmpty)
    {
        return this.chunkProvider.chunkExists(x, z);
    }

//    public <T extends Entity> List<T> getEntitiesWithinAABB(Class <? extends T > clazz, AxisAlignedBB aabb, @Nullable Predicate<? super T > filter)
//    {
//        List<T> list = Lists.<T>newArrayList();
//
//        final Set<CachedEntityBaseData> cachedEntities = getCachedEntitiesWithinAABB(clazz, aabb);
//        for (final CachedEntityBaseData entityData : cachedEntities) {
//
//        }
//
//        return list;
//    }

    public <T extends Entity> Set<CachedEntityData> getEntitiesWithinAABB(Class<? extends T> entityClass, AxisAlignedBB aabb) {
        final Set<CachedEntityData> cachedEntities = new HashSet<>();

        int j2 = MathHelper.floor((aabb.minX - MAX_ENTITY_RADIUS) / 16.0D);
        int k2 = MathHelper.ceil((aabb.maxX + MAX_ENTITY_RADIUS) / 16.0D);
        int l2 = MathHelper.floor((aabb.minZ - MAX_ENTITY_RADIUS) / 16.0D);
        int i3 = MathHelper.ceil((aabb.maxZ + MAX_ENTITY_RADIUS) / 16.0D);

        for (int j3 = j2; j3 < k2; ++j3)
        {
            for (int k3 = l2; k3 < i3; ++k3)
            {
                if (this.isChunkLoaded(j3, k3, true))
                {
                    cachedEntities.addAll(this.getChunk_Actual(j3, k3).getEntitiesOfTypeWithinAABB(entityClass, aabb));
                }
            }
        }

        return cachedEntities;
    }

    public Set<CachedEntityData> getEntitiesWithinAABBExcludingEntity(@Nullable Entity entityIn, AxisAlignedBB bb)
    {
        final Set<CachedEntityData> entities = new HashSet<>();

        int j2 = MathHelper.floor((bb.minX - MAX_ENTITY_RADIUS) / 16.0D);
        int k2 = MathHelper.floor((bb.maxX + MAX_ENTITY_RADIUS) / 16.0D);
        int l2 = MathHelper.floor((bb.minZ - MAX_ENTITY_RADIUS) / 16.0D);
        int i3 = MathHelper.floor((bb.maxZ + MAX_ENTITY_RADIUS) / 16.0D);

        for (int j3 = j2; j3 <= k2; ++j3)
        {
            for (int k3 = l2; k3 <= i3; ++k3)
            {
                if (this.isChunkLoaded(j3, k3, true))
                {
                    entities.addAll(this.getChunk_Actual(j3, k3).getEntitiesWithinAABBForEntity(entityIn, bb));
                }
            }
        }

        return entities;
    }

    /**
     * Performs a raycast against all blocks in the world. Args : Vec1, Vec2, stopOnLiquid,
     * ignoreBlockWithoutBoundingBox, returnLastUncollidableBlock
     */
    @Nullable
    public RayTraceResult rayTraceBlocks(Vec3d vec31, Vec3d vec32, boolean stopOnLiquid, boolean ignoreBlockWithoutBoundingBox, boolean returnLastUncollidableBlock)
    {
        if (!Double.isNaN(vec31.x) && !Double.isNaN(vec31.y) && !Double.isNaN(vec31.z))
        {
            if (!Double.isNaN(vec32.x) && !Double.isNaN(vec32.y) && !Double.isNaN(vec32.z))
            {
                int i = MathHelper.floor(vec32.x);
                int j = MathHelper.floor(vec32.y);
                int k = MathHelper.floor(vec32.z);
                int l = MathHelper.floor(vec31.x);
                int i1 = MathHelper.floor(vec31.y);
                int j1 = MathHelper.floor(vec31.z);
                BlockPos blockpos = new BlockPos(l, i1, j1);
                IBlockState iblockstate = this.getBlockState(blockpos);
                Block block = iblockstate.getBlock();

                if ((!ignoreBlockWithoutBoundingBox || iblockstate.getCollisionBoundingBox(this, blockpos) != Block.NULL_AABB) && block.canCollideCheck(iblockstate, stopOnLiquid))
                {
//                    RayTraceResult raytraceresult = iblockstate.collisionRayTrace(this, blockpos, vec31, vec32);
                    RayTraceResult raytraceresult = this.collisionRayTrace(iblockstate, this, blockpos, vec31, vec32);

                    if (raytraceresult != null)
                    {
                        return raytraceresult;
                    }
                }

                RayTraceResult raytraceresult2 = null;
                int k1 = 200;

                while (k1-- >= 0)
                {
                    if (Double.isNaN(vec31.x) || Double.isNaN(vec31.y) || Double.isNaN(vec31.z))
                    {
                        return null;
                    }

                    if (l == i && i1 == j && j1 == k)
                    {
                        return returnLastUncollidableBlock ? raytraceresult2 : null;
                    }

                    boolean flag2 = true;
                    boolean flag = true;
                    boolean flag1 = true;
                    double d0 = 999.0D;
                    double d1 = 999.0D;
                    double d2 = 999.0D;

                    if (i > l)
                    {
                        d0 = (double)l + 1.0D;
                    }
                    else if (i < l)
                    {
                        d0 = (double)l + 0.0D;
                    }
                    else
                    {
                        flag2 = false;
                    }

                    if (j > i1)
                    {
                        d1 = (double)i1 + 1.0D;
                    }
                    else if (j < i1)
                    {
                        d1 = (double)i1 + 0.0D;
                    }
                    else
                    {
                        flag = false;
                    }

                    if (k > j1)
                    {
                        d2 = (double)j1 + 1.0D;
                    }
                    else if (k < j1)
                    {
                        d2 = (double)j1 + 0.0D;
                    }
                    else
                    {
                        flag1 = false;
                    }

                    double d3 = 999.0D;
                    double d4 = 999.0D;
                    double d5 = 999.0D;
                    double d6 = vec32.x - vec31.x;
                    double d7 = vec32.y - vec31.y;
                    double d8 = vec32.z - vec31.z;

                    if (flag2)
                    {
                        d3 = (d0 - vec31.x) / d6;
                    }

                    if (flag)
                    {
                        d4 = (d1 - vec31.y) / d7;
                    }

                    if (flag1)
                    {
                        d5 = (d2 - vec31.z) / d8;
                    }

                    if (d3 == -0.0D)
                    {
                        d3 = -1.0E-4D;
                    }

                    if (d4 == -0.0D)
                    {
                        d4 = -1.0E-4D;
                    }

                    if (d5 == -0.0D)
                    {
                        d5 = -1.0E-4D;
                    }

                    EnumFacing enumfacing;

                    if (d3 < d4 && d3 < d5)
                    {
                        enumfacing = i > l ? EnumFacing.WEST : EnumFacing.EAST;
                        vec31 = new Vec3d(d0, vec31.y + d7 * d3, vec31.z + d8 * d3);
                    }
                    else if (d4 < d5)
                    {
                        enumfacing = j > i1 ? EnumFacing.DOWN : EnumFacing.UP;
                        vec31 = new Vec3d(vec31.x + d6 * d4, d1, vec31.z + d8 * d4);
                    }
                    else
                    {
                        enumfacing = k > j1 ? EnumFacing.NORTH : EnumFacing.SOUTH;
                        vec31 = new Vec3d(vec31.x + d6 * d5, vec31.y + d7 * d5, d2);
                    }

                    l = MathHelper.floor(vec31.x) - (enumfacing == EnumFacing.EAST ? 1 : 0);
                    i1 = MathHelper.floor(vec31.y) - (enumfacing == EnumFacing.UP ? 1 : 0);
                    j1 = MathHelper.floor(vec31.z) - (enumfacing == EnumFacing.SOUTH ? 1 : 0);
                    blockpos = new BlockPos(l, i1, j1);
                    IBlockState iblockstate1 = this.getBlockState(blockpos);
                    Block block1 = iblockstate1.getBlock();

                    if (!ignoreBlockWithoutBoundingBox || iblockstate1.getMaterial() == Material.PORTAL || iblockstate1.getCollisionBoundingBox(this, blockpos) != Block.NULL_AABB)
                    {
                        if (block1.canCollideCheck(iblockstate1, stopOnLiquid))
                        {
//                            RayTraceResult raytraceresult1 = iblockstate1.collisionRayTrace(this, blockpos, vec31, vec32);
                            RayTraceResult raytraceresult1 = this.collisionRayTrace(iblockstate1, this, blockpos, vec31, vec32);

                            if (raytraceresult1 != null)
                            {
                                return raytraceresult1;
                            }
                        }
                        else
                        {
                            raytraceresult2 = new RayTraceResult(RayTraceResult.Type.MISS, vec31, enumfacing, blockpos);
                        }
                    }
                }

                return returnLastUncollidableBlock ? raytraceresult2 : null;
            }
            else
            {
                return null;
            }
        }
        else
        {
            return null;
        }
    }

    /**
     * Обходной путь, чтобы передавать WorldImitation как IBlockAccess, вместо World, который здесь избыточен
     */
    private RayTraceResult collisionRayTrace(final IBlockState state, final IBlockAccess blockAccess, final BlockPos pos, final Vec3d vec3d1, final Vec3d vec3d2) {
        return state.getBlock().rayTrace(pos, vec3d1, vec3d2, state.getBoundingBox(blockAccess, pos));
    }

    public void setSkylightSubtracted(int newSkylightSubtracted)
    {
        this.skylightSubtracted = newSkylightSubtracted;
    }

    /**
     * Called on construction of the World class to setup the initial skylight values
     */
    public void calculateInitialSkylight()
    {
        int j2 = this.calculateSkylightSubtracted(1.0F);

        if (j2 != this.skylightSubtracted)
        {
            this.skylightSubtracted = j2;
        }
    }

    /**
     * Returns the amount of skylight subtracted for the current time
     */
    public int calculateSkylightSubtracted(float partialTicks)
    {
//        float f = provider.getSunBrightnessFactor(partialTicks);
        float f = this.getSunBrightnessFactor(partialTicks);
        f = 1 - f;
        return (int)(f * 11);
    }

    public float getSunBrightnessFactor(float partialTicks)
    {
        float f = this.getCelestialAngle(partialTicks);
        float f1 = 1.0F - (MathHelper.cos(f * ((float)Math.PI * 2F)) * 2.0F + 0.5F);
        f1 = MathHelper.clamp(f1, 0.0F, 1.0F);
        f1 = 1.0F - f1;
        f1 = (float)((double)f1 * (1.0D - (double)(this.getRainStrength(partialTicks) * 5.0F) / 16.0D));
        f1 = (float)((double)f1 * (1.0D - (double)(this.getThunderStrength(partialTicks) * 5.0F) / 16.0D));
        return f1;
    }

    /**
     * calls calculateCelestialAngle
     */
    // Работа только с числами - значит это полностью потокобезопасный вызов WorldProvider
    public float getCelestialAngle(float partialTicks)
    {
        return this.provider.calculateCelestialAngle(this.getWorldTime(), partialTicks);
    }

    public long getWorldTime()
    {
        return this.worldTime;
    }

    public long getTotalWorldTime()
    {
        return this.totalTime;
    }

    /**
     * Returns rain strength.
     */
    public float getRainStrength(float delta)
    {
        return this.prevRainingStrength + (this.rainingStrength - this.prevRainingStrength) * delta;
    }

    public float getThunderStrength(float delta)
    {
        return (this.prevThunderingStrength + (this.thunderingStrength - this.prevThunderingStrength) * delta) * this.getRainStrength(delta);
    }

    public int getLightFromNeighbors(BlockPos pos)
    {
        return this.getLight(pos, true);
    }

    public int getLight(BlockPos pos, boolean checkNeighbors)
    {
        if (pos.getX() >= -30000000 && pos.getZ() >= -30000000 && pos.getX() < 30000000 && pos.getZ() < 30000000)
        {
            if (checkNeighbors && this.getBlockState(pos).useNeighborBrightness())
            {
                int i1 = this.getLight(pos.up(), false);
                int i = this.getLight(pos.east(), false);
                int j = this.getLight(pos.west(), false);
                int k = this.getLight(pos.south(), false);
                int l = this.getLight(pos.north(), false);

                if (i > i1)
                {
                    i1 = i;
                }

                if (j > i1)
                {
                    i1 = j;
                }

                if (k > i1)
                {
                    i1 = k;
                }

                if (l > i1)
                {
                    i1 = l;
                }

                return i1;
            }
            else if (pos.getY() < 0)
            {
                return 0;
            }
            else
            {
                if (pos.getY() >= 256)
                {
                    pos = new BlockPos(pos.getX(), 255, pos.getZ());
                }

                ChunkSnapshot chunkSnapshot = this.getChunk(pos);
                return chunkSnapshot.getLightSubtracted(pos, this.skylightSubtracted);
            }
        }
        else
        {
            return 15;
        }
    }

    public boolean hasSkyLight() {
        return this.hasSkyLight;
    }

//    /**
//     * Returns the position at this x, z coordinate in the chunk with y set to the value from the height map.
//     */
//    public BlockPos getHeight(BlockPos pos)
//    {
//        return new BlockPos(pos.getX(), this.getHeight(pos.getX(), pos.getZ()), pos.getZ());
//    }

    /**
     * Returns, from the height map, the height of the highest block at this x and z coordinate.
     */
    @Override
    public int getHeight_Actual(int x, int z)
    {
        int i;

        if (x >= -30000000 && z >= -30000000 && x < 30000000 && z < 30000000)
        {
            if (this.isChunkLoaded(x >> 4, z >> 4, true))
            {
                i = this.getChunk_Actual(x >> 4, z >> 4).getHeightValue(x & 15, z & 15);
            }
            else
            {
                i = 0;
            }
        }
        else
        {
            i = this.getSeaLevel() + 1;
        }

        return i;
    }

    /**
     * Returns maximum world height.
     */
    @Override
    public int getHeight_Actual()
    {
//        return 256;
        return this.provider.getHeight();
    }

    /**
     * Returns current world height.
     */
    public int getActualHeight()
    {
//        return this.provider.getActualHeight();
        return this.nether ? 128 : 256;
    }

    public int getSeaLevel()
    {
        return this.seaLevel;
    }

    public boolean canSeeSky(BlockPos pos)
    {
        return this.getChunk(pos).canSeeSky(pos);
    }

    public Set<CachedPlayerData> getPlayers() {
//        final Set<CachedPlayerData> cachedPlayers = new HashSet<>();
//
//        for (final ChunkSnapshot chunkSnapshot : getLoadedChunks().values()) {
//            for (final CachedEntityBaseData entityData : chunkSnapshot.entitiesByCollision) {
//
//                if (entityData instanceof CachedPlayerData) {
//                    cachedPlayers.add((CachedPlayerData) entityData);
//                }
//
//            }
//        }
//
//        return cachedPlayers;

//        return this.players;
        synchronized (this.players) {
            return this.players;
        }
    }

    public void addPlayerToList(final CachedPlayerData playerData) {
//        this.players.add(playerData);
        synchronized (this.players) {
            this.players.add(playerData);
        }
    }

    public void addPlayersToList(final Set<CachedPlayerData> players) {
//        this.players.addAll(players);
        synchronized (this.players) {
            this.players.addAll(players);
        }
    }

    @Nullable
    public CachedPlayerData getPlayerByUsername(final String name) {
        return getPlayers().stream().filter(
                e -> e.name.equals(name)
        ).findFirst().orElse(null);
    }

    public CachedEntityData getEntityCacheOrCreate(final Entity entityIn) {
        final CachedEntityData storedData = getEntityByID(entityIn.getEntityId());

        if (storedData != null) {
//            // TODO remove debug
//            System.out.println("Entity cache: " + storedData.toString());
            return storedData;

        } else {
            // Загрузить чанк с диска, попробовать получить сущность снова
            final ChunkSnapshot entityChunk = this.getChunk_Actual(
                    ((int) Math.ceil(entityIn.posX)) >> 4,
                    ((int) Math.ceil(entityIn.posZ)) >> 4
            );

            final CachedEntityData newStoredData = getEntityByID(entityIn.getEntityId()); // Возможно - сущность будет получена благодаря ранее загруженному чанку. Но не факт.
            if (newStoredData != null) {
//                // TODO remove debug
//                System.out.println("Entity cache: " + newStoredData.toString());
                return newStoredData;

            } else {
                // Ложная тревога. Здесь реальный кейс: метод вызывается моментально после того как в мире появляется новая сущность.
                // Сущность ещё не успела кэшироваться, значит, в кэше мира её снимок не числится.
                // Да, выше по коду был загружен чанк. Однако: если чанк уже был в списке загруженных, и сущность появилась в нём,
                // то метод не пересоздаст снимок чанка заново, снимок сущности не будет создан

                // TODO ненужная проверка
                boolean sadCase = true;
                for (final CachedEntityData entity : entityChunk.entitiesByCollision) {
                    if (entity.entityID == entityIn.getEntityId()) {
                        sadCase = false;
                        break;
                    }
                }
                if (sadCase) {
//                    final CachedEntityData newEntityCache = new CachedEntityData(entityIn); // TODO ClassCastException
                    final CachedEntityData newEntityCache = CachedEntityData.createNewCache(entityIn);
//                    entityChunk.addEntityToChunk(newEntityCache);
                    processNewEntityCache(entityIn, newEntityCache, entityChunk);
//                    // TODO remove debug
//                    System.out.println("Entity cache: " + newEntityCache.toString());
                    return newEntityCache;
                }

                System.err.println("Unable to get existed entity cache. This is unexpected behavior! Please contact the developer.");
                Crash.crashGameIfAllowed();
//                // TODO remove debug
//                System.out.println("Entity cache: " + null);
                return null;
            }
        }
    }


    @Nullable
    public CachedEntityData getEntityByID(final int targetID) {
//        synchronized (this.ALL_ENTITIES) {
        synchronized (this.allEntitiesMonitor) {
//            for (final CachedEntityData entityData : this.ALL_ENTITIES) {
//                if (entityData.entityID == targetID) {
//                    return entityData;
//                }
//            }
            return this.ALL_ENTITIES.get(targetID);
        }

//        if (debug) { System.err.println("Unable to find " + CachedEntityData.class.getSimpleName()
//                + " object for entity with ID " + targetID); }
//
//        return null;
    }

//    public boolean entityCacheAlreadyExist(final Entity entityIn) {
//        if (entityIn.getEntityData().hasKey(CachedEntityBaseData.LINK_TO_ENTITY_CACHE)) {
//
//            return this.getEntityByID(
//                    entityIn.getEntityData().getInteger(CachedEntityBaseData.LINK_TO_ENTITY_CACHE)
//            ) != null;
//
//        } else {
//            return false;
//        }
//    }

//    @Nullable
//    public CachedEntityBaseData getCachedDataForEntity(final EntityLivingBase entity) {
//        // TODO это не до конца верная реализация. Нужно добавлять CachedEntityBaseData так же и в WorldImitation, а не только в подходящие чанки! Так поиск будет быстрее.
//
//        final int cacheID = entity.getEntityData().getInteger(CachedEntityBaseData.LINK_TO_ENTITY_CACHE);
//        CachedEntityBaseData entityData;
//
//        for (final ChunkSnapshot chunkSnapshot : getLoadedChunks().values()) {
//
//            entityData = chunkSnapshot.entitiesByCollision.stream().filter(
//                    e -> e.entityID == cacheID
//            ).findFirst().orElse(null);
//
//            if (entityData != null) {
//                return entityData;
//            }
//        }
//
//        return null;
//    }

    @Nullable
    public CachedEntityData getCachedDataForEntity(final EntityLivingBase entity) {
        final int entityId = entity.getEntityId();
//        synchronized (this.ALL_ENTITIES) {
//            for (final CachedEntityData entityData : this.ALL_ENTITIES) {
//                if (entityData.entityID == entityId) {
//                    return entityData;
//                }
//            }
//        }
        return getEntityByID(entityId);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof WorldImitation)) return false;
        return dimension == ((WorldImitation) obj).dimension;
    }

    @Override
    public int hashCode() {
        return worldImitationHash(dimension);
    }

    public static int worldImitationHash(final int dimension) {
        return 11_000 + dimension;
    }

    @Override
    public String toString() {
        return String.format(
                "{} for dimension {}. Total chunks: {}, total entities: {}, total players: {}"
//                + this.getClass().getSimpleName(), this.dimension, this.chunkProvider.loadedChunks.size(),
                + this.getClass().getSimpleName(), this.dimension, this.chunkProvider.syncGetSize(),
//                Integer.MIN_VALUE, this.players.size()
                Integer.MIN_VALUE, syncGetPlayersCount() // TODO total entities count
        );
    }

    private int syncGetPlayersCount() {
        synchronized (this.players) {
            return this.players.size();
        }
    }

    @Nullable
    public CachedPlayerData getNearestPlayerForChunk(final Chunk chunkIn) {
        return getNearestPlayerForChunk(chunkIn.x, chunkIn.z);
    }

    // null при первой загрузке мира, когда чанки загружаются раньше любого игрока
    @Nullable
    public CachedPlayerData getNearestPlayerForChunk(final int chunkX, final int chunkZ) {
        CachedPlayerData nearest = null;
        int minDistanceTotal = Integer.MAX_VALUE;

        for (final CachedPlayerData player : this.getPlayers()) {
            int dx = player.position.getX() - chunkX;
            int dz = player.position.getZ() - chunkZ;
//            int distanceTotal = dx * dx + dz * dz;
            int distanceTotal = dx + dz;

            if (distanceTotal < minDistanceTotal) {
                minDistanceTotal = distanceTotal;
                nearest = player;
            }
        }

        return nearest;
    }


    public void updateCachedChunks() {
        final long totalWorldTime = this.getActualWorld().getTotalWorldTime();

        // Последовательный обход всех фейк-чанков с одинаковой частотой обновления
        for (final EnumUpdateFrequencyMode mode : EnumUpdateFrequencyMode.getAllModes()) {

            if (!this.CHUNK_COUNT_WITH_EACH_UPDATE_MODE.containsKey(mode.getByteValue())) { // TODO async access, synchronized???
                continue;
            }

            // Максимальное количество чанков, которые будут обновлены в этом тике мира
            final int chunksToUpdateInThisTick = (int) Math.floor(
                    ((float) this.CHUNK_COUNT_WITH_EACH_UPDATE_MODE.get(mode.getByteValue()))
                            / EnumUpdateFrequencyMode.INTERVAL_PER_MODES.get(mode.getByteValue())
            );
            int counter = 0;

            for (final ChunkSnapshot snapshot : this.getChunkProvider().getLoadedChunks().values()) {
                if (snapshot.updateFrequency == mode) {

                    // Не обновлять чанки, уже обновленные недавно
                    if (totalWorldTime - snapshot.getLastUpdateTime() <
                            EnumUpdateFrequencyMode.INTERVAL_PER_MODES.get(mode.getByteValue())) {
                        continue;
                    }

                    // TODO обновлять только изменённые секции, а не все.
                    //  Звучит невозможно без излишней нагрузки на ЦПУ.
                    //  Лучше буду обновлять "в тупую", пожертвовав памятью и GC, чем так же "в тупую" перебирать миллионы блоков в проверке.
//                    final Chunk actualChunk = this.getActualWorld().getChunk(snapshot.x, snapshot.z); // ПЛОХО: выгруженные чанки будут повторно загружены. Бессмысленное действие, отнимающее производительность
                    final Chunk actualChunk = this.getActualWorld().getChunkProvider().getLoadedChunk(snapshot.x, snapshot.z); // Если чанк не загружен - не пытаться загрузить его
                    if (actualChunk == null) {
                        // Обновить снимок для чанка, только если этот чанк загружен на сервере. Иначе обновление не имеет смысла.
                        return;
                    }

                    for (byte index = 0; index < 16; index++) {
                        snapshot.updateExtendedBlockStorage(actualChunk.getBlockStorageArray()[index], index);
                    }

                    snapshot.updateChunkSnapshot(actualChunk); // Обновить второстепенные данные (биом, высоту...)
                    snapshot.updateEntitiesInChunk(actualChunk); // ВНИМАНИЕ Используется другой метод для обновления кэша сущностей

                    snapshot.setLastUpdateTime(totalWorldTime);

                    counter++;
                    // Обновлять равное количество чанков за каждый тик.
                    // Т.е. 3 000 чанков с интервалом обновления в 100 тиков у каждого, это 30 обновлений в тик
                    if (counter >= chunksToUpdateInThisTick) {
                        break;
                    }

                }
            }
        }

    }

    public void updateEntityCacheForChunks(final CachedEntityData entityData, final int oldX, final int oldZ) {
        final ChunkSnapshot oldChunkWithEntity = this.getChunk_Actual(oldX >> 4, oldZ >> 4);
        if (oldChunkWithEntity == null) {
            // TODO add debug
            Crash.crashGameIfAllowed();
            return;
        }

        if (!ChunkSnapshot.isEntityWithinTheChunk(entityData, oldChunkWithEntity)) {

            oldChunkWithEntity.entitiesByPosition.remove(entityData);

//            final ChunkSnapshot newEntityChunk = this.getChunk(entityData.position.getX() >> 4, entityData.position.getZ() >> 4);
            final ChunkSnapshot newEntityChunk = this.getChunk_Actual(entityData.getPosX() >> 4, entityData.getPosZ() >> 4);

            if (newEntityChunk == null) {
                // TODO add debug
                Crash.crashGameIfAllowed();
                return;

            } else {
                newEntityChunk.entitiesByPosition.add(entityData);
            }

        }

        for (final ChunkSnapshot chunkSnapshot : this.entityCollidedChunks(entityData)) {
            chunkSnapshot.entitiesByCollision.add(entityData);
        }
    }

    public Set<ChunkSnapshot> entityCollidedChunks(final CachedEntityData entityData) {
        final Set<ChunkSnapshot> set = new HashSet<>();

//        final AxisAlignedBB box = entityData.collisionBox;
        final AxisAlignedBB box = entityData.getHitBox();
        if (box == null)
            return null;

        final int minX = ((int) Math.floor(box.minX)) >> 4;
        final int maxX = ((int) Math.floor(box.maxX)) >> 4;
        final int minZ = ((int) Math.floor(box.minZ)) >> 4;
        final int maxZ = ((int) Math.floor(box.maxZ)) >> 4;

        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                final ChunkSnapshot chunk = this.getChunk_Actual(x, z);
                if (chunk != null) {
                    set.add(chunk);
                } else {
                    // TODO add debug
                }
            }
        }

        return set;
    }

    /**
     * Выполнить все необходимые действия, чтобы новый объект CachedEntityData получил полноценную интеграцию
     */
    public void processNewEntityCache(final Entity actualEntity, final CachedEntityData entityCache, final ChunkSnapshot entityChunk) {
        CachedEntityData.setTagLink(actualEntity, entityCache.getEntityID());
        entityChunk.addEntityToChunk(entityCache);
        addEntityCache(entityCache);
    }

    public void addEntityCache(final CachedEntityData entityData) {
//        synchronized (this.ALL_ENTITIES) {
        synchronized (this.allEntitiesMonitor) {
//            this.ALL_ENTITIES.add(entityData);
            saveEntityDataToStorage(entityData);
            this.ALL_ENTITY_IDS.add(entityData.getEntityID());
        }
    }

    public void addEntityCache(final Set<CachedEntityData> entityDataSet) {
//        synchronized (this.ALL_ENTITIES) {
        synchronized (this.allEntitiesMonitor) {
//            this.ALL_ENTITIES.addAll(entityDataSet);

            for (final CachedEntityData entityData : entityDataSet) {
                saveEntityDataToStorage(entityData);
                this.ALL_ENTITY_IDS.add(entityData.getEntityID());
            }
        }
    }

    public void removeCacheForDeadEntity(final CachedEntityData entityData) {
        synchronized (this.ALL_ENTITIES) {
            this.ALL_ENTITIES.remove(entityData.getEntityID());
            this.ALL_ENTITY_IDS.remove(entityData.entityID); // TODO что делает 'rem()' из FastUtil?
        }

        final ChunkSnapshot snapshot = this.getChunkProvider().getLoadedChunk(entityData.getPosition().getX() >> 4, entityData.getPosition().getZ() >> 4);
        if (snapshot == null) {
            return;
        }

        synchronized (snapshot) {
            snapshot.removeDeadEntityCache(entityData);
        }
    }

    @Override
    public World getActualWorldObj() {
        return this.getActualWorld();
    }

    @Override
    public boolean collidesWithAnyBlock_Actual(final AxisAlignedBB bbox) {
//        return this.collidesWithAnyBlock(bbox);
        return this.getCollisionBoxes(null, bbox, true, Lists.newArrayList());
    }
}