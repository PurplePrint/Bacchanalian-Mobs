package com.purplerupter.bacchanalianmobs.pathfinding;

import com.purplerupter.bacchanalianmobs.aaalib.exec.AsyncCallIsPossible;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.world.WorldDataProvider;
import net.minecraft.entity.Entity;
import net.minecraft.pathfinding.Path;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockAccess;

import javax.annotation.Nullable;

/**
 * Базовый интерфейс, универсальный и для ванильных PathNavigate, и для моей по-настоящему продвинутой версии.
 * Применяется через миксин к ванильным классам, наследуется изначально в моих.
 * Унифицирует работу: Вместо уникальных методов для каждого класса - методы едины за счёт интерфейса.
 */
public interface INavigator {

    /*
    Objects
     */

    @AsyncCallIsPossible
    EntityLivingDataProvider getEntityData();

    @AsyncCallIsPossible
    WorldDataProvider getWorldData();

    @AsyncCallIsPossible
    default IBlockAccess getBlockAccess() {
        return this.getWorldData();
    }

    @Nullable
    @AsyncCallIsPossible
    Path getCurrentPath();


    /*
    Path finding
     */

    // Предназначен для вызова "извне" навигатора, на замену дефолтного метода.
    @Nullable
    Path findPathToEntity(Entity entityIn);

    // Предназначен для вызова "извне" навигатора, на замену дефолтного метода.
    @Nullable
    Path findPathToPos(BlockPos pos);

    // Предназначен для вызова "извне" навигатора, на замену дефолтного метода.
    boolean tryMoveToEntity(Entity entityIn, double speed);

//    default boolean tryMoveToPos(BlockPos pos, double speed) {
//        return this.tryMoveToPos(pos.getX(), pos.getY(), pos.getZ(), speed);
//    }
    // Предназначен для вызова "извне" навигатора, на замену дефолтного метода.
    boolean tryMoveToPos(BlockPos pos, double speed);

    // Предназначен для работы "снаружи" (с другим кодом):
    // заменяет стандартный метод setPath(), добавляет дополнительную логику.
    boolean setPathTo(@Nullable Path pathIn, double speed);


    /*
    Utils
     */

    // Предназначен для работы "внутри" навигатора.
    // Непосредственно запись объекта пути в поле.
    @AsyncCallIsPossible
    void writePathToField(Path path);

    // Чтение поля this.pathSearchRange.
    // Кастомный метод, чтобы добавить замок синхронизации, если потребуется.
    @AsyncCallIsPossible
    float getPathSearchRange_Actual();

    @AsyncCallIsPossible
    boolean canNavigate_Actual();


    /*
    Проверка, есть ли прямой путь без поворотов между двумя точками
     */

    @AsyncCallIsPossible
    default boolean isDirectPathBetweenPoints_Actual(final Vec3d posVec31, final Vec3d posVec32) {
        int sizeX = this.getEntityWidth();
        int sizeY = this.getEntityHeight();
        return isDirectPathBetweenPoints_Actual(posVec31, posVec32, sizeX, sizeY, sizeX);
    }

    @AsyncCallIsPossible
    default boolean isDirectPathBetweenPoints_Actual(
            final Vec3d posVec31, final Vec3d posVec32,
            int sizeX, final int sizeY, int sizeZ
    ) {
        return isDirectPathBetweenPoints_Actual(posVec31, posVec32, sizeX, sizeY, sizeZ, true);
    }

    @AsyncCallIsPossible
    boolean isDirectPathBetweenPoints_Actual(
            final Vec3d posVec31, final Vec3d posVec32,
            int sizeX, final int sizeY, int sizeZ,
            boolean directPathIfTooClose
    );


    /*
    Проверка, можно ли вообще пройти между двумя точками.
    То есть - можно ли построить хоть какой-то валидный путь.
    Не путать с методом выше, 'isDirectPathBetweenPoints()', - он проверяет ПРЯМУЮ ЛИНИЮ, а не доступность как таковую.
     */

    default int getEntityWidth() {
        return MathHelper.ceil(this.getEntityData().getWidth());
    }

    default int getEntityHeight() {
        return MathHelper.ceil(this.getEntityData().getHeight());
    }

//    boolean isValidPathFromPointToEntity(final Entity target, final Vec3d finishPointVector);
    default boolean isValidPathFromPointToEntity(final Entity target, final Vec3d pointToCheck) {
        return isValidPathFromPointToPoint(target.getPositionVector(), pointToCheck);
    }
    // TODO
//    default boolean isDirectPathFromPointToEntity(final Entity target, final Vec3d finishPointVector) {
//
//    }

    boolean isValidPathFromPointToPoint(final Vec3d target, final Vec3d pointToCheck);








    /*
    Deprecated
    // TODO remove deprecated
     */

    @Deprecated
    default IPathFinder getCustomPathFinder() {
        return null;
    }

    @Deprecated
    default INodeProcessor getCustomNodeProcessor() {
        return null;
    }

    @Deprecated
    @Nullable
    @AsyncCallIsPossible
    default BlockPos getTargetPos() {
        return null;
    }

    // Запись нового BlockPos в поле this.targetPos
    @AsyncCallIsPossible
    @Deprecated
    default void updateTargetPos(BlockPos newTargetPos) {
        return;
    }

    @Deprecated
    @Nullable
    @AsyncCallIsPossible
//    Path findPathToEntity(final Entity entityIn, final boolean updateTargetPosField, final boolean requestNewPath);
    default Path findPathToEntity(final Entity entityIn, final boolean updateTargetPosField, final boolean requestNewPath) {
        return null;
    }

    @Deprecated
    @Nullable
    @AsyncCallIsPossible
//    Path findPathToEntity$GetNew(
    default Path findPathToEntity$GetNew(
            final Entity entityIn, final BlockPos entityPos,
            final boolean updateTargetPosField
    ) {
        return null;
    }

    @Deprecated
    @Nullable
//    Path findPathToPos$GetNew(BlockPos pos);
    default Path findPathToPos$GetNew(BlockPos pos) {
        return null;
    }

    @Deprecated
    @Nullable
    @AsyncCallIsPossible
//    Path callPathFinder(final BlockPos pos, final float maxDistance);
    default Path callPathFinder(final BlockPos pos, final float maxDistance) {
        return null;
    }

    @Deprecated
    @Nullable
    @AsyncCallIsPossible
    default Path callPathFinder(final BlockPos pos) {
        return callPathFinder(pos, this.getPathSearchRange_Actual());
    }

    @Deprecated
    default boolean tryMoveToPos(int x, int y, int z, double speed) {
        return false;
    }


    /*
    Сократить путь (срезать по диагонали)
     */
    @AsyncCallIsPossible
    @Deprecated
    default void shortenPath(Path path) {
        return;
    }
}