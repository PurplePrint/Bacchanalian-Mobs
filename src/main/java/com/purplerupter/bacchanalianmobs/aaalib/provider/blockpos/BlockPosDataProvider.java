package com.purplerupter.bacchanalianmobs.aaalib.provider.blockpos;

public interface BlockPosDataProvider {
    int xFromLong(long in);

    int yFromLong(long in);

    int zFromLong(long in);
}