package com.purplerupter.bacchanalianmobs.aaa;

import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.aitemplate.EntityAITemplate;
import com.purplerupter.bacchanalianmobs.pathfinding.ExtendedPath;
import com.purplerupter.bacchanalianmobs.pathfinding.ExtendedPathPoint;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.init.Blocks;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class DebugPathVisualisation extends EntityAITemplate {

    private final PathNavigate navigator;
    private static final int updateInterval = 10;

    private final Map<BlockPos, IBlockState> originalBlockStates = new HashMap<>();
    private final Set<BlockPos> usedBlocks = new HashSet<>();

    private final IBlockState visualisationBlock;

    public DebugPathVisualisation(final EntityLiving entity) {
        super(entity);
        this.navigator = entity.getNavigator();

//        this.visualisationBlock = Blocks.GLOWSTONE.getDefaultState();
        this.visualisationBlock = Blocks.PACKED_ICE.getDefaultState();
    }

    @Override
    public int getTaskPriority() {
        return 0;
    }

    @Override
    public int getMutexBit() {
        return 0;
    }

    @Override
    public int shouldContinueUpdateInterval() {
        return super.getDefaultShouldContinueInterval();
    }

    @Override
    public boolean shouldExecuteCustom() {
        return conditionHasPath();
    }

    @Override
    public boolean updateShouldContinue() {
        return conditionHasPath();
    }

    private boolean conditionHasPath() {
        return !this.navigator.noPath();
    }

    @Override
    protected void startExecutingCustom() {

    }

    @Override
    protected void updateTaskCustom() {
        if (this.tickTimerAll % updateInterval != 0) {
            return;
        }

        final @Nullable Path path = this.navigator.getPath();
        if (path == null || path.isFinished()) {
            return;
        }

        if (!(path instanceof ExtendedPath)) {
            Crash.crashGame();
            return;
        }
        final ExtendedPath extendedPath = (ExtendedPath) path;

        final ExtendedPathPoint[] points = extendedPath.getPathPoints();
        if (points == null || points.length <= 0) {
            return;
        }

        visualise(extendedPath);
    }

    @Override
    protected void resetTaskCustom() {
        cleanPreviousBlocks();
    }

    private void visualise(final ExtendedPath path) {
        cleanPreviousBlocks();

        for (final ExtendedPathPoint point : path.getPathPoints()) {

            final BlockPos pos = new BlockPos(
                    point.x,
                    point.y - 1,
                    point.z
            );

            saveOriginalData(pos);
            useBlock(pos);

        }
    }

    private void saveOriginalData(final BlockPos pos) {
        this.usedBlocks.add(pos);
        this.originalBlockStates.put(pos, this.world.getBlockState(pos));
    }

    private void useBlock(final BlockPos pos) {
        this.world.setBlockState(pos, this.visualisationBlock);
    }

    private void cleanPreviousBlocks() {
        if (this.usedBlocks.isEmpty() || this.originalBlockStates.isEmpty()) {
            return;
        }

        for (final BlockPos prevPos : this.usedBlocks) {
            this.world.setBlockState(prevPos, this.originalBlockStates.get(prevPos));
            this.originalBlockStates.remove(prevPos);
        }
        this.usedBlocks.clear();
    }


    /**
     * Оригинальные блоки, расположенные на этих координатах до визуализации
     */
    private static final Int2ObjectOpenHashMap<Map<BlockPos, IBlockState>> ORIGINAL_BLOCK_STATES = new Int2ObjectOpenHashMap<>();

    /**
     * Список позиций, которые заняты и нуждаются в очищении (потому что моб умер и обновлений больше не будет)
     */
    private static final Int2ObjectOpenHashMap<Set<BlockPos>> OCCUPIED_BLOCKS = new Int2ObjectOpenHashMap<>();

    private static Map<BlockPos, IBlockState> getOriginalBLockStatesStorage(final int dimensionID) {
        if (ORIGINAL_BLOCK_STATES.containsKey(dimensionID)) {
            return ORIGINAL_BLOCK_STATES.get(dimensionID);

        } else {
            final Map<BlockPos, IBlockState> storage = new HashMap<>();
            ORIGINAL_BLOCK_STATES.put(dimensionID, storage);
            return storage;
        }
    }

    private static Set<BlockPos> getOccupiedBlocks(final int dimensionID) {
        if (OCCUPIED_BLOCKS.containsKey(dimensionID)) {
            return OCCUPIED_BLOCKS.get(dimensionID);

        } else {
            final Set<BlockPos> storage = new HashSet<>();
            OCCUPIED_BLOCKS.put(dimensionID, storage);
            return storage;
        }
    }

    public static void initDebugPathVisualisation(final EntityLiving mob) {
//        // TODO
//        if (true) {
//            return;
//        }

        final DebugPathVisualisation task = new DebugPathVisualisation(mob);
        mob.tasks.addTask(task.getTaskPriority(), task);

//        getOriginalBLockStatesStorage(mob.dimension);
    }


    private static final int worldTickInterval = 20;

    public static void worldTick(final World world) {
        // TODO
//        if (true) {
//            return;
//        }

        if (world.getTotalWorldTime() % worldTickInterval != 0) {
            return;
        }

        final int dimensionID = world.provider.getDimension();
        final Map<BlockPos, IBlockState> originalBlockStates = getOriginalBLockStatesStorage(dimensionID);
        final Set<BlockPos> occupiedBLocks = getOccupiedBlocks(dimensionID);

        for (final BlockPos pos : occupiedBLocks) {
            world.setBlockState(pos, originalBlockStates.get(pos));
            originalBlockStates.remove(pos);
        }
        occupiedBLocks.clear();
    }
}