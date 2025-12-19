package com.purplerupter.bacchanalianmobs.innovationai.pathfinding.path;

import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathPoint;

import javax.annotation.Nonnull;

public class PathContainer extends Path implements IAddDataStorage {

    @Nonnull
    private IPathAddData data;

    public PathContainer(@Nonnull IPathAddData data) {
        super(data.compat$getPathPoints());
        this.setData(data);
    }

    @Override
    public IPathAddData getData() {
        return this.data;
    }

    @Override
    public void setData(IPathAddData data) {
        this.data = data;
    }
}