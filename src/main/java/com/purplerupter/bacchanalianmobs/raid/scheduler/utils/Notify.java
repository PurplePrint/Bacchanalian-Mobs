package com.purplerupter.bacchanalianmobs.raid.scheduler.utils;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;

public class Notify {
    public static void notifyPlayerAboutRaidTonight(EntityPlayer player) {
        player.sendMessage(new TextComponentString("Raid is coming!"));
    }

//    public static void notifyPlayerAboutDelayedRaidByDimension(EntityPlayerMP player) {
//        player.sendMessage(new TextComponentString("Dimension is wrong, raid will be delayed"));
//    }

    public static void notifyPlayerAboutDelayedRaidByArea(EntityPlayer player) {
        player.sendMessage(new TextComponentString("You are too far from your spawn point, raid will be delayed"));
    }

    public static void notifyPlayerAboutDelayedRaidNextNight(EntityPlayer player) {
        player.sendMessage(new TextComponentTranslation("message.bacchanalianmobs.delayedRaidNextNight"));
    }

    public static void notifyPlayerThatAnchorsSafeTimeExpired(EntityPlayer player) {
        player.sendMessage(new TextComponentTranslation("message.bacchanalianmobs.travelersAnchorSafeTimeExpired"));
    }

    public static void unableToStartDelayedRaidCauseProfile(EntityPlayer player) {
        player.sendMessage(new TextComponentString("Unable to start delayed raid for you: you have no raid profile"));
    }
}
