package com.purplerupter.bacchanalianmobs.pathfinding.v3;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.aaalib.blockpos.AsyncBlockPosPool;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedEntityData;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedEntityLivingData;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.world.WorldImitation;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.aaalib.event.WorldLoadEventHandler;
import com.purplerupter.bacchanalianmobs.aaalib.exec.AsyncCallIsPossible;
import com.purplerupter.bacchanalianmobs.aaalib.exec.AsyncCallOnly;
import com.purplerupter.bacchanalianmobs.aaalib.exec.IAsyncExecutor;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.world.WorldDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.util.BlockPos2Long;
import com.purplerupter.bacchanalianmobs.aaalib.util.annotations.ObjectTargetClass;
import com.purplerupter.bacchanalianmobs.aaalib.util.async.PathResultCallback;
import com.purplerupter.bacchanalianmobs.aaalib.util.math.DistanceSq;
import com.purplerupter.bacchanalianmobs.aaalib.util.math.Square;
import com.purplerupter.bacchanalianmobs.aiutils.EntityBlockOccupancy;
import com.purplerupter.bacchanalianmobs.breakblocks.ai.EntityAIDigging;
import com.purplerupter.bacchanalianmobs.breakblocks_new.main.IsDiggingRightNow;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobBreaking;
import com.purplerupter.bacchanalianmobs.pathfinding.*;
import com.purplerupter.bacchanalianmobs.pathfinding.etc.CachedPathEntity;
import com.purplerupter.bacchanalianmobs.pathfinding.etc.CachedPathRelativeXYZ;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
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
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

public class NavigateGroundV3 extends PathNavigateGround implements ICustomNavigator {


    /*
    Constructor usage
     */

    public static NavigateGroundV3 createNewNavigator(
            final EntityLiving mob, final World worldIn,
            final @Nullable CustomMobBreaking breaking,
            final boolean asyncMode
    ) {
        final WorldImitation worldImitation = WorldLoadEventHandler.getWorldImitation(worldIn);
        final CachedEntityData cachedEntity = worldImitation.getEntityCacheOrCreate(mob);
        final EntityLivingDataProvider entityData = (EntityLivingDataProvider) cachedEntity;

        return new NavigateGroundV3(mob, worldIn, breaking, worldImitation, entityData, asyncMode);
    }


    /*
    Fields
     */

//    protected WorldImitation worldImitation;
//    protected EntityLivingDataProvider entityData;

    @ObjectTargetClass(CachedEntityLivingData.class)
    protected final EntityLivingDataProvider entitySnapshot;
    @ObjectTargetClass(EntityLiving.class)
    protected final EntityLivingDataProvider entityActual;

    @ObjectTargetClass(WorldImitation.class)
    protected WorldDataProvider worldSnapshot;
    @ObjectTargetClass(WorldServer.class)
    protected WorldDataProvider worldActual;

    private boolean asyncMode;

    protected CustomMobBreaking breakingConfig;
    private boolean diggingEnabled = false;

    @Nullable
    private ExtendedPath currentPath;
    private final Object currentPathMonitor = new Object();

    private final Object targetPosMonitor = new Object();
    private final Object pathSearchRangeMonitor = new Object();

    protected final ThreadLocal<PathFinderV3> THREAD_LOCAL_PATH_FINDER;
    protected final Supplier<PathFinderV3> SUPPLIER_PATH_FINDER;
    protected final Set<PathFinderV3> ALL_PATH_FINDERS = Collections.synchronizedSet(new HashSet<>());
//    private short pathFinderIndex = 0;
//    public short getPathFinderIndex() {
//        this.pathFinderIndex++;
//        return this.pathFinderIndex;
//    }
    private final AtomicInteger pathFinderIndex = new AtomicInteger();
    public short getPathFinderIndex() {
        return (short) pathFinderIndex.incrementAndGet();
    }

    protected final ThreadLocal<NodeProcessorV3> THREAD_LOCAL_NODE_PROCESSOR;
    protected final Supplier<NodeProcessorV3> SUPPLIER_NODE_PROCESSOR;
    protected final Set<NodeProcessorV3> ALL_NODE_PROCESSORS = Collections.synchronizedSet(new HashSet<>());
//    private short nodeProcessorIndex = 0;
//    public short getNodeProcessorIndex() {
//        this.nodeProcessorIndex++;
//        return this.nodeProcessorIndex;
//    }
    private final AtomicInteger nodeProcessorIndex = new AtomicInteger();
    public short getNodeProcessorIndex() {
        return (short) nodeProcessorIndex.incrementAndGet();
    }

    // использовать для итерации по 'ALL_' коллекциям PathFinder и NodeProcessor
    private final Object asyncCollectionsMonitor = new Object();


    /*
    Constructor
     */

    public NavigateGroundV3(
            final EntityLiving entitylivingIn, final World worldIn,
            final @Nullable CustomMobBreaking breaking,
            final WorldImitation worldImitation, final EntityLivingDataProvider entity,
            final boolean asyncMode
    ) {
        super(entitylivingIn, worldIn);

        this.entityActual = (EntityLivingDataProvider) entitylivingIn;
        this.entitySnapshot = entity;

        this.worldActual = (WorldDataProvider) worldIn;
        this.worldSnapshot = worldImitation;

        this.asyncMode = asyncMode;
        this.breakingConfig = breaking;

        this.THREAD_LOCAL_NODE_PROCESSOR = ThreadLocal.withInitial(() -> {
            final NodeProcessorV3 processor = createCustomNodeProcessor(
                    this,
                    this.breakingConfig, this.entitySnapshot, this.worldSnapshot
            );
            synchronized (this.asyncCollectionsMonitor) {
                this.ALL_NODE_PROCESSORS.add(processor);
            }
            return processor;
        });
        this.SUPPLIER_NODE_PROCESSOR = this.THREAD_LOCAL_NODE_PROCESSOR::get;
        this.nodeProcessor = this.SUPPLIER_NODE_PROCESSOR.get();

        this.THREAD_LOCAL_PATH_FINDER = ThreadLocal.withInitial(() -> {
            final PathFinderV3 pathFinder = createCustomPathFinder(
                    this,
                    this.getActualNodeProcessor(),
                    entitylivingIn
            );
            synchronized (this.asyncCollectionsMonitor) {
                this.ALL_PATH_FINDERS.add(pathFinder);
            }
            return pathFinder;
        });
        this.SUPPLIER_PATH_FINDER = this.THREAD_LOCAL_PATH_FINDER::get;
        this.pathFinder = this.SUPPLIER_PATH_FINDER.get();
    }

    public static PathFinderV3 createCustomPathFinder(
            NavigateGroundV3 navigator, NodeProcessorV3 nodeProcessor, EntityLiving mob
    ) {
        return new PathFinderV3(navigator, nodeProcessor, mob);
    }

    /*
    Родительский метод. Задаёт поле, хранящее PathFinder, из конструктора 'super'.
     */
    @Override
    public PathFinder getPathFinder() {
//        return this.SUPPLIER_PATH_FINDER.get();
//        return (PathFinder) this.getCustomPathFinder();
        return null;
    }

    public static NodeProcessorV3 createCustomNodeProcessor(
            NavigateGroundV3 navigator, CustomMobBreaking breakingConfig,
            EntityLivingDataProvider entityData, WorldDataProvider worldData
    ) {
        NodeProcessorV3 processor = new NodeProcessorV3(entityData, worldData, navigator, breakingConfig);
        processor.changeAsyncState(navigator.isAsync());
        return processor;
    }

    @AsyncCallIsPossible
    public final NodeProcessorV3 getActualNodeProcessor() {
        return this.SUPPLIER_NODE_PROCESSOR.get();
    }


    /*
    Overrides - PathNavigate
     */

    @Override
    public boolean tryMoveToEntityLiving(final Entity entityIn, final double speedIn) {
        if (this.diggingEnabled && IsDiggingRightNow.isDiggingRightNow(this.entity)) {
            return true;
        }

        final Path path = this.getPathToEntityLiving(entityIn);
        return path != null && this.setPath(path, speedIn);
    }

    @Override
    public boolean tryMoveToXYZ(double x, double y, double z, double speedIn) {
        if (this.diggingEnabled && IsDiggingRightNow.isDiggingRightNow(this.entity)) {
            return true;
        }

        return super.tryMoveToXYZ(x, y, z, speedIn);
    }

    @Override
    public boolean setPath(Path pathentityIn, double speedIn) {
        if (pathentityIn == null) {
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
    public ExtendedPath getPathToEntityLiving(Entity entityIn) {
        return findPathToEntity(entityIn);
    }

    @Override
    public ExtendedPath getPathToPos(BlockPos pos) {
        return findPathToPos(pos);
    }

    /**
     * Несмотря на своё название и нахождение в цикле тика, этот метод никогда не вызывается при обычных условиях.
     *
     * Нет, это неверно. Этот код всё ещё вызывается. Трейс:
     * net.minecraft.pathfinding.PathWorldListener.func_184376_a(SourceFile:53)
     * net.minecraft.world.World.func_184138_a(World.java:432)
     * net.minecraft.world.World.markAndNotifyBlock(World.java:376)
     * net.minecraft.world.World.func_180501_a(World.java:361)
     * net.minecraft.world.World.func_175655_b(World.java:419)
     * Это всё после вызова this.entity.world.destroyBlock() в ИИ задаче копания
     */
    @Override
    public void updatePath() {
        if (this.world.getTotalWorldTime() - this.lastTimeUpdated > 20L) {
            final BlockPos targetPos = this.getTargetPos();
            if (targetPos != null) {
                updatePathOnWorldChange(targetPos);
                this.lastTimeUpdated = this.world.getTotalWorldTime();
                this.tryUpdatePath = false;
            }

        } else {
            this.tryUpdatePath = true;
        }
    }

    // TODO remove debug
    private void printDebug() {
        if (this.totalTicks % 10 == 0) {
            System.out.println("Entity: " + this.getEntityData()
                    + " || Current path: " + getCurrentPath()

                    + (this.getCurrentPath() != null
                    ? " || Index/Length: " + getCurrentPath().getCurrentPathIndex() + "/" + getCurrentPath().getCurrentPathLength()
                    : "")

                    + " || Target pos: " + this.getTargetPos()
                    + " || Attack target: " + this.getEntityData().getActualEntity().getAttackTarget()
            );
        }
    }
//
//    // TODO test
//    private void debugTest() {
//        if (this.totalTicks % 5 == 0) {
//            if (this.noPath() && this.getEntityData().getActualEntity().getAttackTarget() != null) {
//                this.findPathToEntity(this.getEntityData().getActualEntity().getAttackTarget());
//            }
//        }
//    }

    //    public static final int UPDATE_TARGET_POS_INTERVAL = 4;
    public static final int UPDATE_TARGET_POS_INTERVAL = 1; // TODO test

    @Override
    public void onUpdateNavigation() {
        ++this.totalTicks;

        // TODO remove debug
        printDebug();
//
//        // TODO test
//        debugTest();

        /*
        Если цель моба это сущность, то нужно регулярно обновлять this.targetPos,
        так как мобы и игроки, обычно, не стоят на месте, а двигаются.
         */
        if (isAsync() && this.world.getTotalWorldTime() % UPDATE_TARGET_POS_INTERVAL == 0) {
            updateTargetPosToEntity();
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

//        final @Nullable ExtendedPath currentPath = this.getCurrentPath(); // этот кэш устаревает
        @Nullable ExtendedPath currentPath = this.getCurrentPath();
        boolean noPathCached = this.noPath(currentPath);

        if (!noPathCached) {
            if (this.canNavigate()) {
                this.pathFollow();

            } else if (currentPath != null && currentPath.getCurrentPathIndex() < currentPath.getCurrentPathLength()) {
                final Vec3d entityPosVec = this.getEntityPosition();
                final Vec3d pathCurrentPosVec = currentPath.getVectorFromIndex(this.entity, currentPath.getCurrentPathIndex());

                if (entityPosVec.y > pathCurrentPosVec.y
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
                    Vec3d entityPosOnPath = currentPath.getPosition(this.entity); // IDE, здесь нет NPE
//                BlockPos blockpos = (new BlockPos(entityPosOnPath)).down();
//                AxisAlignedBB axisalignedbb = this.world.getBlockState(blockpos).getBoundingBox(this.world, blockpos);
                    final AsyncBlockPosPool.AnotherPooledMutableBlockPos blockPos = AsyncBlockPosPool.retain(
                            MathHelper.floor(entityPosOnPath.x),
                            MathHelper.floor(entityPosOnPath.y) - 1,
                            MathHelper.floor(entityPosOnPath.z)
                    );
                    final AxisAlignedBB axisalignedbb = getBlockAccess().getBlockState(blockPos).getBoundingBox(getBlockAccess(), blockPos);
                    entityPosOnPath = entityPosOnPath.subtract(0.0D, 1.0D - axisalignedbb.maxY, 0.0D);
                    this.entity.getMoveHelper().setMoveTo(entityPosOnPath.x, entityPosOnPath.y, entityPosOnPath.z, this.speed);
                    AsyncBlockPosPool.release(blockPos);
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
                                targetPos.getX() + 0.5,
                                targetPos.getY() + 0.5,
                                targetPos.getZ() + 0.5
                        );

                    } else {
                        targetVec = null;
                    }
                }

                if (targetVec != null) {
                    this.entity.getMoveHelper().setMoveTo(targetVec.x, targetVec.y, targetVec.z, this.speed);
                    // TODO использовать getPathablePosY для Y-координаты, как советует Grok
//                    // Adjust Y like path points: use pathable Y or entity.posY
//                    double adjustedY = this.getPathablePosY();
//                    this.entity.getMoveHelper().setMoveTo(targetVec.x, adjustedY, targetVec.z, this.speed);
                }
            }
        }
    }

    private void updateTargetPosToEntity() {
        final @Nullable EntityLivingBase attackTarget = this.entity.getAttackTarget();
        if (attackTarget != null) {
            updateTargetPos(new BlockPos(attackTarget));
        }
    }

    private void followActualTarget() {
        final BlockPos targetPos = this.getTargetPos();
        if (targetPos == null) {
            return;
        }

        final @Nullable ExtendedPath currentPath = this.getCurrentPath();
        if (noPath(currentPath)) {
            return;
        }

        if (currentPath.getPathPoints() == null || currentPath.getPathPoints().length == 0) {
            return;
        }

        final ExtendedPathPoint lastPoint = currentPath.getPathPoints()[currentPath.pathLength - 1];
//        final BlockPos targetPos = this.getTargetPos();

        if (DistanceSq.getDistanceSq(
                lastPoint.x, lastPoint.y, lastPoint.z,
                targetPos.getX(), targetPos.getY(), targetPos.getZ()
        ) >= Square.of(MAX_DEVIATION_TARGET_POS)) {

            correctDeviatedPath();
        }
    }

    //    public static final float MAX_DEVIATION_TARGET_POS = 5.0F;
    public static final float MAX_DEVIATION_TARGET_POS = 3.5F; // TODO Это значение достаточно грамотное?
    private void correctDeviatedPath() {
        final @Nullable EntityLivingBase attackTarget = this.entity.getAttackTarget();
        if (attackTarget != null) {
            callUpdateCacheForEntity(attackTarget);

        } else {
            final BlockPos effectiveTargetPos = this.getTargetPos();
            callPathUpdateForPos(effectiveTargetPos);
            updateTargetPos(effectiveTargetPos);
        }
    }

    @Override
    public void pathFollow() {
        final ExtendedPath currentPath = this.getCurrentPath();
        if (currentPath == null) // на всякий случай
            return;
        final Vec3d entityPosVec = this.getEntityPosition();

        int effectivePathLength = currentPath.getCurrentPathLength();

        for (int pathIndex = currentPath.getCurrentPathIndex(); pathIndex < currentPath.getCurrentPathLength(); ++pathIndex) {
            if ((double) currentPath.getPathPointFromIndex(pathIndex).y != Math.floor(entityPosVec.y)) {
                effectivePathLength = pathIndex;
                break;
            }
        }

        this.maxDistanceToWaypoint = this.entity.width > 0.75F ? this.entity.width / 2.0F : 0.75F - this.entity.width / 2.0F;
        final Vec3d pathCurrentPos = currentPath.getCurrentPos();

        if (MathHelper.abs((float) (this.entity.posX - (pathCurrentPos.x + 0.5D))) < this.maxDistanceToWaypoint
                && MathHelper.abs((float) (this.entity.posZ - (pathCurrentPos.z + 0.5D))) < this.maxDistanceToWaypoint
                && Math.abs(this.entity.posY - pathCurrentPos.y) < 1.0D
        ) {
            currentPath.setCurrentPathIndex(currentPath.getCurrentPathIndex() + 1);
        }

        final int effectiveWidth = MathHelper.ceil(this.entity.width);
        final int effectiveHeight = MathHelper.ceil(this.entity.height);

//        if (this.totalTicks % PATH_SHORTENING_INTERVAL == 0) {
        if (true) {
            if (isAsync()) {
                final int finalEffectivePathLength = effectivePathLength;
                executor().submitBatch(() -> {

                    shortenPath(currentPath, finalEffectivePathLength, entityPosVec, effectiveWidth, effectiveHeight);

                });

            } else {
                shortenPath(currentPath, effectivePathLength, entityPosVec, effectiveWidth, effectiveHeight);
            }
        }

        if (false) {
            // TODO переделать или нет?
            this.checkForStuck(entityPosVec);
        }
    }

    @Override
    public boolean canEntityStandOnPos(final BlockPos pos) {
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
    Overrides - My interface
     */

    @Override
    @AsyncCallIsPossible
    public EntityLivingDataProvider getEntityData() {
        if (isAsync()) {
            return this.entitySnapshot;
        } else {
            return this.entityActual;
        }
    }

    @Override
    @AsyncCallIsPossible
    public WorldDataProvider getWorldData() {
        if (isAsync()) {
            return this.worldSnapshot;
        } else {
            return this.worldActual;
        }
    }

    @Override
    public IAsyncExecutor executor() {
        return BacchanalianMobs.getExecutor();
    }

    @Override
    public ICustomPathFinder getCustomPathFinder() {
        return this.SUPPLIER_PATH_FINDER.get();
    }

    @Override
    public ICustomNodeProcessor getCustomNodeProcessor() {
        return this.SUPPLIER_NODE_PROCESSOR.get();
    }

    @Nullable
    @Override
    public ExtendedPath getCurrentPath() {
        synchronized (this.currentPathMonitor) {
            return this.currentPath;
        }
    }

    @Nullable
    @Override
    public BlockPos getTargetPos() {
        synchronized (this.targetPosMonitor) {
            return this.targetPos;
        }
    }

    /**
     * Кастомный метод, созданный ради синхронизации (защита в многопотоке)
     */
    @AsyncCallIsPossible
    @Override
    public float getPathSearchRange_Actual() {
        synchronized (this.pathSearchRangeMonitor) {
            return super.getPathSearchRange();
        }
    }

    @Override
    public boolean canNavigate_Actual() {
        return false;
    }

    @Override
    public boolean isAsync() {
//        // TODO temporary
//        if (true) {
//            return false;
//        }

        return this.asyncMode;
    }

    @Override
    @AsyncCallIsPossible
    public void shortenPath(Path path) {
        shortenPath(path, -1);
    }

    @Override
    public void changeDiggingState(final boolean state) {
        this.diggingEnabled = state;

        try {

            synchronized (this.asyncCollectionsMonitor) {
                for (ICustomPathFinder pathFinder : this.ALL_PATH_FINDERS) {
                    pathFinder.changeDiggingState(state);
                }
            }

        } catch (Exception e) {
            System.err.println("An Exception occurs when changing digging state to " + state
                    + " for entity: " + this.getEntityData()
            );
            e.printStackTrace();
            Crash.crashGameIfAllowed();
        }
    }

    @Override
    public boolean isDigging() {
//        // TODO temporary
//        if (true) {
//            return false;
//        }

        return this.diggingEnabled;
    }

    @Override
    @Nullable
    public ExtendedPath findPathToEntity(Entity entityIn, boolean updateTargetPosField, boolean requestNewPath) {
        if (!this.canNavigate()) {
            return null;
        }

        final BlockPos entityPos = new BlockPos(entityIn);
        final ExtendedPath currentPath = this.getCurrentPath();

        if (!requestNewPath || getPathTo$currentPathCondition(entityPos, currentPath)) {
            shortenPath(currentPath);
            return currentPath;

        } else {
            if (updateTargetPosField) {
                updateTargetPos(entityPos);
            }
            return findPathToEntity$GetNew(entityIn, entityPos, updateTargetPosField);
        }
    }

    @Override
    @Nullable
    public ExtendedPath findPathToPos(BlockPos pos) {
        if (!this.canNavigate()) {
            return null;
        }

        final ExtendedPath currentPath = this.getCurrentPath();

        if (getPathTo$currentPathCondition(pos, currentPath)) {
            shortenPath(currentPath);
            return currentPath;

        } else {
            updateTargetPos(pos);
            return findPathToPos$Pre(pos);
        }
//        // TODO причина здесь?
//        // TODO test
//        return findPathToPos$Pre(pos);
    }

    @Override
    public boolean tryMoveToEntity(Entity entityIn, double speed) {
        return false;
    }

    @Override
    public boolean tryMoveToPos(BlockPos pos, double speed) {
        return false;
    }

    @Override
    public boolean tryMoveToPos(int x, int y, int z, double speed) {
        return false;
    }

    @Override
    public boolean setPathTo(@Nullable Path pathIn, double speed) {
        return false;
    }

    /**
     * Предварительный алгоритм: Если целевой блок занят и непроходим, найти блок поблизости
     */
    @AsyncCallIsPossible
    @Nullable
    protected ExtendedPath findPathToPos$Pre(BlockPos pos) {
        // TODO эта предварительная обработка ломает режим копания. Или нет?
        if (true) {
            return findPathToPos$Super(pos);
        }

        if (getBlockAccess().getBlockState(pos).getMaterial() == Material.AIR) {
            BlockPos blockpos;

            for (
                    blockpos = pos.down();
                    blockpos.getY() > 0
                            && getBlockAccess().getBlockState(blockpos).getMaterial() == Material.AIR;
                    blockpos = blockpos.down()
            )
            { ; }

            if (blockpos.getY() > 0) {
//                return super.getPathToPos(blockpos.up());
                return findPathToPos$Super(blockpos.up());
            }

            while (blockpos.getY() < this.getWorldData().getHeight_Actual() && getBlockAccess().getBlockState(blockpos).getMaterial() == Material.AIR) {
                blockpos = blockpos.up();
            }

            pos = blockpos;
        }

        if (!getBlockAccess().getBlockState(pos).getMaterial().isSolid()) {
//            return super.getPathToPos(pos);
            return findPathToPos$Super(pos);

        } else {
            BlockPos blockpos1;

            for (
                    blockpos1 = pos.up();
                    blockpos1.getY() < this.getWorldData().getHeight_Actual()
                            && getBlockAccess().getBlockState(blockpos1).getMaterial().isSolid();
                    blockpos1 = blockpos1.up()
            )
            { ; }

//            return super.getPathToPos(blockpos1);
            return findPathToPos$Super(blockpos1);
        }
    }

    /**
     * Этот метод аналогичен вызову 'super.' в PathNavigateGround:
     * Будет использован PathNavigate#GetPathToPos().
     */
    @Nullable
    @AsyncCallIsPossible
    protected ExtendedPath findPathToPos$Super(BlockPos pos) {
        return findPathToPos$GetNew(pos);
    }

    @AsyncCallIsPossible
    private boolean getPathTo$currentPathCondition(final BlockPos pos, final @Nullable Path currentPath) {
        return currentPath != null && !currentPath.isFinished() && pos.equals(this.getTargetPos());
    }

    /**
     * Вычислить новый путь синхронно, либо получить путь из кэша и запросить асинхронное обновление пути.
     */
    @Nullable
    @Override
    public ExtendedPath findPathToEntity$GetNew(Entity entityIn, BlockPos entityPos, boolean updateTargetPosField) {
        if (updateTargetPosField) {
            updateTargetPos(entityPos);
        }

        final @Nullable ExtendedPath path;

        if (isAsync()) {
            path = findPathToEntity$GetNew_AsyncAsCache(entityIn, entityPos);
        } else {
            path = findPathToEntity$GetNew_Normal(entityIn, entityPos);
        }

        shortenPath(path);
        return path;
    }

    @Nullable
    public ExtendedPath findPathToEntity$GetNew_Normal(Entity entityIn, BlockPos entityPos) {
        return findPathToEntity$GetNew_Normal(entityIn, entityPos, true);
    }

    @Nullable
//    public ExtendedPath findPathToEntity$GetNew_Normal(Entity entityIn, BlockPos entityPos) {
    public ExtendedPath findPathToEntity$GetNew_Normal(Entity entityIn, BlockPos entityPos, boolean updateTargetPos) {
        this.world.profiler.startSection("pathfind");
//        final ExtendedPath path = callPathFinder(entityPos);
        /*
        Если позиция моба недоступна, выбрать ближайшую доступную позицию
         */
        // TODO предварительная обработка BlockPos может быть как помощью, так и вредом, в зависимости от контекста.
        //  И вообще, перевод Entity в BlockPos перед вызовом PathFinder - может ломать некоторую специфическую логику.
//        final ExtendedPath path = findPathToPos$Pre(entityPos);
        final ExtendedPath path = findPathToEntity$PathFinderCall(entityIn);
        this.world.profiler.endSection();

        if (updateTargetPos) {
            updateTargetPos(entityPos);
        }

        shortenPath(path);
        return path;
    }

    @Nullable
    public ExtendedPath findPathToEntity$GetNew_AsyncAsCache(Entity entityIn, BlockPos entityPos) {
        if (entityIn == null)
            return null;
        callUpdateCacheForEntity(entityIn, entityPos);
        return pathToEntityFromCache(entityIn, entityIn.getEntityId());
    }

    @Nullable
    @AsyncCallIsPossible
    @Override
    public ExtendedPath findPathToPos$GetNew(BlockPos pos) {
        return callPathFinder(pos);
    }

    @Nullable
    @Override
    public ExtendedPath callPathFinder(BlockPos pos, float maxDistance) {
        // TODO remove debug
        System.out.println("Call!");
        for (StackTraceElement element : Thread.currentThread().getStackTrace()) {
            System.out.println(element);
        }
        return this.getCustomPathFinder().findPath(
                this.getBlockAccess(), this.getEntityData(),
                pos, maxDistance,
                this.getCurrentPath()
        );
    }

    @Override
    public void writePathToField(@Nullable Path p) {
        ExtendedPath path = p instanceof ExtendedPath
                ? (ExtendedPath) p
                : ExtendedPath.from(p);
//        // TODO remove debug
//        if (path == null) {
//            System.out.println("Write null to Path! Previously, the path was: " + this.getCurrentPath());
//            for (StackTraceElement element : Thread.currentThread().getStackTrace()) {
//                System.out.println(element);
//            }
//        }
        // TODO remove debug
        PathPoint finishPoint = path != null ? path.getFinalPathPoint_Extended() : null;
        System.out.println("Write path to field: " + path
                + (finishPoint != null && this.entity.getAttackTarget() != null
                ? " || Distance from finish point to the entity's attack target: "
                + this.entity.getAttackTarget().getDistance(finishPoint.x, finishPoint.y, finishPoint.z)
                : "")
        );
        for (StackTraceElement element : Thread.currentThread().getStackTrace()) {
            System.out.println(element);
        }
        synchronized (this.currentPathMonitor) {
            this.currentPath = path;
            super.currentPath = path;
        }
    }

    @Override
    public void updateTargetPos(BlockPos newTargetPos) {
        // TODO remove debug
        System.out.println("New target pos: " + newTargetPos + " || Previous target pos: " + this.getTargetPos());
        for (StackTraceElement element : Thread.currentThread().getStackTrace()) {
            System.out.println(element);
        }
        synchronized (this.targetPosMonitor) {
            this.targetPos = newTargetPos;
        }
    }

    @Override
    public void updatePathAfterDiggingPermission() {
        if (this.entity == null || this.entity.getAttackTarget() == null) {
            return;
        }

        // Цель для атаки не может быть null, т.к. ReachTaskSelectionLogic уже выполнил проверку о законности цели в самом начале
        // TODO неправильная логика: в асинхронном случае, будет использован кэш, который на момент - null.
        //  Лучше использовать callback с отложенной установкой Path на следующем тике по готовности
//        this.tryMoveToEntityLiving(this.entity.getAttackTarget(), this.speed);
        final AsyncBlockPosPool.AnotherPooledMutableBlockPos pos = AsyncBlockPosPool.retain(this.entity.getAttackTarget());
        this.findPathToPos$AsyncCallback(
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

//        // TODO remove debug
//        System.out.println("updatePathAfterDiggingPermission");
//        for (EntityPlayer player : this.world.playerEntities) {
//            player.sendMessage(new TextComponentString("updatePathAfterDiggingPermission"));
//        }
    }

    private static final int shortenPathAfterDigging_Limit = 1; // TODO нужен ли здесь конфиг?

    @Override
    public ExtendedPath shortenPathAfterDigging(ExtendedPath path) {
        shortenPath(path, shortenPathAfterDigging_Limit);
        return path;
    }

    @Override
    public void callPathToEntity_ReachingNormal(EntityLivingBase entityTarget, PathResultCallback callback, PathResultCallback callbackFallback) {

    }

    @Override
    public Path getCachedPathWithoutNewCall(Entity target) {
        return this.findPathToEntity$Lazy(target);
    }

    @Override
    public Path getCachedPathWithoutNewCall(BlockPos pos) {
        return null;
    }

    @Override
    public boolean isDirectPathBetweenPoints_Actual(
            Vec3d posVec31, Vec3d posVec32,
            int sizeX, int sizeY, int sizeZ,
            boolean directPathIfTooClose
    ) {
        return this.isDirectPathBetweenPoints(posVec31, posVec32, sizeX, sizeY, sizeZ, directPathIfTooClose, false);
    }

    @Override
    public boolean isValidPathFromPointToPoint(Vec3d target, Vec3d pointToCheck) {
        return false;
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
    public final ExtendedPath pathToEntityFromCache(final Entity targetEntity, final int entityId) {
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

    //    public static final int NEARBY_CACHE_CLOSE_ENOUGH_THRESHOLD = 4;
    public static final int NEARBY_CACHE_CLOSE_ENOUGH_THRESHOLD = 3; // TODO from config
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
            // TODO remove debug
            System.out.println("Target pos: " + targetPos);
            if (cachedEntry == null) {
                return false;
            }

//            final @Nullable ExtendedPath path = cachedEntry.getPath();
            path = cachedEntry.getPath();
            if (path == null) {
                return false;
            }
            // TODO remove debug
            System.out.println("Path: " + path);
            if (path.getCurrentPathLength() <= 0) {
                return false;
            }

            final long blockPosID = cachedEntry.getRelativeXYZ();
            removeDelayedPathXYZ(blockPosID);
        }

        return this.setPath(path, this.speed); // return true
    }


    /*
    Util
     */

    @Override
    public boolean noPath() {
        return this.noPath(this.getCurrentPath());
    }

    public boolean noPath(final ExtendedPath path) {
        return path == null || path.isFinished();
    }


    /*
    Custom code
     */

    private boolean tooFarFlag = false;
    private static final float tooFarThreshold = Square.of(14);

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
        Оптимизация (тротлинг)
         */
        if (this.tooFarFlag) { // Тротлинг только если цель достаточно далеко
            if (this.entity.ticksExisted % 10 != 0) {
                return;
            }
        }

        /*
        Только если моб подошёл достаточно близко
         */
//        if (this.entity.getDistanceSq(attackTarget) > 3.2) {
        double distanceSq = this.entity.getDistanceSq(attackTarget);
        if (distanceSq > 5.3) {
            this.tooFarFlag = distanceSq > tooFarThreshold;
            return;
        }
        /*
        Edge case - если моб и игрок стоят по разные стороны тонкой стены в лабиринте
         */
        if (!this.isDirectPathBetweenPoints_Actual(
                this.getEntityPosition(),
                new Vec3d(attackTarget.posX, attackTarget.posY, attackTarget.posZ) // TODO pool and GC
        )) {
            return;
        }

        final Vec3d targetVec = new Vec3d(
                attackTarget.posX,
                attackTarget.posY + attackTarget.width / 2D,
                attackTarget.posZ
        );
//        this.entity.getMoveHelper().setMoveTo(targetVec.x, targetVec.y, targetVec.z, this.speed);
        // Нужно использовать Y-координату моба, а не цели - иначе, когда моб атакует цель,
        // и та подпрыгивает в воздух от отдачи, моб тоже будет прыгать
        this.entity.getMoveHelper().setMoveTo(targetVec.x, this.entity.posY, targetVec.z, this.speed);
    }

    public void callUpdateCacheForEntity(Entity entity) {
        callUpdateCacheForEntity(entity, new BlockPos(entity));
    }

    public void callUpdateCacheForEntity(Entity entity, BlockPos entityPos) {
        final int entityID = entity.getEntityId();

        executor().submitBatch(() -> {

            calculateAndUpdatePathToEntity(entityPos, entityID);

        });
    }

    @AsyncCallOnly
    private void calculateAndUpdatePathToEntity(final BlockPos entityPos, final int entityId) {
        final ExtendedPath asyncCalculatedPath = findPathToEntity$GetNew_AsyncFull(entityPos, true);

        /*
        Сразу же после вычисления, сократить (то есть, срезать) путь
         */
        if (true) {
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
        final long blockPosID = BlockPos2Long.pack(entityPos.getX(), entityPos.getY(), entityPos.getZ(), center);
        this.updateCachedPathXYZ(blockPosID, asyncCalculatedPath);
    }

    @Nullable
    @AsyncCallOnly
    public ExtendedPath findPathToEntity$GetNew_AsyncFull(final BlockPos entityPos, final boolean updateTargetPosField) {
////        return callPathFinder(entityPos);
//        /*
//        Если позиция моба недоступна, выбрать ближайшую доступную позицию
//         */
//        return findPathToPos$Pre(entityPos);
        // TODO отказался от предыдущего кода, использую вызов "как есть" (как было в оригинале).
        //  findPathToPos$Pre меняет BlockPos, но, наверное, это не всегда нужно.
        return findPathToPos$GetNew_AsyncFull(entityPos, updateTargetPosField);
    }

    @Nullable
    @AsyncCallOnly
//    public ExtendedPath findPathToPos$GetNew_AsyncFull(BlockPos pos) {
    public ExtendedPath findPathToPos$GetNew_AsyncFull(BlockPos pos, boolean updateTargetPos) {
        if (updateTargetPos) {
            updateTargetPos(pos);
        }
        // TODO метод findPathToPos$Pre() как бы "выравнивает" позицию.
        //  Это может быть полезно для защиты от ошибок, но вредить при копании блоков
//        return findPathToPos$Pre(pos);
        return callPathFinder(pos);
    }

    @Nullable
    public ExtendedPath findPathToPos$GetNew_AsyncAsCache(BlockPos pos, boolean updateTargetPosField) {
        if (pos == null)
            return null;

        if (updateTargetPosField) {
            updateTargetPos(pos);
        }

        callPathUpdateForPos(pos);
        return getPathToPos_FromCache(pos);
    }

    @Nullable
    public ExtendedPath findPathToPos$GetNew_Normal(BlockPos pos) {
        return findPathToPos$GetNew_Normal(pos, true);
    }

    @Nullable
//    public ExtendedPath findPathToPos$GetNew_Normal(BlockPos pos) {
    public ExtendedPath findPathToPos$GetNew_Normal(BlockPos pos, boolean updateTargetPos) {
        if (pos == null)
            return null;

        this.world.profiler.startSection("pathfind");
        final ExtendedPath path = findPathToPos$Pre(pos);
        this.world.profiler.endSection();

        if (updateTargetPos) {
            updateTargetPos(pos);
        }

        shortenPath(path);
        return path;
    }

    @Nullable
    private ExtendedPath getPathToPos_FromCache(final BlockPos pos) {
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

    public void findPathToPos$AsyncCallback(
            final BlockPos pos, final PathResultCallback callback, final PathResultCallback callbackFallback
    ) {
        findPathToPos$AsyncCallback(pos, callback, callbackFallback, this.world.getMinecraftServer());
    }

    public void findPathToPos$AsyncCallback(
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
//            server.addScheduledTask(() -> callbackFallback.onPathReady(null));
            callbackFallback.onPathReady(null);
            return;
        }

        final @Nullable ExtendedPath currentPath = this.getCurrentPath();
        if (currentPath != null && !currentPath.isFinished() && pos.equals(getTargetPos())) {
//            server.addScheduledTask(() -> callback.onPathReady(currentPath));
            callback.onPathReady(currentPath);
            return;
        }

        executor().submitBatch(() -> {

//            final @Nullable Path asyncPath = getActualPathToPosAsync(pos);
//            final @Nullable Path asyncPath = getActualPathToPos(pos, false);
            final @Nullable Path asyncPath = findPathToPos$GetNew_AsyncFull(pos, false);

            if (asyncPath != null && callback != null) {
//                server.addScheduledTask(() -> callback.onPathReady(asyncPath));
                callback.onPathReady(asyncPath);
            } else if (callbackFallback != null) {
//                server.addScheduledTask(() -> callbackFallback.onPathReady(asyncPath));
                callbackFallback.onPathReady(asyncPath);
            }

        });
    }

    private void callPathUpdateForPos(final BlockPos pos) {
        if (isAsync()) {

            executor().submitBatch(() -> {

                calculateAndUpdatePathToXYZ(pos);

            });

        }
//        else {
//
//            calculateAndUpdatePathToXYZ(pos);
//
//        }
    }

    @AsyncCallOnly
    private void calculateAndUpdatePathToXYZ(BlockPos pos) {
        final ExtendedPath asyncCalculatedPath = findPathToPos$GetNew_AsyncFull(pos, true);

        /*
        Сразу же после вычисления, сократить (то есть, срезать) путь
         */
        shortenPath(asyncCalculatedPath);

        final BlockPos center = this.getXYZCenter();
        final long blockPosID = BlockPos2Long.pack(pos.getX(), pos.getY(), pos.getZ(), center);

        updateCachedPathXYZ(blockPosID, asyncCalculatedPath);

        addDelayedXYZPath(pos, asyncCalculatedPath);
    }

    @AsyncCallIsPossible
    protected void shortenPath(
            final ExtendedPath path, final int effectivePathLength,
            final Vec3d entityPosVec, final int effectiveWidth, final int effectiveHeight
    ) {
        shortenPath(path, effectivePathLength, -1, entityPosVec, effectiveWidth, effectiveHeight);
    }

    /**
     * "Сократить путь" - означает "перепрыгнуть от текущего индекса к максимально дальнему,
     * если между ними можно пройти по прямой". Технически, Path строится как "лесенка" (углами),
     * это идёт вразрез со здравым смыслом (живые существа ходят по прямой, по кротчайшему пути).
     * @param alt_nextPoint Если > 0, включён альтернативный режим. В нём максимально дальняя точка
     *                      ограничена заданным значением.
     */
    @AsyncCallIsPossible
    protected void shortenPath(final @Nullable Path origin, final int alt_nextPoint) {
        if (!(origin instanceof ExtendedPath))
            return;
        final ExtendedPath path = (ExtendedPath) origin;

        if (path.getPathPoints() == null || path.getPathPoints().length == 0) {
            return;
        }

        if (path.isShorted()) {
//            // TODO remove debug
//            System.out.println("This path is already shorted");
            return;
        }

        final Vec3d entityPosVec = this.getEntityPosition();

        int effectivePathLength = path.getCurrentPathLength();
        for (int pathIndex = path.getCurrentPathIndex(); pathIndex < path.getCurrentPathLength(); ++pathIndex) {
            if ((double) path.getPathPointFromIndex(pathIndex).y != Math.floor(entityPosVec.y)) {
                effectivePathLength = pathIndex;
                break;
            }
        }

//        final int effectiveWidth = MathHelper.ceil(this.entityData.getWidth());
//        final int effectiveHeight = MathHelper.ceil(this.entityData.getHeight());
        final int effectiveWidth = this.getEntityWidth();
        final int effectiveHeight = this.getEntityHeight();

        shortenPath(path, effectivePathLength, alt_nextPoint, entityPosVec, effectiveWidth, effectiveHeight);
    }

    @AsyncCallIsPossible
    protected void shortenPath(
            final ExtendedPath path, final int effectivePathLength, int alt_nextPoint,
            final Vec3d entityPosVec, final int effectiveWidth, final int effectiveHeight
    ) {
        if (alt_nextPoint > 0) {
            for (int nextPointIndex = path.getCurrentPathIndex() + alt_nextPoint;
                 alt_nextPoint > 0;
                 alt_nextPoint--, nextPointIndex--
            ) {
                if (nextPointIndex >= path.getCurrentPathLength()) {
                    nextPointIndex = path.getCurrentPathLength() - 1;
                }
                if (this.isDirectPathBetweenPoints(
                        entityPosVec,
                        getVectorFromPathIndex(path, this.getEntityData(), nextPointIndex),
                        effectiveWidth, effectiveHeight, effectiveWidth
                )) {
                    path.setCurrentPathIndex(nextPointIndex);
                    break;
                }
            }

        } else {
//            // TODO remove debug
//            System.out.println("Path: " + path + " || Index/Length: " + path.getCurrentPathIndex() + "/" + path.getCurrentPathLength());
//            System.out.println("Start from " + (effectivePathLength - 1));

//            // TODO test
//            ExtendedPathPoint lastPoint = path.getFinalPathPoint_Extended();
//            if (lastPoint != null
//                    && path.getCurrentPathLength() <= tooCloseToo_ShortPathLength
//                    && tooCloseToPathFinish(lastPoint.x, lastPoint.z)
//            ) {
//                path.shortenPath();
//                return;
//            }

            for (int lastPointIndex = effectivePathLength - 1;
                 lastPointIndex >= path.getCurrentPathIndex();
                 --lastPointIndex
            ) {
                if (this.isDirectPathBetweenPoints_Actual(
                        entityPosVec,
//                            currentPath.getVectorFromIndex(this.entity, lastPointIndex),
                        getVectorFromPathIndex(path, this.getEntityData(), lastPointIndex),
                        effectiveWidth, effectiveHeight, effectiveWidth,
                        false
                )) {
                    // TODO Сразу после выдачи разрешения на копание, эта проверка срабатывает,
                    //  и индекс пути перепрыгивает сквозь стену
//                    // TODO remove debug
//                    System.out.println("New index: " + lastPointIndex);
                    path.setCurrentPathIndex(lastPointIndex);
                    break;
                }
            }
        }

        // Поставить флаг
        path.shortenPath();
    }

    @AsyncCallIsPossible
    protected static Vec3d getVectorFromPathIndex(final ExtendedPath path, final EntityDataProvider entityIn, int index) {
        // Совет ChatGPT
        if (index < 0) {
            index = 0;
        }
        double d0 = (double) path.getPathPoints()[index].x + (double) ((int) (entityIn.getWidth() + 1.0F)) * 0.5D;
        double d1 = (double) path.getPathPoints()[index].y;
        double d2 = (double) path.getPathPoints()[index].z + (double) ((int) (entityIn.getWidth() + 1.0F)) * 0.5D;
        return new Vec3d(d0, d1, d2);
    }

    private void removeSunnyPath_Actual(final @Nullable Path p) {
//        if (path != null) {
        if (p instanceof ExtendedPath) {
            ExtendedPath path = (ExtendedPath) p;
            for (int i = 0; i < path.getCurrentPathLength(); ++i) {

                final ExtendedPathPoint pathpoint = path.getPathPointFromIndex(i);
                final ExtendedPathPoint pathpoint1 = i + 1 < path.getCurrentPathLength() ? path.getPathPointFromIndex(i + 1) : null;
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

    // TODO переделать PathWorldListener
    protected void updatePathOnWorldChange(final BlockPos targetPos) {
        EntityAIDigging breakingAI = EntityAIDigging.getTask(this.entity);
        if (breakingAI != null && breakingAI.isSelectedOrDestroyedBlock(targetPos)) {
            /*
            В режиме копания, моб будет ломать блоки, чтобы продвигаться вперёд по пути.
            Обновлять путь при каждом сломанном поблизости блоки здесь - не требуется.
             */
            return;
        }

        /*
        Если моб подошёл вплотную к цели - асинхронное вычисление может сбоить (моб будет вертеться и дёргаться),
        лучше использовать обычное вычисление пути. Это не окажет серьёзного влияния на производительность,
        потому что путь будет короткий, и обычно не так много мобов будут стоять к игроку вплотную.
         */
        if (isCloseEnoughToTarget(targetPos.getX(), targetPos.getY(), targetPos.getZ())) {
            callPathUpdateForPos(targetPos);
            writePathToField(null); // Сбросить текущий путь, чтобы оптимизация не пыталась оглядываться на него (он уже недействителен после обновления)
            writePathToField(this.findPathToPos$GetNew_Normal(targetPos));
            return;
        }

        /*
        Не нужно пересчитывать путь, если текущий путь всё ещё валидный.
        Для случаев, когда путь достаточно маленький, и моб может пройти напрямик до последнего узла пути.
         */
//        if (pathUpdateCondition$shortEnoughOrDirectPath()) {
//        if (false && pathUpdateCondition$shortEnoughOrDirectPath()) { // TODO придумать хорошее решение в методе и начать использовать
        if (false) { // TODO придумать хорошее решение в методе и начать использовать
            return;
        }

        writePathToField(null); // То же самое
//        writePathToField(this.getPathToPos(targetPos));
//        writePathToField(this.getPathToPos_pathUpdate(targetPos, true));
//        writePathToField(this.getPathToPos_pathUpdate(targetPos, false)); // TODO отказаться от кэша и использовать callback
        writePathToField(this.findPathToPos$PathUpdate(targetPos, false)); // TODO отказаться от кэша и использовать callback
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

    // TODO здесь? (удалить коммент)
    @Nullable
    protected Path findPathToPos$PathUpdate(final BlockPos pos, final boolean updateTargetPosField) {
        final Path path;

        /*
        Стандартная логика
         */
        if (!isAsync()) {
            path = getPathToPos(pos);

        } else {
            path = this.findPathToPos$GetNew_AsyncAsCache(pos, updateTargetPosField);
        }

        /*
        Важно срезать путь здесь, чтобы моб не ходил лесенкой. Так как вызов срезания пути каждый тик я убрал.
         */
        shortenPath(path);

        return path;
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

        if (distanceToLastPoint > Square.of(LONG_DISTANCE_TO_CALCULATE_INVALID_PATH)) {
            return INVALID_CACHED_PATH_DISTANCE_LONG;
        }

        if (distanceToLastPoint <= Square.of(SHORT_DISTANCE_TO_CALCULATE_INVALID_PATH)) {
            return INVALID_CACHED_PATH_DISTANCE_SHORT;
        }

        return INVALID_CACHED_PATH_DISTANCE_DEFAULT;
    }


    @AsyncCallIsPossible
    protected boolean isDirectPathBetweenPoints(
            final Vec3d posVec31, final Vec3d posVec32,
            int sizeX, final int sizeY, int sizeZ,
            boolean directPathIfTooClose,
            boolean debug // TODO remove debug
    ) {
        debug = false;

        int pos1x = MathHelper.floor(posVec31.x);
        int pos1z = MathHelper.floor(posVec31.z);
//        int useY = MathHelper.floor(posVec31.y);

//        // TODO test
//        // TODO вынести из этого метода в отдельный метод 'pre-call', чтобы сделать возможным асинхронное выполнение
//        if (tooCloseToPathFinish(pos1x, pos1z)) {
//            return false;
//        }

        double directionX = posVec32.x - posVec31.x;
        double directionZ = posVec32.z - posVec31.z;
        final double distanceSq = directionX * directionX + directionZ * directionZ;

        if (distanceSq < 1.0E-8D) {
            // TODO remove debug
            if (debug) {
                System.out.println("01");
            }
//            return false; // Код из ванильного PathNavigateGround
            // цель практически совпадает с источником — не отвергаем путь,
            // считаем эту точку достижимой (иначе короткие/нулевые векторы ломают сокращение).
//            return true; // Совет ChatGPT, обоснование выше
            return directPathIfTooClose;

        } else {
            final double multiplierSqrt = 1.0D / Math.sqrt(distanceSq);
            // Превращаем разницу двух векторов в направление "куда смотреть"
            directionX = directionX * multiplierSqrt;
            directionZ = directionZ * multiplierSqrt;
            sizeX = sizeX + 2;
            sizeZ = sizeZ + 2;

//            if (!this.isSafeToStandAt(pos1x, (int) posVec31.y, pos1z, sizeX, sizeY, sizeZ, posVec31, directionX, directionZ)) {
            // Совет ChatGPT - заменить приведение float -> int на floor
//            if (!this.isSafeToStandAt(pos1x, MathHelper.floor(posVec31.y), pos1z, sizeX, sizeY, sizeZ, posVec31, directionX, directionZ, debug)) {
            if (!this.isSafeToStandAt(pos1x, MathHelper.floor(posVec31.y), pos1z, this.getEntityData(), debug)) {
                // TODO remove debug
                if (debug) {
                    System.out.println("02");
                }
                return false;

            } else {
//                sizeX = sizeX - 2;
//                sizeZ = sizeZ - 2;
                final double d4 = 1.0D / Math.abs(directionX);
                final double d5 = 1.0D / Math.abs(directionZ);
                double d6 = (double) pos1x - posVec31.x;
                double d7 = (double) pos1z - posVec31.z;

                if (directionX >= 0.0D) {
                    ++d6;
                }
                if (directionZ >= 0.0D) {
                    ++d7;
                }

                d6 = d6 / directionX;
                d7 = d7 / directionZ;
//                int posOrNegStepX = directionX < 0.0D ? -1 : 1;
//                int posOrNegStepZ = directionZ < 0.0D ? -1 : 1;
                byte posOrNegStepX = directionX < 0.0D ? (byte) -1 : (byte) 1;
                byte posOrNegStepZ = directionZ < 0.0D ? (byte) -1 : (byte) 1;
                final int targetVecActualX = MathHelper.floor(posVec32.x);
                final int targetVecActualZ = MathHelper.floor(posVec32.z);
                int k1 = targetVecActualX - pos1x;
                int l1 = targetVecActualZ - pos1z;

                while (k1 * posOrNegStepX > 0 || l1 * posOrNegStepZ > 0) {
                    if (d6 < d7) {
                        d6 += d4;
                        pos1x += posOrNegStepX;
                        k1 = targetVecActualX - pos1x;

                    } else {
                        d7 += d5;
                        pos1z += posOrNegStepZ;
                        l1 = targetVecActualZ - pos1z;
                    }

//                    if (!this.isSafeToStandAt(pos1x, (int) posVec31.y, pos1z, sizeX, sizeY, sizeZ, posVec31, directionX, directionZ)) {
                    // Совет ChatGPT - заменить приведение float -> int на floor
//                    if (!this.isSafeToStandAt(pos1x, MathHelper.floor(posVec31.y), pos1z, sizeX, sizeY, sizeZ, posVec31, directionX, directionZ, debug)) {
                    if (!this.isSafeToStandAt(pos1x, MathHelper.floor(posVec31.y), pos1z, this.getEntityData(), debug)) {
                        // TODO remove debug
                        if (debug) {
                            System.out.println("03");
                        }
                        return false;
                    }

                    /*
                    Две дополнительных проверки ниже предотвращают проблему - моб срезает путь сквозь ближайшие блоки стены.
                    Это неотъемлемая часть алгоритма: Проверять смежные блоки по сторонам при движении проверяющего луча по диагонали,
                    потому что точка проходит по диагонали, а объём требует пространство на соседних блоках для прохождения.
                    Ванилла компенсирует это за счёт раздувания проверяемой области, но я - нет.
                    TODO Если моб слишком широкий, может ли быть так чтобы проверки двух соседних диагоналей было слишком мало?
                     */
                    if (!isSafeToStandAt(pos1x - posOrNegStepX, MathHelper.floor(posVec31.y), pos1z, this.getEntityData(), debug)) {
                        // TODO remove debug
                        if (debug) {
                            System.out.println("03-b");
                        }
                        return false;
                    }
                    if (!isSafeToStandAt(pos1x, MathHelper.floor(posVec31.y), pos1z - posOrNegStepZ, this.getEntityData(), debug)) {
                        // TODO remove debug
                        if (debug) {
                            System.out.println("03-c");
                        }
                        return false;
                    }
                }

                // TODO remove debug
                if (debug) {
                    System.out.println("04");
                }
                return true;
            }
        }
    }

    //    @AsyncCallIsPossible
//    private boolean isSafeToStandAt(
//            final int x, final int y, final int z, final int sizeX, final int sizeY, final int sizeZ,
//            final Vec3d entityPosVec, final double directionX, final double directionZ
//    ) {
    @AsyncCallIsPossible
    private boolean isSafeToStandAt(
            final int x, final int y, final int z,
            final EntityDataProvider entity,
            boolean debug // TODO remove debug
    ) {
        debug = false;
        /*
        Моя версия алгоритма берёт только блоки, непосредственно занятые хитбоксом моба, без "лишних" блоков вокруг.
        Это должно разрешить перепрыгивать индекс, когда моб идёт по узкому коридору вдоль стены (в ваниле с этим проблема).
        Берутся размеры оригинального моба с учётом направления пути: Если моб занимает несколько блоков по X/Z,
        то логично считать, что этот объём будет впереди, по ходу движения.
         */
        AxisAlignedBB hitbox = entity.getHitBox();
        IntOpenHashSet occupiedX = EntityBlockOccupancy.getAllBlocksWithinHitbox(hitbox.minX, hitbox.maxX, x);
        IntOpenHashSet occupiedY = EntityBlockOccupancy.getAllBlocksWithinHitbox(hitbox.minY, hitbox.maxY, y);
        IntOpenHashSet occupiedZ = EntityBlockOccupancy.getAllBlocksWithinHitbox(hitbox.minZ, hitbox.maxZ, z);

//        if (!this.isPositionClear(useX, y, useZ, sizeX, sizeY, sizeZ, entityPosVec, directionX, directionZ)) {
        if (!this.isPositionClear(entity, occupiedX, occupiedY, occupiedZ)) {
            // TODO remove debug
            if (debug) {
                System.out.println("isSafeToStandAt-01");
            }
            return false;

        } else {
//            for (int shiftInsideSizeX = useX; shiftInsideSizeX < useX + sizeX; ++shiftInsideSizeX) {
//                for (int shiftInsideSizeZ = useZ; shiftInsideSizeZ < useZ + sizeZ; ++shiftInsideSizeZ) {
//
//                    double relativeX = (double) shiftInsideSizeX + 0.5D - entityPosVec.x;
//                    double relativeZ = (double) shiftInsideSizeZ + 0.5D - entityPosVec.z;
//
//                    if (relativeX * directionX + relativeZ * directionZ >= 0.0D) {
////                        PathNodeType pathnodetype = this.nodeProcessor.getPathNodeType(this.world, shiftInsideSizeX, y - 1, shiftInsideSizeZ, this.entity, sizeX, sizeY, sizeZ, true, true);
//
//                    }
//                }
//            }

            // TODO убедиться, что 'y - 1' действительно проверяет блок под ногами моба
            ExtendedPathNodeType pathnodetype = this.getCustomNodeProcessor().getPathNodeType(
                    this.getEntityData(), x, y - 1, z
            );
//            // TODO remove debug
//            if (debug) {
//                printDebugPathNodeType(pathnodetype, x, y - 1, z);
//            }

            if (pathnodetype == ExtendedPathNodeType.WATER) {
                // TODO remove debug
                if (debug) {
                    System.out.println("isSafeToStandAt-02 (WATER)");
                }
                return false;
            }

            if (pathnodetype == ExtendedPathNodeType.LAVA) {
                // TODO remove debug
                if (debug) {
                    System.out.println("isSafeToStandAt-03 (LAVA)");
                }
                return false;
            }

            if (pathnodetype == ExtendedPathNodeType.OPEN) {
                // TODO remove debug
                if (debug) {
                    System.out.println("isSafeToStandAt-04 (OPEN)");
                }
                return false;
            }

            pathnodetype = this.getCustomNodeProcessor().getPathNodeType(
                    this.getEntityData(), x, y, z
            );
//            // TODO remove debug
//            if (debug) {
//                printDebugPathNodeType(pathnodetype, x, y, z);
//            }

            if (pathnodetype.isAnyDigging()) {
                /*
                Не нужно перепрыгивать индекс через ещё не прокопанные стены - это напрочь ломает всё поведение
                 */
                return false;
            }
//                        final float priority = this.entity.getPathPriority(pathnodetype);
            final float priority = EntityPathPriority.getPathPriority(this.getEntityData(), pathnodetype);
            // TODO remove debug
            if (debug) {
                System.out.println("Priority: " + priority);
            }

            if (priority < ExtendedPathNodeType.Constants.NORMAL_PRIORITY || priority >= ExtendedPathNodeType.Constants.DANGER_PRIORITY) {
                // TODO remove debug
                if (debug) {
                    System.out.println("05-isSafeToStandAt");
                }
                return false;
            }

            if (pathnodetype == ExtendedPathNodeType.DAMAGE_FIRE
                    || pathnodetype == ExtendedPathNodeType.DANGER_FIRE
                    || pathnodetype == ExtendedPathNodeType.DAMAGE_OTHER
            ) {
                // TODO remove debug
                if (debug) {
                    System.out.println("06-isSafeToStandAt");
                }
                return false;
            }

            // TODO remove debug
            if (debug) {
                System.out.println("isSafeToStandAt-true");
            }
            return true;
        }
    }

    private static final int isPositionClear_UseRandomThreshold = 3; // TODO from config

    @AsyncCallIsPossible
    private boolean isPositionClear(EntityDataProvider entity, final IntOpenHashSet allX, final IntOpenHashSet allY, final IntOpenHashSet allZ) {
        AsyncBlockPosPool.AnotherPooledMutableBlockPos pos = AsyncBlockPosPool.retain();

        if (allX.size() >= isPositionClear_UseRandomThreshold
                || allY.size() >= isPositionClear_UseRandomThreshold
                || allZ.size() >= isPositionClear_UseRandomThreshold
        ) {

            Random random = this.entity.getRNG();

            IntList listX = new IntArrayList(allX);
            IntList listY = new IntArrayList(allY);
            IntList listZ = new IntArrayList(allZ);
            Collections.shuffle(listX, random);
            Collections.shuffle(listY, random);
            Collections.shuffle(listZ, random);

            for (int x : listX) {
                for (int z : listZ) {
                    for (int y : listY) {

                        pos.setPos(x, y, z);
                        if (!isPositionClear(pos)) {
                            /*
                            На случай вертикальных полублоков или чего-то подобного: блок формально занят,
                            но через него можно пройти, если хитбокс позволяет
                             */
                            if (isPositionPassableByCollision(entity, pos)) {
                                continue;
                            }
                            AsyncBlockPosPool.release(pos);
                            return false;
                        }

                    }
                }
            }

        } else {

            for (int x : allX) {
                for (int z : allZ) {
                    for (int y : allY) {

                        pos.setPos(x, y, z);
                        if (!isPositionClear(pos)) {
//                        // TODO remove debug
//                        System.out.println("Pos: " + pos
//                                + " block at this pos: " + this.getBlockAccess().getBlockState(pos)
//                                .getBlock().getRegistryName().toString()
//                        );
                            AsyncBlockPosPool.release(pos);
                            return false;
                        }

                    }
                }
            }
        }

        AsyncBlockPosPool.release(pos);
        return true;
    }

    @AsyncCallIsPossible
    private boolean isPositionClear(AsyncBlockPosPool.AnotherPooledMutableBlockPos pos) {
        final Block block = this.getBlockAccess().getBlockState(pos).getBlock();
        return block.isPassable(this.getBlockAccess(), pos);
    }

    @AsyncCallIsPossible
    private boolean isPositionPassableByCollision(
            EntityDataProvider entity,
            AsyncBlockPosPool.AnotherPooledMutableBlockPos pos
    ) {
        AxisAlignedBB blockHitbox = this.getBlockAccess().getBlockState(pos).getBoundingBox(
                this.getBlockAccess(), pos
        );
        if (isFullCube(blockHitbox)) {
            return false;
        }
        AxisAlignedBB entityHitboxShifted = new AxisAlignedBB(
                entity.getHitBox().minX + pos.getX(), entity.getHitBox().minY + pos.getY(), entity.getHitBox().minZ + pos.getZ(),
                entity.getHitBox().maxX + pos.getX(), entity.getHitBox().maxY + pos.getY(), entity.getHitBox().maxZ + pos.getZ()
        );
        return !entityHitboxShifted.intersects(blockHitbox);
    }

    @AsyncCallIsPossible
    private boolean isFullCube(AxisAlignedBB blockHitbox) {
        return blockHitbox.maxX - blockHitbox.minX >= 1
                && blockHitbox.maxY - blockHitbox.minY >= 1
                && blockHitbox.maxZ - blockHitbox.minZ >= 1;
    }

    /**
     * "Ленивый" - в данном случае означает "не вмешиваться во внутренние состояния навигатора
     * и не запрашивать асинхронное обновление кэшированного пути до этого Entity".
     * Подходящие настройки для использования в системе "Reaching".
     */
    public Path findPathToEntity$Lazy(final Entity entityIn) {
        return findPathToEntity(entityIn, false, false);
    }

    @Nullable
    @AsyncCallIsPossible
    protected ExtendedPath findPathToEntity$PathFinderCall(Entity entityIn) {
        return this.getCustomPathFinder().findPath(
                this.getBlockAccess(), this.getEntityData(),
                entityIn,
                this.getPathSearchRange_Actual(), this.getCurrentPath()
        );
    }
}