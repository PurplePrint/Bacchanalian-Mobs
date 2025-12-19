package com.purplerupter.bacchanalianmobs.pathfinding;

import com.purplerupter.bacchanalianmobs.aaalib.exec.AsyncCallIsPossible;
import com.purplerupter.bacchanalianmobs.aaalib.exec.IAsyncExecutor;
import com.purplerupter.bacchanalianmobs.aaalib.util.async.PathResultCallback;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.pathfinding.Path;
import net.minecraft.util.math.BlockPos;

import javax.annotation.Nullable;

public interface ICustomNavigator extends INavigator {

    /*
    Objects
     */
    IAsyncExecutor executor();

    ICustomPathFinder getCustomPathFinder();

    ICustomNodeProcessor getCustomNodeProcessor();

    @Nullable
    @Override
    ExtendedPath getCurrentPath();

    /*
    Async stuff
     */
    boolean isAsync();

    /*
    Overrides - custom interface
     */

    @Nullable
    @Override
    default ExtendedPath findPathToEntity(final Entity entityIn) {
        return findPathToEntity(entityIn, true, true);
    }

    @Nullable
    @Override
    ExtendedPath findPathToEntity(final Entity entityIn, final boolean updateTargetPosField, final boolean requestNewPath);

    @Nullable
    @Override
    ExtendedPath findPathToPos(BlockPos pos);

    @Nullable
    @Override
    ExtendedPath findPathToEntity$GetNew(
            final Entity entityIn, final BlockPos entityPos,
            final boolean updateTargetPosField
    );

    @Nullable
    @Override
    ExtendedPath findPathToPos$GetNew(BlockPos pos);

    @Nullable
    @AsyncCallIsPossible
    @Override
    ExtendedPath callPathFinder(final BlockPos pos, final float maxDistance);

    @Nullable
    @AsyncCallIsPossible
    @Override
    default ExtendedPath callPathFinder(final BlockPos pos) {
        return callPathFinder(pos, this.getPathSearchRange_Actual());
    }

//    /*
//    Сократить путь (срезать по диагонали)
//     */
//    void shortenPath(ExtendedPath path);

    /*
    Прокладка пути сквозь блоки (в режиме копания)
     */
    default void enableDiggingMode() { changeDiggingState(true); }
    default void disableDiggingMode() { changeDiggingState(false); }
    void changeDiggingState(final boolean state);
    boolean isDigging();

    void updatePathAfterDiggingPermission(); // Перестроить путь сразу же после разрешения на копание - чтобы моб не тупил

    ExtendedPath shortenPathAfterDigging(final ExtendedPath path);

    default ExtendedPath shortenPathAfterDigging(final Path path) {
        if (path instanceof ExtendedPath) {
            return shortenPathAfterDigging((ExtendedPath) path);
        } else {
            return shortenPathAfterDigging(ExtendedPath.from(path));
        }
    }


    /*
    Система Advanced Reaching (продвинутое достижение целей)
     */

    void callPathToEntity_ReachingNormal(
            final EntityLivingBase entityTarget,
            final PathResultCallback callback, final PathResultCallback callbackFallback
    );


    /*
    Работа с кэшем
     */

    Path getCachedPathWithoutNewCall(final Entity target);

    // TODO usage?
    Path getCachedPathWithoutNewCall(final BlockPos pos);
}