//package com.purplerupter.bacchanalianmobs.etc.utils;
//
//import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
//import net.minecraft.entity.player.EntityPlayer;
//import net.minecraft.nbt.NBTTagCompound;
//import net.minecraft.util.math.BlockPos;
//
//import static com.purpleprint.betterplayerrespawn.BetterPlayerRespawn.SPAWN_CHOICE_NBT_TAG_NAME;
//import static com.purpleprint.betterplayerrespawn.utils.SpawnPosUtils.getBlockPosFromNBT;
//
//public class GetPlayerSpawnPos {
//    public static BlockPos getPlayerSpawnPos(EntityPlayer player) {
//        if (!player.world.isRemote) {
//            if (BacchanalianMobs.betterPlayerRespawnIntegration) {
//
//                // TODO почему бы просто не использовать getBedLocation, если мод автоматически меняет точку респавна на blockpos из тега???
//                NBTTagCompound persistentData = player.getEntityData().getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
//                return getBlockPosFromNBT(persistentData, SPAWN_CHOICE_NBT_TAG_NAME);
//
//            } else {
//                // vanilla bed
//                return player.getBedLocation();
//            }
//        }
//    }
//}
