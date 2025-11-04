package com.purplerupter.bacchanalianmobs.pathfinding.old2;

import com.google.common.collect.Sets;
import com.purplerupter.bacchanalianmobs.aaalib.blockpos.AsyncBlockPosPool;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.world.WorldImitation;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingDataProvider;
import com.purplerupter.bacchanalianmobs.breakblocks.util.DiggingUtils;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobBreaking;
import com.purplerupter.bacchanalianmobs.pathfinding.EntityPathPriority;
import com.purplerupter.bacchanalianmobs.pathfinding.ExtendedPathNodeType;
import com.purplerupter.bacchanalianmobs.pathfinding.ExtendedPathPoint;
import com.purplerupter.bacchanalianmobs.pathfinding.newattempt.PurpleNavigateGround;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.block.*;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.pathfinding.WalkNodeProcessor;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.Set;

public class CustomWalkNodeProcessor extends WalkNodeProcessor {
    private EntityLivingDataProvider entity;

//    protected final IntHashMap<ExtendedPathPoint> pointMap = new IntHashMap<>();
    protected final Int2ObjectOpenHashMap<ExtendedPathPoint> pointMap = new Int2ObjectOpenHashMap<>();

    @Nullable
    public final CustomMobBreaking breaking;

    private boolean diggingEnabled = false;
    private boolean diggingAlwaysEnabled = false;
    private boolean diggingStateCached = false; // TODO redundant?

    private boolean asyncMode = false;
    private final WorldImitation worldImitation;
//    private final CachedEntityData cachedEntity;
//    private final EntityLivingDataProvider cachedEntity; // TODO редундант, удалить

    private final short hashIndex;

    public EntityLivingDataProvider getEntity() {
        return this.entity;
    }

    public CustomWalkNodeProcessor(
            final PurpleNavigateGround navigateGround,
            @Nullable final CustomMobBreaking breakingConfig,
//            final CachedEntityData cachedEntity, final WorldImitation worldImitation
            final EntityLivingDataProvider entityData, final WorldImitation worldImitation
    ) {
        this(navigateGround, breakingConfig, false, entityData, worldImitation);
    }

    public CustomWalkNodeProcessor(
            final PurpleNavigateGround navigateGround,
            @Nullable final CustomMobBreaking breakingConfig, final boolean diggingAlwaysEnabled,
//            final CachedEntityData cachedEntity, final WorldImitation worldImitation
            final EntityLivingDataProvider entityData, final WorldImitation worldImitation
    ) {
        this.breaking = breakingConfig;
        this.diggingAlwaysEnabled = diggingAlwaysEnabled;
        this.worldImitation = worldImitation;
//        this.cachedEntity = entityData;
        this.entity = entityData;
//        if (this.entity != null) {
//            // TODO remove debug
//            System.out.println("Constructor. Entity position XYZ: " + this.entity.getPosX() + ", " + this.entity.getPosY() + ", " + this.entity.getPosZ());
//        }

        this.hashIndex = navigateGround.getNodeProcessorIndex();
    }


    public final boolean async() {
        return this.asyncMode;
    }

    private final IBlockAccess getBlockAccess() {
        if (async()) {
            return this.worldImitation;
        } else {
            return this.blockaccess;
        }
    }

    /**
     * Варианты (опции), в каком направлении двигаться дальше.
     */
    public int findPathOptions(
            final ExtendedPathPoint[] pathOptions,
            final ExtendedPathPoint currentPoint, final ExtendedPathPoint targetPoint, final float maxDistance
    ) {

//        // TODO remove debug
//        if (this.isDiggingAllowed()) {
//            System.out.println("Digging allowed!");
//        }

        int index = 0;
        final int stepHeight;
        // Получить PathNodeType для узла на 1 блок выше, и на основе его проходимости - разрешить или запретить прыжок
        final ExtendedPathNodeType nodeTypeAbove = this.getPathNodeOrDiggingNode_01(this.entity, currentPoint.x, currentPoint.y + 1, currentPoint.z);

        if (getPathPriority(this.entity, nodeTypeAbove) >= 0.0F) {
            stepHeight = MathHelper.floor(Math.max(1.0F, this.entity.getStepHeight()));
        } else {
            stepHeight = 0;
        }

        final BlockPos groundLevelForCurrent = (new BlockPos(currentPoint.x, currentPoint.y, currentPoint.z)).down();
        final double physicalGroundHeight = currentPoint.y - (1.0D - getBlockAccess().getBlockState(groundLevelForCurrent).getBoundingBox(getBlockAccess(), groundLevelForCurrent).maxY);

        /*
        Сначала код получает все узлы вокруг - как обычные, так и доступные только в режиме копания.
        Потом, при наличии незанятых направлений, будут выбраны именно они
         */
        final ExtendedPathPoint[] allOptions = new ExtendedPathPoint[pathOptions.length];

        // TODO учитывать так же смещение +- 1 по оси Y для всех 4 основных сторон

        final ExtendedPathPoint south = this.getSafePoint(currentPoint.x, currentPoint.y, currentPoint.z + 1, stepHeight, physicalGroundHeight, EnumFacing.SOUTH, targetPoint);
        final ExtendedPathPoint west = this.getSafePoint(currentPoint.x - 1, currentPoint.y, currentPoint.z, stepHeight, physicalGroundHeight, EnumFacing.WEST, targetPoint);
        final ExtendedPathPoint east = this.getSafePoint(currentPoint.x + 1, currentPoint.y, currentPoint.z, stepHeight, physicalGroundHeight, EnumFacing.EAST, targetPoint);
        final ExtendedPathPoint north = this.getSafePoint(currentPoint.x, currentPoint.y, currentPoint.z - 1, stepHeight, physicalGroundHeight, EnumFacing.NORTH, targetPoint);

        if (south != null && !south.visited && south.distanceTo(targetPoint) < maxDistance) {
//            pathOptions[index++] = south;
            allOptions[index++] = south;
        }

        if (west != null && !west.visited && west.distanceTo(targetPoint) < maxDistance) {
            allOptions[index++] = west;
        }

        if (east != null && !east.visited && east.distanceTo(targetPoint) < maxDistance) {
            allOptions[index++] = east;
        }

        if (north != null && !north.visited && north.distanceTo(targetPoint) < maxDistance) {
            allOptions[index++] = north;
        }

        if (isDiggingAllowed()) {
            // TODO учитывать так же смещение +- 1 по оси Y для всех 4 основных сторон
            final ExtendedPathPoint southUp = this.getSafePoint(currentPoint.x, currentPoint.y + 1, currentPoint.z + 1, stepHeight, physicalGroundHeight, EnumFacing.SOUTH, targetPoint);
            final ExtendedPathPoint southDown = this.getSafePoint(currentPoint.x, currentPoint.y - 1, currentPoint.z + 1, stepHeight, physicalGroundHeight, EnumFacing.SOUTH, targetPoint);
            final ExtendedPathPoint westUp = this.getSafePoint(currentPoint.x - 1, currentPoint.y + 1, currentPoint.z, stepHeight, physicalGroundHeight, EnumFacing.WEST, targetPoint);
            final ExtendedPathPoint westDown = this.getSafePoint(currentPoint.x - 1, currentPoint.y - 1, currentPoint.z, stepHeight, physicalGroundHeight, EnumFacing.WEST, targetPoint);
            final ExtendedPathPoint eastUp = this.getSafePoint(currentPoint.x + 1, currentPoint.y + 1, currentPoint.z, stepHeight, physicalGroundHeight, EnumFacing.EAST, targetPoint);
            final ExtendedPathPoint eastDown = this.getSafePoint(currentPoint.x + 1, currentPoint.y - 1, currentPoint.z, stepHeight, physicalGroundHeight, EnumFacing.EAST, targetPoint);
            final ExtendedPathPoint northUp = this.getSafePoint(currentPoint.x, currentPoint.y + 1, currentPoint.z - 1, stepHeight, physicalGroundHeight, EnumFacing.NORTH, targetPoint);
            final ExtendedPathPoint northDown = this.getSafePoint(currentPoint.x, currentPoint.y - 1, currentPoint.z - 1, stepHeight, physicalGroundHeight, EnumFacing.NORTH, targetPoint);
        }

        /*
        Чтобы существо могло пройти по диагонали, обе стороны для диагонали должны быть проходимыми
         */
        // TODO кастомная проверка costMalus (возможно)
        boolean flagNorth = north == null || north.nodeType == ExtendedPathNodeType.OPEN || north.costMalus != 0.0F;
        boolean flagSouth = south == null || south.nodeType == ExtendedPathNodeType.OPEN || south.costMalus != 0.0F;
        boolean flagEast = east == null || east.nodeType == ExtendedPathNodeType.OPEN || east.costMalus != 0.0F;
        boolean flagWest = west == null || west.nodeType == ExtendedPathNodeType.OPEN || west.costMalus != 0.0F;

        if (flagNorth && flagWest) {
            final ExtendedPathPoint northWest = this.getSafePoint(currentPoint.x - 1, currentPoint.y, currentPoint.z - 1, stepHeight, physicalGroundHeight, EnumFacing.NORTH, targetPoint);
            if (northWest != null && !northWest.visited && northWest.distanceTo(targetPoint) < maxDistance) {
//                pathOptions[index++] = northWest;
                allOptions[index++] = northWest;
            }
        }

        if (flagNorth && flagEast) {
            final ExtendedPathPoint northEast = this.getSafePoint(currentPoint.x + 1, currentPoint.y, currentPoint.z - 1, stepHeight, physicalGroundHeight, EnumFacing.NORTH, targetPoint);
            if (northEast != null && !northEast.visited && northEast.distanceTo(targetPoint) < maxDistance) {
                allOptions[index++] = northEast;
            }
        }

        if (flagSouth && flagWest) {
            final ExtendedPathPoint southWest = this.getSafePoint(currentPoint.x - 1, currentPoint.y, currentPoint.z + 1, stepHeight, physicalGroundHeight, EnumFacing.SOUTH, targetPoint);
            if (southWest != null && !southWest.visited && southWest.distanceTo(targetPoint) < maxDistance) {
                allOptions[index++] = southWest;
            }
        }

        if (flagSouth && flagEast) {
            final ExtendedPathPoint southEast = this.getSafePoint(currentPoint.x + 1, currentPoint.y, currentPoint.z + 1, stepHeight, physicalGroundHeight, EnumFacing.SOUTH, targetPoint);
            if (southEast != null && !southEast.visited && southEast.distanceTo(targetPoint) < maxDistance) {
                allOptions[index++] = southEast;
            }
        }

        if (isDiggingAllowed()) {

            int trustedOptionsCount = 0;

            for (int index2 = 0; index2 < allOptions.length; index2++) {
                final @Nullable ExtendedPathPoint untrustedOption = allOptions[index2];
                if (untrustedOption == null)
                    continue;
                if (untrustedOption.nodeType.getEfficientNodeType().isWalkable(false)) {
                    pathOptions[trustedOptionsCount++] = untrustedOption;
                }
            }

            // fallback
            if (trustedOptionsCount == 0) {
                for (int index2 = 0; index2 < allOptions.length; index2++) {
                    final @Nullable ExtendedPathPoint fallbackOption = allOptions[index2];
                    if (fallbackOption == null)
                        continue;
                    pathOptions[trustedOptionsCount++] = fallbackOption;
                }
            }

            index = trustedOptionsCount;

        } else {

            System.arraycopy(allOptions, 0, pathOptions, 0, allOptions.length);
        }

        return index;
    }

    @Nullable
    private ExtendedPathPoint getSafePoint(
            final int x, int y, final int z, final int stepHeight, final double physicalGroundLevel, final EnumFacing facing, final ExtendedPathPoint targetPoint
    ) {
        // TODO убрать логику, меняющую Y у искомой точки: это не работает для копания, так что уже другая логика в findPathOptions() меняет Y.

        ExtendedPathPoint pathpoint = null;
        BlockPos newPos = new BlockPos(x, y, z); // TODO pool and GC
        BlockPos groundLevelForNewPos = newPos.down();
        double physicalGroundLevelForNewPos = y - (1.0D - getBlockAccess().getBlockState(groundLevelForNewPos).getBoundingBox(getBlockAccess(), groundLevelForNewPos).maxY);

        if (physicalGroundLevelForNewPos - physicalGroundLevel > 1.125D) {
            return null;
        }

        final boolean diggingAllowed = isDiggingAllowed();

        ExtendedPathNodeType nodeTypeOfNewPos = this.getPathNodeOrDiggingNode_01(this.entity, diggingAllowed, x, y, z);

        float newPosPriority = getPathPriority(this.entity, nodeTypeOfNewPos);
        final double halfMobWidth = this.entity.getWidth() / 2.0D;

        if (newPosPriority >= 0.0F) {
            pathpoint = this.openPointAAA(x, y, z);
            pathpoint.nodeType = nodeTypeOfNewPos;
            pathpoint.costMalus = Math.max(pathpoint.costMalus, newPosPriority);
        }

        if (nodeTypeOfNewPos.isDiggingSafe() || nodeTypeOfNewPos.isDiggingDanger()) {
//            final int firstShiftAboveOrBelow = this.entity.posY - targetPoint.y <= 0
//                    ? 1
//                    : -1;
//
//            final ExtendedPathNodeType nodeTypeOfFirstShiftY = this.getPathNodeOrDiggingNode_01(this.entity, diggingAllowed, x, y + firstShiftAboveOrBelow, z);
//            final float priorityFirstShitY = getPathPriority(this.entity, nodeTypeOfFirstShiftY);
//
//            final ExtendedPathNodeType nodeTypeOfSecondShiftY = this.getPathNodeOrDiggingNode_01(this.entity, diggingAllowed, x, y - firstShiftAboveOrBelow, z);
//            final float prioritySecondShiftY = getPathPriority(this.entity, nodeTypeOfSecondShiftY);

            final ExtendedPathNodeType nodeTypeAbove = this.getPathNodeOrDiggingNode_01(this.entity, diggingAllowed, x, y + 1, z);
            final float priorityOfAbove = getPathPriority(this.entity, nodeTypeAbove);

            if (priorityOfAbove >= 0.0F && nodeTypeAbove != ExtendedPathNodeType.OPEN
                    && (priorityOfAbove < newPosPriority || newPosPriority < 0.0F)) {

                pathpoint = this.openPoint(x, y, z);
                pathpoint.nodeType = nodeTypeAbove;
                pathpoint.costMalus = Math.max(pathpoint.costMalus, priorityOfAbove);
                return pathpoint;
            }
        }

        if (nodeTypeOfNewPos.isWalkable(diggingAllowed)) {
            return pathpoint;

        } else {
            if (pathpoint == null && stepHeight > 0 && nodeTypeOfNewPos != ExtendedPathNodeType.FENCE && nodeTypeOfNewPos != ExtendedPathNodeType.TRAPDOOR) {
                pathpoint = this.getSafePoint(x, y + 1, z, stepHeight - 1, physicalGroundLevel, facing, targetPoint); // Здесь
                // происходит диагональный подъём с прыжком вверх.
                // Процессор пытается найти узел для блока выше, если блок на старом уровне Y это земля.
                // TODO

                if (pathpoint != null
                        && (pathpoint.nodeType == ExtendedPathNodeType.OPEN || pathpoint.nodeType == ExtendedPathNodeType.WALKABLE)
//                        && this.entity.width < 1.0F // TODO Что делает это условие? Неужели для широких мобов не нужно проверять коллизию?
                ) {
                    double d2 = (double)(x - facing.getXOffset()) + 0.5D;
                    double d3 = (double)(z - facing.getZOffset()) + 0.5D;
                    final AxisAlignedBB entityAABB = new AxisAlignedBB(
                            d2 - halfMobWidth, (double)y + 0.001D, d3 - halfMobWidth,
                            d2 + halfMobWidth, (y + this.entity.getHeight()), d3 + halfMobWidth
                    );
                    final AxisAlignedBB newPosBlockAABB = getBlockAccess().getBlockState(newPos).getBoundingBox(getBlockAccess(), newPos);
                    final AxisAlignedBB processedEntityAABB = entityAABB.expand(0.0D, newPosBlockAABB.maxY - 0.002D, 0.0D);

//                    if (this.entity.world.collidesWithAnyBlock(processedEntityAABB)) {
                    if (this.entity.getWorldDataProvider().collidesWithAnyBlock_Actual(processedEntityAABB)) {
                        // Прыжок возможен только если проход достаточно большой для хитбокса моба
                        pathpoint = null;
                    }
                }
            }

            if (nodeTypeOfNewPos == ExtendedPathNodeType.OPEN) {

                final AxisAlignedBB entityAABB = new AxisAlignedBB(
                        (double)x - halfMobWidth + 0.5D, (double)y + 0.001D, (double)z - halfMobWidth + 0.5D,
                        (double)x + halfMobWidth + 0.5D, (double)((float)y + this.entity.getHeight()), (double)z + halfMobWidth + 0.5D
                );

//                if (this.entity.world.collidesWithAnyBlock(entityAABB)) {
                if (this.entity.getWorldDataProvider().collidesWithAnyBlock_Actual(entityAABB)) {
                    return null;
                }

                /**
                 * Широкие мобы могут нависать над краем узкой платформы - формально находиться в воздухе,
                 * но номинально - ходить и иметь опору. Эта проверка исправляет данную проблему.
                 */
                // TODO проверить и убедиться
                if (this.entity.getWidth() >= 1.0F) {
//                    final ExtendedPathNodeType pathnodetype1 = this.getPathNodeType(this.entity, x, y - 1, z);
                    final ExtendedPathNodeType pathnodetype1 = nodeTypeOfNewPos = this.getPathNodeOrDiggingNode_01(
//                            this.entity, diggingAllowed, pathpoint, x, y - 1, z
//                            this.entity, diggingAllowed, capsule, x, y - 1, z // тодо пул и GC
                            this.entity, diggingAllowed, x, y - 1, z // тодо пул и GC
                    );

                    if (pathnodetype1 == ExtendedPathNodeType.BLOCKED) {
                        pathpoint = this.openPointAAA(x, y, z);
                        pathpoint.nodeType = ExtendedPathNodeType.WALKABLE;
                        pathpoint.costMalus = Math.max(pathpoint.costMalus, newPosPriority);
                        return pathpoint;
                    }
                }

                int i = 0;

                while (y > 0 && nodeTypeOfNewPos == ExtendedPathNodeType.OPEN) {
                    // Здесь происходит падение вниз (в т.ч. падение на 1 блок - диагональный спуск)
                    // TODO
                    --y;

                    if (i++ >= this.entity.getMaxFallHeight()) {
                        return null;
                    }

//                    nodeTypeOfNewPos = this.getPathNodeType(this.entity, x, y, z);
//                    nodeTypeOfNewPos = this.getPathNodeOrDiggingNode_01(this.entity, diggingAllowed, pathpoint, x, y, z);
                    nodeTypeOfNewPos = this.getPathNodeOrDiggingNode_01(this.entity, diggingAllowed, x, y, z);
//                    nodeTypeOfNewPos = this.getPathNodeOrDiggingNode_01(this.entity, diggingAllowed, capsule, x, y, z); // тодо пул и GC
                    newPosPriority = getPathPriority(this.entity, nodeTypeOfNewPos);

                    if (nodeTypeOfNewPos != ExtendedPathNodeType.OPEN && newPosPriority >= 0.0F) {
                        pathpoint = this.openPointAAA(x, y, z);
                        pathpoint.nodeType = nodeTypeOfNewPos;
                        pathpoint.costMalus = Math.max(pathpoint.costMalus, newPosPriority);
                        break;
                    }

                    if (newPosPriority < 0.0F) {
                        return null;
                    }
                }
            }

            return pathpoint;
        }
    }

    /**
     * (Скоропостижный вывод)
     * Основной метод для получения PathNodeType
     */
    public ExtendedPathNodeType getPathNodeTypeAAA(
            final IBlockAccess blockaccessIn, final int x, final int y, final int z, final EntityLivingDataProvider entitylivingIn,
            int xSize, int ySize, int zSize, boolean canBreakDoorsIn, boolean canEnterDoorsIn
    ) {
        final EnumSet<ExtendedPathNodeType> enumset = EnumSet.noneOf(ExtendedPathNodeType.class); // Множество PathNodeType
        // для всех блоков, занимаемых объёмом (хитбоксом) существа
        ExtendedPathNodeType pathnodetype = ExtendedPathNodeType.BLOCKED;
//        double d0 = entitylivingIn.width / 2.0D;
        final BlockPos blockpos = new BlockPos(entitylivingIn.getPosX(), entitylivingIn.getPosY(), entitylivingIn.getPosZ());
        this.currentEntity = entitylivingIn.getActualEntity(); // TODO Потенциально небезопасно, если используется в многопотоке!
        pathnodetype = this.getPathNodeType(false,
                0F, false, null, null, null, null, null,
                blockaccessIn, x, y, z, xSize, ySize, zSize, canBreakDoorsIn, canEnterDoorsIn, enumset, pathnodetype, blockpos
        );

        this.currentEntity = null;

        if (enumset.contains(ExtendedPathNodeType.FENCE)) {
            // Препядствие - в приоритете над остальными PathNodeType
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
                if (candidate.isImpassable(getPathPriority(entitylivingIn, candidate), isDiggingAllowed())) {
                    // Непроходимые секции - в приоритете над остальными PathNodeType
                    return candidate;
                }

                if (getPathPriority(entitylivingIn, candidate) >= getPathPriority(entitylivingIn, bestNearby)) {
                    // Поиск блока с самым лучшим приоритетом из всех
                    bestNearby = candidate;
                }

                alreadyProcessedTypes.add(candidate);
            }

            if (pathnodetype == ExtendedPathNodeType.OPEN && getPathPriority(entitylivingIn, bestNearby) == 0.0F) {
                // Если моб находится в воздухе, но рядом с ним есть проходимые блоки - считать как воздух.
                // По логике: "Если сухопутный моб находится в воздухе, он всё равно не в состоянии двигаться"
                return ExtendedPathNodeType.OPEN;

            } else {
                return bestNearby;
            }
        }
    }

    /**
     * Получает PathNodeType для всех блоков, занимаемых объёмом (хитбоксом) существа. Дополнительная логика для дверей.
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

                    if (pathnodetype == ExtendedPathNodeType.DOOR_WOOD_CLOSED && canOpenDoorsIn && canEnterDoorsIn) {
                        pathnodetype = ExtendedPathNodeType.WALKABLE;
                    }

                    if (pathnodetype == ExtendedPathNodeType.DOOR_OPEN && !canEnterDoorsIn) {
                        pathnodetype = ExtendedPathNodeType.BLOCKED;
                    }

                    if (pathnodetype == ExtendedPathNodeType.RAIL && !(blockAccess.getBlockState(entityBlockPos).getBlock() instanceof BlockRailBase) && !(blockAccess.getBlockState(entityBlockPos.down()).getBlock() instanceof BlockRailBase)) {
                        pathnodetype = ExtendedPathNodeType.FENCE;
                    }

                    if (i == 0 && j == 0 && k == 0) {
                        // Устанавливает настоящий PathNodeType для блока, с которого и начался перебор (центр моба, смещение равно нулю на всех осях)
                        current = pathnodetype;
                    }

                    types.add(pathnodetype);
                }
            }
        }

        return current;
    }

    private ExtendedPathNodeType getPathNodeType(final EntityLivingDataProvider entitylivingIn, final BlockPos pos) {
        return this.getPathNodeType(entitylivingIn, pos.getX(), pos.getY(), pos.getZ());
    }

    /**
     * Просто сокращенная версия метода, чтобы не писать каждый раз множество аргументов
     */
    private ExtendedPathNodeType getPathNodeType(EntityLivingDataProvider entitylivingIn, int x, int y, int z) {
//        return this.getPathNodeTypeAAA(this.blockaccess, x, y, z, entitylivingIn, this.entitySizeX, this.entitySizeY, this.entitySizeZ, this.getCanOpenDoors(), this.getCanEnterDoors());
        return this.getPathNodeTypeAAA(getBlockAccess(), x, y, z, entitylivingIn, this.entitySizeX, this.entitySizeY, this.entitySizeZ, this.getCanOpenDoors(), this.getCanEnterDoors());
    }

    private ExtendedPathNodeType getPathNodeOrDiggingNode_01(final EntityLivingDataProvider entityLiving, final int x, final int y, final int z) {
        return getPathNodeOrDiggingNode_01(entityLiving, this.isDiggingAllowed(), x, y, z);
    }

    private ExtendedPathNodeType getPathNodeOrDiggingNode_01(
            final EntityLivingDataProvider entityLiving,
            final boolean diggingEnabled,
            final int x, final int y, final int z
    ) {
        if (diggingEnabled) {
            return getDiggingNodeType(entityLiving, x, y, z);
        } else {
            return getPathNodeType(entityLiving, x, y, z);
        }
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
//        PathNodeType pathnodetype = this.getExtendedPathNodeTypeRaw(blockaccessIn, x, y, z);
        ExtendedPathNodeType pathnodetype = this.getExtendedPathNodeTypeRaw(blockaccessIn, x, y, z);

        if (diggingMode) {
            if (pathnodetype.isBarrier()) {

                // TODO переделать если потребуется (я думаю да)
//                if (capsule != null) {
//                    capsule.setType(pathnodetype);
//                }
//                return ExtendedPathNodeType.getDiggingNodeType(timeToDestroy, hasTool);
                final ExtendedPathNodeType type = ExtendedPathNodeType.getDiggingNodeType(timeToDestroy, hasTool);
                type.setNormalNodeType(pathnodetype);
                return type;

            }
        }

        if (pathnodetype == ExtendedPathNodeType.OPEN && y >= 1) {
            /*
            Получить блок под узлом (уровень земли). Если на этом блоке можно стоять - узел считается проходимым
             */
            final Block block = blockaccessIn.getBlockState(new BlockPos(x, y - 1, z)).getBlock();
            final ExtendedPathNodeType pathnodetypeBelow = this.getExtendedPathNodeTypeRaw(blockaccessIn, x, y - 1, z);
            pathnodetype = pathnodetypeBelow != ExtendedPathNodeType.WALKABLE && pathnodetypeBelow != ExtendedPathNodeType.OPEN
                    && pathnodetypeBelow != ExtendedPathNodeType.WATER && pathnodetypeBelow != ExtendedPathNodeType.LAVA
                    ? ExtendedPathNodeType.WALKABLE
                    : ExtendedPathNodeType.OPEN;

            if (pathnodetypeBelow == ExtendedPathNodeType.DAMAGE_FIRE || block == Blocks.MAGMA) {
                pathnodetype = ExtendedPathNodeType.DAMAGE_FIRE;
            }

            if (pathnodetypeBelow == ExtendedPathNodeType.DAMAGE_CACTUS) {
                pathnodetype = ExtendedPathNodeType.DAMAGE_CACTUS;
            }

            if (pathnodetypeBelow == ExtendedPathNodeType.DAMAGE_OTHER)
                pathnodetype = ExtendedPathNodeType.DAMAGE_OTHER;
        }

        pathnodetype = this.checkNeighborBlocksAAA(blockaccessIn, x, y, z, pathnodetype);
        return pathnodetype;
    }

    /**
     * По аналогии с оригинальным методом: это - перегрузка подставляющая параметры, чтобы не писать вручную
     */
    private ExtendedPathNodeType getDiggingNodeType(final EntityLivingDataProvider entityIn, final int x, final int y, final int z) {
        return this.getDiggingNodeType(getBlockAccess(), x, y, z, entityIn, provideCachedEntity(), this.entitySizeX, this.entitySizeY, this.entitySizeZ, this.canOpenDoors, this.canEnterDoors);
    }

    @Nullable
    private EntityLivingDataProvider provideCachedEntity() {
//        return async() ? this.cachedEntity : null;
        return this.entity; // Может быть null если не асинхронный режим
    }

    private ExtendedPathNodeType getDiggingNodeType(
            final IBlockAccess blockaccessIn, final int x, final int y, final int z,
//            final EntityLivingDataProvider entitylivingIn, final @Nullable CachedEntityData cachedEntity,
            final EntityLivingDataProvider entitylivingIn, final @Nullable EntityLivingDataProvider cachedEntity,
            final int xSize, final int ySize, final int zSize,
            final boolean canBreakDoorsIn, final boolean canEnterDoorsIn) {

        if (this.breaking == null) {
            // TODO add debug
            Crash.crashGame();
            return ExtendedPathNodeType.BLOCKED;
        }

        // Определить все необходимые данные:
        //  Можно ли копать вообще, Есть ли подходящий инструмент в руке, Какая скорость добычи

//        final BlockPos diggablePos = new BlockPos(x, y, z); // слишком много вызовов 'new BlockPos()' - нагружает GC
        final AsyncBlockPosPool.AnotherPooledMutableBlockPos mutableDiggablePos = AsyncBlockPosPool.retain(x, y, z);
        final IBlockState blockStateAtPos = blockaccessIn.getBlockState(mutableDiggablePos);
        final Block blockAtPos = blockStateAtPos.getBlock();

        // TODO брать CachedEntityBaseData из аргументов
        // Ложное предупреждение об NPE: с 'async() == true)', поле 'this.cachedEntity' всегда будет действительным
//        final ItemStack heldItem = async() ? cachedEntity.mainHandStack : entitylivingIn.getHeldItemMainhand();
        final ItemStack heldItem = null; // TODO temporary
//        final ItemStack offhandItem = async() ? cachedEntity.offHandStack : entitylivingIn.getHeldItemOffhand();
        final ItemStack offhandItem = null; // TODO temporary

        final @Nullable String requiredTool = blockAtPos.getHarvestTool(blockStateAtPos); // Инструмент, наиболее быстро добывающий этот блок
        final int harvestLevel = blockAtPos.getHarvestLevel(blockStateAtPos);
//        final boolean hasEffectiveTool = !requiresTool
//                || DiggingUtils.hasEffectiveTool(heldItem, offhandItem, harvestLevel, blockAtPos, blockStateAtPos);
        final boolean hasEffectiveTool = DiggingUtils.hasEffectiveTool(heldItem, offhandItem, harvestLevel, blockAtPos, blockStateAtPos);

        final boolean validBlockForDigging = DiggingUtils.validBlockForDigging(this.breaking, hasEffectiveTool, blockStateAtPos);
        if (!validBlockForDigging) {
            // fallback
            return this.getPathNodeTypeAAA(blockaccessIn, x, y, z, entitylivingIn, xSize, ySize, zSize, canBreakDoorsIn, canEnterDoorsIn);
        }

        final boolean requiresTool = DiggingUtils.isToolRequiredForBlock(requiredTool);
        // Время, в течении которого моб сломает блок. Нужно для определения приоритета этого узла
        final float timeToDestroy = DiggingUtils.getTimeToDestroy(
                this.breaking, blockStateAtPos, requiresTool, hasEffectiveTool, heldItem, offhandItem
        );


        /*
        Код ниже получает PathNodeType для центрального блока в хитбоксе моба,
        и так же проверяет все блоки, занимаемые хитбоксом моба, и проверяет: не блокирует ли движение хотя бы один из них;
        не находится ли моб в воздухе (не может двигаться)
         */
        final EnumSet<ExtendedPathNodeType> enumset = EnumSet.noneOf(ExtendedPathNodeType.class); // Множество PathNodeType
        // для всех блоков, занимаемых объёмом (хитбоксом) существа
        ExtendedPathNodeType pathnodetype = ExtendedPathNodeType.BLOCKED;
//        double d0 = entitylivingIn.width / 2.0D;
        final BlockPos blockpos = new BlockPos(entitylivingIn.getPosX(), entity.getPosY(), entity.getPosZ());
        this.currentEntity = entitylivingIn.getActualEntity(); // TODO Потенциально небезопасно, если используется в многопотоке!
        pathnodetype = this.getPathNodeType(true,
                timeToDestroy, hasEffectiveTool, blockStateAtPos, blockAtPos, mutableDiggablePos, heldItem, offhandItem,
//                capsule, // TODO пул и GC
                blockaccessIn, x, y, z, xSize, ySize, zSize, canBreakDoorsIn, canEnterDoorsIn, enumset, pathnodetype, blockpos
        );
        this.currentEntity = null;

        AsyncBlockPosPool.release(mutableDiggablePos);

        ExtendedPathNodeType bestNearby = ExtendedPathNodeType.BLOCKED;

        // Оптимизация: не выполнять код для одинаковых PathNodeType
        final EnumSet<ExtendedPathNodeType> alreadyProcessedTypes = EnumSet.noneOf(ExtendedPathNodeType.class);

        for (final ExtendedPathNodeType candidate : enumset) {
            if (alreadyProcessedTypes.contains(candidate)) {
                continue;
            }

            if (candidate.isImpassable(getPathPriority(entitylivingIn, candidate), true)) {
                // Если в хитбоксе моба есть хотя бы один непроходимый узел - значит движение невозможно.
                return candidate;
            }

            if (getPathPriority(entitylivingIn, candidate) >= getPathPriority(entitylivingIn, bestNearby)) {
                // Поиск блока с самым лучшим приоритетом из всех
                bestNearby = candidate;
            }

            alreadyProcessedTypes.add(candidate);
        }

        if (pathnodetype == ExtendedPathNodeType.OPEN && getPathPriority(entitylivingIn, bestNearby) == 0.0F) {
            // Если моб находится в воздухе, но рядом с ним есть проходимые блоки - считать как воздух.
            // По логике: "Если сухопутный моб находится в воздухе, он всё равно не в состоянии двигаться"
            return ExtendedPathNodeType.OPEN;

        } else {
            return bestNearby;
        }

    }

    /**
     * Проверяет соседние от узла блоки. Если соседний блок наносит урон - узел считается опасным.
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

    /**
     * Непосредственное (сырое) получение PathNodeType для конкретной позиции X, Y, Z.
     * "Сырое" ещё и потому, что метод не возвращает 'WALKABLE' - только непосредственное состояние блока,
     * которое может быть (а может - и нет) интерпретировано в дальнейшем как "проходимый узел".
     */
    protected ExtendedPathNodeType getExtendedPathNodeTypeRaw(final IBlockAccess blockAccess, final int x, final int y, final int z)
    {
        final BlockPos blockpos = new BlockPos(x, y, z);
        final IBlockState iblockstate = blockAccess.getBlockState(blockpos);
        final Block block = iblockstate.getBlock();
        final Material material = iblockstate.getMaterial();

        /*
        Этот метод может быть переопределён в `Block` разработчиками модов. Аргументы в вызове - могут быть использованы.
         */
//        PathNodeType type = block.getAiPathNodeType(iblockstate, blockAccess, blockpos, this.currentEntity);
        // TODO метод небезопасный для многопотока (зависит от сторонних разработчиков модов)
        final ExtendedPathNodeType type = ExtendedPathNodeType.getAiPathNodeType(block, iblockstate, blockAccess, blockpos, this.currentEntity);
        if (type != null)
            return type;

        if (material == Material.AIR) {
            return ExtendedPathNodeType.OPEN;

        } else if (block != Blocks.TRAPDOOR && block != Blocks.IRON_TRAPDOOR && block != Blocks.WATERLILY) {
            if (block == Blocks.FIRE) {
                return ExtendedPathNodeType.DAMAGE_FIRE;
            } else if (block == Blocks.CACTUS) {
                return ExtendedPathNodeType.DAMAGE_CACTUS;

            } else if (block instanceof BlockDoor && material == Material.WOOD && !(iblockstate.getValue(BlockDoor.OPEN)).booleanValue()) {
                return ExtendedPathNodeType.DOOR_WOOD_CLOSED;
            } else if (block instanceof BlockDoor && material == Material.IRON && !(iblockstate.getValue(BlockDoor.OPEN)).booleanValue()) {
                return ExtendedPathNodeType.DOOR_IRON_CLOSED;
            } else if (block instanceof BlockDoor && (iblockstate.getValue(BlockDoor.OPEN)).booleanValue()) {
                return ExtendedPathNodeType.DOOR_OPEN;

            } else if (block instanceof BlockRailBase) {
                return ExtendedPathNodeType.RAIL;

            } else if (!(block instanceof BlockFence) && !(block instanceof BlockWall) && (!(block instanceof BlockFenceGate) || (iblockstate.getValue(BlockFenceGate.OPEN)).booleanValue())) {
                if (material == Material.WATER) {
                    return ExtendedPathNodeType.WATER;
                } else if (material == Material.LAVA) {
                    return ExtendedPathNodeType.LAVA;

                } else {
                    return block.isPassable(blockAccess, blockpos)
                            ? ExtendedPathNodeType.OPEN
                            : ExtendedPathNodeType.BLOCKED;
                }

            } else {
                return ExtendedPathNodeType.FENCE;
            }

        } else {
            return ExtendedPathNodeType.TRAPDOOR;
        }
    }

    public boolean isDiggingAllowed() {
        return getDiggingState();
    }

//    private void updateDiggingState() {
//        if (this.diggingStateCached != getDiggingState()) {
//            this.diggingStateCached = !this.diggingStateCached;
//        }
//    }

    private boolean getDiggingState() {
        // TODO remove debug
//        if (true) {
////            return true;
//            return false;
//        }
        return this.diggingEnabled || this.diggingAlwaysEnabled;
    }

    public void enableDigging() {
        this.changeDiggingState(true);
    }

    public void changeDiggingState(final boolean state) {
        this.diggingEnabled = state;
    }

    public void changeDiggingPermission(final boolean permission) {
        // TODO применение?
    }

    public static float getPathPriority(final EntityLivingDataProvider entityIn, final ExtendedPathNodeType pathNodeType) {
        return EntityPathPriority.getPathPriority(entityIn, pathNodeType);
    }

    public static void setPathPriority(final EntityLivingDataProvider entityIn, final ExtendedPathNodeType pathNodeType, final float newPriority) {
        EntityPathPriority.setPathPriority(entityIn, pathNodeType, newPriority);
    }

    /**
     * Получать PathPoint или взять из кэша
     */
    protected ExtendedPathPoint openPointAAA(final int x, final int y, final int z)
    {
        int i = ExtendedPathPoint.makeHash(x, y, z);
        ExtendedPathPoint pathpoint = this.pointMap.get(i);

        if (pathpoint == null)
        {
            pathpoint = new ExtendedPathPoint(x, y, z);
            this.pointMap.put(i, pathpoint);
        }

        return pathpoint;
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

    public ExtendedPathPoint getPathPointToCoords(final double x, final double y, final double z) {
        return this.openPoint(MathHelper.floor(x), MathHelper.floor(y), MathHelper.floor(z));
    }

    protected ExtendedPathPoint openPoint(final int x, final int y, final int z) {
        int i = ExtendedPathPoint.makeHash(x, y, z);
        ExtendedPathPoint pathpoint = this.pointMap.get(i);

        if (pathpoint == null) {
            pathpoint = new ExtendedPathPoint(x, y, z);
            this.pointMap.put(i, pathpoint);
        }

        return pathpoint;
    }

    public void init(final IBlockAccess sourceIn, final EntityLivingDataProvider mob) {
        this.blockaccess = sourceIn;
//        if (this.entity != null) {
//            // TODO remove debug
//            System.out.println("'init' method (before). Entity position XYZ: " + this.entity.getPosX() + ", " + this.entity.getPosY() + ", " + this.entity.getPosZ());
//        }
        this.entity = mob;
//        if (this.entity != null) {
//            // TODO remove debug
//            System.out.println("'init' method (after). Entity position XYZ: " + this.entity.getPosX() + ", " + this.entity.getPosY() + ", " + this.entity.getPosZ());
//        }
        this.pointMap.clear();
        this.entitySizeX = MathHelper.floor(mob.getWidth() + 1.0F);
        this.entitySizeY = MathHelper.floor(mob.getHeight() + 1.0F);
        this.entitySizeZ = MathHelper.floor(mob.getWidth() + 1.0F);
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
    private void postProcess_super() {
        this.blockaccess = null;
        this.entity = null;
    }


    @Override
    public int hashCode() {
        return this.hashIndex;
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj)
            return true;
        if (!(obj instanceof CustomWalkNodeProcessor))
            return false;

        final CustomWalkNodeProcessor that = (CustomWalkNodeProcessor) obj;
        return this.getEntity().getEntityID() == that.getEntity().getEntityID(); // TODO костыль (но этот метод и не будет никогда вызван)
    }
}