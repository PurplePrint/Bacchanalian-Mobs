package com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.oldimpl;

import com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.oldimpl.pack.BitFlagPackage;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

/**
 * Свойства клетки навигации.
 * Абстракция, предоставляющая ответы на вопросы, адресованные к блоку на XYZ.
 * Лучше обычного enum (как PathNodeType) - более гибко
 */
public interface ICellProps {

    /**
     * Расстояние между этой клеткой и клеткой над ней,
     * непосредственное количество пустых блоков "где можно стоять"
     */
    float ceilingHeight();

    /**
     * Реальные данные на всякий случай.
     */
    IBlockState getRealState();
    Block getRealBlock();

    default Material getMaterial() {
        return this.getRealState().getMaterial();
    }

    default AxisAlignedBB getHitbox(IBlockAccess access, BlockPos pos) {
        return this.getRealState().getBoundingBox(access, pos);
    }

    /**
     * Данные об опасности для этой клетки
     */
    CellDangerProps dangerProperties();


    /**
     * Можно ли пройти
     * Дополнительные состояния клетки возможны, даже если клетка проходима
     */
    @BitFlagPackage
    boolean isWalkable();


    /**
     * Полностью ли пустая
     * Не противоречит isWalkable() - если клетка завалена мусором, она не будет пустой, но будет проходимой
     */
    @BitFlagPackage
    boolean isEmpty();

    /**
     * В бездне нет опоры, чтобы ходить
     */
    @BitFlagPackage
    boolean isVoid();

    /**
     * Загромождена ли эта клетка
     * (хлам, препятствие)
     */
    @BitFlagPackage
    boolean isOccupied();

    /**
     * Заблокирована ли эта клетка
     * (скала, стена)
     */
    @BitFlagPackage
    boolean isBlocked();


    /**
     * Любая жидкость в любом состоянии
     */
    @BitFlagPackage
    boolean isAnyLiquid();

    /**
     * Стоит разделять жидкость на потоки и источники
     */
    @BitFlagPackage
    boolean isLiquidSource();

    @BitFlagPackage
    boolean isLiquidFlow();

    /**
     * Глубокий резервуар с жидкостью
     */
    @BitFlagPackage
    boolean isDeepLiquid();

    /**
     * Поверхность жидкости
     * TODO чёткие критерии определения поверхности
     */
    @BitFlagPackage
    boolean isLiquidSurface();


    @BitFlagPackage
    boolean isDoor();

    @BitFlagPackage
    boolean isDoorOpen();

    /**
     * Есть или нет на двери "замок", мешающий открывать её нежеланным посетителям
     */
    @BitFlagPackage
    boolean isPossibleToOpenDoor();
}