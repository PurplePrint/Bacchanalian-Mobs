package com.purplerupter.bacchanalianmobs.aaa;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.purplerupter.bacchanalianmobs.BMobsConstants;
import com.purplerupter.bacchanalianmobs.aaalib.blockpos.AsyncBlockPosPool;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.world.WorldImitation;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.world.WorldDataProvider;
import com.purplerupter.bacchanalianmobs.breakblocks.util.DiggingSpeed;
import com.purplerupter.bacchanalianmobs.breakblocks.util.DiggingUtils;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobBreaking;
import com.purplerupter.bacchanalianmobs.pathfinding.EntityPathPriority;
import com.purplerupter.bacchanalianmobs.pathfinding.ExtendedPathNodeType;
import com.purplerupter.bacchanalianmobs.pathfinding.ExtendedPathPoint;
import com.purplerupter.bacchanalianmobs.pathfinding.newattempt.PurpleNavigateGround;
import net.minecraft.block.*;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.pathfinding.WalkNodeProcessor;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IntHashMap;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static com.purplerupter.bacchanalianmobs.aiutils.utils3d.Is180Back.isStairs180Back;

public class NewWalkNodeProcessor extends WalkNodeProcessor {

    private EntityLivingDataProvider entity;
    private WorldImitation worldImitation;
    private World world; // Дублируется полем this.blockAccess в родительском классе

    public EntityLivingDataProvider getEntity() {
        return this.entity;
    }

    protected final IntHashMap<ExtendedPathPoint> pointMap = new IntHashMap<>();

    private boolean diggingEnabled = false;
    private boolean diggingAlwaysEnabled = false;

    @Nullable
    public final CustomMobBreaking breaking;

    private boolean asyncMode = false;

    private final short hashIndex;

    private boolean canBreakBlocks = false;
    private boolean breakableFlag = false;

    // ==================== НАСТРОЙКА ЛЕСТНИЦЫ ====================
    private static final int[][] STAIR_DELTAS_ALL = new int[][] {
            // подъём 1:1
            { 1, 1,  0}, { -1, 1,  0}, { 0, 1,  1}, { 0, 1, -1},
            { 1, 1,  1}, { 1, 1, -1}, {-1, 1,  1}, {-1, 1, -1},
            // спуск 1:1
            { 1, -1,  0}, { -1, -1,  0}, { 0, -1,  1}, { 0, -1, -1},
            { 1, -1,  1}, { 1, -1, -1}, {-1, -1,  1}, {-1, -1, -1}
            // При необходимости добавь/удали направления, например для 1:2 просто замени на {±2, ±1, 0} и т.д.
    };

    private static final int[][] STAIR_DELTAS_VALID = new int[][] {
            // подъём 1:1
            { 1, 1,  0}, { -1, 1,  0}, { 0, 1,  1}, { 0, 1, -1},
            // спуск 1:1
            { 1, -1,  0}, { -1, -1,  0}, { 0, -1,  1}, { 0, -1, -1}
    };

    private static final byte ARR_X = 0;
    private static final byte ARR_Y = 1;
    private static final byte ARR_Z = 2;

//    private static final float PENALTY_WRONG_STAIR_DIRECTION = 60.0F;
    private static final float PENALTY_WRONG_STAIR_DIRECTION = 25.0F;
    private static final float BONUS_ACTUAL_STAIR_DIRECTION = -10.0F; // TODO по-другому
    // ===============================================================================

    public NewWalkNodeProcessor(
            final PurpleNavigateGround navigateGround,
            @Nullable final CustomMobBreaking breakingConfig,
//            final CachedEntityData cachedEntity, final WorldImitation worldImitation
            final EntityLivingDataProvider entityData, final WorldImitation worldImitation
    ) {
        this(navigateGround, breakingConfig, false, entityData, worldImitation);
    }

    public NewWalkNodeProcessor(
            final PurpleNavigateGround navigateGround,
            @Nullable final CustomMobBreaking breakingConfig, final boolean diggingAlwaysEnabled,
//            final CachedEntityData cachedEntity, final WorldImitation worldImitation
            final EntityLivingDataProvider entityData, final WorldImitation worldImitation
    ) {
        this.worldImitation = worldImitation;
        this.entity = entityData;

//        this.blockaccess = worldImitation.getActualWorld();
        this.blockaccess = this.world = worldImitation.getActualWorld();

        this.breaking = breakingConfig;
        this.diggingAlwaysEnabled = diggingAlwaysEnabled;

        this.hashIndex = navigateGround.getNodeProcessorIndex();

        enableStuff();
        initMobSize();
    }

    private void enableStuff() {
        this.setBreakBlocks(true);
        this.setCanEnterDoors(true);
        this.setCanOpenDoors(true);
    }

    private void initMobSize() {
        this.entitySizeX = getMobSize(this.entity.getWidth());
        this.entitySizeY = getMobSize(this.entity.getHeight());
        this.entitySizeZ = getMobSize(this.entity.getWidth());
    }

    private static int getMobSize(final float source) {
        return MathHelper.floor(source + 1.0F);
    }


    public final boolean async() {
        return this.asyncMode;
    }

    public void changeAsyncState(final boolean state) {
        this.asyncMode = state;
    }

    private IBlockAccess getBlockAccess() {
//        if (async()) {
//            return this.worldImitation;
//        } else {
//            return this.blockaccess;
//        }
        return this.getWorldData();
    }

    private WorldDataProvider getWorldData() {
        if (async()) {
            return this.worldImitation;
        } else {
            return WorldDataProvider.getProvider(this.world);
        }
    }


    public boolean isDiggingAllowed() {
//        // TODO test
//        if (true) {
//            return true;
//        }

        return getDiggingState();
    }

    private boolean getDiggingState() {
        return this.diggingEnabled || this.diggingAlwaysEnabled;
    }

    public void enableDigging() {
        this.changeDiggingState(true);
    }

    public void disableDigging() {
        this.changeDiggingState(false);
    }

    public void changeDiggingState(final boolean state) {
//        // TODO remove debug
//        System.out.println("Digging now is: " + state);
        this.diggingEnabled = state;
    }


    /**
     * Перегрузка ради установки флага
     */
//    private PathNodeType getPathNodeType(EntityLiving entitylivingIn, int x, int y, int z) {
//    private ExtendedPathNodeType getPathNodeOrDiggingNode_01(final EntityLivingDataProvider entityLiving, int x, int y, int z) {
    private ExtendedPathNodeType getPathNodeType(EntityLivingDataProvider entityLiving, int x, int y, int z) {
        this.breakableFlag = false;
//        return this.getPathNodeType(getBlockAccess(), x, y, z, entityLiving, this.entitySizeX, this.entitySizeY, this.entitySizeZ, this.getCanOpenDoors(), this.getCanEnterDoors());
        return this.getPathNodeTypeAAA(getBlockAccess(), x, y, z, entityLiving, this.entitySizeX, this.entitySizeY, this.entitySizeZ, this.getCanOpenDoors(), this.getCanEnterDoors());
    }

    public ExtendedPathNodeType getPathNodeTypeAAA(
            final IBlockAccess blockaccessIn, final int x, final int y, final int z, final EntityLivingDataProvider entitylivingIn,
            int xSize, int ySize, int zSize, boolean canBreakDoorsIn, boolean canEnterDoorsIn
    ) {
        return getPathNodeTypeAAA(blockaccessIn, x, y, z, entitylivingIn, xSize, ySize, zSize, canBreakDoorsIn, canEnterDoorsIn, this.isDiggingAllowed());
    }

    /**
     * Основной метод для получения PathNodeType
     */
    public ExtendedPathNodeType getPathNodeTypeAAA(
            final IBlockAccess blockaccessIn, final int x, final int y, final int z, final EntityLivingDataProvider entitylivingIn,
            int xSize, int ySize, int zSize, boolean canBreakDoorsIn, boolean canEnterDoorsIn, boolean isDiggingAllowed
    ) {
        final EnumSet<ExtendedPathNodeType> enumset = EnumSet.noneOf(ExtendedPathNodeType.class); // Множество PathNodeType
        // для всех блоков, занимаемых объёмом (хитбоксом) существа
        ExtendedPathNodeType pathnodetype = ExtendedPathNodeType.BLOCKED;
//        double d0 = entitylivingIn.width / 2.0D;
        final BlockPos entityPos = new BlockPos(entitylivingIn.getPosX(), entitylivingIn.getPosY(), entitylivingIn.getPosZ()); // TODO pool and GC
        this.currentEntity = entitylivingIn.getActualEntity(); // Сомневаюсь, что это нужно в текущей реализации, где вместо Entity - другой объект другого класса

        pathnodetype = this.getPathNodeType(false, // TODO а почему false???
                0F, false, null, null, null, null, null,
                blockaccessIn, x, y, z, xSize, ySize, zSize, canBreakDoorsIn, canEnterDoorsIn, enumset, pathnodetype, entityPos
        );

        this.currentEntity = null;

        if (false && enumset.contains(ExtendedPathNodeType.FENCE)) {
            /*
            Эту логику для заборов нужно отключить - иначе, WALKABLE узлы (проходимые) в непосредственной близости от забора
            будут считаться забором (будут непроходимыми)
             */

            // Препядствие - в приоритете над остальными PathNodeType
            // TODO remove debug
            if (localDebug) {
                System.out.println("EnumSet contains a " + ExtendedPathNodeType.FENCE + ", so - return " + ExtendedPathNodeType.FENCE);
            }
            return ExtendedPathNodeType.FENCE;

        } else {
            ExtendedPathNodeType bestNearby = ExtendedPathNodeType.BLOCKED;

            // Оптимизация: не выполнять код для одинаковых PathNodeType
            final EnumSet<ExtendedPathNodeType> alreadyProcessedTypes = EnumSet.noneOf(ExtendedPathNodeType.class);

            for (final ExtendedPathNodeType candidate : enumset) {
                if (alreadyProcessedTypes.contains(candidate)) {
                    continue;
                }

//                if (getPathPriority(entitylivingIn, candidate) < 0.0F) { // TODO другая логика проверки непроходимости
//                if (candidate.isImpassable2(getPathPriority(entitylivingIn, candidate))) {
                // TODO здесь можно использовать false, т.к. во всех случаях использования этого метода, режим копания выключен
                if (candidate.isImpassable(
                        getPathPriority(entitylivingIn, candidate),
                        isDiggingAllowed())
                ) {
                    // Непроходимые секции - в приоритете над остальными PathNodeType
                    // TODO remove debug
                    if (localDebug) {
                        System.out.println("A candidate (" + candidate + ") is impassable, so - return it");
                    }
                    return candidate;
                }

                if (getPathPriority(entitylivingIn, candidate) >= getPathPriority(entitylivingIn, bestNearby)) {
                    // Поиск блока с самым лучшим приоритетом из всех
                    bestNearby = candidate;
                    // TODO remove debug
                    if (localDebug) {
                        System.out.println("The 'best nearby' updated, now it is: " + bestNearby);
                    }
                }

                alreadyProcessedTypes.add(candidate);
            }

            if (pathnodetype == ExtendedPathNodeType.OPEN && getPathPriority(entitylivingIn, bestNearby) == 0.0F) {
                // Если моб находится в воздухе, но рядом с ним есть проходимые блоки - считать как воздух.
                // По логике: "Если сухопутный моб находится в воздухе, он всё равно не в состоянии двигаться"
                // TODO remove debug
                if (localDebug) {
                    System.out.println("NodeType is " + ExtendedPathNodeType.OPEN + ", and condition is passed, so return " + ExtendedPathNodeType.OPEN);
                }
                return ExtendedPathNodeType.OPEN;

            } else {
                /*
                Будет использован лучший PathNodeType среди всех "под ногами" моба (внутри его объёма (хитбокса)).
                Если есть выбор между разными PathNodeType - можно наступать на лучший из них,
                а не на тот что непосредственно на X/Y/Z (что логично).
                 */
                // TODO remove debug
                if (localDebug) {
                    System.out.println("Return the 'best nearby', it is: " + bestNearby);
                }
                return bestNearby;
            }
        }
    }

    /**
     * Получает PathNodeType для всех блоков, занимаемых объёмом (хитбоксом) существа. Плюс дополнительная логика для дверей.
     * Так же - определяет фактический PathNodeType для текущего узла. (Но результат будет получен не по ссылке (переменной),
     * а через перебор EnumSet)
     */
    public ExtendedPathNodeType getPathNodeType(
            final boolean diggingMode,
            final float timeToDestroy, final boolean hasTool, final IBlockState blockState, final Block block, final BlockPos nodeBlockPos,
            final ItemStack mainhand, final ItemStack offhand,
//            final @Nullable IncapsulatedNodeType capsule,
            final IBlockAccess blockAccess, final int x, final int y, final int z, final int xSize, final int ySize, final int zSize,
            final boolean canOpenDoorsIn, final boolean canEnterDoorsIn,
            final EnumSet<ExtendedPathNodeType> types, ExtendedPathNodeType current, BlockPos entityBlockPos
    ) {
        for (int i = 0; i < xSize; ++i)
        {
            for (int j = 0; j < ySize; ++j)
            {
                for (int k = 0; k < zSize; ++k)
                {

                    int l = i + x;
                    int i1 = j + y;
                    int j1 = k + z;
//                    PathNodeType pathnodetype = this.getPathNodeTypeAAA(blockAccess, l, i1, j1);
                    ExtendedPathNodeType pathnodetype = this.getPathNodeTypeAAA(diggingMode,
                            timeToDestroy, hasTool, blockState, block, nodeBlockPos, mainhand, offhand,
//                            capsule,
                            blockAccess, l, i1, j1
                    );

//                    // TODO remove debug
//                    if (pathnodetype == ExtendedPathNodeType.FENCE) {
//                        if (this.getBlockAccess().isAirBlock(new BlockPos(x, y, z))) {
//                            System.out.println("Origin pos: " + new BlockPos(x, y, z) + " || Shifted pos: " + new BlockPos(l, i1, j1));
//                            Crash.crashGame();
//                        }
//                    }

                    // TODO remove debug
                    if (localDebug) {
                        System.out.println("NodeType at X/Y/Z iteration " + i + ", " + j + ", " + k + " is: " + pathnodetype);
                    }

                    if (pathnodetype == ExtendedPathNodeType.DOOR_WOOD_CLOSED && canOpenDoorsIn && canEnterDoorsIn) {
                        // TODO remove debug
                        if (localDebug) {
                            System.out.println("Convert to " + ExtendedPathNodeType.WALKABLE);
                        }
                        pathnodetype = ExtendedPathNodeType.WALKABLE;
                    }

                    if (pathnodetype == ExtendedPathNodeType.DOOR_OPEN && !canEnterDoorsIn) {
                        // TODO remove debug
                        if (localDebug) {
                            System.out.println("Convert to " + ExtendedPathNodeType.BLOCKED);
                        }
                        pathnodetype = ExtendedPathNodeType.BLOCKED;
                    }

                    if (pathnodetype == ExtendedPathNodeType.RAIL && !(blockAccess.getBlockState(entityBlockPos).getBlock() instanceof BlockRailBase) && !(blockAccess.getBlockState(entityBlockPos.down()).getBlock() instanceof BlockRailBase)) {
                        // TODO remove debug
                        if (localDebug) {
                            System.out.println("Convert to " + ExtendedPathNodeType.FENCE);
                        }
                        pathnodetype = ExtendedPathNodeType.FENCE;
                    }

                    if (i == 0 && j == 0 && k == 0) {
                        // Устанавливает настоящий PathNodeType для блока, с которого и начался перебор (центр моба, смещение равно нулю на всех осях)
                        // TODO remove debug
                        if (localDebug) {
                            System.out.println("Current NodeType is " + pathnodetype);
                        }
                        current = pathnodetype;
                    }

                    types.add(pathnodetype);
                }
            }
        }

        // TODO remove debug
        if (localDebug) {
            System.out.println("Returned NodeType is: " + current);
        }
        return current;
    }

    /**
     * Надстройка над 'Raw'-вызовом: узнать, проходим блок или нет, так же дополнительные проверки.
     * Именно здесь получается 'WALKABLE'.
     */
    public ExtendedPathNodeType getPathNodeTypeAAA(
            final boolean diggingMode,
            final float timeToDestroy, final boolean hasTool, final IBlockState blockState, final Block diggingNodeBlock, final BlockPos nodeBlockPos,
            final ItemStack mainhand, final ItemStack offhand,
//            final @Nullable IncapsulatedNodeType capsule,
            final IBlockAccess blockaccessIn, final int x, final int y, final int z
    ) {
//        PathNodeType pathNodeType = this.getExtendedPathNodeTypeRaw(blockaccessIn, x, y, z);
        ExtendedPathNodeType pathNodeType = this.getExtendedPathNodeTypeRaw(blockaccessIn, x, y, z);
        // TODO remove debug
        BlockPos aaa = new BlockPos(x, y, z);
        if (this.getBlockAccess().getBlockState(aaa).getMaterial() == Material.AIR && false) {
            System.out.println("BlockPos: " + aaa + " || NodeType: " + pathNodeType);
        }

        if (diggingMode) {
            if (pathNodeType.isBarrier()) {

                // TODO remove debug
                if (localDebug) {
                    System.out.println(pathNodeType + " is a barrier!");
                }

                // TODO переделать если потребуется (я думаю да)
//                if (capsule != null) {
//                    capsule.setType(pathNodeType);
//                }
//                return ExtendedPathNodeType.getDiggingNodeType(timeToDestroy, hasTool);
                final ExtendedPathNodeType type = ExtendedPathNodeType.getDiggingNodeType(timeToDestroy, hasTool);
                type.setNormalNodeType(pathNodeType);
                // TODO remove debug
                if (localDebug) {
                    System.out.println("returned NodeType: " + type + " (and the 'normal' NodeType in the field - " + type.getNormalNodeType() + ")");
                }
                return type;

            }
        }

        /*
        'y' - это реальная Y-координата узла плюс смещение внутри хитбокса моба.
        То есть - проверка предотвращает уход ниже границы мира... ОК.
         */
        if (pathNodeType == ExtendedPathNodeType.OPEN && y >= 1) {
            /*
            Получить блок под узлом (уровень земли). Если на этом блоке можно стоять - узел считается проходимым
             */
            // TODO remove debug
            if (localDebug) {
                System.out.println("NodeType before replace: " + pathNodeType);
            }
            final Block block = blockaccessIn.getBlockState(new BlockPos(x, y - 1, z)).getBlock();
            final ExtendedPathNodeType pathNodeTypeBelow = this.getExtendedPathNodeTypeRaw(blockaccessIn, x, y - 1, z);
            // TODO remove debug
            BlockPos bbb = new BlockPos(x, y, z);
            if (this.getBlockAccess().getBlockState(bbb).getMaterial() == Material.AIR && false) {
                System.out.println("BlockPos: " + bbb + " || NodeType: " + pathNodeType);
            }
            // TODO remove debug
            if (localDebug) {
                System.out.println("NodeType below is: " + pathNodeTypeBelow);
            }
            pathNodeType = pathNodeTypeBelow != ExtendedPathNodeType.WALKABLE && pathNodeTypeBelow != ExtendedPathNodeType.OPEN
                    && pathNodeTypeBelow != ExtendedPathNodeType.WATER && pathNodeTypeBelow != ExtendedPathNodeType.LAVA
                    ? ExtendedPathNodeType.WALKABLE
                    : ExtendedPathNodeType.OPEN;
            // TODO remove debug
            if (localDebug) {
                System.out.println("NodeType after replace: " + pathNodeType);
            }

            if (pathNodeTypeBelow == ExtendedPathNodeType.DAMAGE_FIRE || block == Blocks.MAGMA) {
                pathNodeType = ExtendedPathNodeType.DAMAGE_FIRE;
            }

            if (pathNodeTypeBelow == ExtendedPathNodeType.DAMAGE_CACTUS) {
                pathNodeType = ExtendedPathNodeType.DAMAGE_CACTUS;
            }

            if (pathNodeTypeBelow == ExtendedPathNodeType.DAMAGE_OTHER)
                pathNodeType = ExtendedPathNodeType.DAMAGE_OTHER;
        }

        pathNodeType = this.checkNeighborBlocksAAA(blockaccessIn, x, y, z, pathNodeType);
        // TODO remove debug
        if (localDebug) {
            System.out.println("returned NodeType: " + pathNodeType + " (and the 'normal' NodeType in the field - " + pathNodeType.getNormalNodeType() + ")");
        }
        return pathNodeType;
    }

    /**
     * Проверка соседних узлов (+-1 по X/Z осям), чтобы узнать, есть ли рядом источники урона (такие, как кактус, огонь)
     */
    public ExtendedPathNodeType checkNeighborBlocksAAA(final IBlockAccess blockAccess, final int x, final int y, final int z, ExtendedPathNodeType typeIn) {
//        BlockPos.PooledMutableBlockPos blockpos$pooledmutableblockpos = BlockPos.PooledMutableBlockPos.retain();
        AsyncBlockPosPool.AnotherPooledMutableBlockPos pooledMutableBlockPos = AsyncBlockPosPool.retain();

        if (typeIn == ExtendedPathNodeType.WALKABLE) {
            for (int i = -1; i <= 1; ++i) {
                for (int j = -1; j <= 1; ++j) {
                    if (i != 0 || j != 0) {

                        final IBlockState state = blockAccess.getBlockState(pooledMutableBlockPos.setPos(i + x, y, j + z));
                        final Block block = state.getBlock();
//                        PathNodeType typeNearby = block.getAiPathNodeType(state, blockAccess, blockpos$pooledmutableblockpos, this.currentEntity);
                        // TODO метод небезопасный для многопотока (зависит от сторонних разработчиков модов)
                        final ExtendedPathNodeType typeNearby = ExtendedPathNodeType.getAiPathNodeType(block, state, blockAccess, pooledMutableBlockPos, this.currentEntity);

                        if (block == Blocks.CACTUS || typeNearby == ExtendedPathNodeType.DAMAGE_CACTUS) {
                            typeIn = ExtendedPathNodeType.DANGER_CACTUS;
                        } else if (block == Blocks.FIRE || typeNearby == ExtendedPathNodeType.DAMAGE_FIRE) {
                            typeIn = ExtendedPathNodeType.DANGER_FIRE;
                        } else if (typeNearby == ExtendedPathNodeType.DAMAGE_OTHER)
                            typeIn = ExtendedPathNodeType.DANGER_OTHER;

                    }
                }
            }
        }

//        blockpos$pooledmutableblockpos.release();
        AsyncBlockPosPool.release(pooledMutableBlockPos);
        return typeIn;
    }


//    @Override
//    public int findPathOptions(PathPoint[] pathOptions, PathPoint currentPoint, PathPoint targetPoint, float maxDistance) {
    public int findPathOptions(
            final ExtendedPathPoint[] pathOptions,
            final ExtendedPathPoint currentPoint, final ExtendedPathPoint targetPoint, final float maxDistance
    ) {
        int index = 0;
        int effectiveStepHeight = 0;
        final ExtendedPathNodeType nodeTypeAbove = this.getPathNodeType(this.entity, currentPoint.x, currentPoint.y + 1, currentPoint.z);
        // TODO remove debug
        if (localDebug) {
            System.out.println("NodeType above is: " + nodeTypeAbove);
        }

//        if (this.entity.getPathPriority(nodeTypeAbove) >= 0.0F) {
        if (getPathPriority(this.entity, nodeTypeAbove) >= 0.0F) {
            effectiveStepHeight = MathHelper.floor(Math.max(1.0F, this.entity.getStepHeight()));
        }

//        BlockPos groundLevelForCurrent = (new BlockPos(currentPoint.x, currentPoint.y, currentPoint.z)).down();
        BlockPos groundLevelForCurrent = new BlockPos(currentPoint.x, currentPoint.y - 1, currentPoint.z);
        double physicalGroundHeight = currentPoint.y - (1.0D - getBlockAccess().getBlockState(groundLevelForCurrent).getBoundingBox(getBlockAccess(), groundLevelForCurrent).maxY);

        ExtendedPathPoint south = this.getSafePoint(currentPoint.x, currentPoint.y, currentPoint.z + 1, effectiveStepHeight, physicalGroundHeight, EnumFacing.SOUTH);
        // TODO remove debug
        if (localDebug) {
            System.out.println("South: " + south);
        }
        ExtendedPathPoint west = this.getSafePoint(currentPoint.x - 1, currentPoint.y, currentPoint.z, effectiveStepHeight, physicalGroundHeight, EnumFacing.WEST);
        // TODO remove debug
        if (localDebug) {
            System.out.println("West: " + west);
        }
        ExtendedPathPoint east = this.getSafePoint(currentPoint.x + 1, currentPoint.y, currentPoint.z, effectiveStepHeight, physicalGroundHeight, EnumFacing.EAST);
        // TODO remove debug
        if (localDebug) {
            System.out.println("East: " + east);
        }
        ExtendedPathPoint north = this.getSafePoint(currentPoint.x, currentPoint.y, currentPoint.z - 1, effectiveStepHeight, physicalGroundHeight, EnumFacing.NORTH);
        // TODO remove debug
        if (localDebug) {
            System.out.println("North: " + north);
        }

        // TODO отдельное разрешение на лестницы
        ExtendedPathPoint ladderUp = this.openPoint(currentPoint.x, currentPoint.y + 1, currentPoint.z);
        ExtendedPathPoint ladderDown = this.openPoint(currentPoint.x, currentPoint.y - 1, currentPoint.z);

//        if (south != null && !south.visited && south.distanceTo(targetPoint) < maxDistance) {
        if (addPointCondition(south, targetPoint, maxDistance)) {
            pathOptions[index++] = south;
        }

//        if (west != null && !west.visited && west.distanceTo(targetPoint) < maxDistance) {
        if (addPointCondition(west, targetPoint, maxDistance)) {
            pathOptions[index++] = west;
        }

//        if (east != null && !east.visited && east.distanceTo(targetPoint) < maxDistance) {
        if (addPointCondition(east, targetPoint, maxDistance)) {
            pathOptions[index++] = east;
        }

//        if (north != null && !north.visited && north.distanceTo(targetPoint) < maxDistance) {
        if (addPointCondition(north, targetPoint, maxDistance)) {
            pathOptions[index++] = north;
        }

        IBlockState ladderCheck = getBlockAccess().getBlockState(new BlockPos(currentPoint.x, currentPoint.y + 1, currentPoint.z));
        if (ladderCondition(EnumFacing.UP, ladderUp, targetPoint, ladderCheck, maxDistance, currentPoint)) {
            pathOptions[index++] = ladderUp;
        }

        // Название переменной 'groundLevelForCurrent' не интуитивное, но в обоих случаях это Y - 1
        IBlockState ladderCheckDown = getBlockAccess().getBlockState(groundLevelForCurrent);
        if (ladderCondition(EnumFacing.DOWN, ladderDown, targetPoint, ladderCheckDown, maxDistance, currentPoint)) {
            pathOptions[index++] = ladderDown;
        }

        boolean flagNorth = getPathPointFlag(north);
        boolean flagSouth = getPathPointFlag(south);
        boolean flagEast = getPathPointFlag(east);
        boolean flagWest = getPathPointFlag(west);

        double entityHalfWidth = this.entity.getWidth() / 2.0D;

        if (flagNorth && flagWest) {
            ExtendedPathPoint northWest = this.getSafePoint(currentPoint.x - 1, currentPoint.y, currentPoint.z - 1, effectiveStepHeight, physicalGroundHeight, EnumFacing.NORTH);
//            double entityHalfWidth = this.entity.getWidth() / 2.0D;
            AxisAlignedBB aabb1 = new AxisAlignedBB(
                    currentPoint.x - 0.5 - entityHalfWidth + 0.5D,
                    currentPoint.y + 1.001D,
                    currentPoint.z - 0.5 - entityHalfWidth + 0.5D,
                    currentPoint.x - 0.5 + entityHalfWidth + 0.5D,
                    ((float) currentPoint.y + 1 + this.entity.getHeight()),
                    currentPoint.z - 0.5 + entityHalfWidth + 0.5D
            );
            if (pathPointFlagCondition(northWest, aabb1, targetPoint, maxDistance)) {
                pathOptions[index++] = northWest;
            }
        }

        if (flagNorth && flagEast) {
            ExtendedPathPoint northEast = this.getSafePoint(currentPoint.x + 1, currentPoint.y, currentPoint.z - 1, effectiveStepHeight, physicalGroundHeight, EnumFacing.NORTH);
//            double entityHalfWidth = this.entity.getWidth() / 2.0D;
            AxisAlignedBB aabb1 = new AxisAlignedBB(
                    currentPoint.x + 0.5 - entityHalfWidth + 0.5D,
                    currentPoint.y + 1.001D,
                    currentPoint.z - 0.5 - entityHalfWidth + 0.5D,
                    currentPoint.x + 0.5 + entityHalfWidth + 0.5D,
                    ((float) currentPoint.y + 1 + this.entity.getHeight()),
                    currentPoint.z - 0.5 + entityHalfWidth + 0.5D
            );
//            if(!this.worldImitation.collidesWithAnyBlock(aabb1) && northEast != null && !northEast.visited && northEast.distanceTo(targetPoint) < maxDistance){
            if (pathPointFlagCondition(northEast, aabb1, targetPoint, maxDistance)) {
                pathOptions[index++] = northEast;
            }
        }

        if (flagSouth && flagWest) {
            ExtendedPathPoint southWest = this.getSafePoint(currentPoint.x - 1, currentPoint.y, currentPoint.z + 1, effectiveStepHeight, physicalGroundHeight, EnumFacing.SOUTH);

//            double entityHalfWidth = this.entity.getWidth() / 2.0D;
            AxisAlignedBB aabb1 = new AxisAlignedBB(
                    currentPoint.x - 0.5 - entityHalfWidth + 0.5D,
                    currentPoint.y + 1.001D,
                    currentPoint.z + 0.5 - entityHalfWidth + 0.5D,
                    currentPoint.x - 0.5 + entityHalfWidth + 0.5D,
                    ((float) currentPoint.y + 1 + this.entity.getHeight()),
                    currentPoint.z + 0.5 + entityHalfWidth + 0.5D
            );
//            if(!this.worldImitation.collidesWithAnyBlock(aabb1) && southWest != null && !southWest.visited && southWest.distanceTo(targetPoint) < maxDistance){
            if (pathPointFlagCondition(southWest, aabb1, targetPoint, maxDistance)) {
                pathOptions[index++] = southWest;
            }
        }

        if (flagSouth && flagEast) {
            ExtendedPathPoint southEast = this.getSafePoint(currentPoint.x + 1, currentPoint.y, currentPoint.z + 1, effectiveStepHeight, physicalGroundHeight, EnumFacing.SOUTH);
//            double entityHalfWidth = this.entity.getWidth() / 2.0D;
            AxisAlignedBB aabb1 = new AxisAlignedBB(
                    currentPoint.x + 0.5 - entityHalfWidth + 0.5D,
                    currentPoint.y + 1.001D,
                    currentPoint.z + 0.5 - entityHalfWidth + 0.5D,
                    currentPoint.x + 0.5 + entityHalfWidth + 0.5D,
                    ((float) currentPoint.y + 1 + this.entity.getHeight()),
                    currentPoint.z + 0.5 + entityHalfWidth + 0.5D
            );
//            if(!this.worldImitation.collidesWithAnyBlock(aabb1) && southEast != null && !southEast.visited && southEast.distanceTo(targetPoint) < maxDistance){
            if (pathPointFlagCondition(southEast, aabb1, targetPoint, maxDistance)) {
                pathOptions[index++] = southEast;
            }
        }

        if (this.isDiggingAllowed()) {

            // === НОВАЯ ЛЕСТНИЦА ===
            byte dySign = (byte) Integer.signum(targetPoint.y - currentPoint.y); // +1 = цель выше, -1 = ниже, 0 = на высоте

            for (int[] dirArray : STAIR_DELTAS_VALID) {
                int stairX = currentPoint.x + dirArray[ARR_X];
                int stairY = currentPoint.y + dirArray[ARR_Y];
                int stairZ = currentPoint.z + dirArray[ARR_Z];

                ExtendedPathPoint stairPoint = this.getSafePoint(stairX, stairY, stairZ, -1, physicalGroundHeight, null);
                if (stairPoint == null
                        || !stairPoint.nodeType.isWalkable(true)
                        || stairPoint.visited
                        || stairPoint.distanceTo(targetPoint) >= maxDistance
                ) {
                    continue;
                }

                final ExtendedPathPoint previousPoint = currentPoint.getPrevious();
                // Нельзя строить подъём лестницы с разворотом на 180 градусов от предыдущего подъёма
                if (previousPoint != null && isStairs180Back(previousPoint, currentPoint, stairPoint)) {
                    continue;
                }

                // === Асимметричная стоимость (именно то, что нужно для крюков) ===
                int localDy = dirArray[ARR_Y]; // +1 или -1
                if (dySign != 0 && Integer.signum(localDy) != dySign) {
                    // неправильное направление — большой штраф, но всё ещё возможно
                    stairPoint.costMalus += PENALTY_WRONG_STAIR_DIRECTION; // ← настрой под себя (20–50)
                } else {
                    // правильное направление или уже на высоте — бонус
//                stairPoint.costMalus = Math.min(stairPoint.costMalus, 0.4f); // очень дёшево
                    stairPoint.costMalus = Math.max(stairPoint.costMalus, 0.0F); // очень дёшево
                }

                stairPoint.increaseCostMalusForDigging();

                pathOptions[index++] = stairPoint;
            }

        }

//        // TODO remove debug
//        System.out.println("North: " + north + " || South: " + south + " || East: " + east + " || West: " + west);

        return index;
    }

    private boolean pathPointFlagCondition(
            final ExtendedPathPoint pathPoint, final AxisAlignedBB aabb,
            final ExtendedPathPoint targetPoint, final float maxDistance
    ) {
//        return !this.worldImitation.collidesWithAnyBlock(aabb) && pathPoint != null && !pathPoint.visited && pathPoint.distanceTo(targetPoint) < maxDistance;
        return !this.getWorldData().collidesWithAnyBlock_Actual(aabb) && pathPoint != null && !pathPoint.visited && pathPoint.distanceTo(targetPoint) < maxDistance;
    }

//    private boolean getPathPointFlag(PathPoint point) {
//        return point == null || point.nodeType == PathNodeType.OPEN || point.costMalus != 0.0F;
//    }
    private boolean getPathPointFlag(ExtendedPathPoint point) {
        return point == null || point.nodeType == ExtendedPathNodeType.OPEN || point.costMalus != 0.0F;
    }

    private boolean addPointCondition(ExtendedPathPoint point, ExtendedPathPoint targetPoint, float maxDistance) {
        return point != null && !point.visited && point.distanceTo(targetPoint) < maxDistance;
    }

    private boolean ladderCondition(
            EnumFacing direction, PathPoint ladderPoint, PathPoint targetPoint,
            IBlockState ladderCheck, float maxDistance, PathPoint currentPoint
    ) {

//        return ladderPoint != null && !ladderPoint.visited
//                && ladderPoint.distanceTo(targetPoint) < maxDistance
//                && ladderCheck.getBlock().isLadder(
//                        ladderCheck, getBlockAccess(), new BlockPos(
//                                currentPoint.x,
//                                direction == EnumFacing.DOWN ? currentPoint.y - 1 : currentPoint.y + 1,
//                                currentPoint.z
//                        ), this.entity
//        );
        // TODO аргумент 'entity' нигде в ваниле не используется, но, в теории, он может использоваться модами
        return ladderPoint != null && !ladderPoint.visited
                && ladderPoint.distanceTo(targetPoint) < maxDistance
                && ladderCheck.getBlock().isLadder(
                ladderCheck, getBlockAccess(), new BlockPos(
                        currentPoint.x,
                        direction == EnumFacing.DOWN ? currentPoint.y - 1 : currentPoint.y + 1,
                        currentPoint.z
                ), this.entity.getActualEntity()
        );
    }

    private boolean localDebug = false;

    @Nullable
    private ExtendedPathPoint getSafePoint(int x, int y, int z, int stepHeight, double physicalGroundLevel, EnumFacing facing) {
        ExtendedPathPoint pathpoint = null;
        BlockPos newPos = new BlockPos(x, y, z);
        BlockPos groundLevelForNewPos = newPos.down();
        double physicalGroundLevelForNewPos = y - (1.0D - getBlockAccess().getBlockState(groundLevelForNewPos).getBoundingBox(getBlockAccess(), groundLevelForNewPos).maxY);
        final boolean diggingAllowed = isDiggingAllowed();

//        // TODO remove debug
//        if (this.isDiggingAllowed()) {
//            final Block block = this.getBlockAccess().getBlockState(new BlockPos(x, y, z)).getBlock();
//            if (block == Blocks.BEDROCK || block == Blocks.BARRIER || block == Blocks.IRON_DOOR) {
////                localDebug = true;
//                localDebug = false; // TODO
//            } else {
//                localDebug = false;
//            }
//        }
//        if (x == -611 && z == 399) {
////            localDebug = true;
//            localDebug = false; // TODO
//        } else {
//            localDebug = false;
//        }

        if (physicalGroundLevelForNewPos - physicalGroundLevel > 1.125D) {
            // TODO remove debug
            if (localDebug) {
                System.out.println("Return null");
            }
            return null;

        } else {
            this.breakableFlag = false; // TODO поменять логику или оставить???
            ExtendedPathNodeType nodeTypeOfNewPos = this.getPathNodeType(this.entity, x, y, z);
            // TODO remove debug
            if (localDebug) {
                System.out.println("NodeType of new pos is: " + nodeTypeOfNewPos);
            }
//            float newPosPriority = this.entity.getPathPriority(nodeTypeOfNewPos);
            float newPosPriority = getPathPriority(this.entity, nodeTypeOfNewPos);
            double halfMobWidth = this.entity.getWidth() / 2.0D;

            if (newPosPriority >= 0.0F) {
                pathpoint = this.openPoint(x, y, z);
                pathpoint.nodeType = nodeTypeOfNewPos;
                pathpoint.costMalus = Math.max(pathpoint.costMalus, newPosPriority);
                if (this.breakableFlag) { // TODO поменять логику или оставить???
//                    pathpoint.costMalus++;
                    pathpoint.increaseCostMalusForDigging();
                }
                // TODO remove debug
                if (localDebug) {
                    System.out.println("Use new XYZ for the PathPoint, so - it will be " + pathpoint);
                }
            }

            if (nodeTypeOfNewPos == ExtendedPathNodeType.WALKABLE) {
//            if (nodeTypeOfNewPos.isWalkable(diggingAllowed)) { // TODO использовать кастомную логику???


            } else {

                if (pathpoint == null && stepHeight > 0
                        && nodeTypeOfNewPos != ExtendedPathNodeType.FENCE && nodeTypeOfNewPos != ExtendedPathNodeType.TRAPDOOR
                ) {
                    /*
                    Если этот узел недоступен, значит, узел над ним может оказаться ступенькой, на которую можно взабраться
                     */
                    pathpoint = this.getSafePoint(x, y + 1, z, stepHeight - 1, physicalGroundLevel, facing);
                    // TODO remove debug
                    if (localDebug) {
                        System.out.println("PathPoint after the 'getSafePoint()' method is: " + pathpoint);
                    }
                    if (pathpoint != null
                            && (pathpoint.nodeType == ExtendedPathNodeType.OPEN || pathpoint.nodeType == ExtendedPathNodeType.WALKABLE)
                            // TODO Что делает это условие? Неужели для широких мобов не нужно проверять коллизию?
                            //  Или, может быть, эта проверка подходит только для мобов не шире одного блока?
                            && this.entity.getWidth() < 1.0F
                    ) {
                        double xShiftedAndCenter = (x - facing.getXOffset()) + 0.5D;
                        double zShiftedAndCenter = (z - facing.getZOffset()) + 0.5D;
                        AxisAlignedBB entityBoxOnShifted = new AxisAlignedBB(
                                xShiftedAndCenter - halfMobWidth, y + 0.001D, zShiftedAndCenter - halfMobWidth,
                                xShiftedAndCenter + halfMobWidth, ((float) y + this.entity.getHeight()), zShiftedAndCenter + halfMobWidth
                        );
                        AxisAlignedBB newPosBlockBox = this.getBlockAccess().getBlockState(newPos).getBoundingBox(this.getBlockAccess(), newPos);
                        AxisAlignedBB entityBoxOnShiftedIncludeBlockBelow = entityBoxOnShifted.expand(0.0D, newPosBlockBox.maxY - 0.002D, 0.0D);
                        if (this.getWorldData().collidesWithAnyBlock_Actual(entityBoxOnShiftedIncludeBlockBelow)) {
                            // TODO remove debug
                            if (localDebug) {
                                System.out.println("A collision condition is passed, so - the PathPoint will be null");
                            }
                            pathpoint = null;
                        }
                    }
                }

                if (nodeTypeOfNewPos == ExtendedPathNodeType.OPEN) {
                    AxisAlignedBB entityBox = new AxisAlignedBB(
                            x - halfMobWidth + 0.5D, y + 0.001D, z - halfMobWidth + 0.5D,
                            x + halfMobWidth + 0.5D, ((float) y + this.entity.getHeight()), z + halfMobWidth + 0.5D
                    );
                    if (this.getWorldData().collidesWithAnyBlock_Actual(entityBox)) {
                        // TODO remove debug
                        if (localDebug) {
                            System.out.println("A collision condition is passed, so - return null");
                        }
                        return null;
                    }

                    /**
                     * Широкие мобы могут нависать над краем узкой платформы - формально находиться в воздухе,
                     * но номинально - ходить и иметь опору. Эта проверка исправляет данную проблему.
                     */
                    if (this.entity.getWidth() >= 1.0F) {
                        ExtendedPathNodeType nodeTypeBelow = this.getPathNodeType(this.entity, x, y - 1, z);
                        if (nodeTypeBelow == ExtendedPathNodeType.BLOCKED) {
//                            // TODO remove debug
//                            System.out.println("GHRRAAAAAAA");
                            pathpoint = this.openPoint(x, y, z);
                            pathpoint.nodeType = ExtendedPathNodeType.WALKABLE;
                            pathpoint.costMalus = Math.max(pathpoint.costMalus, newPosPriority);
                            if (this.breakableFlag) {
//                                pathpoint.costMalus++;
                                pathpoint.increaseCostMalusForDigging();
                            }
                            // TODO remove debug
                            if (localDebug) {
                                System.out.println("NodeType at Y-1 is " + ExtendedPathNodeType.BLOCKED + ", so - increase 'cost malus' and return PathPoint " + pathpoint);
                            }
                            return pathpoint;
                        }
                    }

                    /*
                    Прыжок вниз (или спускаться по ступеням)
                     */
                    int i = 0;
                    while (y > 0 && nodeTypeOfNewPos == ExtendedPathNodeType.OPEN) {
                        --y;
                        if (i++ >= this.entity.getMaxFallHeight()) {
                            // TODO remove debug
                            if (localDebug) {
                                System.out.println("The 'max fall height' condition is not passed, so - return null");
                            }
                            return null;
                        }

                        nodeTypeOfNewPos = this.getPathNodeType(this.entity, x, y, z);
//                        newPosPriority = this.entity.getPathPriority(nodeTypeOfNewPos);
                        newPosPriority = getPathPriority(this.entity, nodeTypeOfNewPos);

                        if (nodeTypeOfNewPos != ExtendedPathNodeType.OPEN && newPosPriority >= 0.0F) {
                            pathpoint = this.openPoint(x, y, z);
                            pathpoint.nodeType = nodeTypeOfNewPos;
                            pathpoint.costMalus = Math.max(pathpoint.costMalus, newPosPriority);
                            if (this.breakableFlag) {
//                                pathpoint.costMalus++;
                                pathpoint.increaseCostMalusForDigging();
                            }
                            // TODO remove debug
                            if (localDebug) {
                                System.out.println("NodeType of new pos condition is passed, so - increase 'cost malus' and use PathPoint: " + pathpoint);
                            }
                            break;
                        }

                        if (newPosPriority < 0.0F) {
                            // TODO remove debug
                            if (localDebug) {
                                System.out.println("Priority of new pos is too low, less than 0 (" + newPosPriority + "), so - return null");
                            }
                            return null;
                        }
                    }
                }
            }

            // TODO remove debug
            if (localDebug) {
                System.out.println("Return PathPoint " + pathpoint);
            }
            return pathpoint;
        }
    }

    // TODO remove debug
    int debugCounter = 0;

//    protected ExtendedPathNodeType getExtendedPathNodeTypeRaw(IBlockAccess acc, int x, int y, int z) {
//        // TODO remove debug
//        if (localDebug) {
//            System.out.println("X: " + x + ", Y: " + y + ", Z: " + z);
//        }
//        ExtendedPathNodeType nodeType = getExtendedPathNodeTypeRaw(acc, x, y, z, false);
//        // TODO remove debug
//        if (localDebug) {
//            System.out.println("NodeType from 'getExtendedPathNodeTypeRaw': " + nodeType);
//        }
//        return nodeType;
//    }
//
//    /**
//     * Именно в этом методе происходят махинации для копания из оригинальной логики
//     */
////    @Override
////    protected PathNodeType getPathNodeTypeRaw(IBlockAccess acc, int x, int y, int z) {
////    protected ExtendedPathNodeType getPathNodeTypeRaw(IBlockAccess acc, int x, int y, int z) {
////    protected ExtendedPathNodeType getExtendedPathNodeTypeRaw(IBlockAccess acc, int x, int y, int z) { // TODO remove debug
//    protected ExtendedPathNodeType getExtendedPathNodeTypeRaw(IBlockAccess acc, int x, int y, int z, boolean huy) {
////        BlockPos nodePos = new BlockPos(x, y, z);
//        AsyncBlockPosPool.AnotherPooledMutableBlockPos nodePos = AsyncBlockPosPool.retain(x, y, z);
//        IBlockState nodeState = acc.getBlockState(nodePos);
//        Block nodeBlock = nodeState.getBlock();
//
//        if (this.entity != null // Предотвращение NPE
//                && this.canBreakBlocks() /*Разрешено ли вообще ломать блоки*/ && this.isDiggingAllowed() /*Разрешено ли ломать блоки сейчас*/
////                && canBreakThisBlock(nodeState, this.entity) // Разрешено ли ломать конкретно этот блок (перенёс ниже по коду)
//        ) {
//
//            // TODO remove debug
//            if (localDebug) {
//                System.out.println("Digging enabled!");
//            }
//
//            if (this.entity.getPosYExact() > nodePos.getY() + 0.8) {
//                // TODO remove debug
//                if (localDebug) {
//                    System.out.println("Y-coordinate condition is passed, so - return default node");
//                }
//                AsyncBlockPosPool.release(nodePos);
//                return this.defaultNode(acc, nodeState, nodePos, nodeBlock);
//
//            } else if (this.entity.getPosYExact() <= nodePos.getY() + 1 && this.entity.getPosYExact() >= nodePos.getY()) {
//                boolean hasEffectiveTool = DiggingUtils.hasEffectiveTool(this.entity, nodeState);
//                /*
//                Разрешено ли ломать конкретно этот блок
//                 */
//                if (canBreakThisBlock(nodeState, this.entity, hasEffectiveTool)) {
//
//                    // TODO test
//                    if (true) {
//                        // TODO remove debug
//                        if (localDebug) {
//                            System.out.println("(Test condition) return a digging node type");
//                        }
//                        return ExtendedPathNodeType.getDiggingNodeType(
//                                DiggingSpeed.getDiggingSpeed(this.entity, nodeState),
//                                hasEffectiveTool
//                        );
//                    }
//
////                    // TODO remove debug
////                    if (nodeState.getBlock() == Blocks.IRON_DOOR) {
////                        System.out.println("Can break iron door");
////                    }
//
//                    double entityHalfWidth = (double) this.entity.getWidth() / 2.0D;
//                    /*
//                    Вычислить эффективный хитбокс по формуле:
//                    X/Z min/max: центр блока со смещением в позитив/негатив координаты на половину ширины моба,
//                    Y min: второй по высоте блок,
//                    Y max: вся высота моба со сдвигом на 1 вверх.
//                    Проверка по такому хитбоксу проверяет, что туловище моба помещается в объём
//                    TODO Но как, в таком случае, стандартный гуманоидный моб копает туннель 2 блока высотой - для меня непостижимо.
//                    Но, учитывая, что в методе getPathNodeTypeAAA() этот 'raw'-метод вызывается дважды, и один раз с '-1' -
//                    можно сделать вывод, что "плюс на минус даёт плюс".
//                     */
//                    AxisAlignedBB entityBoxOnPos = new AxisAlignedBB(
//                            (double) x - entityHalfWidth + BMobsConstants.XZ_SHIFT_TO_BLOCK_CENTER_DOUBLE,
//                            (double) y + 1.001D,
//                            (double) z - entityHalfWidth + BMobsConstants.XZ_SHIFT_TO_BLOCK_CENTER_DOUBLE,
//                            (double) x + entityHalfWidth + BMobsConstants.XZ_SHIFT_TO_BLOCK_CENTER_DOUBLE,
//                            (double) y + 1 + this.entity.getHeight(),
//                            (double) z + entityHalfWidth + BMobsConstants.XZ_SHIFT_TO_BLOCK_CENTER_DOUBLE
//                    );
//
//                    if (this.worldImitation.collidesWithAnyBlock(entityBoxOnPos)
//                            || (nodeBlock instanceof BlockDoor && nodeState.getValue(BlockDoor.HALF) == BlockDoor.EnumDoorHalf.LOWER)
//                    ) {
//                        this.breakableFlag = true;
//                        AsyncBlockPosPool.release(nodePos);
//                        // TODO remove debug
//                        if (localDebug) {
//                            System.out.println("Default collision condition for digging is passed, return a digging NodeType");
//                        }
////                    return ExtendedPathNodeType.WALKABLE;
//                        return ExtendedPathNodeType.getDiggingNodeType(
//                                DiggingSpeed.getDiggingSpeed(this.entity, nodeState),
//                                hasEffectiveTool
//                        );
//
//                    } else {
//                        // TODO remove debug
//                        if (localDebug) {
//                            System.out.println("Collision condition is not passed, return the default NodeType");
//                        }
//                        AsyncBlockPosPool.release(nodePos);
//                        return this.defaultNode(acc, nodeState, nodePos, nodeBlock);
//                    }
//
//                }
//                // Не, не помогает, а даже хуже делает
////                else {
////                    // TODO hmmm???
////                    return this.defaultNode(acc, nodeState, nodePos, nodeBlock);
////                }
//            }
//
//            // TODO test, судя по всему, проблема здесь
//            // Однако, без этого кода, поиск пути ломается
//            // TODO remove debug
////            if (localDebug) {
////                System.out.println("Return " + ExtendedPathNodeType.OPEN);
////            }
////            AsyncBlockPosPool.release(nodePos);
////            return ExtendedPathNodeType.OPEN;
//
//        }
////        else {
////
////        }
//        if (this.entity != null) {
//            // TODO отдельное разрешение на использование лестниц
//            if (nodeBlock.isLadder(nodeState, acc, nodePos, this.entity.getActualEntity())) { // TODO аргумент 'entity' нигде в ваниле не используется, но, в теории, он может использоваться модами
//                AsyncBlockPosPool.release(nodePos);
//                // TODO отдельный PathNodeType для лестниц
//                return ExtendedPathNodeType.WALKABLE;
//            }
//        }
//
//        AsyncBlockPosPool.release(nodePos);
//        return this.defaultNode(acc, nodeState, nodePos, nodeBlock);
//    }

    // TODO этот метод из бэкапа 700 - после изменений Grok, но даже до них, с моими предыдущими изменениями -
    //  моб падает с платформы в бездну
    protected ExtendedPathNodeType getExtendedPathNodeTypeRaw(IBlockAccess acc, int x, int y, int z) {
        AsyncBlockPosPool.AnotherPooledMutableBlockPos nodePos = AsyncBlockPosPool.retain(x, y, z);
        IBlockState nodeState = acc.getBlockState(nodePos);
        Block nodeBlock = nodeState.getBlock();

        // *** Новая digging-логика: БЕЗ Y-ограничений, всегда проверяем если разрешено ***
        if (this.entity != null && this.canBreakBlocks() && this.isDiggingAllowed()) {
            boolean hasEffectiveTool = DiggingUtils.hasEffectiveTool(this.entity, nodeState);
            if (canBreakThisBlock(nodeState, this.entity, hasEffectiveTool)) {
                // Проверяем, действительно ли блок мешает (коллизия с хитбоксом моба на узле)
                double entityHalfWidth = (double) this.entity.getWidth() / 2.0D;
                AxisAlignedBB entityBoxOnPos = new AxisAlignedBB(
                        (double) x - entityHalfWidth + BMobsConstants.XZ_SHIFT_TO_BLOCK_CENTER_DOUBLE,
                        (double) y + 1.001D,
                        (double) z - entityHalfWidth + BMobsConstants.XZ_SHIFT_TO_BLOCK_CENTER_DOUBLE,
                        (double) x + entityHalfWidth + BMobsConstants.XZ_SHIFT_TO_BLOCK_CENTER_DOUBLE,
                        (double) y + 1 + this.entity.getHeight(),
                        (double) z + entityHalfWidth + BMobsConstants.XZ_SHIFT_TO_BLOCK_CENTER_DOUBLE
                );
                if (this.worldImitation.collidesWithAnyBlock_Actual(entityBoxOnPos)
                        || (nodeBlock instanceof BlockDoor && nodeState.getValue(BlockDoor.HALF) == BlockDoor.EnumDoorHalf.LOWER)) {
                    this.breakableFlag = true;  // Флаг для доп. стоимости
                    AsyncBlockPosPool.release(nodePos);
                    return ExtendedPathNodeType.getDiggingNodeType(
                            DiggingSpeed.getDiggingSpeed(this.entity, nodeState),
                            hasEffectiveTool
                    );
                } else {
                    // Не мешает → как обычный блок (воздух/WALKABLE)
                    AsyncBlockPosPool.release(nodePos);
                    return this.defaultNode(acc, nodeState, nodePos, nodeBlock);
                }
            }
            // !canBreakThisBlock (железо/бедрок) → default (BLOCKED/DOOR_IRON_CLOSED)
        }

        // Лестницы
        if (this.entity != null) {
            if (nodeBlock.isLadder(nodeState, acc, nodePos, this.entity.getActualEntity())) {
                AsyncBlockPosPool.release(nodePos);
                return ExtendedPathNodeType.WALKABLE;
            }
        }

        AsyncBlockPosPool.release(nodePos);
        return this.defaultNode(acc, nodeState, nodePos, nodeBlock);
    }

    // TODO этот метод из бэкапа №691, здесь моб не падает с платформы
//    protected ExtendedPathNodeType getExtendedPathNodeTypeRaw(IBlockAccess acc, int x, int y, int z) {
////        BlockPos blockPos = new BlockPos(x, y, z);
//        AsyncBlockPosPool.AnotherPooledMutableBlockPos blockPos = AsyncBlockPosPool.retain(x, y, z);
//        IBlockState iblockstate = acc.getBlockState(blockPos);
//        Block block = iblockstate.getBlock();
//
//        if (this.entity != null && this.canBreakBlocks() && canBreak(iblockstate)) {
//
//            if (this.entity.getPosYExact() > blockPos.getY() + 0.8) {
//                AsyncBlockPosPool.release(blockPos);
//                return this.defaultNode(acc, iblockstate, blockPos, block);
//
//            } else if (this.entity.getPosYExact() <= blockPos.getY() + 1 && this.entity.getPosYExact() >= blockPos.getY()) {
//                double entityWidth = (double) this.entity.getWidth() / 2.0D;
//                AxisAlignedBB aabb = new AxisAlignedBB(
//                        (double) x - entityWidth + 0.5D,
//                        (double) y + 1.001D,
//                        (double) z - entityWidth + 0.5D,
//                        (double) x + entityWidth + 0.5D,
//                        (float) y + 1 + this.entity.getHeight(),
//                        (double) z + entityWidth + 0.5D
//                );
//
//                if (this.worldImitation.collidesWithAnyBlock(aabb) || (block instanceof BlockDoor && iblockstate.getValue(BlockDoor.HALF) == BlockDoor.EnumDoorHalf.LOWER)) {
//                    this.breakableFlag = true;
//                    AsyncBlockPosPool.release(blockPos);
//                    return ExtendedPathNodeType.WALKABLE;
//
//                } else {
//                    AsyncBlockPosPool.release(blockPos);
//                    return this.defaultNode(acc, iblockstate, blockPos, block);
//                }
//            }
//
//            AsyncBlockPosPool.release(blockPos);
//            return ExtendedPathNodeType.OPEN;
//
//        } else {
//            if (this.entity != null) {
//                if (block.isLadder(iblockstate, acc, blockPos, this.entity.getActualEntity())) { // TODO аргумент 'entity' нигде в ваниле не используется, но, в теории, он может использоваться модами
//                    AsyncBlockPosPool.release(blockPos);
//                    return ExtendedPathNodeType.WALKABLE;
//                }
//            }
//
//            AsyncBlockPosPool.release(blockPos);
//            return this.defaultNode(acc, iblockstate, blockPos, block);
//        }
//    }
//
//    // TODO temporary code
//    public static boolean canBreak(IBlockState state) {
//        if (state.getMaterial() == Material.AIR || false) {
//            return false;
//        }
////        if (false && state.getBlock().hasTileEntity(state)) {
////            return false;
////        }
//        return true;
//    }

    private ExtendedPathNodeType defaultNode(IBlockAccess acc, IBlockState iblockstate, BlockPos blockpos, Block block) {
        ExtendedPathNodeType nodeType = defaultNode(acc, iblockstate, blockpos, block, false);
        // TODO remove debug
        if (localDebug) {
            if (blockpos.getX() == -611 && blockpos.getZ() == 399) {
                System.out.println("THIIIIIIS. Default NodeType is: " + nodeType);
//            } else if ((blockpos.getX() == -609 || blockpos.getX() == -613) && blockpos.getZ() == 399) {
            } else if (this.getBlockAccess().getBlockState(blockpos).getBlock() instanceof BlockGlass) {
                System.out.println("THAAAAAAT (glass). Default NodeType is: " + nodeType);
            } else {
                System.out.println("Default NodeType is: " + nodeType);
            }
        }
        return nodeType;
    }

//    private ExtendedPathNodeType defaultNode(IBlockAccess acc, IBlockState iblockstate, BlockPos blockpos, Block block) { // TODO remove debug
    private ExtendedPathNodeType defaultNode(IBlockAccess acc, IBlockState iblockstate, BlockPos blockpos, Block block, boolean huy) {
        Material material = iblockstate.getMaterial();
        // TODO потенциально небезопасный вызов для многопотока
//        PathNodeType typeAI = block.getAiPathNodeType(iblockstate, acc, blockpos, this.entity);
        ExtendedPathNodeType typeAI = ExtendedPathNodeType.getAiPathNodeType(block, iblockstate, getBlockAccess(), blockpos, this.entity.getActualEntity());

        // TODO test
//        if (typeAI != null) {
//            return typeAI;
//        }

        if (material == Material.AIR || iblockstate.getCollisionBoundingBox(acc, blockpos) == Block.NULL_AABB)
            return ExtendedPathNodeType.OPEN;
        else if (block instanceof BlockTrapDoor || block instanceof BlockLilyPad)
            return ExtendedPathNodeType.TRAPDOOR;
        else if (block instanceof BlockFire)
            return ExtendedPathNodeType.DAMAGE_FIRE;
        else if (block instanceof BlockCactus)
            return ExtendedPathNodeType.DAMAGE_CACTUS;
        else if (block instanceof BlockDoor)
            return this.getDoorType(iblockstate);
        else if (block instanceof BlockRailBase)
            return ExtendedPathNodeType.RAIL;
        else if (this.isFence(acc, iblockstate, blockpos, block))
            return ExtendedPathNodeType.FENCE;
        else if (material == Material.WATER)
            return ExtendedPathNodeType.WATER;
        else if (material == Material.LAVA)
            return ExtendedPathNodeType.LAVA;
        else
            return block.isPassable(acc, blockpos) ? ExtendedPathNodeType.OPEN : ExtendedPathNodeType.BLOCKED;
    }


    public void init(final IBlockAccess sourceIn, final EntityLivingDataProvider mob) {
        this.blockaccess = sourceIn;
        if (sourceIn instanceof World) {
            this.world = (World) sourceIn;
        } else if (sourceIn instanceof WorldImitation) {
            this.worldImitation = (WorldImitation) sourceIn;
        } else {
            System.err.println(
                    "[affected entity: " + (this.entity != null ? this.entity.toString() : null) + "]"
                    + " This " + IBlockAccess.class.getSimpleName()
                    + " is not " + World.class.getSimpleName()
                    + " neither " + WorldImitation.class.getSimpleName()
                    + ", it is: " + (sourceIn != null ? sourceIn.getClass().getSimpleName() : null)
            );
//            Crash.crashGame();
            Crash.crashGameIfAllowed();
        }

        this.entity = mob;

        this.pointMap.clearMap();

        initMobSize();
    }

    public ExtendedPathPoint getStart() {
        int i;

        if (this.getCanSwim() && this.entity.isInWater()) {
            i = (int) this.entity.getHitBox().minY;
            BlockPos.MutableBlockPos blockpos$mutableblockpos = new BlockPos.MutableBlockPos(MathHelper.floor(this.entity.getPosXExact()), i, MathHelper.floor(this.entity.getPosZExact()));

            for (Block block = this.blockaccess.getBlockState(blockpos$mutableblockpos).getBlock(); block == Blocks.FLOWING_WATER
                    || block == Blocks.WATER; block = this.blockaccess.getBlockState(blockpos$mutableblockpos).getBlock()) {
                ++i;
                blockpos$mutableblockpos.setPos(MathHelper.floor(this.entity.getPosXExact()), i, MathHelper.floor(this.entity.getPosZExact()));
            }

        } else if (this.entity.onGround()) {
            i = MathHelper.floor(this.entity.getHitBox().minY + 0.5D);

        } else {
            BlockPos blockpos;

            for (blockpos = new BlockPos(this.entity.getPosX(), this.entity.getPosY(), this.entity.getPosZ()); (this.blockaccess.getBlockState(blockpos).getMaterial() == Material.AIR || this.blockaccess.getBlockState(blockpos).getBlock().isPassable(this.blockaccess, blockpos)) && blockpos.getY() > 0; blockpos = blockpos.down())
            { ; }

            i = blockpos.up().getY();
        }

        BlockPos blockpos2 = new BlockPos(this.entity.getPosX(), this.entity.getPosY(), this.entity.getPosZ());
        ExtendedPathNodeType pathnodetype1 = this.getPathNodeType(this.entity, blockpos2.getX(), i, blockpos2.getZ());

//        // TODO remove debug
//        System.out.println("Entity position XYZ: " + this.entity.getPosX() + ", " + this.entity.getPosY() + ", " + this.entity.getPosZ());

        if (getPathPriority(this.entity, pathnodetype1) < 0.0F) {
            Set<BlockPos> set = Sets.<BlockPos>newHashSet();
            set.add(new BlockPos(this.entity.getHitBox().minX, (double)i, this.entity.getHitBox().minZ));
            set.add(new BlockPos(this.entity.getHitBox().minX, (double)i, this.entity.getHitBox().maxZ));
            set.add(new BlockPos(this.entity.getHitBox().maxX, (double)i, this.entity.getHitBox().minZ));
            set.add(new BlockPos(this.entity.getHitBox().maxX, (double)i, this.entity.getHitBox().maxZ));

            for (final BlockPos blockpos1 : set) {
                final ExtendedPathNodeType pathnodetype = this.getPathNodeType(this.entity, blockpos1);

                if (getPathPriority(this.entity, pathnodetype) >= 0.0F) {
                    return this.openPoint(blockpos1.getX(), blockpos1.getY(), blockpos1.getZ());
                }
            }
        }

        return this.openPoint(blockpos2.getX(), i, blockpos2.getZ());
    }

    private ExtendedPathNodeType getPathNodeType(final EntityLivingDataProvider entitylivingIn, final BlockPos pos) {
        return this.getPathNodeType(entitylivingIn, pos.getX(), pos.getY(), pos.getZ());
    }

    public ExtendedPathPoint getPathPointToCoords(final double x, final double y, final double z) {
        return this.openPoint(MathHelper.floor(x), MathHelper.floor(y), MathHelper.floor(z));
    }

    protected ExtendedPathPoint openPoint(final int x, final int y, final int z) {
        int i = ExtendedPathPoint.makeHash(x, y, z);
        ExtendedPathPoint pathpoint = this.pointMap.lookup(i);

        if (pathpoint == null) {
            pathpoint = new ExtendedPathPoint(x, y, z);
            this.pointMap.addKey(i, pathpoint);
        }

        return pathpoint;
    }

    @Override
    public void postProcess()
    {
//        this.entity.setPathPriority(PathNodeType.WATER, this.avoidsWater);
//        super.postProcess();
        setPathPriority(this.entity, ExtendedPathNodeType.WATER, this.avoidsWater);
        postProcess_super();
    }

    // TODO целесообразность этого метода
    // TODO обнуление this.entity приводит к NPE (что логично).
    //  Но я писал этот код, явно копируя код ваниллы. Зачем оно это делает???!
    private void postProcess_super() {
        // TODO remove
//        // В ванилле, структура очищается при инициализации. Однако,
//        // между концом прошлого вычисления пути и началом нового, может пройти достаточно времени,
//        // и всё это время хранилище будет содержать в себе уже ненужные данные.
//        this.pointMap.clearMap();

        // заглушка
        if (true) {
            return;
        }

        this.blockaccess = null;
        this.entity = null;
    }

    public static float getPathPriority(final EntityLivingDataProvider entityIn, final ExtendedPathNodeType pathNodeType) {
        return EntityPathPriority.getPathPriority(entityIn, pathNodeType);
    }

    public static void setPathPriority(final EntityLivingDataProvider entityIn, final ExtendedPathNodeType pathNodeType, final float newPriority) {
        EntityPathPriority.setPathPriority(entityIn, pathNodeType, newPriority);
    }


    @Deprecated
    public boolean canBreakBlocks() {
        return this.canBreakBlocks;
    }

    public void setBreakBlocks(boolean flag) {
        this.canBreakBlocks = flag;
    }

    //For some block not extending fences but having a bigger collision box
    private boolean isFence(IBlockAccess acc, IBlockState iblockstate, BlockPos blockpos, Block block) {
        if (block instanceof BlockFence || block instanceof BlockWall
                || (block instanceof BlockFenceGate && !iblockstate.getValue(BlockFenceGate.OPEN))
        ) {
            return true;

        } else if (this.entity != null) {
            AxisAlignedBB collision2 = new AxisAlignedBB(
                    0, 0, 0,
                    1, 1, 1
            ).offset(blockpos.up());
            List<AxisAlignedBB> list = Lists.newArrayList();
//            iblockstate.addCollisionBoxToList(this.worldImitation, blockpos, collision2, list, null, false);
            this.worldImitation.addCollisionBoxToList(iblockstate, blockpos, collision2, list);
            return !list.isEmpty();
        }

        return false;
    }

    private ExtendedPathNodeType getDoorType(IBlockState state) {
        ExtendedPathNodeType nodeType = getDoorType(state, false);
        // TODO remove debug
        if (localDebug) {
            System.out.println("NodeType specific for door is: " + nodeType);
        }
        return nodeType;
    }

//    private ExtendedPathNodeType getDoorType(IBlockState state) { // TODO remove debug
    private ExtendedPathNodeType getDoorType(IBlockState state, boolean huy) {
        boolean open = state.getValue(BlockDoor.OPEN);
        if (!open){
            if (state.getMaterial() == Material.WOOD)
                return ExtendedPathNodeType.DOOR_WOOD_CLOSED;
            else
                return ExtendedPathNodeType.DOOR_IRON_CLOSED;
        }
        return ExtendedPathNodeType.DOOR_OPEN;
    }


    public boolean canBreakThisBlock(IBlockState state, EntityLivingDataProvider entity, boolean hasEffectiveTool) {
        final Material material = state.getMaterial();

        if (material == Material.AIR) {
            /*
            Невозможно добыть блок, который уже добыт (на его месте воздух).
            Это мера предосторожности, чтобы алгоритм работал корректно
             */
            return false;
        }

        if (blackListedMaterial(material)) {
            return false;
        }

        if (state.getBlock().blockHardness < 0) {
            /*
            Неразрушимый блок
             */
//            // TODO remove debug
//            System.out.println("Unbreakable block: " + state.getBlock().getRegistryName().toString());
            return false;
        }

        if (this.breaking != null) {
            if (!this.breaking.breakTileEntities && state.getBlock().hasTileEntity(state)) {
                /*
                Tile entity - это отдельная головная боль с отдельной логикой,
                разрушать их или нет - отдельное разрешение.
                 */
                return false;
            }

            if (!DiggingUtils.validBlockForDigging(
                    this.breaking,
//                    DiggingUtils.hasEffectiveTool(entity, state),
                    hasEffectiveTool,
                    state
            )) {
                /*
                Основная проверка - можно ли ломать этот блок
                 */
                return false;
            }

        } else {
            /*
            Если конфиг копания не определён - копать запрещено
             */
            return false;
        }

        return true;
    }

    private boolean blackListedMaterial(final Material material) {
        return material == Material.BARRIER
                || material == Material.DRAGON_EGG;
    }


    @Deprecated
    public void changeDiggingPermission(final boolean permission) {
        // TODO применение?
    }
}