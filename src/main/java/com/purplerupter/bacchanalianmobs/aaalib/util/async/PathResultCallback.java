package com.purplerupter.bacchanalianmobs.aaalib.util.async;

import net.minecraft.pathfinding.Path;

import javax.annotation.Nullable;

public interface PathResultCallback {
    void onPathReady(final @Nullable Path path);
}