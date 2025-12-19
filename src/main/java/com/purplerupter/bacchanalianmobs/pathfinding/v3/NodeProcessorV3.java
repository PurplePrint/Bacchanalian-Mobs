package com.purplerupter.bacchanalianmobs.pathfinding.v3;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.purplerupter.bacchanalianmobs.aaalib.blockpos.AsyncBlockPosPool;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedEntityLivingData;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.world.WorldImitation;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.world.WorldDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.util.annotations.ObjectTargetClass;
import com.purplerupter.bacchanalianmobs.aaalib.util.math.Square;
import com.purplerupter.bacchanalianmobs.breakblocks.util.DiggingSpeed;
import com.purplerupter.bacchanalianmobs.breakblocks.util.DiggingUtils;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobBreaking;
import com.purplerupter.bacchanalianmobs.pathfinding.EntityPathPriority;
import com.purplerupter.bacchanalianmobs.pathfinding.ExtendedPathNodeType;
import com.purplerupter.bacchanalianmobs.pathfinding.ExtendedPathPoint;
import com.purplerupter.bacchanalianmobs.pathfinding.ICustomNodeProcessor;
import net.minecraft.block.*;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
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
import net.minecraft.world.WorldServer;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static com.purplerupter.bacchanalianmobs.aiutils.utils3d.Is180Back.isStairs180Back;

public class NodeProcessorV3 extends WalkNodeProcessor implements ICustomNodeProcessor {
    /*
    Fields
     */

//    protected final EntityLivingDataProvider entity;
//    protected WorldDataProvider world; // Действительный объект, который будет использован для работы с World

    @ObjectTargetClass(EntityLiving.class)
    protected final EntityLivingDataProvider entityActual; // "Настоящий" Entity, не подходит для многопотока
    @Nullable // null если асинхронный режим выключен
    @ObjectTargetClass(EntityLivingDataProvider.class)
    protected final EntityLivingDataProvider entitySnapshot; // Независимая копия Entity

    @ObjectTargetClass(WorldServer.class)
    protected WorldDataProvider worldActual; // "Настоящий" World, не подходит для многопотока
    @Nullable // null если асинхронный режим выключен
    @ObjectTargetClass(WorldImitation.class)
    protected WorldDataProvider worldSnapshot; // WorldImitation - независимая копия World
    private boolean asyncMode = false;

    protected final IntHashMap<ExtendedPathPoint> pointMap = new IntHashMap<>();

    @Nullable
    public final CustomMobBreaking breakingConfig;
    private boolean diggingEnabled = false;
    // Флаг, динамически изменяемый в процессе работы NodeProcessor, чтобы менять логику для копания
    private boolean breakableFlag = false;

    // TODO менять логику копания лестниц или оставить?
    private static final int[][] STAIR_DELTAS_VALID = new int[][] {
            // подъём 1:1
            { 1, 1,  0}, { -1, 1,  0}, { 0, 1,  1}, { 0, 1, -1},
            // спуск 1:1
            { 1, -1,  0}, { -1, -1,  0}, { 0, -1,  1}, { 0, -1, -1}
    };
    private static final float PENALTY_WRONG_STAIR_DIRECTION = 25.0F;

    private static final byte ARR_X = 0;
    private static final byte ARR_Y = 1;
    private static final byte ARR_Z = 2;

    private final short hashIndex;


    /*
    Overrides - Java
     */

    @Override
    public int hashCode() {
        return this.hashIndex;
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj)
            return true;
        if (!(obj instanceof NodeProcessorV3))
            return false;

        final NodeProcessorV3 that = (NodeProcessorV3) obj;
        return this.getEntityData().getEntityID() == that.getEntityData().getEntityID();
    }


    /*
    Constructor
     */

    public NodeProcessorV3(
            final EntityLivingDataProvider entityData, final WorldDataProvider worldData,
            final NavigateGroundV3 navigator,
            @Nullable final CustomMobBreaking breakingConfig
    ) {
        // this.entity не используется моим кастомным кодом, но, может быть, используется другим кодом
        if (entityData instanceof EntityLiving) {
            this.entity = (EntityLiving) entityData;
            this.entityActual = entityData;
            this.entitySnapshot = null;

        } else if (entityData instanceof CachedEntityLivingData) {
            this.entity = entityData.getActualEntity();
            this.entityActual = (EntityLivingDataProvider) entityData.getActualEntity();
            this.entitySnapshot = entityData;

        } else {
            this.entity = null;
            this.entityActual = null;
            this.entitySnapshot = null;
            System.err.println("Invalid " + EntityLivingDataProvider.class.getSimpleName()
                    + " class used in the " + this.getClass().getSimpleName() + " constructor."
                    + " It is: " + entityData
            );
            Crash.crashGame();
        }

        updateWorldData(worldData);

        this.breakingConfig = breakingConfig;
        this.hashIndex = navigator.getNodeProcessorIndex();

        enableStuff();
        initMobSize();
    }

    private void enableStuff() {
        this.setCanEnterDoors(true);
        this.setCanOpenDoors(true);
    }

    private void initMobSize() {
        this.entitySizeX = getMobSize(this.getEntityData().getWidth());
        this.entitySizeY = getMobSize(this.getEntityData().getHeight());
        this.entitySizeZ = getMobSize(this.getEntityData().getWidth());
    }

    private static int getMobSize(final float source) {
        return MathHelper.floor(source + 1.0F);
    }


    /*
    Overrides - My interface
     */

    @Override
    public WorldDataProvider getWorldData() {
        if (isAsync()) {
            return this.worldSnapshot;
        } else {
            return this.worldActual;
        }
    }

    @Override
    public EntityLivingDataProvider getEntityData() {
        if (isAsync()) {
            return this.entitySnapshot;
        } else {
            return this.entityActual;
        }
    }

    @Override
    public void changeAsyncState(final boolean state) {
        this.asyncMode = state;
    }

    @Override
    public boolean isAsync() {
        return this.asyncMode;
    }

    @Override
    public void changeDiggingState(final boolean state) {
        this.diggingEnabled = state;
    }

    @Override
    public boolean isDigging() {
        return this.diggingEnabled;
    }

    /**
     * В оригинале, метод init() передаёт IBlockAccess и Entity. В моём случае, достаточно лишь обновить IBlockAccess.
     */
    @Override
    public void init(IBlockAccess access) {
        updateWorldData(access);
        clearPointMap();
    }

    @Override
    public void updateWorldData(IBlockAccess access) {
        this.blockaccess = access;

        if (access instanceof WorldDataProvider) {

            if (access instanceof WorldImitation) {
                this.worldSnapshot = (WorldDataProvider) access;
            } else if (access instanceof World) {
                this.worldActual = (WorldDataProvider) access;
            }
        }
    }

    private void clearPointMap() {
        this.pointMap.clearMap();
    }

    @Override
    public void postProcess() {
        postProcess_Actual();
    }

    @Override
    public void postProcess_Actual() {
        setPathPriority(this.getEntityData(), ExtendedPathNodeType.WATER, this.avoidsWater);
//        postProcess_super(); // метод-заглушка, ванильная логика здесь не нужна
    }

    public static void setPathPriority(final EntityLivingDataProvider entityIn, final ExtendedPathNodeType pathNodeType, final float newPriority) {
        EntityPathPriority.setPathPriority(entityIn, pathNodeType, newPriority);
    }


    /*
    Main code
     */

    public ExtendedPathNodeType getPathNodeType(EntityLivingDataProvider entityLiving, BlockPos pos) {
        return getPathNodeType(entityLiving, pos.getX(), pos.getY(), pos.getZ());
    }

    /**
     * Перегрузка ради установки флага
     */
    @Override
    public ExtendedPathNodeType getPathNodeType(EntityLivingDataProvider entityLiving, int x, int y, int z) {
        this.breakableFlag = false;
        return this.getPathNodeType01(getBlockAccess(), x, y, z, entityLiving, this.entitySizeX, this.entitySizeY, this.entitySizeZ, this.getCanOpenDoors(), this.getCanEnterDoors());
    }

    public ExtendedPathNodeType getPathNodeType01(
            final IBlockAccess blockaccessIn, final int x, final int y, final int z, final EntityLivingDataProvider entitylivingIn,
            int xSize, int ySize, int zSize, boolean canBreakDoorsIn, boolean canEnterDoorsIn
    ) {
        return getPathNodeType02(blockaccessIn, x, y, z, entitylivingIn, xSize, ySize, zSize, canBreakDoorsIn, canEnterDoorsIn, this.isDigging());
    }

    /**
     * Основной метод для получения PathNodeType
     */
    public ExtendedPathNodeType getPathNodeType02(
            final IBlockAccess blockaccessIn, final int x, final int y, final int z, final EntityLivingDataProvider entitylivingIn,
            int xSize, int ySize, int zSize, boolean canBreakDoorsIn, boolean canEnterDoorsIn, boolean isDiggingAllowed
    ) {
        boolean localDebug = false;

        final EnumSet<ExtendedPathNodeType> enumset = EnumSet.noneOf(ExtendedPathNodeType.class); // Множество PathNodeType
        // для всех блоков, занимаемых объёмом (хитбоксом) существа
        ExtendedPathNodeType pathnodetype = ExtendedPathNodeType.BLOCKED;
        final BlockPos entityPos = new BlockPos(entitylivingIn.getPosX(), entitylivingIn.getPosY(), entitylivingIn.getPosZ()); // TODO pool and GC
        this.currentEntity = entitylivingIn.getActualEntity(); // Сомневаюсь, что это нужно в текущей реализации, где вместо Entity - другой объект другого класса

        pathnodetype = this.getPathNodeType03(false, // TODO а почему false???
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
                        isDigging())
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
    public ExtendedPathNodeType getPathNodeType03(
            final boolean diggingMode,
            final float timeToDestroy, final boolean hasTool, final IBlockState blockState, final Block block, final BlockPos nodeBlockPos,
            final ItemStack mainhand, final ItemStack offhand,
            final IBlockAccess blockAccess, final int x, final int y, final int z, final int xSize, final int ySize, final int zSize,
            final boolean canOpenDoorsIn, final boolean canEnterDoorsIn,
            final EnumSet<ExtendedPathNodeType> types, ExtendedPathNodeType current, BlockPos entityBlockPos
    ) {
        boolean localDebug = false;

        for (int i = 0; i < xSize; ++i)
        {
            for (int j = 0; j < ySize; ++j)
            {
                for (int k = 0; k < zSize; ++k)
                {

                    int l = i + x;
                    int i1 = j + y;
                    int j1 = k + z;
                    ExtendedPathNodeType pathnodetype = this.getPathNodeType04(diggingMode,
                            timeToDestroy, hasTool, blockState, block, nodeBlockPos, mainhand, offhand,
                            blockAccess, l, i1, j1
                    );

                    if (localDebug) {
                        System.out.println("NodeType at X/Y/Z iteration " + i + ", " + j + ", " + k + " is: " + pathnodetype);
                    }

                    if (pathnodetype == ExtendedPathNodeType.DOOR_WOOD_CLOSED && canOpenDoorsIn && canEnterDoorsIn) {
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
                        if (localDebug) {
                            System.out.println("Current NodeType is " + pathnodetype);
                        }
                        current = pathnodetype;
                    }

                    types.add(pathnodetype);
                }
            }
        }

        if (localDebug) {
            System.out.println("Returned NodeType is: " + current);
        }
        return current;
    }

    /**
     * Надстройка над 'Raw'-вызовом: узнать, проходим блок или нет, так же дополнительные проверки.
     * Именно здесь получается 'WALKABLE'.
     */
    public ExtendedPathNodeType getPathNodeType04(
            final boolean diggingMode,
            final float timeToDestroy, final boolean hasTool, final IBlockState blockState, final Block diggingNodeBlock, final BlockPos nodeBlockPos,
            final ItemStack mainhand, final ItemStack offhand,
            final IBlockAccess blockaccessIn, final int x, final int y, final int z
    ) {
        boolean localDebug = false;

        ExtendedPathNodeType pathNodeType = this.getPathNodeTypeRaw(x, y, z);
//        // TODO remove debug
//        BlockPos aaa = new BlockPos(x, y, z);
//        if (this.getBlockAccess().getBlockState(aaa).getMaterial() == Material.AIR && false) {
//            System.out.println("BlockPos: " + aaa + " || NodeType: " + pathNodeType);
//        }

        if (diggingMode) {
            if (pathNodeType.isBarrier()) {

                if (localDebug) {
                    System.out.println(pathNodeType + " is a barrier!");
                }

                final ExtendedPathNodeType type = ExtendedPathNodeType.getDiggingNodeType(timeToDestroy, hasTool);
                type.setNormalNodeType(pathNodeType);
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
            if (localDebug) {
                System.out.println("NodeType before replace: " + pathNodeType);
            }
            final Block block = blockaccessIn.getBlockState(new BlockPos(x, y - 1, z)).getBlock();
            final ExtendedPathNodeType pathNodeTypeBelow = this.getPathNodeTypeRaw(x, y - 1, z);
            if (localDebug) {
                System.out.println("NodeType below is: " + pathNodeTypeBelow);
            }
            pathNodeType = pathNodeTypeBelow != ExtendedPathNodeType.WALKABLE && pathNodeTypeBelow != ExtendedPathNodeType.OPEN
                    && pathNodeTypeBelow != ExtendedPathNodeType.WATER && pathNodeTypeBelow != ExtendedPathNodeType.LAVA
                    ? ExtendedPathNodeType.WALKABLE
                    : ExtendedPathNodeType.OPEN;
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

        pathNodeType = this.checkNeighborBlocks(blockaccessIn, x, y, z, pathNodeType);
        // TODO remove debug
        if (localDebug) {
            System.out.println("returned NodeType: " + pathNodeType + " (and the 'normal' NodeType in the field - " + pathNodeType.getNormalNodeType() + ")");
        }
        return pathNodeType;
    }

    @Override
    public ExtendedPathNodeType getPathNodeTypeRaw(int x, int y, int z) {
        IBlockAccess acc = this.getBlockAccess();
        AsyncBlockPosPool.AnotherPooledMutableBlockPos nodePos = AsyncBlockPosPool.retain(x, y, z);
        IBlockState nodeState = acc.getBlockState(nodePos);
        Block nodeBlock = nodeState.getBlock();

        // *** Новая digging-логика: БЕЗ Y-ограничений, всегда проверяем если разрешено ***
        if (this.getEntityData() != null && this.isDigging()) {
            boolean hasEffectiveTool = DiggingUtils.hasEffectiveTool(this.getEntityData(), nodeState);
            if (canBreakThisBlock(nodeState, this.getEntityData(), hasEffectiveTool)) {
                // Проверяем, действительно ли блок мешает (коллизия с хитбоксом моба на узле)
                double entityHalfWidth = (double) this.getEntityData().getWidth() / 2.0D;
                AxisAlignedBB entityBoxOnPos = new AxisAlignedBB(
                        (double) x - entityHalfWidth + 0.5,
                        (double) y + 1.001D,
                        (double) z - entityHalfWidth + 0.5,
                        (double) x + entityHalfWidth + 0.5,
                        (double) y + 1 + this.getEntityData().getHeight(),
                        (double) z + entityHalfWidth + 0.5
                );
                if (this.getWorldData().collidesWithAnyBlock_Actual(entityBoxOnPos)
                        || (nodeBlock instanceof BlockDoor && nodeState.getValue(BlockDoor.HALF) == BlockDoor.EnumDoorHalf.LOWER)) {
                    this.breakableFlag = true;  // Флаг для доп. стоимости
                    AsyncBlockPosPool.release(nodePos);
                    return ExtendedPathNodeType.getDiggingNodeType(
                            DiggingSpeed.getDiggingSpeed(this.getEntityData(), nodeState),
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
//            if (nodeBlock.isLadder(nodeState, acc, nodePos, this.getEntityData().getActualEntity())) {
            if (nodeBlock.isLadder(nodeState, acc, nodePos, null)) { // Комментарии MC/Forge разрешают null. Полезно для многопоточности.
                AsyncBlockPosPool.release(nodePos);
                return ExtendedPathNodeType.WALKABLE;
            }
        }

        AsyncBlockPosPool.release(nodePos);
        return this.defaultNode(acc, nodeState, nodePos, nodeBlock);
    }

    /**
     * Найти опасность поблизости (+- 1 блок), если таковая имеется
     */
    @Override
    public ExtendedPathNodeType checkNeighborBlocks(IBlockAccess blockAccess, int x, int y, int z, ExtendedPathNodeType typeIn) {
        AsyncBlockPosPool.AnotherPooledMutableBlockPos pooledBlockPos = AsyncBlockPosPool.retain();

        if (typeIn == ExtendedPathNodeType.WALKABLE) {
            for (int i = -1; i <= 1; ++i) {
                for (int j = -1; j <= 1; ++j) {
                    if (i != 0 || j != 0) {

                        final IBlockState state = blockAccess.getBlockState(pooledBlockPos.setPos(i + x, y, j + z));
                        final Block block = state.getBlock();
//                        PathNodeType typeNearby = block.getAiPathNodeType(state, blockAccess, blockpos$pooledmutableblockpos, this.currentEntity);
                        // TODO метод небезопасный для многопотока (зависит от сторонних разработчиков модов)
                        ExtendedPathNodeType typeNearby = ExtendedPathNodeType.getAiPathNodeType(block, state, blockAccess, pooledBlockPos, this.currentEntity);

                        if (typeNearby == null) {
                            // fallback
                            typeNearby = this.getPathNodeTypeRaw(
                                    pooledBlockPos.getX(), pooledBlockPos.getY(), pooledBlockPos.getZ()
                            );
                        }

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

        AsyncBlockPosPool.release(pooledBlockPos);
        return typeIn;
    }

    @Override
    public ExtendedPathNodeType defaultNode(IBlockAccess acc, IBlockState iblockstate, BlockPos blockpos, Block block) {
        Material material = iblockstate.getMaterial();
        // TODO потенциально небезопасный вызов для многопотока
//        PathNodeType typeAI = block.getAiPathNodeType(iblockstate, acc, blockpos, this.entity);
        ExtendedPathNodeType typeAI = ExtendedPathNodeType.getAiPathNodeType(
                block, iblockstate, getBlockAccess(), blockpos, this.getEntityData().getActualEntity()
        );

        // "Умный" (AI) тип в приоритете над "обычным".
        // null, если AI-тип отсутствует, или если try-catch внутри ловит Exception
        if (typeAI != null) {
            return typeAI;
        }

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

    @Override
    public ExtendedPathPoint getStartPoint() {
        int groundLevel;

        if (this.getCanSwim() && this.getEntityData().isInWater()) {
            groundLevel = (int) this.getEntityData().getHitBox().minY;
            BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos(
                    MathHelper.floor(this.getEntityData().getPosXExact()), groundLevel, MathHelper.floor(this.getEntityData().getPosZExact())
            );

            for (
                    Block block = this.getBlockAccess().getBlockState(mutablePos).getBlock();
                    block == Blocks.FLOWING_WATER || block == Blocks.WATER;
                    block = this.getBlockAccess().getBlockState(mutablePos).getBlock()
            ) {
                ++groundLevel;
                mutablePos.setPos(
                        MathHelper.floor(this.getEntityData().getPosXExact()),
                        groundLevel,
                        MathHelper.floor(this.getEntityData().getPosZExact())
                );
            }

        } else if (this.getEntityData().onGround()) {
            groundLevel = MathHelper.floor(this.getEntityData().getHitBox().minY + 0.5D);

        } else {
            BlockPos blockpos;

            for (
                    blockpos = new BlockPos(
                            this.getEntityData().getPosX(), this.getEntityData().getPosY(), this.getEntityData().getPosZ()
                    );
                    (this.getBlockAccess().getBlockState(blockpos).getMaterial() == Material.AIR
                            || this.getBlockAccess().getBlockState(blockpos).getBlock().isPassable(this.getBlockAccess(), blockpos))
                            && blockpos.getY() > 0;
                    blockpos = blockpos.down()
            ) { ; }

            groundLevel = blockpos.up().getY();
        }

        BlockPos blockpos2 = new BlockPos(this.getEntityData().getPosX(), this.getEntityData().getPosY(), this.getEntityData().getPosZ());
        ExtendedPathNodeType pathnodetype1 = this.getPathNodeType(this.getEntityData(), blockpos2.getX(), groundLevel, blockpos2.getZ());

//        // TODO remove debug
//        System.out.println("Entity position XYZ: " + this.entity.getPosX() + ", " + this.entity.getPosY() + ", " + this.entity.getPosZ());

        if (getPathPriority(this.getEntityData(), pathnodetype1) < 0.0F) {
            Set<BlockPos> set = Sets.<BlockPos>newHashSet();
            set.add(new BlockPos(this.getEntityData().getHitBox().minX, (double)groundLevel, this.getEntityData().getHitBox().minZ));
            set.add(new BlockPos(this.getEntityData().getHitBox().minX, (double)groundLevel, this.getEntityData().getHitBox().maxZ));
            set.add(new BlockPos(this.getEntityData().getHitBox().maxX, (double)groundLevel, this.getEntityData().getHitBox().minZ));
            set.add(new BlockPos(this.getEntityData().getHitBox().maxX, (double)groundLevel, this.getEntityData().getHitBox().maxZ));

            for (final BlockPos blockpos1 : set) {
                final ExtendedPathNodeType type = this.getPathNodeType(this.getEntityData(), blockpos1);

                if (getPathPriority(this.getEntityData(), type) >= 0.0F) {
                    return this.openPoint(blockpos1.getX(), blockpos1.getY(), blockpos1.getZ());
                }
            }
        }

        return this.openPoint(blockpos2.getX(), groundLevel, blockpos2.getZ());
    }

    public ExtendedPathPoint getPathPointToCoords_Actual(double x, double y, double z) {
        return this.getPathPointToCoords_Actual(MathHelper.floor(x), MathHelper.floor(y), MathHelper.floor(z));
    }

    @Override
    public ExtendedPathPoint getPathPointToCoords_Actual(int x, int y, int z) {
        return this.openPoint(x, y, z);
    }

    private ExtendedPathNodeType getDoorType(IBlockState state) {
        boolean open = state.getValue(BlockDoor.OPEN);
        if (!open){
            if (state.getMaterial() == Material.WOOD)
                return ExtendedPathNodeType.DOOR_WOOD_CLOSED;
            else
                return ExtendedPathNodeType.DOOR_IRON_CLOSED;
        }
        return ExtendedPathNodeType.DOOR_OPEN;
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
            this.getWorldData().addCollisionBoxToList(iblockstate, blockpos, collision2, list);
            return !list.isEmpty();
        }

        return false;
    }

    @Override
    public int findPathOptions(
            ExtendedPathPoint[] pathOptions,
            ExtendedPathPoint currentPoint, ExtendedPathPoint targetPoint, float maxDistance
    ) {
                boolean localDebug = false;
//        boolean localDebug = this.getEntityData().getActualEntity().getNavigator().noPath(); // TODO test

        if (pathOptions == null || currentPoint == null || targetPoint == null) {
            // TODO remove debug
            if (localDebug) {
                System.out.println("pathOptions == null || currentPoint == null || targetPoint == null");
            }
            return 0;
        }

        // TODO убрать или оставить?
//        if (maxDistance < 1)
//            return 0;

        /*
        Разрешить/запретить мобу строить путь по диагонали.
        В ваниле, путь строится "лесенкой". Это выглядит очень неестественно, поэтому требует сглаживания
        (перепрыгивание индекса, срезание, или 'shortenPath' у меня).
        Строить путь по диагонали - нативное решение для проблемы со "ступенчатыми" маршрутами,
        но не полное - бывают и другие углы кроме как 45 и 90 градусов.
        Почему бы просто не разрешать проходить по диагонали всегда?
        Это вдвое больше вариантов, куда можно ступить (4 -> 8), значительно выше нагрузка на ЦПУ.
         */
        boolean diagonalMovement = diagonalMovementCondition(currentPoint, targetPoint);

        int index = 0;
        int effectiveStepHeight = 0;
        final ExtendedPathNodeType nodeTypeAbove = this.getPathNodeType(this.getEntityData(), currentPoint.x, currentPoint.y + 1, currentPoint.z);
        if (localDebug) {
            System.out.println("NodeType above is: " + nodeTypeAbove);
        }

        if (getPathPriority(this.getEntityData(), nodeTypeAbove) >= 0.0F) {
            effectiveStepHeight = MathHelper.floor(Math.max(1.0F, this.getEntityData().getStepHeight()));
        }

//        BlockPos groundLevelForCurrent = (new BlockPos(currentPoint.x, currentPoint.y, currentPoint.z)).down();
        BlockPos groundLevelForCurrent = new BlockPos(currentPoint.x, currentPoint.y - 1, currentPoint.z);
        double physicalGroundHeight = currentPoint.y - (1.0D - getBlockAccess().getBlockState(groundLevelForCurrent).getBoundingBox(getBlockAccess(), groundLevelForCurrent).maxY);

        ExtendedPathPoint south = this.getSafePoint(currentPoint.x, currentPoint.y, currentPoint.z + 1, effectiveStepHeight, physicalGroundHeight, EnumFacing.SOUTH);
        if (localDebug) {
            System.out.println("South: " + south);
        }
        ExtendedPathPoint west = this.getSafePoint(currentPoint.x - 1, currentPoint.y, currentPoint.z, effectiveStepHeight, physicalGroundHeight, EnumFacing.WEST);
        if (localDebug) {
            System.out.println("West: " + west);
        }
        ExtendedPathPoint east = this.getSafePoint(currentPoint.x + 1, currentPoint.y, currentPoint.z, effectiveStepHeight, physicalGroundHeight, EnumFacing.EAST);
        if (localDebug) {
            System.out.println("East: " + east);
        }
        ExtendedPathPoint north = this.getSafePoint(currentPoint.x, currentPoint.y, currentPoint.z - 1, effectiveStepHeight, physicalGroundHeight, EnumFacing.NORTH);
        if (localDebug) {
            System.out.println("North: " + north);
        }

        // TODO сделать узлы для лестницы

        if (addPointCondition(south, targetPoint, maxDistance)) {
            if (localDebug)
                System.out.println("Add South");
            pathOptions[index++] = south;
        }

        if (addPointCondition(west, targetPoint, maxDistance)) {
            if (localDebug)
                System.out.println("Add West");
            pathOptions[index++] = west;
        }

        if (addPointCondition(east, targetPoint, maxDistance)) {
            if (localDebug)
                System.out.println("Add East");
            pathOptions[index++] = east;
        }

        if (addPointCondition(north, targetPoint, maxDistance)) {
            if (localDebug)
                System.out.println("Add North");
            pathOptions[index++] = north;
        }

//        boolean flagNorth = diagonalMovement || getPathPointFlag(north);
//        boolean flagSouth = diagonalMovement || getPathPointFlag(south);
//        boolean flagEast = diagonalMovement || getPathPointFlag(east);
//        boolean flagWest = diagonalMovement || getPathPointFlag(west);
        /*
        Не нужно двигаться по диагонали в режиме копания
         */
        boolean flagNorth = (diagonalMovement || getPathPointFlag(north)) && !isDigging();
        boolean flagSouth = (diagonalMovement || getPathPointFlag(south)) && !isDigging();
        boolean flagEast = (diagonalMovement || getPathPointFlag(east)) && !isDigging();
        boolean flagWest = (diagonalMovement || getPathPointFlag(west)) && !isDigging();

        double entityHalfWidth = this.getEntityData().getWidth() / 2.0D;

        if (flagNorth && flagWest) {
            ExtendedPathPoint northWest = this.getSafePoint(currentPoint.x - 1, currentPoint.y, currentPoint.z - 1, effectiveStepHeight, physicalGroundHeight, EnumFacing.NORTH);
            AxisAlignedBB aabb1 = new AxisAlignedBB(
                    currentPoint.x - 0.5 - entityHalfWidth + 0.5D,
                    currentPoint.y + 1.001D,
                    currentPoint.z - 0.5 - entityHalfWidth + 0.5D,
                    currentPoint.x - 0.5 + entityHalfWidth + 0.5D,
                    ((float) currentPoint.y + 1 + this.getEntityData().getHeight()),
                    currentPoint.z - 0.5 + entityHalfWidth + 0.5D
            );
            if (pathPointFlagCondition(northWest, aabb1, targetPoint, maxDistance)) {
                pathOptions[index++] = northWest;
            }
        }

        if (flagNorth && flagEast) {
            ExtendedPathPoint northEast = this.getSafePoint(currentPoint.x + 1, currentPoint.y, currentPoint.z - 1, effectiveStepHeight, physicalGroundHeight, EnumFacing.NORTH);
            AxisAlignedBB aabb1 = new AxisAlignedBB(
                    currentPoint.x + 0.5 - entityHalfWidth + 0.5D,
                    currentPoint.y + 1.001D,
                    currentPoint.z - 0.5 - entityHalfWidth + 0.5D,
                    currentPoint.x + 0.5 + entityHalfWidth + 0.5D,
                    ((float) currentPoint.y + 1 + this.getEntityData().getHeight()),
                    currentPoint.z - 0.5 + entityHalfWidth + 0.5D
            );
            if (pathPointFlagCondition(northEast, aabb1, targetPoint, maxDistance)) {
                pathOptions[index++] = northEast;
            }
        }

        if (flagSouth && flagWest) {
            ExtendedPathPoint southWest = this.getSafePoint(currentPoint.x - 1, currentPoint.y, currentPoint.z + 1, effectiveStepHeight, physicalGroundHeight, EnumFacing.SOUTH);
            AxisAlignedBB aabb1 = new AxisAlignedBB(
                    currentPoint.x - 0.5 - entityHalfWidth + 0.5D,
                    currentPoint.y + 1.001D,
                    currentPoint.z + 0.5 - entityHalfWidth + 0.5D,
                    currentPoint.x - 0.5 + entityHalfWidth + 0.5D,
                    ((float) currentPoint.y + 1 + this.getEntityData().getHeight()),
                    currentPoint.z + 0.5 + entityHalfWidth + 0.5D
            );
            if (pathPointFlagCondition(southWest, aabb1, targetPoint, maxDistance)) {
                pathOptions[index++] = southWest;
            }
        }

        if (flagSouth && flagEast) {
            ExtendedPathPoint southEast = this.getSafePoint(currentPoint.x + 1, currentPoint.y, currentPoint.z + 1, effectiveStepHeight, physicalGroundHeight, EnumFacing.SOUTH);
            AxisAlignedBB aabb1 = new AxisAlignedBB(
                    currentPoint.x + 0.5 - entityHalfWidth + 0.5D,
                    currentPoint.y + 1.001D,
                    currentPoint.z + 0.5 - entityHalfWidth + 0.5D,
                    currentPoint.x + 0.5 + entityHalfWidth + 0.5D,
                    ((float) currentPoint.y + 1 + this.getEntityData().getHeight()),
                    currentPoint.z + 0.5 + entityHalfWidth + 0.5D
            );
            if (pathPointFlagCondition(southEast, aabb1, targetPoint, maxDistance)) {
                pathOptions[index++] = southEast;
            }
        }

        if (this.isDigging()) {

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
                        // TODO multY - true or false?
//                        || stairPoint.distanceTo(targetPoint, true) >= maxDistance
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

        return index;
    }

    private static final int DIAGONAL_MOVEMENT_CONDITION_DISTANCE_MANHATTAN_THRESHOLD = 8; // TODO from config
    private boolean diagonalMovementCondition(ExtendedPathPoint currentPoint, ExtendedPathPoint targetPoint) {
        if (currentPoint == null || targetPoint == null)
            return false;
        return currentPoint.distanceManhattan(targetPoint) <= DIAGONAL_MOVEMENT_CONDITION_DISTANCE_MANHATTAN_THRESHOLD;
    }

    private boolean pathPointFlagCondition(
            final ExtendedPathPoint pathPoint, final AxisAlignedBB aabb,
            final ExtendedPathPoint targetPoint, final float maxDistance
    ) {
        return !this.getWorldData().collidesWithAnyBlock_Actual(aabb) && pathPoint != null && !pathPoint.visited && pathPoint.distanceTo(targetPoint) < maxDistance;
    }

    private boolean getPathPointFlag(ExtendedPathPoint point) {
        return point == null || point.nodeType == ExtendedPathNodeType.OPEN || point.costMalus != 0.0F;
    }

    private boolean addPointCondition(ExtendedPathPoint point, ExtendedPathPoint targetPoint, float maxDistance) {
//        return point != null && !point.visited && point.distanceTo(targetPoint) < maxDistance;
        /*
        Использую квадрат для предотвращения тяжёлого вызова Math.sqrt()
         */
        return point != null && !point.visited && point.squareDistanceToo(targetPoint) < Square.of(maxDistance);
//        // TODO temporary
//        // TODO remove debug
//        boolean c1 = point != null;
//        if (!c1)
//            return false;
//        boolean c2 = !point.visited;
//        boolean c3 = point.distanceTo(targetPoint) < maxDistance;
//        if (point != null) {
//            System.out.println("Point: " + point
//                    + " || c2? " + c2
//                    + " || c3? " + c3 + " (maxDistance: " + maxDistance // TODO use square distance
//                    + ", distance between: " + point.distanceTo(targetPoint) + ")"
//            );
//        }
//        return c1 && c2 && c3;
    }

    @Override
    public ExtendedPathPoint getSafePoint(
            int x, int y, int z,
            int stepHeight, double physicalGroundLevel,
            EnumFacing facing,
            // Для диагональных переходов нельзя менять Y - иначе будет слишком резкая траектория, и, скорее всего, лажа
            boolean diagonalMode
    ) {
        boolean localDebug = false;

        ExtendedPathPoint pathpoint = null;
        BlockPos newPos = new BlockPos(x, y, z);
        BlockPos groundLevelForNewPos = newPos.down();
        double physicalGroundLevelForNewPos = y- (1.0D - getBlockAccess()
                .getBlockState(groundLevelForNewPos)
                .getBoundingBox(getBlockAccess(), groundLevelForNewPos).maxY
        );

        if (physicalGroundLevelForNewPos - physicalGroundLevel > 1.125D) {
            if (localDebug) {
                System.out.println("Return null");
            }
            return null;

        } else {
            this.breakableFlag = false; // TODO поменять логику или оставить???
            ExtendedPathNodeType nodeTypeOfNewPos = this.getPathNodeType(this.getEntityData(), x, y, z);
            if (localDebug) {
                System.out.println("NodeType of new pos is: " + nodeTypeOfNewPos);
            }
            float newPosPriority = getPathPriority(this.getEntityData(), nodeTypeOfNewPos);
            double halfMobWidth = this.getEntityData().getWidth() / 2.0D;

            if (newPosPriority >= 0.0F) {
                pathpoint = this.openPoint(x, y, z);
                pathpoint.nodeType = nodeTypeOfNewPos;
                pathpoint.costMalus = Math.max(pathpoint.costMalus, newPosPriority);
                if (this.breakableFlag) { // TODO поменять логику или оставить???
//                    pathpoint.costMalus++;
                    pathpoint.increaseCostMalusForDigging();
                }
                if (localDebug) {
                    System.out.println("Use new XYZ for the PathPoint, so - it will be " + pathpoint);
                }
            }

            if (nodeTypeOfNewPos == ExtendedPathNodeType.WALKABLE) {
//            if (nodeTypeOfNewPos.isWalkable(diggingAllowed)) { // TODO использовать кастомную логику???


            } else {

                if (!diagonalMode // Не нужно шагать и вверх/вниз и по диагонали одновременно - слишком резкая траектория
                        && pathpoint == null && stepHeight > 0
                        && nodeTypeOfNewPos != ExtendedPathNodeType.FENCE && nodeTypeOfNewPos != ExtendedPathNodeType.TRAPDOOR
                ) {
                    /*
                    Если этот узел недоступен, значит, узел над ним может оказаться ступенькой, на которую можно взабраться
                     */
                    pathpoint = this.getSafePoint(x, y + 1, z, stepHeight - 1, physicalGroundLevel, facing);
                    if (localDebug) {
                        System.out.println("PathPoint after the 'getSafePoint()' method is: " + pathpoint);
                    }
                    if (pathpoint != null
                            && (pathpoint.nodeType == ExtendedPathNodeType.OPEN || pathpoint.nodeType == ExtendedPathNodeType.WALKABLE)
                            // TODO Что делает это условие? Неужели для широких мобов не нужно проверять коллизию?
                            //  Или, может быть, эта проверка подходит только для мобов не шире одного блока?
                            && this.getEntityData().getWidth() < 1.0F
                    ) {
                        double xShiftedAndCenter = (x - facing.getXOffset()) + 0.5D;
                        double zShiftedAndCenter = (z - facing.getZOffset()) + 0.5D;
                        AxisAlignedBB entityBoxOnShifted = new AxisAlignedBB(
                                xShiftedAndCenter - halfMobWidth, y + 0.001D, zShiftedAndCenter - halfMobWidth,
                                xShiftedAndCenter + halfMobWidth, ((float) y + this.getEntityData().getHeight()), zShiftedAndCenter + halfMobWidth
                        );
                        AxisAlignedBB newPosBlockBox = this.getBlockAccess().getBlockState(newPos).getBoundingBox(this.getBlockAccess(), newPos);
                        /*
                        Проверяем, может ли существо шагнуть на ступеньку с подъёмом вверх,
                        или ему не даст подпрыгнуть для подъёма препятствие выше.
                         */
                        AxisAlignedBB entityBoxOnShiftedIncludeBlockAbove = entityBoxOnShifted.expand(0.0D, newPosBlockBox.maxY - 0.002D, 0.0D);
                        if (this.getWorldData().collidesWithAnyBlock_Actual(entityBoxOnShiftedIncludeBlockAbove)) {
                            if (localDebug) {
                                System.out.println("A collision condition is passed, so - the PathPoint will be null");
                            }
                            pathpoint = null;
                        }
                    }
                }

                if (nodeTypeOfNewPos == ExtendedPathNodeType.OPEN) {
                    AxisAlignedBB entityBoxAtPos = new AxisAlignedBB(
                            x - halfMobWidth + 0.5D, y + 0.001D, z - halfMobWidth + 0.5D,
                            x + halfMobWidth + 0.5D, ((float) y + this.getEntityData().getHeight()), z + halfMobWidth + 0.5D
                    );
                    if (this.getWorldData().collidesWithAnyBlock_Actual(entityBoxAtPos)) {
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
                    if (this.getEntityData().getWidth() >= 1.0F) {
                        ExtendedPathNodeType nodeTypeBelow = this.getPathNodeType(this.getEntityData(), x, y - 1, z);
                        if (nodeTypeBelow == ExtendedPathNodeType.BLOCKED) {
                            pathpoint = this.openPoint(x, y, z);
                            pathpoint.nodeType = ExtendedPathNodeType.WALKABLE;
                            pathpoint.costMalus = Math.max(pathpoint.costMalus, newPosPriority);
                            if (this.breakableFlag) {
                                pathpoint.increaseCostMalusForDigging();
                            }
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
                            if (localDebug) {
                                System.out.println("The 'max fall height' condition is not passed, so - return null");
                            }
                            return null;
                        }

                        nodeTypeOfNewPos = this.getPathNodeType(this.getEntityData(), x, y, z);
                        newPosPriority = getPathPriority(this.getEntityData(), nodeTypeOfNewPos);

                        /*
                        Нашли любой допустимый узел кроме воздуха
                         */
                        if (nodeTypeOfNewPos != ExtendedPathNodeType.OPEN && newPosPriority >= 0.0F) {
                            pathpoint = this.openPoint(x, y, z);
                            pathpoint.nodeType = nodeTypeOfNewPos;
                            pathpoint.costMalus = Math.max(pathpoint.costMalus, newPosPriority);
                            if (this.breakableFlag) {
                                pathpoint.increaseCostMalusForDigging();
                            }
                            if (localDebug) {
                                System.out.println("NodeType of new pos condition is passed, so - increase 'cost malus' and use PathPoint: " + pathpoint);
                            }
                            break;
                        }

                        /*
                        Нашли недопустимый узел
                         */
                        if (newPosPriority < 0.0F) {
                            if (localDebug) {
                                System.out.println("Priority of new pos is too low, less than 0 (" + newPosPriority + "), so - return null");
                            }
                            return null;
                        }
                    }
                }
            }

            if (localDebug) {
                System.out.println("Return PathPoint " + pathpoint);
            }
            return pathpoint;
        }
    }

    @Override
    public float getPathPriority(EntityLivingDataProvider entityIn, ExtendedPathNodeType pathNodeType) {
        return EntityPathPriority.getPathPriority(entityIn, pathNodeType);
    }

    @Override
    public ExtendedPathPoint openPoint(int x, int y, int z) {
        int i = PathPoint.makeHash(x, y, z);
        ExtendedPathPoint pathpoint = this.pointMap.lookup(i);

        if (pathpoint == null)
        {
            pathpoint = new ExtendedPathPoint(x, y, z);
            this.pointMap.addKey(i, pathpoint);
        }

        return pathpoint;
    }


    /*
    Util
     */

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

        if (this.breakingConfig != null) {
            if (!this.breakingConfig.breakTileEntities && state.getBlock().hasTileEntity(state)) {
                /*
                Tile entity - это отдельная головная боль с отдельной логикой,
                разрушать их или нет - отдельное разрешение.
                 */
                return false;
            }

            if (!DiggingUtils.validBlockForDigging(
                    this.breakingConfig,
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
}