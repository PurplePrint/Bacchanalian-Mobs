package com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.oldimpl;

import it.unimi.dsi.fastutil.bytes.ByteOpenHashSet;

public class CellDangerProps {
    // TODO использовать именно этот способ хранения, или есть получше?
    private final ByteOpenHashSet dangerTypes = new ByteOpenHashSet();

    public boolean isSafe() {
//        return dangerTypes.contains(DangerType.NONE.getByteValue());
        return dangerTypes.isEmpty();
    }
}