package com.purplerupter.bacchanalianmobs.features.spider.web.etc.data;

import net.minecraft.util.math.BlockPos;

public class TempWebStorage {
    public final int lifeTime;
    public final long worldAge;
    public final BlockPos pos;

    public TempWebStorage(int lifeTime, long worldAge, BlockPos pos) {
        this.lifeTime = lifeTime;
        this.worldAge = worldAge;
        this.pos = pos;
    }
}
