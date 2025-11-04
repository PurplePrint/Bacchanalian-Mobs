package com.purplerupter.bacchanalianmobs.features.spider.web.etc;

import com.purplerupter.bacchanalianmobs.content.BlocksAll;
import com.purplerupter.bacchanalianmobs.features.spider.web.etc.content.TileEntityTimedWeb;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class AddTempWeb {
    public static void placeTempWeb(World world, BlockPos pos, int lifeTime) {
        world.setBlockState(pos, BlocksAll.TIMED_WEB.getDefaultState());
        TileEntity tile = world.getTileEntity(pos);
        if (tile instanceof TileEntityTimedWeb) {
            ((TileEntityTimedWeb) tile).setLifeTime(lifeTime);
            return;
        }
//        System.out.println("HUUUUUUUY");
    }
}
