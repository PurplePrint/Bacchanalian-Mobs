package com.purplerupter.bacchanalianmobs.innovationai.pathfinding.path;

import net.minecraft.pathfinding.PathPoint;

/**
 * Хранит кастомные данные, используемые в Инновационном Навигаторе.
 * Они сохраняются и передаются в объекте Path.
 * Это нужно, чтобы сохранить совместимость с чужим и ванильным кодом, который делает так:
 *      Path path = someCode();
 *      entity.getNavigator().setPath(path);
 */
public class PathAddDataImpl implements IPathAddData {

    @Override
    public PathPoint[] compat$getPathPoints() {
        // TODO
        return null;
    }
}