package com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.newimpl.update;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.event.world.BlockEvent;

public class NavGridUpdater {
    public static final Int2ObjectOpenHashMap<LongOpenHashSet> dirtyBlocks = new Int2ObjectOpenHashMap<>();

    public static void processBlockEvent(BlockEvent event) {
        addPosToWaitingSet(event.getWorld().provider.getDimension(), event.getPos());
    }

    private static void addPosToWaitingSet(int dimensionID, BlockPos pos) {
        dirtyBlocks.computeIfAbsent(dimensionID, k -> new LongOpenHashSet()).add(pos.toLong());
    }
}