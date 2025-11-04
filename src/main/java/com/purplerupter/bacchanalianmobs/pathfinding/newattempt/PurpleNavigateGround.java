package com.purplerupter.bacchanalianmobs.pathfinding.newattempt;

import com.purplerupter.bacchanalianmobs.BMobsConstants;
import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.aaa.NewWalkNodeProcessor;
import com.purplerupter.bacchanalianmobs.aaalib.blockpos.AsyncBlockPosPool;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedEntityData;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.world.WorldImitation;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.aaalib.event.WorldLoadEventHandler;
import com.purplerupter.bacchanalianmobs.aaalib.exec.AsyncCallIsPossible;
import com.purplerupter.bacchanalianmobs.aaalib.exec.AsyncCallOnly;
import com.purplerupter.bacchanalianmobs.aaalib.exec.IAsyncExecutor;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.util.BlockPos2Long;
import com.purplerupter.bacchanalianmobs.aaalib.util.async.PathResultCallback;
import com.purplerupter.bacchanalianmobs.aaalib.util.math.DistanceSq;
import com.purplerupter.bacchanalianmobs.aaalib.util.math.Square;
import com.purplerupter.bacchanalianmobs.breakblocks_new.main.IsDiggingRightNow;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobBreaking;
import com.purplerupter.bacchanalianmobs.pathfinding.*;
import com.purplerupter.bacchanalianmobs.pathfinding.etc.CachedPathEntity;
import com.purplerupter.bacchanalianmobs.pathfinding.etc.CachedPathRelativeXYZ;
import com.purplerupter.bacchanalianmobs.pathfinding.old2.CustomPathFinder;
import com.purplerupter.bacchanalianmobs.pathfinding.old2.CustomWalkNodeProcessor;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.*;
import java.util.function.Supplier;

public class PurpleNavigateGround extends PathNavigateGround implements ICustomNavigator {

    /*
    Constructor usage
     */

    public static PurpleNavigateGround createNewNavigator(
            final EntityLiving mob, final World worldIn,
            final @Nullable CustomMobBreaking breaking,
            final boolean asyncMode
    ) {
        final WorldImitation worldImitation = WorldLoadEventHandler.getWorldImitation(worldIn);
        final CachedEntityData cachedEntity = worldImitation.getEntityCacheOrCreate(mob);
        final EntityLivingDataProvider entityData = (EntityLivingDataProvider) cachedEntity;

        return new PurpleNavigateGround(
                mob, worldIn,
                breaking,
                worldImitation, entityData, asyncMode
        );
    }


    /*
    Constants
     */

    private static final double SHIFT_CENTER = BMobsConstants.XZ_SHIFT_TO_BLOCK_CENTER_DOUBLE;
    private static final float SHIFT_CENTER_F = BMobsConstants.XZ_SHIFT_TO_BLOCK_CENTER_FLOAT;


    /*
    Fields
     */

    protected boolean asyncMode;

    protected WorldImitation worldImitation;
    public final EntityLivingDataProvider entityData;

    @Nullable
    public final CustomMobBreaking breaking;
    protected boolean diggingEnabled = false;

    public boolean isDiggingEnabled() {
        return this.diggingEnabled;
    }

    @Nullable
    private ExtendedPath currentPath;
    private final Object currentPathMonitor = new Object();

    private final Object targetPosMonitor = new Object();
    private final Object pathSearchRangeMonitor = new Object();

    protected final ThreadLocal<CustomPathFinder> THREAD_LOCAL_PATH_FINDER;
    protected final Supplier<CustomPathFinder> SUPPLIER_PATH_FINDER;
//    protected final List<CustomPathFinder> ALL_PATH_FINDERS = Collections.synchronizedList(new ArrayList<>());
    protected final Set<CustomPathFinder> ALL_PATH_FINDERS = Collections.synchronizedSet(new HashSet<>());
    private short pathFinderIndex = 0;
    public short getPathFinderIndex() {
        return this.pathFinderIndex++;
    }

    protected final ThreadLocal<NewWalkNodeProcessor> THREAD_LOCAL_NODE_PROCESSOR;
    protected final Supplier<NewWalkNodeProcessor> SUPPLIER_NODE_PROCESSOR;
//    protected final List<CustomWalkNodeProcessor> ALL_NODE_PROCESSORS = Collections.synchronizedList(new ArrayList<>());
    protected final Set<NewWalkNodeProcessor> ALL_NODE_PROCESSORS = Collections.synchronizedSet(new HashSet<>());
    private short nodeProcessorIndex = 0;
    public short getNodeProcessorIndex() {
        return this.nodeProcessorIndex++;
    }


    /*
    Constructor and related
     */

    public PurpleNavigateGround(
            final EntityLiving entitylivingIn, final World worldIn,
            final @Nullable CustomMobBreaking breaking,
            final WorldImitation worldImitation, final EntityLivingDataProvider entity,
            final boolean asyncMode
    ) {
        super(entitylivingIn, worldIn);

        this.asyncMode = asyncMode;

        this.worldImitation = worldImitation;
        this.entityData = entity;

        this.breaking = breaking;

        this.THREAD_LOCAL_NODE_PROCESSOR = ThreadLocal.withInitial(() -> {
            final NewWalkNodeProcessor processor = createCustomNodeProcessor(
                    this,
                    this.breaking, this.entityData, this.worldImitation
            );
            this.ALL_NODE_PROCESSORS.add(processor);
            return processor;
        });
        this.SUPPLIER_NODE_PROCESSOR = this.THREAD_LOCAL_NODE_PROCESSOR::get;
        this.nodeProcessor = this.SUPPLIER_NODE_PROCESSOR.get();

        this.THREAD_LOCAL_PATH_FINDER = ThreadLocal.withInitial(() -> {
            final CustomPathFinder pathFinder = createCustomPathFinder(
                    this,
                    this.getActualNodeProcessor(),
                    entitylivingIn
            );
            this.ALL_PATH_FINDERS.add(pathFinder);
            return pathFinder;
        });
        this.SUPPLIER_PATH_FINDER = this.THREAD_LOCAL_PATH_FINDER::get;
        this.pathFinder = this.SUPPLIER_PATH_FINDER.get();
    }

    /**
     * Вызов из конструктора родительского PathNavigate
     */
    @Override
    public PathFinder getPathFinder() {
        if (this.SUPPLIER_PATH_FINDER != null) {
            return this.SUPPLIER_PATH_FINDER.get();
        } else {
            return null;
        }
    }

//    private static CustomWalkNodeProcessor createCustomNodeProcessor(
    private static NewWalkNodeProcessor createCustomNodeProcessor(
            final PurpleNavigateGround navigateGround,
            final @Nullable CustomMobBreaking breaking,
            final EntityLivingDataProvider entityData, final WorldImitation worldImitation
    ) {
//        final CustomWalkNodeProcessor processor = new CustomWalkNodeProcessor(
        final NewWalkNodeProcessor processor = new NewWalkNodeProcessor(
                navigateGround,
                breaking, entityData, worldImitation
        );

        if (breaking != null) {
//            processor.changeDiggingState(breaking.breakSoftBlocks || breaking.breakStoneBlocks);
            processor.changeDiggingPermission(breaking.breakSoftBlocks || breaking.breakStoneBlocks);
        }

        processor.setCanEnterDoors(true);
        processor.setCanOpenDoors(true);

        return processor;
    }

    private static CustomPathFinder createCustomPathFinder(
            final PurpleNavigateGround navigateGround,
            final NewWalkNodeProcessor nodeProcessor, final EntityLiving entity
    ) {
        return new CustomPathFinder(navigateGround, nodeProcessor, entity);
    }


    /*
    Cache
     */

    /**
     * Сохранять путь до Entity в кэш - неотъемлемый элемент асинхронной архитектуры.
     * При каждом вызове, требующем 'Path', будет использован старый 'Path' из кэша,
     * и отправлен запрос на обновление 'Path' в кэше асинхронно позже.
     */
    private final Int2ObjectOpenHashMap<CachedPathEntity> entityPathCache = new Int2ObjectOpenHashMap<>();
    private final Object entityPathCacheMonitor = new Object();

    public final void updateCachedPathEntity(final int entityId, final ExtendedPath newPath) {
        if (newPath != null) {
            synchronized (this.entityPathCacheMonitor) {
                final CachedPathEntity cachedEntry = this.getEntityPathCacheOrDefault(entityId);
                cachedEntry.updatePath(newPath);
            }
        }
    }

    private CachedPathEntity getEntityPathCacheOrDefault(final int key) {
        if (this.entityPathCache.containsKey(key)) {
            return this.entityPathCache.get(key);

        } else {
            final CachedPathEntity cachedPath = new CachedPathEntity(key);
            this.entityPathCache.put(key, cachedPath);
            return cachedPath;
        }
    }

//    @Nullable
//    public final Path getEntityPathFromCache(final Entity target) {
//        return getEntityPathFromCache(target.getEntityId());
//    }

    @Nullable
    public final ExtendedPath getEntityPathFromCache(final int entityId) {
        final @Nullable Entity targetEntity = this.world.getEntityByID(entityId);
        /*
        Если такого моба нет в мире, или он мёртв - путь к нему не может быть построен,
        даже если соответствующий кэш сохранён
         */
//        if (targetEntity == null) {
//            return null;
//        }
        if (!(targetEntity instanceof EntityLivingBase) // TODO pointless check or not?
                || !((EntityLivingBase) targetEntity).isEntityAlive() // TODO redundant cast or not?
        ) {
            return null;
        }

        synchronized (this.entityPathCacheMonitor) {
            final @Nullable CachedPathEntity cacheEntry = this.entityPathCache.get(entityId);
            return cacheEntry != null ? cacheEntry.getPath() : null;
        }
    }

    private final Object delayedEntityPathMonitor = new Object();
    private final Int2ObjectOpenHashMap<CachedPathEntity> delayedEntityPath = new Int2ObjectOpenHashMap<>();

    private void addDelayedEntityPath(final int entityID, final ExtendedPath path) {
        synchronized (this.delayedEntityPathMonitor) {
            final CachedPathEntity cachedEntry = getCachedEntryForDelayedEntityOrDefault(entityID);
            cachedEntry.updatePath(path);
        }
    }

    @Nullable
    private CachedPathEntity getDelayedPathEntity(final int entityID) {
//        synchronized (this.delayedEntityPathMonitor) {
//            if (this.delayedEntityPath.containsKey(entityID)) {
//                return this.delayedEntityPath.get(entityID);
//            }
//        }

        if (this.delayedEntityPath.containsKey(entityID)) {
            return this.delayedEntityPath.get(entityID);
        }

        return null;
    }

    private CachedPathEntity getCachedEntryForDelayedEntityOrDefault(final int entityID) {
        if (this.delayedEntityPath.containsKey(entityID)) {
            return this.delayedEntityPath.get(entityID);

        } else {
            final CachedPathEntity cacheEntry = new CachedPathEntity(entityID);
            this.delayedEntityPath.put(entityID, cacheEntry);
            return cacheEntry;
        }
    }

    private void removeDelayedPathEntity(final int entityID) {
//        synchronized (this.delayedEntityPathMonitor) {
//            this.delayedEntityPath.remove(entityID);
//        }

        this.delayedEntityPath.remove(entityID);
    }

    private final Object delayedXYZPathMonitor = new Object();
    private final Long2ObjectOpenHashMap<CachedPathRelativeXYZ> delayedXYZPath = new Long2ObjectOpenHashMap<>();

    private void addDelayedXYZPath(final BlockPos pos, final ExtendedPath path) {
        final BlockPos center = this.getXYZCenter();
        final long blockPosID = BlockPos2Long.pack(
                pos.getX(), pos.getY(), pos.getZ(),
                center.getX(), center.getY(), center.getZ()
        );

        synchronized (this.delayedXYZPathMonitor) {
            final CachedPathRelativeXYZ cachedEntry = getCachedEntryForDelayedXYZOrDefault(blockPosID, center);
            cachedEntry.updatePath(path);
        }
    }

    @Nullable
    private CachedPathRelativeXYZ getDelayedPathXYZ(final BlockPos pos) {
        final BlockPos center = this.getXYZCenter();
        final long blockPosID = BlockPos2Long.pack(
                pos.getX(), pos.getY(), pos.getZ(),
                center.getX(), center.getY(), center.getZ()
        );

//        synchronized (this.delayedXYZPathMonitor) {
//            if (this.delayedXYZPath.containsKey(blockPosID)) {
//                return this.delayedXYZPath.get(blockPosID);
//            }
//        }

        if (this.delayedXYZPath.containsKey(blockPosID)) {
            return this.delayedXYZPath.get(blockPosID);
        }

        return null;
    }

    private CachedPathRelativeXYZ getCachedEntryForDelayedXYZOrDefault(final long blockPosID, final BlockPos center) {
        if (this.delayedXYZPath.containsKey(blockPosID)) {
            return this.delayedXYZPath.get(blockPosID);

        } else {
            final CachedPathRelativeXYZ cacheEntry = new CachedPathRelativeXYZ(center, blockPosID);
            this.delayedXYZPath.put(blockPosID, cacheEntry);
            return cacheEntry;
        }
    }

    private void removeDelayedPathXYZ(final long blockPosID) {
//        synchronized (this.delayedXYZPathMonitor) {
//            this.delayedXYZPath.remove(blockPosID);
//        }

        this.delayedXYZPath.remove(blockPosID);
    }

    private BlockPos XYZCenter;
    private final Object XYZCenterMonitor = new Object();
    private final Long2ObjectOpenHashMap<CachedPathRelativeXYZ> blockPosPathCache = new Long2ObjectOpenHashMap<>();
    private final Object blockPosPathCacheMonitor = new Object();

    private BlockPos getXYZCenter() {
        synchronized (this.XYZCenterMonitor) {
            if (this.XYZCenter == null) {
                this.XYZCenter = new BlockPos(this.entity);
            }

            return this.XYZCenter;
        }
    }

    private BlockPos updateXYZCenter() {
        synchronized (this.XYZCenterMonitor) {
            this.XYZCenter = new BlockPos(this.entity);
            return this.XYZCenter;
        }
    }

    public void updateXYZRelativePathCache() {
        final BlockPos newCenter = updateXYZCenter();

        synchronized (this.blockPosPathCacheMonitor) {
//            for (final long oldBlockPosID : this.blockPosPathCache.keySet()) {
            final long[] keys = this.blockPosPathCache.keySet().toLongArray();
            for (final long oldBlockPosID : keys) {
                final CachedPathRelativeXYZ cachedEntry = this.blockPosPathCache.get(oldBlockPosID);

                final BlockPos oldCenter = cachedEntry.getCenter();
                final long oldRelativeXYZ = cachedEntry.getRelativeXYZ();

                cachedEntry.updateCenter(newCenter);

                final BlockPos absolutePos = BlockPos2Long.unpack(
                        oldRelativeXYZ, oldCenter
                );
                final long newRelativeXYZ = BlockPos2Long.pack(absolutePos, newCenter);

                cachedEntry.updateRelativeXYZ(newRelativeXYZ);

                this.blockPosPathCache.remove(oldBlockPosID);
                this.blockPosPathCache.put(newRelativeXYZ, cachedEntry);
            }
        }
    }

    public final void updateCachedPathXYZ(final long blockPosID, final ExtendedPath newPath) {
        if (newPath != null) { // TODO нужно ли?
            synchronized (this.blockPosPathCacheMonitor) {
                final CachedPathRelativeXYZ cachedEntry = this.getXYZCacheOrDefault(blockPosID);
                cachedEntry.updatePath(newPath);
            }
        }
    }

    private CachedPathRelativeXYZ getXYZCacheOrDefault(final long blockPosID) {
        // Замок здесь излишен - единственный вызов метода в updateCachedPathXYZ(), и там он уже есть

        if (this.blockPosPathCache.containsKey(blockPosID)) {
            return blockPosPathCache.get(blockPosID);

        } else {
            final CachedPathRelativeXYZ cachedPath = new CachedPathRelativeXYZ(this.getXYZCenter(), blockPosID);
            blockPosPathCache.put(blockPosID, cachedPath);
            return cachedPath;
        }
    }

    @Nullable
    public final ExtendedPath getXYZPathFromCache(final double x, final double y, final double z) {
        return this.getXYZPathFromCache(
                (int) x,
                (int) y,
                (int) z
        );
    }

    @Nullable
    public final ExtendedPath getXYZPathFromCache(final int x, final int y, final int z) {
        return this.getXYZPathFromCache(x, y, z, this.getXYZCenter());
    }

    @Nullable
    public final ExtendedPath getXYZPathFromCache(final int x, final int y, final int z, final BlockPos center) {
        synchronized (this.blockPosPathCacheMonitor) {
            final long blockPosID = BlockPos2Long.pack(
                    x, y, z,
                    center
            );
            final @Nullable CachedPathRelativeXYZ cacheEntry = this.blockPosPathCache.get(blockPosID);
            return cacheEntry != null ? cacheEntry.getPath() : null;
        }
    }

    @Nullable
    public final ExtendedPath getXYZPathFromNearbyXYZCache(final int x, final int y, final int z) {
        synchronized (this.blockPosPathCacheMonitor) {
            final long[] keys = this.blockPosPathCache.keySet().toLongArray();
            /*
            Этот перебор не должен занимать много времени, поскольку кэшированные пути регулярно очищаются,
            если они старше 10 секунд.
             */
            for (final long blockPosID : keys) {
                final @Nullable CachedPathRelativeXYZ cacheEntry = this.blockPosPathCache.get(blockPosID);
                if (cacheEntry == null || cacheEntry.getPath() == null) {
                    continue;
                }

                final ExtendedPath cachedPath = cacheEntry.getPath();
                final ExtendedPathPoint lastPoint = cachedPath.getPathPoints()[cachedPath.pathLength - 1];

                if (!isNearbyCacheCloseEnough(
                        lastPoint.x, lastPoint.y, lastPoint.z,
                        x, y, z
                )) {
                    continue;
                }

                // TODO Это решение работает?
                if (cacheEntry.isOutdatedCache_Expanded()) {
                    continue;
                }

                return cachedPath;
            }
        }

        return null;
    }

    public static final int NEARBY_CACHE_CLOSE_ENOUGH_THRESHOLD = 4;
    private static boolean isNearbyCacheCloseEnough(
            final int cacheX, final int cacheY, final int cacheZ,
            final int requiredX, final int requiredY, final int requiredZ
    ) {
        return isNearbyCacheCloseEnough$axis(cacheX, requiredX)
                && isNearbyCacheCloseEnough$axis(cacheY, requiredY)
                && isNearbyCacheCloseEnough$axis(cacheZ, requiredZ);
    }

    private static boolean isNearbyCacheCloseEnough$axis(final int a, final int b) {
        return Math.abs(a - b) <= NEARBY_CACHE_CLOSE_ENOUGH_THRESHOLD;
    }

    public void cleanOutdatedPathCache() {
        synchronized (this.entityPathCacheMonitor) {
//            for (final int key : entityPathCache.keySet()) {
            final int[] keys = entityPathCache.keySet().toIntArray();
            for (final int key : keys) {

                final CachedPathEntity cachedPath = entityPathCache.get(key);
                if (cachedPath == null)
                    continue;

                if (cachedPath.isOutdatedCache()) {
                    entityPathCache.remove(key);
                }
            }
        }

        synchronized (this.blockPosPathCacheMonitor) {
//            for (final long key : blockPosPathCache.keySet()) {
            final long[] keys = blockPosPathCache.keySet().toLongArray();
            for (final long key : keys) {

                final CachedPathRelativeXYZ cachedPath = blockPosPathCache.get(key);
                if (cachedPath == null)
                    continue;

                if (cachedPath.isOutdatedCache()) {
                    blockPosPathCache.remove(key);
                }
            }
        }

        synchronized (this.delayedEntityPathMonitor) {
            final int[] keys = delayedEntityPath.keySet().toIntArray();
            for (final int entityID : keys) {

                final CachedPathEntity cachedPath = delayedEntityPath.get(entityID);
                if (cachedPath == null)
                    continue;

                if (cachedPath.isOutdatedCache()) {
                    delayedEntityPath.remove(entityID);
                }
            }
        }
    }


    /*
    Utility
     */

    /**
     * Используется, когда нужно получить PathFinder, подходящий для текущего потока (ThreadLocal).
     */
    @AsyncCallIsPossible
    public final CustomPathFinder getActualPathFinder() {
        return this.SUPPLIER_PATH_FINDER.get();
    }

    /**
     * Используется, когда нужно получить PathFinder, подходящий для текущего потока (ThreadLocal).
     */
    @AsyncCallIsPossible
//    public final CustomWalkNodeProcessor getActualNodeProcessor() {
    public final NewWalkNodeProcessor getActualNodeProcessor() {
        return this.SUPPLIER_NODE_PROCESSOR.get();
    }

    @Nullable
    @AsyncCallIsPossible
    public ExtendedPath getCurrentPath() {
        synchronized (this.currentPathMonitor) {
            return this.currentPath;
        }
    }

    @AsyncCallIsPossible
    public BlockPos getTargetPos() {
        synchronized (this.targetPosMonitor) {
            return this.targetPos;
        }
    }

    @AsyncCallIsPossible
    public void writePathToField(final @Nullable Path path) {
        if (path == null) {
            writePathToField(null);

//        } else if (path instanceof ExtendedPath) {
//            writePathToField((ExtendedPath) path);
//
//        } else {
//            System.err.println("Unexpected error: this path (" + path + ") is not an instance of " + ExtendedPath.class.getSimpleName());
//            Crash.crashGame();
//        }
//        } else {
//            writePathToField((ExtendedPath) path);
//        }
        // Каким-то неведомым образом, другой игрок словил здесь ClassCastException на обычный Path - https://mclo.gs/665EGVj
        } else {
            if (path instanceof ExtendedPath) {
                writePathToField((ExtendedPath) path);
            } else {
                final ExtendedPath convertedPath = ExtendedPath.from(path);
                writePathToField(convertedPath);
            }
        }
    }

//    private void writePathToField_Fallback(final Path path) {
//        synchronized (this.currentPathMonitor) {
//            super.currentPath = path;
//        }
//    }

    /**
     * Необходимость из-за field hiding (поля с одинаковыми названиями в родителе и наследниках - разные поля)
     */
    @AsyncCallIsPossible
    public void writePathToField(final @Nullable ExtendedPath path) {
        synchronized (this.currentPathMonitor) {

            // TODO remove debug
//            if (path != null && path.getPathPoints() != null && path.getPathPoints().length > 0) {
//                for (final ExtendedPathPoint point : path.getPathPoints()) {
//                    BlockPos pos = new BlockPos(point.x, point.y, point.z);
//                    IBlockState state = this.worldImitation.getBlockState(pos);
//                    if (state.getBlock() == Blocks.IRON_DOOR) {
//                        System.out.println("Iron door!");
//                        for (StackTraceElement element : Thread.currentThread().getStackTrace()) {
//                            System.out.println(element);
//                        }
//                        Crash.crashGame();
//                    }
//                }
//            }

            this.currentPath = path;
            super.currentPath = path;
        }
    }

    @AsyncCallIsPossible
    public void writeBlockPosToField(final BlockPos targetPos) {
//        writeBlockPosToField(targetPos, false);
        writeBlockPosToField(
                targetPos,
                targetPos instanceof BlockPos.PooledMutableBlockPos
                        || targetPos instanceof AsyncBlockPosPool.AnotherPooledMutableBlockPos
        );
    }

    @AsyncCallIsPossible
    public void writeBlockPosToField(final BlockPos targetPos, final boolean pooled) {
        synchronized (this.targetPosMonitor) {
            // TODO это оптимизация или бесполезное действие?
            // Имеет смысл, если в метод подаётся pooled BlockPos, координаты которого идентичны уже сохранённым координатам
//            if (this.targetPos.getX() == targetPos.getX()
//                    && this.targetPos.getY() == targetPos.getY()
//                    && this.targetPos.getZ() == targetPos.getZ()) {
//                return;
//            }

            if (pooled) {
                this.targetPos = new BlockPos(targetPos.getX(), targetPos.getY(), targetPos.getZ());
            } else {
                this.targetPos = targetPos;
            }
        }
    }

//    @AsyncCallIsPossible
//    public void updateTargetPos(final @Nullable BlockPos pos) {
//        synchronized (this.targetPosMonitor) {
//            this.targetPos = pos;
//        }
//    }

    /**
    Get async state of this navigator
     */
    public boolean isAsync() {
        return this.asyncMode;
    }

    // As the default
    protected IAsyncExecutor executor() {
        return BacchanalianMobs.getExecutor();
    }

    protected IBlockAccess getBlockAccess() {
        if (true) {
            return this.worldImitation;
        }

        if (isAsync()) {
            return this.worldImitation;
        } else {
            return this.world;
        }
    }


    /*
    Debug stuff
     */

    private void debug$navigationTick() {

    }

    private void debug$pathConstructEntity() {

    }

    private void debug$pathConstructBlockPos() {

    }


    /*
    Overridden methods
     */

    @Override
    @AsyncCallIsPossible
    // TODO Безопасно ли вызывать этот метод асинхронно, даже под синхронизацией?
    public float getPathSearchRange() {
        synchronized (this.pathSearchRangeMonitor) {
            return super.getPathSearchRange();
        }
    }

    public static final int UPDATE_TARGET_POS_INTERVAL = 4;

    /**
     * Несмотря на своё название и нахождение в цикле тика, этот метод никогда не вызывается при обычных условиях.
     */
    @Override
    public void updatePath() {
        if (this.world.getTotalWorldTime() - this.lastTimeUpdated > 20L) {
            final BlockPos targetPos = this.getTargetPos();
            if (targetPos != null) {
                updatePathIfRequired(targetPos);
                this.lastTimeUpdated = this.world.getTotalWorldTime();
                this.tryUpdatePath = false;
            }

        } else {
            this.tryUpdatePath = true;
        }
    }

    private boolean getPathTo$currentPathCondition(final BlockPos pos, final @Nullable Path currentPath) {
//        final Path currentPath = this.getCurrentPath();
        return currentPath != null && !currentPath.isFinished() && pos.equals(this.getTargetPos());
    }

    /**
     * Переопределение метода getPathToPos(), используя код PathNavigateGround.
     * Сделал перегрузку, чтобы вставить флаг, разрешающий проверку 'canNavigate()' (это предотвратит повторные вызовы).
     */
    @Override
    public Path getPathToPos(final BlockPos pos) {
        return getPathToPos(pos, true);
    }

    private Path getPathToPos(BlockPos pos, final boolean canNavigateCheck) {
        final IBlockAccess blockAccess = this.getBlockAccess();
        if (blockAccess.getBlockState(pos).getMaterial() == Material.AIR) {
            BlockPos blockpos;

            for (
                    blockpos = pos.down();
                    blockpos.getY() > 0
                            && blockAccess.getBlockState(blockpos).getMaterial() == Material.AIR;
                    blockpos = blockpos.down()
            )
            { ; }

            if (blockpos.getY() > 0) {
//                return super.getPathToPos(blockpos.up());
                return getPathToPos_Super(blockpos.up(), canNavigateCheck);
            }

            // TODO заменить ссылку на поле и его класс использованием единого интерфейса для World
            while (blockpos.getY() < this.worldImitation.getHeight() && blockAccess.getBlockState(blockpos).getMaterial() == Material.AIR) {
                blockpos = blockpos.up();
            }

            pos = blockpos;
        }

        if (!blockAccess.getBlockState(pos).getMaterial().isSolid()) {
//            return super.getPathToPos(pos);
            return getPathToPos_Super(pos, canNavigateCheck);

        } else {
            BlockPos blockpos1;

            for (
                    blockpos1 = pos.up();
                    blockpos1.getY() < this.worldImitation.getHeight()
                            && blockAccess.getBlockState(blockpos1).getMaterial().isSolid();
                    blockpos1 = blockpos1.up()
            )
            { ; }

//            return super.getPathToPos(blockpos1);
            return getPathToPos_Super(blockpos1, canNavigateCheck);
        }
    }

    @Nullable
    @AsyncCallIsPossible
    public Path getPathToPos_Super(final BlockPos pos, final boolean canNavigateCheck) {
//        return getPathToPos_Super(pos, canNavigateCheck, true);
        return getPathToPos_CalculateNew(pos);
    }

//    /**
//     * Переопределение метода getPathToPos(), используя код PathNavigate.
//     * Вызовы 'super.getPathToPos()' в переопределённом методе заменены на вызов этого метода.
//     */
//    @Nullable
//    @AsyncCallIsPossible
//    public Path getPathToPos_Super(final BlockPos pos, final boolean canNavigateCheck, final boolean writeTargetPosField) {
//        if (canNavigateCheck && !this.canNavigate()) {
//            return null;
//
//////        } else if (this.currentPath != null && !this.currentPath.isFinished() && pos.equals(this.targetPos)) {
////        } else if (getPathToPos$currentPathCondition(pos)) {
////            return this.getCurrentPath();
////
////        } else {
////
////            return getPathToPos_Actual(pos);
////        }
//        } else {
//            final @Nullable Path currentPath = this.getCurrentPath();
//            if (getPathTo$currentPathCondition(pos, currentPath)) {
//                shortenPath(currentPath);
//                return currentPath;
//
//            } else {
//                if (writeTargetPosField) {
//                    writeBlockPosToField(pos);
//                }
////                return getPathToPos_CalculateNew(pos);
//                final ExtendedPath path = getPathToPos_CalculateNew(pos);
//                shortenPath(path);
//                return path;
//            }
//        }
//    }

    @Nullable
    private ExtendedPath getPathToPos_CalculateNew(final BlockPos pos) {
        final @Nullable ExtendedPath path;

        if (isAsync()) {
//            path = getPathToPos_AsyncFallback(pos, true);
            /*
            Если моб достаточно близко к цели, то нужно использовать синхронный код.
            Асинхронное вычисление сбоит, если моб и цель вплотную друг к другу.
             */
//            if (getPathToPos$isCloseEnough(pos)) {
            // TODO TPS пробивает плинтус на вызовах 'getPathToPos_Normal()'.
            //  Дело в том, что это условие срабатывает слишком часто, или в чем тогда?
            if (false && getPathToPos$isCloseEnough(pos)) {
                callPathUpdateForPos(pos);
                path = getPathToPos_Normal(pos, true);

            } else {
                path = getPathToPos_AsyncFallback(pos, true);
            }
        } else {
            path = getPathToPos_Normal(pos, true);
        }

        return path;
    }

    private boolean getPathToPos$isCloseEnough(final BlockPos targetPos) {
        return isCloseEnoughToTarget(targetPos.getX(), targetPos.getY(), targetPos.getZ());
    }

    @Nullable
    private ExtendedPath getPathToPos_Normal(final BlockPos pos, final boolean updateTargetPosField) {
//        this.targetPos = pos;
        if (updateTargetPosField) {
            writeBlockPosToField(pos);
        }
        final float maxDistance = this.getPathSearchRange();
        this.world.profiler.startSection("pathfind");
//        BlockPos blockpos = new BlockPos(this.entity);
//        int i = (int)(maxDistance + 8.0F);
//        ChunkCache chunkcache = new ChunkCache(this.world, blockpos.add(-i, -i, -i), blockpos.add(i, i, i), 0);
        /**
         * Нет смысла ограничивать доступный участок мира через ChunkCache, если есть независимый снимок мира WorldImitation
         */
        final IBlockAccess blockAccess = this.worldImitation;

        final ExtendedPath path = this.getActualPathFinder().findPath_Actual(blockAccess, this.entityData, pos, maxDistance);

        /*
        Чтобы моб не ходил "лесенкой". Потому что срезание пути каждый тик я выключил.
         */
        shortenPath(path);

        this.world.profiler.endSection();

        return path;
    }

    @Override
    @Nullable
    public Path getPathToEntityLiving(final Entity entityIn) {
//        if (!this.canNavigate()) {
//            return null;
//
//        } else {
////            final BlockPos entityPos = new BlockPos(entityIn);
//            final AsyncBlockPosPool.AnotherPooledMutableBlockPos entityPos = AsyncBlockPosPool.retain(entity);
//            final Path currentPath = this.getCurrentPath();
//
////            if (this.currentPath != null && !this.currentPath.isFinished() && entityPos.equals(this.targetPos)) {
//            if (getPathTo$currentPathCondition(entityPos, currentPath)) {
//                AsyncBlockPosPool.release(entityPos);
//                return currentPath;
//
//            } else {
//                return getPathToEntityLiving_CalculateNew(entityIn, entityPos);
//            }
//        }

        return getPathToEntityLiving_Actual(entityIn, true, true);
    }

    /**
     * "Ленивый" - в данном случае означает "не вмешиваться во внутренние состояния навигатора
     * и не запрашивать асинхронное обновление кэшированного пути до этого Entity".
     * Подходящие настройки для использования в системе "Reaching".
     */
    public Path getPathToEntityLiving_Lazy(final Entity entityIn) {
        return getPathToEntityLiving_Actual(entityIn, false, false);
    }

    /**
     * Действительный метод получения пути до Entity, с boolean-флагами и перегрузкой для дополнительных вариантов вызова.
     */
    protected Path getPathToEntityLiving_Actual(final Entity entityIn, final boolean updateTargetPosField, final boolean requestNewPath) {
        if (!this.canNavigate()) {
            return null;

        } else {
//            final BlockPos entityPos = new BlockPos(entityIn);
            final AsyncBlockPosPool.AnotherPooledMutableBlockPos entityPos = AsyncBlockPosPool.retain(entity);
            final Path currentPath = this.getCurrentPath();

//            if (this.currentPath != null && !this.currentPath.isFinished() && entityPos.equals(this.targetPos)) {
            if (getPathTo$currentPathCondition(entityPos, currentPath)) {
                AsyncBlockPosPool.release(entityPos);
                return currentPath;

            } else {
                return getPathToEntityLiving_CalculateNew(entityIn, entityPos, updateTargetPosField, requestNewPath);
            }
        }
    }

    @Nullable
//    private ExtendedPath getPathToEntityLiving_CalculateNew(final Entity entityIn, final AsyncBlockPosPool.AnotherPooledMutableBlockPos blockpos) {
    private ExtendedPath getPathToEntityLiving_CalculateNew(
            final Entity entityIn, final AsyncBlockPosPool.AnotherPooledMutableBlockPos blockpos,
            final boolean updateTargetPosField, final boolean requestNewPath
    ) {
        final @Nullable ExtendedPath path;

        if (isAsync()) {
//            path = getPathToEntity_FromCache(entityIn);
            /*
            Если моб достаточно близко к цели, то нужно использовать синхронный код.
            Асинхронное вычисление сбоит, если моб и цель вплотную друг к другу.
             */
//            if (getPathToEntity$isCloseEnough(entityIn)) {
//            if (false && getPathToEntity$isCloseEnough(entityIn)) {
            /*
            При 'ленивом' вызове (requestNewPath == false), не нужно использовать синхронный поиск пути,
            даже если цель близко (это бесполезный алгоритм в данном случае).
             */
            if (false && requestNewPath && getPathToEntity$isCloseEnough(entityIn)) {
                callPathUpdateForEntity(entity);
                path = getPathToEntityLiving_Normal(entityIn, blockpos, updateTargetPosField);

            } else {
//                path = this.getPathToEntity_AsyncFallback(entityIn);
                path = this.getPathToEntity_AsyncFallback(entityIn, updateTargetPosField, requestNewPath);
            }
        } else {
            /*
            Флаг 'requestNewPath' касается только асинхронной работы навигатора, (там где есть кэш).
            При синхронной работе, нужно всё так же вычислять новый путь, иначе никак.
             */
            path = getPathToEntityLiving_Normal(entityIn, blockpos, updateTargetPosField);
        }

        // излишний код, который уже был выполнен ранее
//        shortenPath(path);

        AsyncBlockPosPool.release(blockpos);
        return path;
    }

    private boolean getPathToEntity$isCloseEnough(final Entity entityTarget) {
        return isCloseEnoughToTarget(entityTarget.posX, entityTarget.posY, entityTarget.posZ);
    }

    @Nullable
//    private ExtendedPath getPathToEntityLiving_Normal(final Entity entityIn, final AsyncBlockPosPool.AnotherPooledMutableBlockPos blockpos) {
    private ExtendedPath getPathToEntityLiving_Normal(
            final Entity entityIn, final AsyncBlockPosPool.AnotherPooledMutableBlockPos blockpos,
            final boolean updateTargetPosField
    ) {
//        this.targetPos = blockpos;
//        writeBlockPosToField(blockpos, true);
//        writeBlockPosToField(blockpos); // Не нужно указывать каждый раз 'true' - проверка 'instanceof' внутри сама решит, pooled это или нет
        if (updateTargetPosField) {
            writeBlockPosToField(blockpos);
        }
        float maxDistance = this.getPathSearchRange();

        this.world.profiler.startSection("pathfind");

//        BlockPos blockpos1 = (new BlockPos(this.entity)).up();
//        int i = (int) (maxDistance + 16.0F);
//        ChunkCache chunkcache = new ChunkCache(this.world, blockpos1.add(-i, -i, -i), blockpos1.add(i, i, i), 0);
        final IBlockAccess blockAccess = this.worldImitation;

        final ExtendedPath path = this.getActualPathFinder().findPath_Actual(blockAccess, this.entityData, entityIn, maxDistance);

        this.world.profiler.endSection();

        shortenPath(path);
        return path;
    }

    // TODO // TODO что именно?
    @Override
    public boolean tryMoveToEntityLiving(final Entity entityIn, final double speedIn) {
        if (this.diggingEnabled && IsDiggingRightNow.isDiggingRightNow(this.entity)) {
            return true;
        }

        final Path path = this.getPathToEntityLiving(entityIn);
        return path != null && this.setPath(path, speedIn);
    }

    @Override
    public boolean setPath(final @Nullable Path pathentityIn, final double speedIn) {
        if (pathentityIn == null) {
//            this.currentPath = null;
            writePathToField(null);
            return false;

        } else {
            ExtendedPath currentPath = this.getCurrentPath();
            if (!pathentityIn.isSamePath(currentPath)) {
//                this.currentPath = pathentityIn;
                writePathToField(pathentityIn);
                // ClassCastException быть не может, так как любой Path, полученный для моба (с его навигатором) - это ExtendedPath
                currentPath = (ExtendedPath) pathentityIn; // Обновить локальную переменную, чтобы соответствовать новому this.currentPath
            }

            this.removeSunnyPath_Actual(currentPath);

//            if (this.currentPath.getCurrentPathLength() <= 0) {
            if (currentPath.getCurrentPathLength() <= 0) {
                return false;

            } else {
                this.speed = speedIn;
                final Vec3d vec3d = this.getEntityPosition();
                this.ticksAtLastPos = this.totalTicks;
                this.lastPosCheck = vec3d;
                return true;
            }
        }
    }

    @Override
    @Nullable
    public Path getPath() {
        return this.getCurrentPath();
    }

    @Override
    public void onUpdateNavigation() {
        ++this.totalTicks;

        /*
        Если цель моба это другая сущность, то нужно регулярно обновлять this.targetPos,
        так как мобы и игроки, обычно, не стоят на месте, а двигаются.
         */
        if (this.world.getTotalWorldTime() % UPDATE_TARGET_POS_INTERVAL == 0) {
            updateTargetPos();
            /*
            Нужно не только обновлять целевую точку, но и корректировать путь, если путь отклонился.
             */
            followActualTarget();
        }

        if (this.tryUpdatePath) {
            this.updatePath();
        }

        if (!this.applyDelayedPathEntity()) {
            applyDelayedPathXYZ();
        }

        moveIfTooClose();

//        final @Nullable ExtendedPath currentPath = this.getCurrentPath(); // TODO этот кэш устаревает
        @Nullable ExtendedPath currentPath = this.getCurrentPath();
        boolean noPathCached = this.noPath(currentPath);

        if (!noPathCached) {
            if (this.canNavigate()) {
                this.pathFollow();

            } else if (currentPath != null && currentPath.getCurrentPathIndex() < currentPath.getCurrentPathLength()) {
                final Vec3d entityPosVec = this.getEntityPosition();
                final Vec3d pathCurrentPosVec = currentPath.getVectorFromIndex(this.entity, currentPath.getCurrentPathIndex());

                if (
                        entityPosVec.y > pathCurrentPosVec.y
                        && !this.entity.onGround && MathHelper.floor(entityPosVec.x) == MathHelper.floor(pathCurrentPosVec.x)
                        && MathHelper.floor(entityPosVec.z) == MathHelper.floor(pathCurrentPosVec.z)
                ) {
                    currentPath.setCurrentPathIndex(currentPath.getCurrentPathIndex() + 1);
                }
            }

            this.debugPathFinding(); // empty method

            /*
            Обновить ссылку на текущий Path - так как асинхронные вычисления могли обновить this.currentPath
            в процессе работы этого метода.
             */
            currentPath = this.getCurrentPath();
            noPathCached = this.noPath(currentPath);

            try {
                if (!noPathCached) {
                    Vec3d entityPosOnPath = currentPath.getPosition(this.entity);
//                BlockPos blockpos = (new BlockPos(entityPosOnPath)).down();
//                AxisAlignedBB axisalignedbb = this.world.getBlockState(blockpos).getBoundingBox(this.world, blockpos);
                    final AsyncBlockPosPool.AnotherPooledMutableBlockPos blockPos = AsyncBlockPosPool.retain(
                            MathHelper.floor(entityPosOnPath.x),
                            MathHelper.floor(entityPosOnPath.y) - 1,
                            MathHelper.floor(entityPosOnPath.z)
                    );
                    final IBlockAccess blockAccess = this.getBlockAccess();
                    final AxisAlignedBB axisalignedbb = blockAccess.getBlockState(blockPos).getBoundingBox(blockAccess, blockPos);
                    entityPosOnPath = entityPosOnPath.subtract(0.0D, 1.0D - axisalignedbb.maxY, 0.0D);
                    this.entity.getMoveHelper().setMoveTo(entityPosOnPath.x, entityPosOnPath.y, entityPosOnPath.z, this.speed);
                }

            } catch (final ArrayIndexOutOfBoundsException e1) {
                /*
                Врррум, врррум! Гонки данных!
                 */

                final Vec3d targetVec;

                final @Nullable EntityLivingBase attackTarget = this.entity.getAttackTarget();
                if (attackTarget != null) {
                    targetVec = new Vec3d(
                            attackTarget.posX,
                            attackTarget.posY + attackTarget.width / 2D,
                            attackTarget.posZ
                    );

                } else {
                    final BlockPos targetPos = this.getTargetPos();
                    if (targetPos != null) {
                        targetVec = new Vec3d(
                                targetPos.getX() + SHIFT_CENTER,
                                targetPos.getY() + SHIFT_CENTER,
                                targetPos.getZ() + SHIFT_CENTER
                        );

                    } else {
                        targetVec = null;
                    }
                }

                if (targetVec != null) {
                    this.entity.getMoveHelper().setMoveTo(targetVec.x, targetVec.y, targetVec.z, this.speed);
                }
            }
        }

//        this.debugOnStuck(); // TODO remove debug
    }

    public static final int PATH_SHORTENING_INTERVAL = 5;

    @Override
    protected void pathFollow() {
        final Vec3d entityPosVec = this.getEntityPosition();
        final ExtendedPath currentPath = this.getCurrentPath();

        int effectivePathLength = currentPath.getCurrentPathLength();

        // Код, необходимый для сокращения пути, которое в цикле тика отключено
        if (false) {
            for (int pathIndex = currentPath.getCurrentPathIndex(); pathIndex < currentPath.getCurrentPathLength(); ++pathIndex) {
                if ((double) currentPath.getPathPointFromIndex(pathIndex).y != Math.floor(entityPosVec.y)) {
                    effectivePathLength = pathIndex;
                    break;
                }
            }
        }

        this.maxDistanceToWaypoint = this.entity.width > 0.75F ? this.entity.width / 2.0F : 0.75F - this.entity.width / 2.0F;
        final Vec3d pathCurrentPos = currentPath.getCurrentPos();

        if (
                MathHelper.abs((float) (this.entity.posX - (pathCurrentPos.x + 0.5D))) < this.maxDistanceToWaypoint
                && MathHelper.abs((float) (this.entity.posZ - (pathCurrentPos.z + 0.5D))) < this.maxDistanceToWaypoint
                && Math.abs(this.entity.posY - pathCurrentPos.y) < 1.0D
        ) {
            currentPath.setCurrentPathIndex(currentPath.getCurrentPathIndex() + 1);
        }

//        final int effectiveWidth = MathHelper.ceil(this.entity.width);
//        final int effectiveHeight = MathHelper.ceil(this.entity.height);
        final int effectiveWidth = 1;
        final int effectiveHeight = 1;

//        for (int lastPointIndex = effectivePathLength - 1; lastPointIndex >= currentPath.getCurrentPathIndex(); --lastPointIndex) {
//            if (this.isDirectPathBetweenPoints(entityPosVec, currentPath.getVectorFromIndex(this.entity, lastPointIndex), effectiveWidth, effectiveHeight, effectiveWidth)) {
//                currentPath.setCurrentPathIndex(lastPointIndex);
//                break;
//            }
//        }

        // TODO разобраться с этим делом
        // TODO на самом деле, не нужно срезать путь в цикле тика - каждое вычисление пути срезает по прямой, и этого достаточно.
        if (false && this.totalTicks % PATH_SHORTENING_INTERVAL == 0) {
            if (isAsync()) {
                final int finalEffectivePathLength = effectivePathLength;
                executor().submitBatch(() -> {

                    shortenPath(currentPath, finalEffectivePathLength, entityPosVec, effectiveWidth, effectiveHeight);

                });

            } else {
                shortenPath(currentPath, effectivePathLength, entityPosVec, effectiveWidth, effectiveHeight);
            }
        }

        // TODO remove
//        if (true) {
//            shortenPath(currentPath, effectivePathLength, entityPosVec, effectiveWidth, effectiveHeight);
//        }

        this.checkForStuck(entityPosVec);
    }

    @AsyncCallIsPossible
    protected static Vec3d getVectorFromPathIndex(final ExtendedPath path, final EntityDataProvider entityIn, final int index) {
        double d0 = (double) path.getPathPoints()[index].x + (double) ((int) (entityIn.getWidth() + 1.0F)) * 0.5D;
        double d1 = (double) path.getPathPoints()[index].y;
        double d2 = (double) path.getPathPoints()[index].z + (double) ((int) (entityIn.getWidth() + 1.0F)) * 0.5D;
        return new Vec3d(d0, d1, d2);
    }

    @AsyncCallIsPossible
    protected void shortenPath(final @Nullable Path origin) {
        if (!(origin instanceof ExtendedPath)) {
            return;
        }
        final ExtendedPath path = (ExtendedPath) origin;

        if (path.getPathPoints() == null || path.getPathPoints().length <= 0) {
            return;
        }

        // TODO проверка
//        final @Nullable EntityLivingBase attackTarget = this.entity.getAttackTarget();
//        if (attackTarget == null) {
//            return;
//        }
//        if (this.entity.getDistance(attackTarget) <= 6) {
//            return;
//        }

        final Vec3d entityPosVec = this.getEntityPosition();

        int effectivePathLength = path.getCurrentPathLength();
        for (int pathIndex = path.getCurrentPathIndex(); pathIndex < path.getCurrentPathLength(); ++pathIndex) {
            if ((double) path.getPathPointFromIndex(pathIndex).y != Math.floor(entityPosVec.y)) {
                effectivePathLength = pathIndex;
                break;
            }
        }

        final int effectiveWidth = MathHelper.ceil(this.entityData.getWidth());
        final int effectiveHeight = MathHelper.ceil(this.entityData.getHeight());

        shortenPath(path, effectivePathLength, entityPosVec, effectiveWidth, effectiveHeight);
    }

    @AsyncCallIsPossible
    protected void shortenPath(
            final ExtendedPath path, final int effectivePathLength,
            final Vec3d entityPosVec, final int effectiveWidth, final int effectiveHeight
    ) {
        for (int lastPointIndex = effectivePathLength - 1; lastPointIndex >= path.getCurrentPathIndex(); --lastPointIndex) {
            if (this.isDirectPathBetweenPoints(
                    entityPosVec,
//                            currentPath.getVectorFromIndex(this.entity, lastPointIndex),
                    getVectorFromPathIndex(path, this.entityData, lastPointIndex),
                    effectiveWidth, effectiveHeight, effectiveWidth
            )) {
                path.setCurrentPathIndex(lastPointIndex);
                break;
            }
        }
    }

    private Vec3d previousVector = null;
    private Vec3d currentVector = null;
    private double stuckDistance = 0.15;
    private final int defaultStuckCounter = 20;
    private int stuckCounter = defaultStuckCounter;
    private int debugMessageInterval = 10;
    private void debugOnStuck() {
        if (true) {
            return;
        }

        if (this.entity.getAttackTarget() == null) {
            return;
        }

        this.previousVector = this.currentVector;
        this.currentVector = new Vec3d(this.entity.posX, this.entity.posY, this.entity.posZ);

        if (this.previousVector == null || this.currentVector == null) {
            return;
        }

        final double shiftX = Math.abs(this.currentVector.x - this.previousVector.x);
        final double shiftZ = Math.abs(this.currentVector.z - this.previousVector.z);

        if (shiftX <= stuckDistance || shiftZ <= stuckDistance) {
            stuckCounter--;
            stuckCounter = Math.max(stuckCounter, 0);
        } else {
            stuckCounter = defaultStuckCounter;
        }

        if (stuckCounter <= 0) {
            if (this.entity.ticksExisted % debugMessageInterval == 0) {
                printDebug();
            }
        }
    }

    private void printDebug() {
        final String debugString = getNavigatorOwner() + "  "
                + "Current path: " + getCurrentPathObj() + separator()
                + "Path index/length: " + getCurrentPathIndexAndLength() + separator()
//                + "Attack target: " + (
//                        this.entity.getAttackTarget() == null ? null : this.entity.getAttackTarget().getClass().getSimpleName()
//                ) + separator()
                + "Entity pos: " + (new BlockPos(this.entity)).toString() + separator()
                + "Target pos: " + this.targetPos.toString() + separator()
                + "Path's first point pos: " + printFirstPathPointPos() + separator()
                + "Path's last point pos: " + printLastPathPointPos()
                ;

        for (EntityPlayer player : this.entity.world.playerEntities) {
            player.sendMessage(new TextComponentString(debugString));
        }
    }

    private String separator() {
        return " || ";
    }

    private String getNavigatorOwner() {
        return "<" + this.entity.getEntityId() + "/" + this.entity.getClass().getSimpleName() + ">";
    }

    private String getCurrentPathObj() {
        if (this.currentPath == null) {
            return "null";
        }
        return this.currentPath.getClass().getSimpleName() + "@" + this.currentPath.toString().split("@")[1];
    }

    private String getCurrentPathIndexAndLength() {
        if (this.currentPath == null) {
            return "";
        }
        return this.currentPath.getCurrentPathIndex() + "/" + this.currentPath.getCurrentPathLength();
    }

    private String printFirstPathPointPos() {
        final Path path = this.currentPath;
        if (path == null || path.points == null || path.points.length <= 0) {
            return "ERROR!";
        }
        return pathPointPos(path, 0);
    }

    private String printLastPathPointPos() {
        final Path path = this.currentPath;
        if (path == null || path.points == null || path.points.length <= 0) {
            return "ERROR!";
        }
        return pathPointPos(path, path.points.length - 1);
    }

    private String pathPointPos(final Path path, final int index) {
        return (new BlockPos(
                path.points[index].x, path.points[index].y, path.points[index].z
        )).toString();
    }

    @Override
    public boolean noPath() {
        final @Nullable ExtendedPath currentPath = this.getCurrentPath();
//        return currentPath == null || currentPath.isFinished();
        return noPath(currentPath);
    }

    public boolean noPath(final ExtendedPath path) {
        return path == null || path.isFinished();
    }

    @Override
    public void clearPath() {
        writePathToField(null);
    }

    /**
     * Смысл изменений:
     * - Читать данные не из Entity-объекта напрямую (небезопасно для потоков),
     * а из EntityDataProvider-объекта (независимая копия данных)
     */
    @Override
    @AsyncCallIsPossible
    protected Vec3d getEntityPosition() {
        return new Vec3d(
                this.entityData.getPosXExact(),
                (double) this.getPathablePosY(),
                this.entityData.getPosZExact()
        );
    }

    /**
     * Смысл изменений:
     * - Читать данные не из Entity-объекта напрямую (небезопасно для потоков),
     * а из EntityDataProvider-объекта (независимая копия данных)
     * - Заменить 'new BlockPos()' на пул мутабельных объектов, это более полезно для GC
     */
    @AsyncCallIsPossible
    private int getPathablePosY() {
        if (this.entityData.isInWater() && this.getCanSwim()) {
            int i = (int) this.entityData.getHitBox().minY;
            final AsyncBlockPosPool.AnotherPooledMutableBlockPos pos = AsyncBlockPosPool.retain(
                    MathHelper.floor(this.entityData.getPosXExact()),
                    i,
                    MathHelper.floor(this.entityData.getPosZExact())
            );
            Block block = this.worldImitation.getBlockState(pos).getBlock();
            int j = 0;

            while (block == Blocks.FLOWING_WATER || block == Blocks.WATER) {
                ++i;
                pos.setPos(
                        MathHelper.floor(this.entityData.getPosXExact()),
                        i,
                        MathHelper.floor(this.entityData.getPosZExact())
                );
                block = this.worldImitation.getBlockState(pos).getBlock();
                ++j;

                if (j > 16) {
                    AsyncBlockPosPool.release(pos);
                    return (int) this.entityData.getHitBox().minY;
                }
            }

            AsyncBlockPosPool.release(pos);
            return i;

        } else {
            return (int) (this.entityData.getHitBox().minY + SHIFT_CENTER);
        }
    }

    @Override
    protected void removeSunnyPath() {
        final @Nullable ExtendedPath currentPath = this.getCurrentPath();
        removeSunnyPath_Actual(currentPath);
    }

    private void removeSunnyPath_Actual(final @Nullable ExtendedPath path) {
        if (path != null) {
            for (int i = 0; i < path.getCurrentPathLength(); ++i) {

                // TODO заменить на ExtendedPathPoint
                final PathPoint pathpoint = path.getPathPointFromIndex(i);
                final PathPoint pathpoint1 = i + 1 < path.getCurrentPathLength() ? path.getPathPointFromIndex(i + 1) : null;
//                final IBlockState iblockstate = this.world.getBlockState(new BlockPos(pathpoint.x, pathpoint.y, pathpoint.z));
                final AsyncBlockPosPool.AnotherPooledMutableBlockPos blockPos = AsyncBlockPosPool.retain(pathpoint.x, pathpoint.y, pathpoint.z);
                final IBlockState iblockstate = getBlockAccess().getBlockState(blockPos);
                final Block block = iblockstate.getBlock();

                if (block == Blocks.CAULDRON) {
                    path.setPoint(i, pathpoint.cloneMove(pathpoint.x, pathpoint.y + 1, pathpoint.z));

                    if (pathpoint1 != null && pathpoint.y >= pathpoint1.y) {
                        path.setPoint(i + 1, pathpoint1.cloneMove(pathpoint1.x, pathpoint.y + 1, pathpoint1.z));
                    }
                }

                AsyncBlockPosPool.release(blockPos);
            }
        }
    }

    @Override
    @AsyncCallIsPossible
    protected boolean isDirectPathBetweenPoints(
            final Vec3d posVec31, final Vec3d posVec32,
            int sizeX, final int sizeY, int sizeZ
    ) {
        int i = MathHelper.floor(posVec31.x);
        int j = MathHelper.floor(posVec31.z);
        double d0 = posVec32.x - posVec31.x;
        double d1 = posVec32.z - posVec31.z;
        final double d2 = d0 * d0 + d1 * d1;

        if (d2 < 1.0E-8D) {
            return false;

        } else {
            final double d3 = 1.0D / Math.sqrt(d2);
            d0 = d0 * d3;
            d1 = d1 * d3;
            sizeX = sizeX + 2;
            sizeZ = sizeZ + 2;

            if (!this.isSafeToStandAt(i, (int) posVec31.y, j, sizeX, sizeY, sizeZ, posVec31, d0, d1)) {
                return false;

            } else {
                sizeX = sizeX - 2;
                sizeZ = sizeZ - 2;
                final double d4 = 1.0D / Math.abs(d0);
                final double d5 = 1.0D / Math.abs(d1);
                double d6 = (double)i - posVec31.x;
                double d7 = (double)j - posVec31.z;

                if (d0 >= 0.0D) {
                    ++d6;
                }

                if (d1 >= 0.0D) {
                    ++d7;
                }

                d6 = d6 / d0;
                d7 = d7 / d1;
                int k = d0 < 0.0D ? -1 : 1;
                int l = d1 < 0.0D ? -1 : 1;
                final int i1 = MathHelper.floor(posVec32.x);
                final int j1 = MathHelper.floor(posVec32.z);
                int k1 = i1 - i;
                int l1 = j1 - j;

                while (k1 * k > 0 || l1 * l > 0) {
                    if (d6 < d7) {
                        d6 += d4;
                        i += k;
                        k1 = i1 - i;

                    } else {
                        d7 += d5;
                        j += l;
                        l1 = j1 - j;
                    }

                    if (!this.isSafeToStandAt(i, (int) posVec31.y, j, sizeX, sizeY, sizeZ, posVec31, d0, d1)) {
                        return false;
                    }
                }

                return true;
            }
        }
    }

    @AsyncCallIsPossible
    private boolean isSafeToStandAt(
            final int x, final int y, final int z, final int sizeX, final int sizeY, final int sizeZ,
            final Vec3d vec31, final double p_179683_8_, final double p_179683_10_
    ) {
        int i = x - sizeX / 2;
        int j = z - sizeZ / 2;

        if (!this.isPositionClear(i, y, j, sizeX, sizeY, sizeZ, vec31, p_179683_8_, p_179683_10_)) {
            return false;

        } else {
            for (int k = i; k < i + sizeX; ++k) {
                for (int l = j; l < j + sizeZ; ++l) {

                    double d0 = (double)k + 0.5D - vec31.x;
                    double d1 = (double)l + 0.5D - vec31.z;

                    if (d0 * p_179683_8_ + d1 * p_179683_10_ >= 0.0D) {
//                        PathNodeType pathnodetype = this.nodeProcessor.getPathNodeType(this.world, k, y - 1, l, this.entity, sizeX, sizeY, sizeZ, true, true);
                        ExtendedPathNodeType pathnodetype = this.getActualNodeProcessor().getPathNodeTypeAAA(
                                this.worldImitation, k, y - 1, l, this.entityData, sizeX, sizeY, sizeZ, true, true
                        );

                        if (pathnodetype == ExtendedPathNodeType.WATER) {
                            return false;
                        }

                        if (pathnodetype == ExtendedPathNodeType.LAVA) {
                            return false;
                        }

                        if (pathnodetype == ExtendedPathNodeType.OPEN) {
                            return false;
                        }

                        pathnodetype = this.getActualNodeProcessor().getPathNodeTypeAAA(
                                this.worldImitation, k, y, l, this.entityData, sizeX, sizeY, sizeZ, true, true
                        );
//                        final float f = this.entity.getPathPriority(pathnodetype);
                        final float f = EntityPathPriority.getPathPriority(this.entityData, pathnodetype);

                        if (f < ExtendedPathNodeType.Constants.NORMAL_PRIORITY || f >= ExtendedPathNodeType.Constants.DANGER_PRIORITY) {
                            return false;
                        }

                        if (pathnodetype == ExtendedPathNodeType.DAMAGE_FIRE
                                || pathnodetype == ExtendedPathNodeType.DANGER_FIRE
                                || pathnodetype == ExtendedPathNodeType.DAMAGE_OTHER
                        ) {
                            return false;
                        }
                    }
                }
            }

            return true;
        }
    }

    @AsyncCallIsPossible
    private boolean isPositionClear(
            final int x, final int y, final int z, final int sizeX, final int sizeY, final int sizeZ,
            final Vec3d p_179692_7_, final double p_179692_8_, final double p_179692_10_
    ) {
        final AsyncBlockPosPool.AnotherPooledMutableBlockPos pos1 = AsyncBlockPosPool.retain(x, y, z);
        final AsyncBlockPosPool.AnotherPooledMutableBlockPos pos2 = AsyncBlockPosPool.retain(x + sizeX - 1, y + sizeY - 1, z + sizeZ - 1);

//        for (final BlockPos blockpos : BlockPos.getAllInBox(new BlockPos(x, y, z), new BlockPos(x + sizeX - 1, y + sizeY - 1, z + sizeZ - 1))) {
        for (final BlockPos blockpos : BlockPos.getAllInBox(pos1, pos2)) {
            final double d0 = (double) blockpos.getX() + 0.5D - p_179692_7_.x;
            final double d1 = (double) blockpos.getZ() + 0.5D - p_179692_7_.z;

            if (d0 * p_179692_8_ + d1 * p_179692_10_ >= 0.0D) {
                final Block block = this.getBlockAccess().getBlockState(blockpos).getBlock();

                if (!block.isPassable(this.getBlockAccess(), blockpos)) {
                    AsyncBlockPosPool.release(pos1, pos2);
                    return false;
                }
            }
        }

        AsyncBlockPosPool.release(pos1, pos2);
        return true;
    }

    @Override
    public boolean canEntityStandOnPos(final BlockPos pos) {
//        return this.world.getBlockState(pos.down()).isFullBlock();
        final AsyncBlockPosPool.AnotherPooledMutableBlockPos pooledPos = AsyncBlockPosPool.retain(
                pos.getX(),
                pos.getY() - 1,
                pos.getZ()
        );
        final boolean result = getBlockAccess().getBlockState(pooledPos).isFullBlock();
        AsyncBlockPosPool.release(pooledPos);
        return result;
    }


    /*
    Custom code
     */

    /**
     * (В этом классе небольшая путаница с названиями - слишком много '_Async'-методов...)
     * Это универсальный метод, используемый везде: в логике 'getPathToPos_AsyncFallback()' (асинхронно вычислить Path до BlockPos),
     * в логике 'getPathToEntity_AsyncFallback()' (асинхронно вычислить Path до Entity),
     * и так же он может быть использован в полностью асинхронных вычислениях (то есть - без кэша).
     */
    @AsyncCallOnly
    private ExtendedPath getPathToPos_AsyncActual(final BlockPos pos, final boolean updateTargetPosField) {
        if (updateTargetPosField) {
            writeBlockPosToField(pos);
        }
        return getPathToPos_AsyncActual(pos);
    }

    @AsyncCallOnly
    private ExtendedPath getPathToPos_AsyncActual(final BlockPos pos) {
        final float maxDistance = this.getPathSearchRange();
//        return getActualPathFinder().findPath_Actual(this.worldImitation, this.entityData, pos, maxDistance);
        return getPathToPos_PathFinderCall(pos, maxDistance);
    }

//    @AsyncCallOnly
    @AsyncCallIsPossible
    private ExtendedPath getPathToPos_PathFinderCall(final BlockPos pos, final float maxDistance) {
        return getActualPathFinder().findPath_Actual(this.worldImitation, this.entityData, pos, maxDistance);
    }

    @AsyncCallIsPossible
    private ExtendedPath getPathToPos_Async_ReachingNormal(final BlockPos pos) {
        final float maxDistance = this.getPathSearchRange();
        CustomPathFinder pathFinder = this.getActualPathFinder();

        if (this.isDiggingEnabled()) {
            /*
            Нужно менять состояние вкл/выкл копания только если копание уже включено в навигаторе
             */
            pathFinder.disableDigging();
        }

        try {
//            return pathFinder.findPath_Actual(this.worldImitation, this.entityData, pos, maxDistance);
            return getPathToPos_PathFinderCall(pos, maxDistance);

        } finally {
            if (this.isDiggingEnabled()) {
                pathFinder.enableDigging();
            }
        }
    }

    /**
     * Получить асинхронно путь к этому BlockPos.
     * Ключевая особенность - этот метод рассчитан на работу с обычным (синхронным) кодом,
     * поэтому асинхронные вычисления вступят в силу позже, а в данный момент (синхронно)
     * будет передан кэшированный путь, вычисленный ранее асинхронно.
     * Отсюда и название - "fallback", как костыль для работы асинхронных вычислений в синхронном коде.
     */
    @Nullable
    private ExtendedPath getPathToPos_AsyncFallback(final BlockPos pos, final boolean updateTargetPosField) {
        callPathUpdateForPos(pos);
        if (updateTargetPosField) {
            writeBlockPosToField(pos);
        }
        return getPathToPos_FromCache(pos);
    }

    private void callPathUpdateForPos(final BlockPos pos) {
        callPathUpdateForPos(pos, false);
    }

    private void callPathUpdateForPos(final BlockPos pos, final boolean shortenPath) {
        final int x = pos.getX();
        final int y = pos.getY();
        final int z = pos.getZ();

        executor().submitBatch(() -> {

            calculateAndUpdatePathToXYZ(x, y, z, shortenPath);

        });
    }

    @Nullable
    private ExtendedPath getPathToPos_FromCache(final BlockPos pos) {
//        return this.getXYZPathFromCache(
//                pos.getX(),
//                pos.getY(),
//                pos.getZ()
//        );

        final ExtendedPath pathFromCache = this.getXYZPathFromCache(pos.getX(), pos.getY(), pos.getZ());

        /*
        Предотвращение бага: Иногда, моб на долю секунды использует путь, который находится вообще не там где его цель,
        но где цель могла стоять секунду-другую назад. Вероятнее всего, это связано с кэшем.
        (Баг появляется, если цель (игрок) бегает кругами вокруг моба на площадке 30x30)
         */
        if (isCachedPathSuitable(pathFromCache)) {
            return pathFromCache;

        } else {
            /*
            На случай, если в кэше сохранён путь к соседней позиции, недалеко от целевых координат
             */
            final @Nullable ExtendedPath pathToNeighbor = getXYZPathFromNearbyXYZCache(
                    pos.getX(), pos.getY(), pos.getZ()
            );

            if (pathToNeighbor != null) {
                return pathToNeighbor;

            } else {
                return null;
            }
        }
    }

    @Nullable
    private ExtendedPath getPathToEntity_AsyncFallback(final Entity entity) {
//        return getPathToEntity_AsyncFallback(entity, true);
        return getPathToEntity_AsyncFallback(entity, true); // TODO вернуть true
    }

    @Nullable
    private ExtendedPath getPathToEntity_AsyncFallback(final Entity entity, final boolean writePosToField) {
        return getPathToEntity_AsyncFallback(entity, writePosToField, true);
    }

    /**
     * Получить асинхронно путь к этому Entity.
     * Ключевая особенность - этот метод рассчитан на работу с обычным (синхронным) кодом,
     * поэтому асинхронные вычисления вступят в силу позже, а в данный момент (синхронно)
     * будет передан кэшированный путь, вычисленный ранее асинхронно.
     * Отсюда и название - "fallback", как костыль для работы асинхронных вычислений в синхронном коде.
     */
    @Nullable
    private ExtendedPath getPathToEntity_AsyncFallback(final Entity entity, final boolean writePosToField, final boolean requestNewPath) {
        /*
        Некоторые вызовы можно отнести к "Я просто спросить", им не нужно менять внутренние состояния навигатора
        (записывать новый BlockPos в поле)
         */
        if (writePosToField) {
            final BlockPos pos = new BlockPos(entity);
            writeBlockPosToField(pos);
        }

        /*
        Вызовы, относящиеся к системе Reaching, предполагается, что будут происходить лишь с большой задержкой.
        За время этой задержки, моб уже гарантированно успеет сделать несколько вызовов обновления пути до Entity цели,
        и если все эти вызовы вернули null, то запрашивать путь ещё раз не имеет смысла.
         */
        if (requestNewPath) {
            callPathUpdateForEntity(entity);
        }

        return getPathToEntity_FromCache(entity);
    }

    @Nullable
    private ExtendedPath getPathToEntity_FromCache(final Entity entity) {
//        return this.getEntityPathFromCache(entity.getEntityId());

        final ExtendedPath fromCache = this.getEntityPathFromCache(entity.getEntityId());

        /*
        Предотвращение бага: Иногда, моб на долю секунды использует путь, который находится вообще не там где его цель,
        но где цель могла стоять секунду-другую назад. Вероятнее всего, это связано с кэшем.
        (Баг появляется, если цель (игрок) бегает кругами вокруг моба на площадке 30x30)
         */
        if (isCachedPathSuitable(fromCache)) {
            return fromCache;

        } else {
            /*
            На случай, если в кэше сохранён путь до той позиции, где стоит целевой моб
             */
            final AsyncBlockPosPool.AnotherPooledMutableBlockPos entityPos = AsyncBlockPosPool.retain(entity);
            final ExtendedPath cachedPathToXYZ = this.getXYZPathFromCache(
                    entityPos.getX(), entityPos.getY(), entityPos.getZ()
            );

            if (isCachedPathSuitable(cachedPathToXYZ)) {
                return cachedPathToXYZ;

            } else {
                /*
                На случай, если в кэше сохранён путь к соседней позиции, недалеко от координат целевого моба
                 */
                final @Nullable ExtendedPath pathToNeighbor = getXYZPathFromNearbyXYZCache(
                        entityPos.getX(), entityPos.getY(), entityPos.getZ()
                );

                if (pathToNeighbor != null) {
                    return pathToNeighbor;

                } else {
                    return null;
                }
            }
        }
    }

    private void callPathUpdateForEntity(final Entity entity) {
        callPathUpdateForEntity(entity, false);
    }

//    private void callPathUpdateForEntity(final Entity entity) {
    private void callPathUpdateForEntity(final Entity entity, final boolean shortenPath) {
        final int entityID = entity.getEntityId();
        final int entityX = MathHelper.floor(entity.posX);
        final int entityY = MathHelper.floor(entity.posY);
        final int entityZ = MathHelper.floor(entity.posZ);

        executor().submitBatch(() -> {

            calculateAndUpdatePathToEntity(entityX, entityY, entityZ, entityID, shortenPath);

        });
    }

    @AsyncCallOnly
    private void calculateAndUpdatePathToEntity(
            final int entityX, final int entityY, final int entityZ, final int entityId
    ) {
        calculateAndUpdatePathToEntity(entityX, entityY, entityZ, entityId, false);
    }

    @AsyncCallOnly
    private void calculateAndUpdatePathToEntity(
            final int entityX, final int entityY, final int entityZ, final int entityId,
            final boolean shortenPath // TODO redundant
    ) {
        final ExtendedPath asyncCalculatedPath = this.getPathToEntityLiving_AsyncActual(entityX, entityY, entityZ, false);

//        /*
//        Сразу же после вычисления, сократить (то есть, срезать) путь
//         */
//        shortenPath(asyncCalculatedPath);
//        if (shortenPath) {
        if (shortenPath || true) {
            shortenPath(asyncCalculatedPath);
        }

        this.updateCachedPathEntity(entityId, asyncCalculatedPath);

        /*
        Сохранить вычисленный путь как отложенный, чтобы применить в следующем тике, если цель для атаки не изменилась
         */
        addDelayedEntityPath(entityId, asyncCalculatedPath);

        /*
        Путь до сущности - это так же пути до координат XYZ, где она стоит.
        Это важно, так как некоторая логика в навигаторе использует путь к XYZ, а не к Entity.
         */
        final BlockPos center = this.getXYZCenter();
        final long blockPosID = BlockPos2Long.pack(entityX, entityY, entityZ, center);
        this.updateCachedPathXYZ(blockPosID, asyncCalculatedPath);
    }

    /**
     * (Небольшая путаница с названиями в этом классе - очередной '_Async' метод)
     * Этот метод вычисляет асинхронно путь до сущности, чтобы другой метод сохранил его в кэш.
     */
    @AsyncCallOnly
    private ExtendedPath getPathToEntityLiving_AsyncActual(
            final int entityX, final int entityY, final int entityZ,
            final boolean canNavigateCheck
    ) {
        // TODO бесполезная проверка
//        if (canNavigateCheck) {
//            if (!this.canNavigate()) {
//                return null;
//            }
//        }

        final AsyncBlockPosPool.AnotherPooledMutableBlockPos pos = AsyncBlockPosPool.retain(entityX, entityY, entityZ);
        // TODO Могут ли возникнуть ситуации, когда обновлять поле 'targetPos' не стоит?
        final ExtendedPath path = getPathToPos_AsyncActual(pos, true);
        AsyncBlockPosPool.release(pos);
        return path;
    }

    @AsyncCallOnly
    private void calculateAndUpdatePathToXYZ(
            final int x, final int y, final int z
    ) {
        calculateAndUpdatePathToXYZ(x, y, z, false);
    }

    @AsyncCallOnly
    private void calculateAndUpdatePathToXYZ(
            final int x, final int y, final int z,
            final boolean shortenPath // TODO redundant
    ) {
        final AsyncBlockPosPool.AnotherPooledMutableBlockPos pos = AsyncBlockPosPool.retain(x, y, z);
        // TODO Могут ли возникнуть ситуации, когда обновлять поле 'targetPos' не стоит?
        final ExtendedPath asyncCalculatedPath = this.getPathToPos_AsyncActual(pos, true);

        /*
        Сразу же после вычисления, сократить (то есть, срезать) путь
         */
        shortenPath(asyncCalculatedPath);

        final BlockPos center = this.getXYZCenter();
        final long blockPosID = BlockPos2Long.pack(x, y, z, center);

        this.updateCachedPathXYZ(blockPosID, asyncCalculatedPath);

        this.addDelayedXYZPath(pos, asyncCalculatedPath);

        AsyncBlockPosPool.release(pos);
    }

    protected void updatePathIfRequired(final BlockPos targetPos) {
        /*
        Если моб подошёл вплотную к цели - асинхронное вычисление может сбоить (моб будет вертеться и дёргаться),
        лучше использовать обычное вычисление пути. Это не окажет серьёзного влияния на производительность,
        потому что путь будет короткий, и не так много мобов могут стоять к игроку вплотную.
         */
        if (isCloseEnoughToTarget(targetPos.getX(), targetPos.getY(), targetPos.getZ())) {
            callPathUpdateForPos(targetPos);
            writePathToField(null);
            writePathToField(this.getPathToPos_Normal(targetPos, true));
            return;
        }

        /*
        Не нужно пересчитывать путь, если текущий путь всё ещё валидный.
        Для случаев, когда путь достаточно маленький, и моб может пройти напрямик до последнего узла пути.
         */
//        if (pathUpdateCondition$shortEnoughOrDirectPath()) {
        if (false && pathUpdateCondition$shortEnoughOrDirectPath()) { // TODO remove debug
            return;
        }

        writePathToField(null);
//        writePathToField(this.getPathToPos(targetPos));
//        writePathToField(this.getPathToPos_pathUpdate(targetPos, true));
        writePathToField(this.getPathToPos_pathUpdate(targetPos, false));
    }

    /**
     * Вызывается из метода 'updatePath()'
     */
    @Nullable
    protected Path getPathToPos_pathUpdate(final BlockPos pos, final boolean updateTargetPosField) {
        final Path path;

        /*
        Стандартная логика
         */
        if (!isAsync()) {
//            return getPathToPos(pos);
            path = getPathToPos(pos);

        } else {
            path = this.getPathToPos_AsyncFallback(pos, updateTargetPosField);
        }

//        return this.getPathToPos_AsyncFallback(pos, updateTargetPosField);

        /*
        Важно срезать путь здесь, чтобы моб не ходил лесенкой. Так как вызов срезания пути каждый тик я убрал.
         */
        shortenPath(path);

        return path;
    }

    public static final int PATH_LENGTH_TO_UPDATE = 24;
    protected boolean pathUpdateCondition$shortEnoughOrDirectPath() {
        final ExtendedPath currentPath = this.getCurrentPath();
        if (currentPath == null || currentPath.getPathPoints() == null || currentPath.getPathPoints().length <= 0) {
            return false;
        }

        /*
        Если путь слишком длинный - слишком многие факторы могут вмешаться и сделать его невалидным,
        Да и проверка 'isDirectPath', скорее всего, будет неэффективной
         */
        if (currentPath.pathLength > PATH_LENGTH_TO_UPDATE) {
            return false;
        }

//        final int lastPointIndex = currentPath.getPathPoints().length - 1;
        final int lastPointIndex = currentPath.pathLength - 1;

        final ExtendedPathPoint lastPoint = currentPath.getPathPoints()[lastPointIndex];
        final BlockPos targetPos = this.getTargetPos();
        /*
        Название метода 'isNearbyCacheCloseEnough()' может сбить с толку, так как он предназначен для другого.
        Но и здесь он подходит.
        Если конечная точка текущего пути слишком далеко от актуальной целевой точки - это невалидный путь.
         */
        if (!isNearbyCacheCloseEnough(
                lastPoint.x, lastPoint.y, lastPoint.z,
                targetPos.getX(), targetPos.getY(), targetPos.getZ()
        )) {
            return false;
        }

        final int width = MathHelper.ceil(this.entity.width);
        final int height = MathHelper.ceil(this.entity.height);
        final Vec3d entityPos = this.getEntityPosition();
        final Vec3d targetPosOnPath = currentPath.getVectorFromIndex(this.entity, lastPointIndex);

        /*
        Эта проверка предотвращает ситуации, когда игрок (цель для атаки) вмешался в мир, создав препятствие на пути моба.
        Есть препятствие -> нет прямого пути -> обновить путь.
        Нет препятствия -> продолжить текущий путь -> экономия времени ЦПУ.
         */
        return isDirectPathBetweenPoints(entityPos, targetPosOnPath, width, height, width);
    }

    protected boolean isCloseEnoughToTarget(final double x, final double y, final double z) {
        return isCloseEnoughToTarget((float) x, (float) y, (float) z);
    }

    public static final float CLOSE_ENOUGH_TO_NORMAL_PATH_CALC_XZ = 4.0F;
    protected boolean isCloseEnoughToTarget(final float x, final float y, final float z) {
        /*
        Если поблизости нет игроков - некому будет увидеть, как моб дёргается, подойдя вплотную к цели.
        :)
         */
        if (!anyPlayerNearby(MathHelper.floor(x), MathHelper.floor(y), MathHelper.floor(z))) {
            return false;
        }

        final float diffX = Math.abs( ((float) this.entity.posX) - x );
        final float diffZ = Math.abs( ((float) this.entity.posZ) - z );

        return diffX <= CLOSE_ENOUGH_TO_NORMAL_PATH_CALC_XZ || diffZ <= CLOSE_ENOUGH_TO_NORMAL_PATH_CALC_XZ;
    }

//    public static final int PLAYER_DISTANCE_TO_MOB = 48;
    public static final int PLAYER_DISTANCE_TO_MOB = 64;
    protected boolean anyPlayerNearby(final int x, final int y, final int z) {
        for (final EntityPlayer player : this.world.playerEntities) {
            if (player != null && !player.isDead) {
                if (Math.abs(MathHelper.floor(player.posX) - x) <= PLAYER_DISTANCE_TO_MOB
                        || Math.abs(MathHelper.floor(player.posZ) - z) <= PLAYER_DISTANCE_TO_MOB) {
                    return true;
                }
            }
        }

        return false;
    }

//    public static final float INVALID_CACHED_PATH_DISTANCE_DEFAULT = 4.0F;
//    public static final float INVALID_CACHED_PATH_DISTANCE_LONG = 8.0F;
//    public static final float INVALID_CACHED_PATH_DISTANCE_SHORT = 2.5F;
    public static final float INVALID_CACHED_PATH_DISTANCE_DEFAULT = 3.0F;
    public static final float INVALID_CACHED_PATH_DISTANCE_LONG = 6.0F;
    public static final float INVALID_CACHED_PATH_DISTANCE_SHORT = 2.0F;
    public static final float LONG_DISTANCE_TO_CALCULATE_INVALID_PATH = 24.0F;
    public static final float SHORT_DISTANCE_TO_CALCULATE_INVALID_PATH = 8.0F;

    public float getInvalidPathCacheDistance_Scaled(final BlockPos lastPointPos) {
        final double distanceToLastPoint = this.entity.getDistanceSq(lastPointPos);

        if (distanceToLastPoint > Square.square(LONG_DISTANCE_TO_CALCULATE_INVALID_PATH)) {
            return INVALID_CACHED_PATH_DISTANCE_LONG;
        }

        if (distanceToLastPoint <= Square.square(SHORT_DISTANCE_TO_CALCULATE_INVALID_PATH)) {
            return INVALID_CACHED_PATH_DISTANCE_SHORT;
        }

        return INVALID_CACHED_PATH_DISTANCE_DEFAULT;
    }

    private boolean isCachedPathSuitable(final ExtendedPath path) {
        if (path == null) {
            return false;
        }

        final ExtendedPathPoint[] points = path.getPathPoints();
        if (points == null || points.length <= 0) {
            return false;
        }

        final ExtendedPathPoint lastPoint = points[path.pathLength - 1];
        final AsyncBlockPosPool.AnotherPooledMutableBlockPos lastPointPos = AsyncBlockPosPool.retain(lastPoint);
        final BlockPos targetPos = this.getTargetPos();

        /*
        Если конечная точка (точка назначения) в этом пути ведёт намного дальше, чем находится реальная цель моба,
        значит этот кешированный путь невалиден.
         */
        if (lastPointPos.getDistance(
                targetPos.getX(),
                targetPos.getY(),
                targetPos.getZ()

        ) >= getInvalidPathCacheDistance_Scaled(lastPointPos)) {
            return false;
        }

        return true;
    }

    public void getPathToPos_AsyncCallBack(
            final BlockPos pos, final PathResultCallback callback, final PathResultCallback callbackFallback
    ) {
        getPathToPos_AsyncCallBack(pos, callback, callbackFallback, this.world.getMinecraftServer());
    }

    public void getPathToPos_AsyncCallBack(
            final BlockPos pos, final PathResultCallback callback, final PathResultCallback callbackFallback,
            final MinecraftServer server
    ) {
        if (server == null) {
            System.err.println("Server is null!");
            Crash.crashGame();
            return;
        }

        if (!this.canNavigate()) {
            if (callbackFallback == null) {
                return;
            }
            server.addScheduledTask(() -> callbackFallback.onPathReady(null));
            return;
        }

        final @Nullable ExtendedPath currentPath = this.getCurrentPath();
        if (currentPath != null && !currentPath.isFinished() && pos.equals(getTargetPos())) {
            server.addScheduledTask(() -> callback.onPathReady(currentPath));
            return;
        }

        executor().submitBatch(() -> {

//            final @Nullable Path asyncPath = getActualPathToPosAsync(pos);
//            final @Nullable Path asyncPath = getActualPathToPos(pos, false);
            final @Nullable Path asyncPath = getPathToPos_AsyncActual(pos, false);

//            // TODO remove debug
//            if (true) {
//                StringBuilder log = new StringBuilder();
//                for (final ExtendedPathPoint point : ((ExtendedPath) asyncPath).getPathPoints()) {
//                    log
//                            .append("{X=").append(point.x - pos.getX())
//                            .append(",Y=").append(point.y - pos.getY())
//                            .append(",Z=").append(point.z - pos.getZ())
//                            .append("},  ");
//                }
//
//                for (EntityPlayer player : server.getPlayerList().getPlayers()) {
//                    player.sendMessage(new TextComponentString(log.toString()));
//                }
//            }

            if (asyncPath != null && callback != null) {
                server.addScheduledTask(() -> callback.onPathReady(asyncPath));
            } else if (callbackFallback != null) {
                server.addScheduledTask(() -> callbackFallback.onPathReady(asyncPath));
            }

        });
    }


    /*
    The block digging feature
     */

    @Override
    public void enableDiggingMode() {
        this.diggingEnabled = true;
        for (final NewWalkNodeProcessor processor : this.ALL_NODE_PROCESSORS) {
            processor.enableDigging();
        }
    }

    @Override
    public void disableDiggingMode() {
        this.diggingEnabled = false;
        for (final NewWalkNodeProcessor processor : this.ALL_NODE_PROCESSORS) {
            processor.disableDigging();
        }
    }

    @Override
    public void updatePathAfterDiggingPermission() {
        // Цель для атаки не может быть null, т.к. ReachTaskSelectionLogic уже выполнил проверку о законности цели в самом начале
        // TODO неправильная логика: в асинхронном случае, будет использован кэщ, который на момент - null.
        //  Лучше использовать callback с отложенной установкой Path на следующем тике по готовности
//        this.tryMoveToEntityLiving(this.entity.getAttackTarget(), this.speed);
        final AsyncBlockPosPool.AnotherPooledMutableBlockPos pos = AsyncBlockPosPool.retain(this.entity.getAttackTarget());
        this.getPathToPos_AsyncCallBack(
                pos,
                path -> {
//                    // TODO remove debug
//                    if (path != null) {
//                        System.out.println("Path: " + path + " || Length: " + path.pathLength);
////                        if (this.entity.getAttackTarget() != null) {
////                            System.out.println("Distance to the target entity: " + path.getFinalPathPoint());
////                        }
//                    } else {
//                        System.out.println("Path is null!");
//                    }
                    this.setPath(path, this.speed);
                },
                null
        );
        AsyncBlockPosPool.release(pos);

        // TODO remove debug
        System.out.println("updatePathAfterDiggingPermission");
        for (EntityPlayer player : this.world.playerEntities) {
            player.sendMessage(new TextComponentString("updatePathAfterDiggingPermission"));
        }
    }

    private boolean applyDelayedPathEntity() {
        final @Nullable EntityLivingBase attackTarget = this.entity.getAttackTarget();
        if (attackTarget == null) {
            return false;
        }

        final int entityID = attackTarget.getEntityId();

        // Разместить блокировку synchronized здесь - выглядит более надёжным, чем несколько вызовов подряд, каждый со своим замком.
        final @Nullable ExtendedPath path;
        synchronized (this.delayedEntityPathMonitor) {
            final @Nullable CachedPathEntity cachedEntry = getDelayedPathEntity(entityID);
            if (cachedEntry == null) {
                return false;
            }

//            final @Nullable ExtendedPath path = cachedEntry.getPath();
            path = cachedEntry.getPath();
            if (path == null) {
                return false;
            }

            if (path.getCurrentPathLength() <= 0) {
                return false;
            }

            removeDelayedPathEntity(entityID);
        }

        return this.setPath(path, this.speed); // return true
    }

    private boolean applyDelayedPathXYZ() {
        final @Nullable ExtendedPath path;
        // Разместить блокировку synchronized здесь - выглядит более надёжным, чем несколько вызовов подряд, каждый со своим замком.
        synchronized (this.delayedXYZPathMonitor) {
            final BlockPos targetPos = this.getTargetPos();
            if (targetPos == null) {
                return false;
            }

            final @Nullable CachedPathRelativeXYZ cachedEntry = getDelayedPathXYZ(targetPos);
            if (cachedEntry == null) {
                return false;
            }

//            final @Nullable ExtendedPath path = cachedEntry.getPath();
            path = cachedEntry.getPath();
            if (path == null) {
                return false;
            }

            if (path.getCurrentPathLength() <= 0) {
                return false;
            }

            final long blockPosID = cachedEntry.getRelativeXYZ();
            removeDelayedPathXYZ(blockPosID);
        }

        return this.setPath(path, this.speed); // return true
    }

    private void updateTargetPos() {
        final @Nullable EntityLivingBase attackTarget = this.entity.getAttackTarget();
        if (attackTarget != null) {
            writeBlockPosToField(new BlockPos(attackTarget));
        }
    }

//    public static final float MAX_DEVIATION_TARGET_POS = 5.0F;
    public static final float MAX_DEVIATION_TARGET_POS = 3.5F; // TODO Это значение достаточно грамотное?
    private void followActualTarget() {
        final BlockPos targetPos = this.getTargetPos();
        if (targetPos == null) {
            return;
        }

        final @Nullable ExtendedPath currentPath = this.getCurrentPath();
        if (noPath(currentPath)) {
            return;
        }

        if (currentPath.getPathPoints() == null || currentPath.getPathPoints().length <= 0) {
            return;
        }

        final ExtendedPathPoint lastPoint = currentPath.getPathPoints()[currentPath.pathLength - 1];
//        final BlockPos targetPos = this.getTargetPos();

        if (DistanceSq.getDistanceSq(
                lastPoint.x, lastPoint.y, lastPoint.z,
                targetPos.getX(), targetPos.getY(), targetPos.getZ()
        ) >= Square.square(MAX_DEVIATION_TARGET_POS)) {

            correctDeviatedPath();
        }
    }

    private void correctDeviatedPath() {
        final @Nullable EntityLivingBase attackTarget = this.entity.getAttackTarget();
        if (attackTarget != null) {
            callPathUpdateForEntity(attackTarget, true);

        } else {
            final BlockPos effectiveTargetPos = this.getTargetPos();
            callPathUpdateForPos(effectiveTargetPos, true);
            writeBlockPosToField(effectiveTargetPos);
        }
    }

    /**
     * Исправляет проблему, наблюдаемую когда моб, атакующий вблизи, подходит вплотную к своей цели.
     * Проблема в том что после первого удара моб начинает немного ждать, и не сразу возобновляет движение к цели.
     * Этот простой код позволит мобу продолжать движение, если его цель для атаки стоит вплотную.
     */
    private void moveIfTooClose() {
        final @Nullable EntityLivingBase attackTarget = this.entity.getAttackTarget();
        if (attackTarget == null) {
            return;
        }
        /*
        Оптимизация (тротлинг):
        isEntityAlive() обращается к кастомной структуре данных от Mojang для проверки HP,
        лучше сократить эти вызовы.
         */
        if (this.entity.ticksExisted % 10 == 0 && !attackTarget.isEntityAlive()) {
            return;
        }

        final Vec3d targetVec = new Vec3d(
                attackTarget.posX,
                attackTarget.posY + attackTarget.width / 2D,
                attackTarget.posZ
        );
        this.entity.getMoveHelper().setMoveTo(targetVec.x, targetVec.y, targetVec.z, this.speed);
    }


    /*
    Specific stuff...
     */

    public boolean isDirectPathToEntity(final Entity target) {
        final int width = MathHelper.ceil(this.entity.width);
        final int height = MathHelper.ceil(this.entity.height);

        return this.isDirectPathBetweenPoints(
                this.getEntityPosition(),
                isDirectPath$getTargetEntityVector(target),
                width, height, width
        );
    }

    private static Vec3d isDirectPath$getTargetEntityVector(final Entity entity) {
        final double d0 = (double) ((int) entity.posX) + (double)((int)(entity.width + 1.0F)) * 0.5D;
        final double d1 = (double) ((int) entity.posY);
        final double d2 = (double) ((int) entity.posZ) + (double)((int)(entity.width + 1.0F)) * 0.5D;
        return new Vec3d(d0, d1, d2);
    }

    @Override
    public boolean tryMoveToXYZ(double x, double y, double z, double speedIn) {
        if (this.diggingEnabled && IsDiggingRightNow.isDiggingRightNow(this.entity)) {
            return true;
        }

        return super.tryMoveToXYZ(x, y, z, speedIn);
    }

    @Override
    public void callPathToEntity_ReachingNormal(
            EntityLivingBase entity,
            PathResultCallback callback, PathResultCallback callbackFallback
    ) {
        AsyncBlockPosPool.AnotherPooledMutableBlockPos pos = AsyncBlockPosPool.retain(entity);

        try {
            final Runnable runnable = () -> reachingNormalPathRunnable(pos, callback);

            if (this.isAsync()) {
                this.executor().submitBatch(runnable);
            } else {
                this.world.getMinecraftServer().addScheduledTask(runnable);
            }

        } catch (Throwable t) {
            t.printStackTrace();
            callbackFallback.onPathReady(null);

        } finally {
            AsyncBlockPosPool.release(pos);
        }
    }

    private void reachingNormalPathRunnable(BlockPos pos, PathResultCallback callback) {
        // TODO remove debug
        System.out.println("reachingNormalPathRunnable");
        ExtendedPath path = this.getPathToPos_Async_ReachingNormal(pos);
        callback.onPathReady(path);
    }
}