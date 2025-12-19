package com.purplerupter.bacchanalianmobs.pathfinding.old2;

import com.purplerupter.bacchanalianmobs.Compat;
import com.purplerupter.bacchanalianmobs.aaa.NewWalkNodeProcessor;
import com.purplerupter.bacchanalianmobs.aaalib.blockpos.AsyncBlockPosPool;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedEntityData;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.world.WorldImitation;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.aaalib.event.WorldLoadEventHandler;
import com.purplerupter.bacchanalianmobs.aaalib.exec.AsyncCallIsPossible;
import com.purplerupter.bacchanalianmobs.aaalib.exec.AsyncCallOnly;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.util.BlockPos2Long;
import com.purplerupter.bacchanalianmobs.aaalib.util.async.PathResultCallback;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobBreaking;
import com.purplerupter.bacchanalianmobs.pathfinding.EntityPathPriority;
import com.purplerupter.bacchanalianmobs.pathfinding.ExtendedPath;
import com.purplerupter.bacchanalianmobs.pathfinding.ExtendedPathNodeType;
import com.purplerupter.bacchanalianmobs.pathfinding.etc.CachedPathEntity;
import com.purplerupter.bacchanalianmobs.pathfinding.etc.CachedPathRelativeXYZ;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.getExecutor;

public class CURSED_DOGHSIT_NAVIGATOR extends PathNavigateGround {

//    public final CustomPathFinder customPathFinder;
    public final ThreadLocal<CustomPathFinder> THREAD_LOCAL_PATH_FINDER;
    public final Supplier<CustomPathFinder> SUPPLIER_PATH_FINDER;
    public final List<CustomPathFinder> ALL_PATH_FINDERS = Collections.synchronizedList(new ArrayList<>());

//    public final CustomWalkNodeProcessor customWalkNodeProcessor;
    public final ThreadLocal<CustomWalkNodeProcessor> THREAD_LOCAL_NODE_PROCESSOR;
    public final Supplier<CustomWalkNodeProcessor> SUPPLIER_NODE_PROCESSOR;
    public final List<CustomWalkNodeProcessor> ALL_NODE_PROCESSORS = Collections.synchronizedList(new ArrayList<>());

//    public static final int defaultRadius = 32; // TODO нужно ли?

    @Nullable
    private final CustomMobBreaking breaking;
    private boolean diggingEnabled = false;

    private ExtendedPath currentPath;

    private final EntityLivingDataProvider entityData;
    private final WorldImitation worldImitation;
    private final boolean asyncMode;

    protected float pathSearchRangeCached = Float.MIN_VALUE;
    private final Object pathSearchRangeCached_Monitor = new Object();

    private void initPathSearchRangeCache() {
        synchronized (this.pathSearchRangeCached_Monitor) {
            this.pathSearchRangeCached = super.getPathSearchRange();
        }
    }

    private final Object targetPos_Monitor = new Object();
    private final Object currentPath_Monitor = new Object();

    public BlockPos getTargetPos_SyncLock() {
        synchronized (this.targetPos_Monitor) {
            return this.targetPos;
        }
    }


    /**
     * Сохранять путь до Entity в кэш - неотъемлемый элемент асинхронной архитектуры.
     * При каждом вызове, требующем 'Path', будет использован старый 'Path' из кэша,
     * и отправлен запрос на обновление 'Path' в кэше асинхронно позже.
     */
    private final Int2ObjectOpenHashMap<CachedPathEntity> entityPathCache = new Int2ObjectOpenHashMap<>();
    private final Object entityPathCacheMonitor = new Object();

    public final void updateCachedPathEntity(final int entityId, final ExtendedPath newPath) {
        synchronized (this.entityPathCacheMonitor) {
            final CachedPathEntity cachedEntry = this.getEntityCacheOrDefault(entityId);
            cachedEntry.updatePath(newPath);
        }
    }

    private CachedPathEntity getEntityCacheOrDefault(final int key) {
        // Излишний замок, т.к. этот метод используется только в updateCachedPath(), а там уже есть этот замок
//        synchronized (this.entityPathCacheMonitor) {
//
//        }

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
        if (targetEntity == null
                || !(targetEntity instanceof EntityLivingBase) // TODO pointless check or not?
                || !((EntityLivingBase) targetEntity).isEntityAlive() // TODO redundant cast or not?
        ) {
            return null;
        }

        synchronized (this.entityPathCacheMonitor) {
            final @Nullable CachedPathEntity cacheEntry = this.entityPathCache.get(entityId);
            return cacheEntry != null ? cacheEntry.getPath() : null;
        }
    }

    private BlockPos XYZCenter;
    private final Object XYZCenterMonitor = new Object();
    private final Long2ObjectOpenHashMap<CachedPathRelativeXYZ> blockPosPathCache = new Long2ObjectOpenHashMap<>();
    private final Object blockPosPathCacheMonitor = new Object();

    private BlockPos getXYZCenter() {
        synchronized (this.XYZCenterMonitor) {
            return this.XYZCenter;
        }
    }

    private BlockPos updateXYZCenter() {
        synchronized (this.XYZCenterMonitor) {
            this.XYZCenter = new BlockPos(this.entity);
            return this.XYZCenter;
        }
    }

    // TODO вызывать этот метод регулярно, тем чаще - чем быстрее моб удаляется от старого BlockPos center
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
        synchronized (this.blockPosPathCacheMonitor) {
            final CachedPathRelativeXYZ cachedEntry = this.getXYZCacheOrDefault(blockPosID);
            cachedEntry.updatePath(newPath);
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
    }


    public static CURSED_DOGHSIT_NAVIGATOR createNewNavigator(
            final EntityLiving mob, final World worldIn,
            final @Nullable CustomMobBreaking breaking,
            final boolean asyncMode
    ) {
        final WorldImitation worldImitation = WorldLoadEventHandler.getWorldImitation(worldIn);
        final CachedEntityData cachedEntity = worldImitation.getEntityCacheOrCreate(mob);
        final EntityLivingDataProvider entityData = (EntityLivingDataProvider) cachedEntity;

        return new CURSED_DOGHSIT_NAVIGATOR(
                mob, worldIn,
                breaking,
                worldImitation, entityData, asyncMode
        );
    }

    public CURSED_DOGHSIT_NAVIGATOR(
            final EntityLiving entitylivingIn, final World worldIn,
            final @Nullable CustomMobBreaking breaking,
            final WorldImitation worldImitation, final EntityLivingDataProvider entity,
            final boolean asyncMode
    ) {
        super(entitylivingIn, worldIn);

//        if (debug) { System.out.println("Async mode: " + asyncMode); } // TODO remove debug

        this.initPathSearchRangeCache();
        this.updateXYZCenter();

        this.worldImitation = worldImitation;
        this.entityData = entity;
        this.asyncMode = asyncMode;

        this.breaking = breaking;

        this.THREAD_LOCAL_NODE_PROCESSOR = ThreadLocal.withInitial(() -> {
            final CustomWalkNodeProcessor processor = createCustomNodeProcessor(this.breaking, this.entityData, this.worldImitation);
            this.ALL_NODE_PROCESSORS.add(processor);
            return processor;
        });
        this.SUPPLIER_NODE_PROCESSOR = this.THREAD_LOCAL_NODE_PROCESSOR::get;
        this.nodeProcessor = this.SUPPLIER_NODE_PROCESSOR.get();

        this.THREAD_LOCAL_PATH_FINDER = ThreadLocal.withInitial(() -> {
            final CustomPathFinder pathFinder = createCustomPathFinder(
//                    this.getActualNodeProcessor(),
                    null,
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

    private static CustomWalkNodeProcessor createCustomNodeProcessor(
            final @Nullable CustomMobBreaking breaking,
            final EntityLivingDataProvider entityData, final WorldImitation worldImitation
    ) {
        final CustomWalkNodeProcessor processor = new CustomWalkNodeProcessor(
                null, //
                breaking, entityData, worldImitation
        );

        if (breaking != null) {
            processor.changeDiggingState( breaking.breakSoftBlocks || breaking.breakStoneBlocks );
        }

        processor.setCanEnterDoors(true);
        processor.setCanOpenDoors(true);

        return processor;
    }

    private static CustomPathFinder createCustomPathFinder(final NewWalkNodeProcessor nodeProcessor, final EntityLiving entity) {
        return new CustomPathFinder(null, nodeProcessor, entity); //
    }


    public final CustomPathFinder getActualPathFinder() {
//        return this.THREAD_LOCAL_PATH_FINDER.get();
        return this.SUPPLIER_PATH_FINDER.get();
    }

    public final CustomWalkNodeProcessor getActualNodeProcessor() {
        return this.SUPPLIER_NODE_PROCESSOR.get();
    }


    public final boolean isAsyncMode() {
        return this.asyncMode;
    }





    // TODO remove debug
    private final Logger LOGGER = LogManager.getLogger("DEBUG PATHFINDING");
    private int debugTicks;
    private static final String targetEntityIDs = Compat.srparasitesId;

    private void printDebug() {
        if (this.entity == null) {
            return;
        }
        final ResourceLocation resourceLocation = EntityList.getKey(this.entity);
        if (resourceLocation == null) {
            return;
        }
//        if (!resourceLocation.toString().split(":")[0].equals(targetEntityIDs)) {
//            return;
//        }

        final Path currentPath = this.getCurrentPath();

        LOGGER.debug(
                processDebugOwnerID()
                + "Current path: " + processPathDebugString(currentPath)
                + " || Parent's current path: " + processPathDebugString(super.currentPath)
                + (currentPath != null ? " || Path Index/Length: " + currentPath.getCurrentPathIndex() + "/" + currentPath.getCurrentPathLength() : "")
                + " || Mob's attack target: " + processDebugEntityString(this.entity.getAttackTarget())
                + " || Try update path?: " + this.tryUpdatePath
                + " || Target pos: " + this.targetPos
        );
    }

    private String processDebugOwnerID() {
        if (this.entity == null) {
            return "null";
        }
        return "<" + this.entity.getEntityId() + ">  ";
    }

    private static String processPathDebugString(final Path path) {
        if (path == null) {
            return "null";
        }
        return path.getClass().getSimpleName() + "@" + path.toString().split("@")[1];
    }

    private static String processDebugEntityString(final Entity entity) {
        if (entity == null) {
            return "null";
        }
        return entity.getName() + "/" + entity.getEntityId();
    }

    /**
     * Тик навигации, вызываемый из тика обновления моба
     */
    @Override
    public void onUpdateNavigation() {
        ++this.totalTicks;

        // TODO remove debug
//        if (this.debugTicks++ % 20 == 0) {
//            printDebug();
//        }

        if (this.tryUpdatePath) {
            this.updatePath();
        }

        final Path currentPathCached = this.getCurrentPath();
        final boolean noPath = this.noPath(currentPathCached);

        if (!noPath) {
            if (this.canNavigate()) {
                this.pathFollow();

            } else if (currentPathCached != null && currentPathCached.getCurrentPathIndex() < currentPathCached.getCurrentPathLength()) {
                final Vec3d entityPos = this.getEntityPosition();
                final Vec3d pathVecFromCurIndex_1 = currentPathCached.getVectorFromIndex(this.entity, currentPathCached.getCurrentPathIndex());

                if (
                        entityPos.y > pathVecFromCurIndex_1.y
                        && !this.entity.onGround
                        && MathHelper.floor(entityPos.x) == MathHelper.floor(pathVecFromCurIndex_1.x)
                        && MathHelper.floor(entityPos.z) == MathHelper.floor(pathVecFromCurIndex_1.z)
                ) {
                    currentPathCached.setCurrentPathIndex(currentPathCached.getCurrentPathIndex() + 1);
                }
            }

            this.debugPathFinding(); // Redundant, метод пустой

            if (!noPath) {
//                final IBlockAccess blockAccess = this.world;
                final IBlockAccess blockAccess;
                if (isAsyncMode()) {
                    blockAccess = this.worldImitation;
                } else {
                    blockAccess = this.world;
                }

                // TODO Этот метод возвращает XYZ места где моб уже стоит - вот и кручение на месте.
                //  Вероятнее всего, причина - текущий индекс пути не передвигается на +1, когда должен
                Vec3d pathVecFromCurIndex_2 = currentPathCached.getPosition(this.entity);
//                BlockPos belowPathVec = (new BlockPos(pathVecFromCurIndex_2)).down();
                final AsyncBlockPosPool.AnotherPooledMutableBlockPos belowPathVec = AsyncBlockPosPool.retain(
//                        (int) pathVecFromCurIndex_2.x,
//                        ((int) pathVecFromCurIndex_2.y) - 1,
//                        (int) pathVecFromCurIndex_2.z
                        MathHelper.floor(pathVecFromCurIndex_2.x),
                        MathHelper.floor(pathVecFromCurIndex_2.y) - 1,
                        MathHelper.floor(pathVecFromCurIndex_2.z)
                );
//                final AxisAlignedBB blockBelowAABB = this.world.getBlockState(belowPathVec).getBoundingBox(this.world, belowPathVec);
                final AxisAlignedBB blockBelowAABB = blockAccess.getBlockState(belowPathVec).getBoundingBox(blockAccess, belowPathVec);
                pathVecFromCurIndex_2 = pathVecFromCurIndex_2.subtract(0.0D, 1.0D - blockBelowAABB.maxY, 0.0D);
                this.entity.getMoveHelper().setMoveTo(pathVecFromCurIndex_2.x, pathVecFromCurIndex_2.y, pathVecFromCurIndex_2.z, this.speed);

                // TODO remove debug
                ((WorldServer)this.world).spawnParticle(
                        EnumParticleTypes.CLOUD,
                        pathVecFromCurIndex_2.x,
                        pathVecFromCurIndex_2.y,
                        pathVecFromCurIndex_2.z,
                        25,    // count
                        0.1,   // offsetX
                        0.1,   // offsetY
                        0.1,   // offsetZ
                        0.01   // speed
                );

                AsyncBlockPosPool.release(belowPathVec);
            }
        }
    }

    // TODO попытка не пытка...
//    @Override
//    public void updatePath() {
//        if (this.world.getTotalWorldTime() - this.lastTimeUpdated > 20L) {
//            if (this.getTargetPos_SyncLock() != null) {
////                updateCurrentPath(this.getPathToPos(this.targetPos));
//                updateCurrentPath(this.getActualPathToPos(this.targetPos, false)); // TODO В оригинале, поле this.targetPos обновляется. Но это не имеет смысла - оно обновляется само на себя!
//                this.lastTimeUpdated = this.world.getTotalWorldTime();
//                this.tryUpdatePath = false;
//            }
//
//        } else {
//            this.tryUpdatePath = true;
//        }
//    }

    private static final byte PATH_SHORTENING_UPDATE_INTERVAL = 4;

    /**
     * Проверяет, можно ли срезать путь между узлами, то есть - позволяет мобу двигаться по диагонали там где это возможно.
     * В моём тесте (плоский мир, много мобов, сражающихся между собой),
     * этот метод занимал больше всего процессорного времени во всей игре.
     */
    @Override
    protected void pathFollow() {
//        // TODO remove debug
//        System.out.println("path follow...");

        final Vec3d entityPos = this.getEntityPosition();
//        int effectivePathLength = this.currentPath.getCurrentPathLength();
//
//        for (int j = this.currentPath.getCurrentPathIndex(); j < this.currentPath.getCurrentPathLength(); ++j) {
//            if ((double)this.currentPath.getPathPointFromIndex(j).y != Math.floor(entityPos.y)) {
//                effectivePathLength = j;
//                break;
//            }
//        }

        final Path currentPathSaved = this.getCurrentPath();
        if (currentPathSaved == null || currentPathSaved.isFinished()) {
            return;
        }

        this.maxDistanceToWaypoint = this.entity.width > 0.75F ? this.entity.width / 2.0F : 0.75F - this.entity.width / 2.0F;
        final Vec3d pathCurrentPos = currentPathSaved.getCurrentPos();

        // TODO эта проверка может быть виновником проблемы с кручением: Она не срабатывает когда нужно -> индекс не увеличивается
        //  -> другой код получает текущий вектор на самом деле для прошлой позиции (где моб уже стоит)
        //  -> происходит кручение на месте.
        if (shouldIncrementPathIndex(pathCurrentPos)) {
            // TODO remove debug
            for (final EntityPlayer player : this.world.playerEntities) {
                player.sendMessage(new TextComponentString("Increment! "
                        + currentPathSaved.getCurrentPathIndex() + " -> " + (currentPathSaved.getCurrentPathIndex() + 1))
                );
            }
            currentPathSaved.setCurrentPathIndex(currentPathSaved.getCurrentPathIndex() + 1);
        }

//        int entityWidth = MathHelper.ceil(this.entity.width);
//        int entityHeight = MathHelper.ceil(this.entity.height);
////        int useWidth = entityWidth;
//
//        for (int j1 = effectivePathLength - 1; j1 >= this.currentPath.getCurrentPathIndex(); --j1) {
//            if (this.isDirectPathBetweenPoints(
//                    entityPos,
//                    this.currentPath.getVectorFromIndex(this.entity, j1),
////                    entityWidth, entityHeight, useWidth
//                    entityWidth, entityHeight, entityWidth
//            )) {
//                this.currentPath.setCurrentPathIndex(j1);
//                break;
//            }
//        }

        if (this.entity.ticksExisted % PATH_SHORTENING_UPDATE_INTERVAL == 0) {
//            final Path currentPathSnapshot = this.currentPath;
            getExecutor().submitBatch(() -> {

//                shortenPath(currentPathSnapshot);
                shortenPath(currentPathSaved);

            });
        }

        this.checkForStuck(entityPos);
    }

    private boolean shouldIncrementPathIndex(final Vec3d pathCurrentPos) {
//        return MathHelper.abs((float) (this.entity.posX - (pathCurrentPos.x + 0.5D))) < this.maxDistanceToWaypoint
//                && MathHelper.abs((float) (this.entity.posZ - (pathCurrentPos.z + 0.5D))) < this.maxDistanceToWaypoint
//                && Math.abs(this.entity.posY - pathCurrentPos.y) < 1.0D;

//        return passedByXZ(this.entity.posX, pathCurrentPos.x)
//                && passedByXZ(this.entity.posZ, pathCurrentPos.z)
//                && passedByY(this.entity.posY, pathCurrentPos.y);

        // TODO remove debug
        final boolean condition1 = passedByXZ(this.entity.posX, pathCurrentPos.x);
        if (!condition1) {
            System.out.println("Condition 1 failed. Entity pos X: " + this.entity.posX + " || Current Path pos X: " + pathCurrentPos.x);
        }

        final boolean condition2 = passedByXZ(this.entity.posZ, pathCurrentPos.z);
        if (!condition2) {
            System.out.println("Condition 2 failed. Entity pos Z: " + this.entity.posZ + " || Current Path pos Z: " + pathCurrentPos.z);
        }

        final boolean condition3 = passedByY(this.entity.posY, pathCurrentPos.y);
        if (!condition3) {
            System.out.println("Condition 3 failed. Entity pos Y: " + this.entity.posY + " || Current Path pos Y: " + pathCurrentPos.y);
        }

        return condition1 && condition2 && condition3;
    }

    private boolean passedByXZ(final double entityHorizontalPos, final double pathHorizontalPos) {
        return passedByXZ(entityHorizontalPos, pathHorizontalPos, this.maxDistanceToWaypoint);
    }

    private boolean passedByXZ(final double entityHorizontalPos, final double pathHorizontalPos, final double maxDistance) {
        return MathHelper.abs((float) (entityHorizontalPos - (pathHorizontalPos + 0.5D))) < maxDistance;
    }

    private boolean passedByY(final double entityPosY, final double pathPosY) {
        return passedByY(entityPosY, pathPosY, 1.0D);
    }

    private boolean passedByY(final double entityPosY, final double pathPosY, final double maxDistance) {
        return Math.abs(entityPosY - pathPosY) < maxDistance;
    }

    @AsyncCallIsPossible
    private void shortenPath(final Path path) {
//        // TODO remove debug
//        if (true) {
//            return;
//        }

        if (path == null || path.isFinished()) {
            return;
        }

        final Vec3d entityPos = this.getEntityPosition();

        int effectivePathLength = path.getCurrentPathLength();
        for (int index = path.getCurrentPathIndex(); index < path.getCurrentPathLength(); ++index) {
            if ((double)path.getPathPointFromIndex(index).y != Math.floor(entityPos.y)) {
                effectivePathLength = index;
                break;
            }
        }

        int entityWidth = MathHelper.ceil(this.entityData.getWidth());
        int entityHeight = MathHelper.ceil(this.entityData.getHeight());

        shortenPath(
                path, effectivePathLength, this.entityData,
                entityPos, entityWidth, entityHeight
        );
    }

    /**
     * "Сокращение пути" - это поиск прямого диагонального маршрута к наиболее дальнему узлу PathPoint.
     * Вместо того чтобы идти неестественно змейкой (как выглядит Path), моб будет срезать углы.
     * Код взят из pathFollow(). В самом методе, этот код удалён, т.к. возникли проблемы с многопоточностью и этим кодом.
     */
    @AsyncCallIsPossible
    private void shortenPath(
            final Path path, final int effectivePathLength, final EntityDataProvider entity,
            final Vec3d entityPos, final int entityWidth, final int entityHeight
    ) {
        if (path == null) {
            return;
        }

        for (int index = effectivePathLength - 1; index >= path.getCurrentPathIndex(); --index) {
            if (this.isDirectPathBetweenPoints(
                    entityPos,
//                    path.getVectorFromIndex(entity, index),
                    getVectorFromIndex(entity, path, index),
                    entityWidth, entityHeight, entityWidth
            )) {
                path.setCurrentPathIndex(index); // TODO небезопасно для потоков, поменять в Path
                break;
            }
        }
    }

    @AsyncCallIsPossible
    protected static Vec3d getVectorFromIndex(final EntityDataProvider entityIn, final Path path, final int index) {
        double d0 = (double) path.points[index].x + (double) ((int) (entityIn.getWidth() + 1.0F)) * 0.5D;
        double d1 = path.points[index].y;
        double d2 = (double) path.points[index].z + (double) ((int) (entityIn.getWidth() + 1.0F)) * 0.5D;
        return new Vec3d(d0, d1, d2);
    }

    @Override
    @AsyncCallIsPossible
    protected boolean isDirectPathBetweenPoints(final Vec3d originPoint, final Vec3d targetPoint, int sizeX, int sizeY, int sizeZ) {
        int i = MathHelper.floor(originPoint.x);
        int j = MathHelper.floor(originPoint.z);
        double d0 = targetPoint.x - originPoint.x;
        double d1 = targetPoint.z - originPoint.z;
        double d2 = d0 * d0 + d1 * d1;

        if (d2 < 1.0E-8D) {
            return false;

        } else {
            double d3 = 1.0D / Math.sqrt(d2);
            d0 = d0 * d3;
            d1 = d1 * d3;
            sizeX = sizeX + 2;
            sizeZ = sizeZ + 2;

            if (!this.isSafeToStandAt(i, (int) originPoint.y, j, sizeX, sizeY, sizeZ, originPoint, d0, d1)) {
                return false;

            } else {
                sizeX = sizeX - 2;
                sizeZ = sizeZ - 2;
                double d4 = 1.0D / Math.abs(d0);
                double d5 = 1.0D / Math.abs(d1);
                double d6 = (double) i - originPoint.x;
                double d7 = (double) j - originPoint.z;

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
                int i1 = MathHelper.floor(targetPoint.x);
                int j1 = MathHelper.floor(targetPoint.z);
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

                    if (!this.isSafeToStandAt(i, (int) originPoint.y, j, sizeX, sizeY, sizeZ, originPoint, d0, d1)) {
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

                    double d0 = (double) k + 0.5D - vec31.x;
                    double d1 = (double) l + 0.5D - vec31.z;

                    if (d0 * p_179683_8_ + d1 * p_179683_10_ >= 0.0D) {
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
//                        float f = this.entity.getPathPriority(pathnodetype);
                        float f = EntityPathPriority.getPathPriority(this.entityData, pathnodetype);

//                        if (f < 0.0F || f >= 8.0F) {
                        if (f < ExtendedPathNodeType.Constants.NORMAL_PRIORITY
                                || f >= ExtendedPathNodeType.Constants.DANGER_PRIORITY
                        ) {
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
        final AsyncBlockPosPool.AnotherPooledMutableBlockPos point1 = AsyncBlockPosPool.retain(x, y, z);
        final AsyncBlockPosPool.AnotherPooledMutableBlockPos point2 = AsyncBlockPosPool.retain(x + sizeX - 1, y + sizeY - 1, z + sizeZ - 1);
//        for (BlockPos blockpos : BlockPos.getAllInBox(new BlockPos(x, y, z), new BlockPos(x + sizeX - 1, y + sizeY - 1, z + sizeZ - 1))) {
        for (final BlockPos blockpos : BlockPos.getAllInBox(point1, point2)) { // TODO сделать свою реализацию этого кода, с использованием пула
            double d0 = (double) blockpos.getX() + 0.5D - p_179692_7_.x;
            double d1 = (double) blockpos.getZ() + 0.5D - p_179692_7_.z;

            if (d0 * p_179692_8_ + d1 * p_179692_10_ >= 0.0D) {
                final Block block = this.worldImitation.getBlockState(blockpos).getBlock();

                if (!block.isPassable(this.worldImitation, blockpos)) {
                    AsyncBlockPosPool.release(point1, point2);
                    return false;
                }
            }
        }

        AsyncBlockPosPool.release(point1, point2);
        return true;
    }


    @AsyncCallOnly
//    private void calculateAndUpdatePath(final Entity entityIn, final int entityId) {
    private void calculateAndUpdatePathToEntity(
            final double entityX, final double entityY, final double entityZ, final int entityId
    ) {
        final ExtendedPath asyncCalculatedPath = this.getPathToEntityLiving(entityX, entityY, entityZ, false);
        shortenPath(asyncCalculatedPath);
        this.updateCachedPathEntity(entityId, asyncCalculatedPath);
    }

    @AsyncCallOnly
    private void calculateAndUpdatePathToXYZ(
            final double x, final double y, final double z
    ) {
        final ExtendedPath asyncCalculatedPath = this.getPathToXYZ_Actual(x, y, z);
        shortenPath(asyncCalculatedPath);

        final BlockPos center = this.getXYZCenter();
        final long blockPosID = BlockPos2Long.pack(x, y, z, center);

        this.updateCachedPathXYZ(blockPosID, asyncCalculatedPath);
    }


    /**
     * Логика, взятая из ванильного навигатора, проверяющая, является ли текущий путь всё ещё действительным.
     * Важная проверка, чтобы сократить количество повторных перерасчётов пути.
     */
    private boolean isCurrentPathValid(final Entity entityGoal) {
        synchronized (this.currentPath_Monitor) {
            if (this.currentPath == null || this.currentPath.isFinished()) {
                return false;
            }
        }

        final AsyncBlockPosPool.AnotherPooledMutableBlockPos goalPos = AsyncBlockPosPool.retain(entityGoal);
        boolean result;
        synchronized (this.targetPos_Monitor) {
//            if (!goalPos.equals(this.targetPos)) {
//                AsyncBlockPosPool.release(goalPos);
//                return false;
//            } else {
//                AsyncBlockPosPool.release(goalPos);
//            }
            result = !goalPos.equals(this.targetPos);
        }
        AsyncBlockPosPool.release(goalPos);
        if (result) {
            return false;
        }

        return true;
    }

    /**
     * Стандартный метод, заставляющий моба идти к цели
     */
    @Override
    public boolean tryMoveToEntityLiving(final Entity entityIn, final double speedIn)
    {
        if (!this.canNavigate()) {
            return false;
        }

        if (isAsyncMode()) {
            return tryMoveToEntityLiving_AsyncFallback(entityIn, speedIn);
        } else {
            return tryMoveToEntityLiving_Normal(entityIn, speedIn);
        }
    }

    /**
     * "AsyncFallback" - потому что путь вычисляется асинхронно, но используется в обычном (синхронном) коде,
     * который по умолчанию не предназначен для многопоточности. Поэтому и "fallback".
     * Принцип работы: вызов запрашивает вычисление, и возвращает результат предыдущего вычисления, если он готов
     * (по умолчанию результат это null). ПОЭТОМУ ПРОТИВОПОКАЗАНО использовать этот метод там,
     * где путь до 'entityIn' вычисляется один раз и "навсегда".
     */
    private boolean tryMoveToEntityLiving_AsyncFallback(final Entity entityIn, final double speedIn) {
        final @Nullable ExtendedPath path;
        final int entityId = entityIn.getEntityId();

        final boolean currentPathValid = isCurrentPathValid(entityIn);

        if (currentPathValid) {
            path = getCurrentPath();
            shortenPath(path);

        } else {
            final double entityX = entityIn.posX;
            final double entityY = entityIn.posY;
            final double entityZ = entityIn.posZ;
            getExecutor().submitBatch(() -> {

//                final ExtendedPath asyncCalculatedPath = this.getPathToEntityLiving(entityIn, false);
//                shortenPath(asyncCalculatedPath);
//                this.updateCachedPath(entityId, asyncCalculatedPath);
                calculateAndUpdatePathToEntity(entityX, entityY, entityZ, entityId);

            });

            path = this.getEntityPathFromCache(entityId);
        }

        if (currentPathValid && path == null) {
            return this.setPathAAA(this.getCurrentPath(), speedIn);
        }

        return path != null && this.setPathAAA(path, speedIn);
    }

    /**
     * Нормальный режим вычисления путь - в основном потоке, последовательно
     */
    private boolean tryMoveToEntityLiving_Normal(final Entity entityIn, final double speedIn) {
        final @Nullable ExtendedPath path;
        path = this.getPathToEntityLiving(entityIn, false);
        return path != null && this.setPathAAA(path, speedIn);
    }

    @Override
    public Path getPathToEntityLiving(final Entity entityIn) {
        if (isAsyncMode()) {
            final int entityID = entityIn.getEntityId();
            final double entityX = entityIn.posX;
            final double entityY = entityIn.posY;
            final double entityZ = entityIn.posZ;

            getExecutor().submitBatch(() -> {

                calculateAndUpdatePathToEntity(entityX, entityY, entityZ, entityID);

            });

            return this.getEntityPathFromCache(entityID);

        } else {
            return getPathToEntityLiving(entityIn, true);
        }
    }


    @AsyncCallIsPossible
    @Deprecated
    public ExtendedPath getPathToEntityLiving(final Entity entityIn, final boolean canNavigateCheck)
    {
        if (canNavigateCheck) {
            if (!this.canNavigate()) {
                return null;
            }
        }

        return this.getPathToPos(new BlockPos(entityIn));
    }

    /**
     * Универсальный метод, получающий путь между мобом и целью
     * Внимание: этот метод может быть вызван как в основном потоке, так и асинхронно!
     */
    @AsyncCallIsPossible
    public ExtendedPath getPathToEntityLiving(
            final double entityX, final double entityY, final double entityZ,
            final boolean canNavigateCheck
    ) {
        if (canNavigateCheck) {
            if (!this.canNavigate()) {
                return null;
            }
        }

        return this.getPathToPos(new BlockPos(entityX, entityY, entityZ));
    }


    @Override
    public boolean tryMoveToXYZ(final double x, final double y, final double z, final double speedIn) {
        return this.setPath(this.getPathToXYZ_Actual(x, y, z), speedIn);
    }

//    @Override
    @Nullable
    public final ExtendedPath getPathToXYZ_Actual(final double x, final double y, final double z) {
        final AsyncBlockPosPool.AnotherPooledMutableBlockPos pos = AsyncBlockPosPool.retain(x, y, z);

        if (isAsyncMode()) {

            getExecutor().submitBatch(() -> {

                calculateAndUpdatePathToXYZ(x, y, z);

            });

            final ExtendedPath cachedPathToPos = this.getXYZPathFromCache(x, y, z); // TODO
            AsyncBlockPosPool.release(pos);
            return cachedPathToPos;

        } else {

            final ExtendedPath path = this.getPathToPos(pos);
            AsyncBlockPosPool.release(pos);
            return path;
        }
    }


    /**
     * Универсальный метод, получающий путь до блока.
     * Делает предварительно некоторую работу, обрабатывая проблемные ситуации, в которых невозможно построить путь.
     * Этот метод вызывается как из основного потока, так и асинхронно.
     */
    @AsyncCallIsPossible
    @Override
    public ExtendedPath getPathToPos(BlockPos pos)
    {
        if (this.worldImitation.getBlockState(pos).getMaterial() == Material.AIR)
        {
            BlockPos blockpos;

            for (blockpos = pos.down(); blockpos.getY() > 0 && this.worldImitation.getBlockState(blockpos).getMaterial() == Material.AIR; blockpos = blockpos.down())
            { ; }

            if (blockpos.getY() > 0)
            {
//                return super.getPathToPos(blockpos.up()); // TODO не тот 'super.'
                return this.getActualPathToPos(blockpos.up());
            }

            while (blockpos.getY() < this.worldImitation.getHeight_Actual() && this.worldImitation.getBlockState(blockpos).getMaterial() == Material.AIR)
            {
                blockpos = blockpos.up();
            }

            pos = blockpos;
        }

        if (!this.worldImitation.getBlockState(pos).getMaterial().isSolid())
        {
//            return super.getPathToPos(pos); // TODO не тот 'super.'
            return this.getActualPathToPos(pos);
        }
        else
        {
            BlockPos blockpos1;

            for (blockpos1 = pos.up(); blockpos1.getY() < this.worldImitation.getHeight_Actual() && this.worldImitation.getBlockState(blockpos1).getMaterial().isSolid(); blockpos1 = blockpos1.up())
            { ; }

//            return super.getPathToPos(blockpos1); // TODO не тот 'super.'
            return this.getActualPathToPos(blockpos1);
        }
    }

    /**
     * Оба метода (и этот, и getPathToPos()) могут быть использованы асинхронно. Разница: этот метод вызывается синхронно
     * и использует callback'и для применения пути, а другой метод просто вычисляет Path.
     */
    public void getPathToPosAsync(final BlockPos pos, final PathResultCallback callback, final PathResultCallback callbackFallback) {
        getPathToPosAsync(pos, callback, callbackFallback, this.world.getMinecraftServer());
    }

    /**
     * Предполагается, что этот метод просто получает путь, без изменения свойств моба/его навигатора.
     * Поэтому здесь в вызове 'getActualPathToPos()' передаётся аргумент 'false' - не обновлять поле this.targetPos.
     */
    public void getPathToPosAsync(
            final BlockPos pos, final PathResultCallback callback, final PathResultCallback callbackFallback,
            final MinecraftServer server
    ) {
        if (server == null) {
            System.err.println("Server is null!");
            Crash.crashGame();
            return;
        }

        if (!this.canNavigate()) {
            server.addScheduledTask(() -> callbackFallback.onPathReady(null));
            return;
        }

        if (getCurrentPath() != null && !getCurrentPath().isFinished() && pos.equals(getTargetPos())) {
            server.addScheduledTask(() -> callback.onPathReady(getCurrentPath()));
            return;
        }

        getExecutor().submitBatch(() -> {

//            final @Nullable Path asyncPath = getActualPathToPosAsync(pos);
            final @Nullable Path asyncPath = getActualPathToPos(pos, false);

            if (asyncPath != null) {
                server.addScheduledTask(() -> callback.onPathReady(asyncPath));
            } else {
                server.addScheduledTask(() -> callbackFallback.onPathReady(asyncPath));
            }

        });
    }

    @Nullable
    @AsyncCallIsPossible
    public final ExtendedPath getActualPathToPos(final BlockPos pos) {
        return getActualPathToPos(pos, true);
    }

    /**
     * Действительный метод получения 'Path' из 'PathFinder'
     * Внимание: этот метод может быть вызван как в основном потоке, так и асинхронно!
     */
    @Nullable
    @AsyncCallIsPossible
    public final ExtendedPath getActualPathToPos(
            final BlockPos pos,
            final boolean changeTargetPosField // Флаг, разрешающий обновить поле "targetPos" - текущее положение моба для навигатора.
    ) {

//        if (!this.canNavigate()) { // обращение к 'entity' асинхронно!!!
//            return null;
        // Эта проверка уже была выполнена ранее по коду, выполнение её здесь - излишне
        if (false) {
            return null;

        } else if (getCurrentPath() != null && !getCurrentPath().isFinished() && pos.equals(getTargetPos())) {
            return getCurrentPath();

        } else {
//            if (changeTargetPosField) // Это - запись данных во внутренне поле навигатора. Иногда это может быть лишним.
            if (changeTargetPosField) // Это - запись данных во внутренне поле навигатора. Иногда это может быть лишним.
                this.updateTargetPos(pos);
            final float f = this.getPathSearchRange();
//            this.world.profiler.startSection("pathfind"); // TODO обращение к World в методе, который может быть вызван асинхронно
            // Использовать ChunkCache не имеет смысла, т.к. WorldImitation... TODO объяснить почему
//            final ChunkCache chunkcache = new ChunkCache(this.world, blockpos.add(-i, -i, -i), blockpos.add(i, i, i), 0);
            final IBlockAccess access = this.worldImitation;
//            final Path path = this.getActualPathFinder().findPath(access, this.entity, getTargetPos(), f);
            final ExtendedPath path = this.getActualPathFinder().findPath_Actual(access, this.entityData, getTargetPos(), f, null);

//            this.world.profiler.endSection();
            return path;
        }
    }


    @Override
    public float getPathSearchRange() {
        return getPathSearchRange(this.isAsyncMode());
    }

    private float getPathSearchRange(final boolean asyncMode) {
        final float cached = getPathSearchRangeCached();

        if (!asyncMode) {
            final float range = super.getPathSearchRange();
            if (cached == Float.MIN_VALUE || cached != range) {
                updatePathSearchRangeCached(range);
            }
            return range;

        } else {
            if (cached == Float.MIN_VALUE) {
                final MinecraftServer server = this.entity.getEntityWorld().getMinecraftServer();
                if (server == null) {
                    // TODO add debug
                    Crash.crashGame();
                }

                server.callFromMainThread(() -> {
                    this.updatePathSearchRangeCached(super.getPathSearchRange());
                    return null; // It's fine
                });
            }

            return cached;
        }
    }

    @Override
    protected Vec3d getEntityPosition() {
        return new Vec3d(
//                this.entity.posX, (double)this.getPathablePosY(), this.entity.posZ
                this.entityData.getPosXExact(),
                this.getPathablePosY(),
                this.entityData.getPosZExact()
        );
    }

    @AsyncCallIsPossible
    private int getPathablePosY() {
//        if (this.entity.isInWater() && this.getCanSwim()) {
        if (this.entityData.isInWater() && this.getCanSwim()) {
            int i = (int) this.entityData.getHitBox().minY;
//            Block block = this.world.getBlockState(new BlockPos(MathHelper.floor(this.entity.posX), i, MathHelper.floor(this.entity.posZ))).getBlock();
            final AsyncBlockPosPool.AnotherPooledMutableBlockPos blockPos = AsyncBlockPosPool.retain();
            blockPos.setPos(
                    MathHelper.floor(this.entityData.getPosXExact()),
                    i,
                    MathHelper.floor(this.entityData.getPosZExact())
            );
            Block block = this.worldImitation.getBlockState(blockPos).getBlock();

            int j = 0;

            while (block == Blocks.FLOWING_WATER || block == Blocks.WATER) {
                ++i;
                blockPos.setPos(
                        MathHelper.floor(this.entity.posX),
                        i,
                        MathHelper.floor(this.entity.posZ)
                );
                block = this.worldImitation.getBlockState(blockPos).getBlock();
                ++j;

                if (j > 16) {
                    AsyncBlockPosPool.release(blockPos);
                    return (int) this.entityData.getHitBox().minY;
                }
            }

            AsyncBlockPosPool.release(blockPos);
            return i;

        } else {
            return (int) (this.entityData.getHitBox().minY + 0.5D);
        }
    }

    private float getPathSearchRangeCached() {
        synchronized (this.pathSearchRangeCached_Monitor) {
            return this.pathSearchRangeCached;
        }
    }

    private void updatePathSearchRangeCached(final float newValue) {
        synchronized (this.pathSearchRangeCached_Monitor) {
            this.pathSearchRangeCached = newValue;
        }
    }


    public BlockPos getTargetPos() {
        synchronized (this.targetPos_Monitor) {
            return this.targetPos;
        }
    }

    /**
     * targetPos - это отправная точка, из которой вычисляются все пути для текущего навигатора.
     * Предполагается, что использование навигатора всегда будет связано с этой точкой. Это логично,
     * но плохо сочетается с асинхронным навигатором, как здесь.
     */
    public void updateTargetPos(final BlockPos newTargetPos) {
        synchronized (this.targetPos_Monitor) {
            this.targetPos = newTargetPos;
        }
    }


    public @Nullable ExtendedPath getCurrentPath() {
        synchronized (this.currentPath_Monitor) {
            return this.currentPath;
        }
    }

    public void updateCurrentPath(final @Nullable ExtendedPath newPath) {
        synchronized (this.currentPath_Monitor) {
            this.currentPath = newPath;
//            super.currentPath = newPath; // field hiding, я злодей
        }
    }


    public void enableDiggingMode() {
        this.diggingEnabled = true;
//        this.customWalkNodeProcessor.enableDigging(); // Нужно всем потокам, а не одному!
        for (final CustomWalkNodeProcessor processor : this.ALL_NODE_PROCESSORS) {
            processor.enableDigging();
        }
    }

    public void updatePathAfterDiggingPermission() {
        // Цель для атаки не может быть null, т.к. ReachTaskSelectionLogic уже выполнил проверку о законности цели в самом начале
        this.tryMoveToEntityLiving(this.entity.getAttackTarget(), this.speed);
    }

    public boolean setPathAAA(final @Nullable ExtendedPath pathentityIn, final double speedIn) {
        if (pathentityIn == null) {
//            this.currentPath = null;
            updateCurrentPath(null);
            return false;

        } else {
            if (!pathentityIn.isSamePath(getCurrentPath())) {
//                System.out.println("The path is not same!"); // Оно
//                this.currentPath = pathentityIn;
                updateCurrentPath(pathentityIn);
            }

            this.removeSunnyPath();

            if (getCurrentPath().getCurrentPathLength() <= 0) {
                return false;

            } else {
                this.speed = speedIn;
                final Vec3d vec3d = this.getEntityPosition();
                this.ticksAtLastPos = this.totalTicks;
                this.lastPosCheck = vec3d;
//                System.out.println("True!"); // Оно
                return true;
            }
        }
    }

    // bruh. field hiding
    @Override
    public boolean noPath() {
        synchronized (this.currentPath_Monitor) {
            return noPath(this.currentPath);
        }
    }

    public boolean noPath(final Path currentPath) {
        return currentPath == null || currentPath.isFinished();
    }

    // bruh. field hiding
    @Override
    public void clearPath() {
        this.currentPath = null;
    }
}