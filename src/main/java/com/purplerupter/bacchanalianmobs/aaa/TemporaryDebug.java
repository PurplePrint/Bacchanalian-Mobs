package com.purplerupter.bacchanalianmobs.aaa;

import com.purplerupter.bacchanalianmobs.Tags;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobLord;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;

public class TemporaryDebug {
    public static void invalidCustomMobLord(final CustomMobLord customMobLord, final EntityLiving mob) {
        if (mob == null || mob.world == null || mob.world.isRemote || customMobLord == null) {
            return;
        }

        for (final EntityPlayer player : mob.world.playerEntities) {
            final String string = "[" + Tags.MOD_NAME + "] WARNING - Invalid "
                    + customMobLord.getClass().getSimpleName() + " data" +
                    " for entity " + mob.getClass().getSimpleName() + " (" + (new BlockPos(mob)).toString()
                    + ", " + processEntityKey(mob) + ")." +
                    " LordData is:" + processLordData(customMobLord);
            player.sendMessage(new TextComponentString(string));
        }
    }

    private static String processEntityKey(final EntityLiving mob) {
        final ResourceLocation resourceLocation = EntityList.getKey(mob);
        return resourceLocation != null ? resourceLocation.toString() : "null";
    }

    private static String processLordData(final CustomMobLord lordData) {
        String aaa = "[";
        aaa = aaa + "Level: " + lordData.level + separator();
        aaa = aaa + "Abilities: " + lordData.abilities + separator();
        aaa = aaa + "Buffs: " + lordData.buffs;
        aaa = aaa + "]";

        return aaa;
    }

    private static String separator() {
        return ", ";
    }
}