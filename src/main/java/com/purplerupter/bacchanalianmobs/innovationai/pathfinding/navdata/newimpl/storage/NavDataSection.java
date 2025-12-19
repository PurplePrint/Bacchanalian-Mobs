package com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.newimpl.storage;

import com.purplerupter.bacchanalianmobs.aaalib.blockpos.AsyncBlockPosPool;
import com.purplerupter.bacchanalianmobs.aaalib.provider.world.EBSDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.world.WorldDataProvider;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BitArray;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public abstract class NavDataSection {
    @Nullable
    public static NavDataSection from(@Nonnull EBSDataProvider realSection, WorldDataProvider world) {
//        return new NavDataSection(realSection, world);
        PaletteNavDataSection section = new PaletteNavDataSection(realSection, world);
        if (section.isInvalid()) {
            return new LargeNavDataSection(section);
        } else {
            return section;
        }
    }

    /**
     * Вызывается, когда в процессе обновления данных нужно создать новую секцию
     * там где раньше был только воздух, а уже нет.
     */
    protected static NavDataSection createNew(EBSDataProvider realSection, WorldDataProvider world) {
        return new PaletteNavDataSection(realSection, world);
    }

    public abstract long[] getPalette();

    @Nullable // null для LargeNavDataSection
    public abstract BitArray getIndices();

    public abstract long[] getBitStorageWalkable();

    public abstract long[] getBitStorageOccupied();


    protected abstract void updatePalette(int linearIndex, long newDetailedData);


    protected static boolean isOccupied(IBlockState state) {
        return state.getMaterial().blocksMovement();
    }

    protected static boolean isWalkable(
            IBlockState state, IBlockState below,
            int x, int y, int z,
            AsyncBlockPosPool.AnotherPooledMutableBlockPos mutableBlockPos, IBlockAccess access
    ) {
        mutableBlockPos.setPos(x, y, z);
//        return (state.getMaterial().isReplaceable() || notFullCollision(state.getBoundingBox(access, mutableBlockPos)))
        return (state.getMaterial().isReplaceable() || notFullCollision(state, mutableBlockPos, access))
                && isOccupied(below);
    }

    // TODO переместить константу в другое место
    // TODO from config
    private static final float MINIMUM_MOB_SIZE = 0.2F;
    private static final float collisionThreshold = 1.0F - MINIMUM_MOB_SIZE;

    protected static boolean notFullCollision(IBlockState state, BlockPos pos, IBlockAccess access) {
        if (access instanceof World) {
            /*
            Простая проверка в начале
             */
            if (notFullCollision(state.getBoundingBox(access, pos))) {
                return true;
            }

            /*
            Получаем сложную (составную из нескольких) коллизию, чтобы правильно учитывать нестандартные блоки,
            такие как одиночный забор (проверено: обычная проверка не срабатывает).
             */
            // TODO Обратить внимание в случае лагов
            List<AxisAlignedBB> list = new ArrayList<>();
            state.addCollisionBoxToList((World) access, pos, new AxisAlignedBB(0, 0, 0, 1, 1, 1), list, null, false);
            for (AxisAlignedBB collision : list) {
                if (notFullCollision(collision)) {
                    return true;
                }
            }
            return false;

        } else {
            /*
            Не могу вызвать метод выше для IBlockAccess напрямую - сигнатура требует именно World.
            Если оно так, то даже "обманывать" может не получиться, если какой-то нестандартный блок
            рассчитан на это и использует специфические методы для World.
             */
            return notFullCollision(state.getBoundingBox(access, pos));
        }
    }

    protected static boolean notFullCollision(AxisAlignedBB collision) {
        return collision.maxX - collision.minX <= collisionThreshold
                || collision.maxY - collision.minY <= collisionThreshold
                || collision.maxZ - collision.minZ <= collisionThreshold;
    }

    protected static long pack(IBlockState state, WorldDataProvider world, boolean walkable, boolean occupied) {
        // TODO сделать код
        return 0L;
    }

    // TODO переместить в общие утилиты
    protected static int ceilLog2(int x) {
        return 32 - Integer.numberOfLeadingZeros(x - 1);
    }


//    public void calculateAndUpdateCell(
//            WorldDataProvider world, EBSDataProvider realSection,
//            AsyncBlockPosPool.AnotherPooledMutableBlockPos mutableBlockPos,
//            int localX, int localY, int localZ, int linearIndex
//    ) {
//        IBlockState newState = realSection.get_Actual(localX, localY, localZ);
//
//        boolean isWalkable = isWalkable(
//                newState, realSection.get_Actual(localX, localY - 1, localZ),
//                localX, localY, localZ,
//                mutableBlockPos, world
//        );
//
//        boolean isOccupied = isOccupied(newState);
//
//        long detailedData = pack(newState, world, isWalkable, isOccupied);
//
//        updateCellData(linearIndex, isWalkable, isOccupied, detailedData);
//    }

    protected abstract void updateCellData(int linearIndex, boolean walkable, boolean occupied, long detailedData);
}