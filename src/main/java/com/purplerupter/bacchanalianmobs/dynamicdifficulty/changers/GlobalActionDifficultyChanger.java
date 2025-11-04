package com.purplerupter.bacchanalianmobs.dynamicdifficulty.changers;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.MESSAGE_PREFIX;
import static com.purplerupter.bacchanalianmobs.dynamicdifficulty.utils.access.ChangeDifficultyPoints.changeDifficultyPointsActionGlobal;

public class GlobalActionDifficultyChanger {

    private static final String prefix = MESSAGE_PREFIX + "difficultyChangeMessage_";

    // Game Stages
    public static void changePlayerPointsByGlobal(EntityPlayerMP player, double amount, String stageName, boolean lost) {
//        player.sendMessage(new TextComponentString("first method: " + amount + " points"));
        changePlayerPointsByGlobal(player, amount, stageName, lost, false); // TODO remove
    }
    public static void changePlayerPointsByGlobal(EntityPlayerMP player, double amount, String stageName, boolean lost, boolean spoiler) {
//        player.sendMessage(new TextComponentString("second method: " + amount + " points")); // TODO remove
        String message;
        if (!spoiler) {
            if (!lost) {
                message = prefix + "gs1";
            } else {
                message = prefix + "gs2";
            }
//            player.sendMessage(new TextComponentString(CustomTextManager.getText(message, amount, stageName)));
            player.sendMessage(new TextComponentTranslation(message, amount, stageName));
        } else {
            if (!lost) {
                message = prefix + "gs_spoiler1";
            } else {
                message = prefix + "gs_spoiler2";
            }
//            player.sendMessage(new TextComponentString(CustomTextManager.getText(message, amount)));
            player.sendMessage(new TextComponentTranslation(message, amount));
        }

        changeDifficultyPointsActionGlobal(player, amount);
    }

    // SRP evolution phases
    public static void changePlayerPointsByGlobal(EntityPlayerMP player, double amount, byte phase, byte previousPhase) {
        if (previousPhase > phase) {
//            player.sendMessage(new TextComponentString(CustomTextManager.getText("srp2", amount, phase, previousPhase)));
            player.sendMessage(new TextComponentTranslation(prefix + "srp2", amount, phase, previousPhase));
            changeDifficultyPointsActionGlobal(player, amount);
        } else {
//            player.sendMessage(new TextComponentString(CustomTextManager.getText("srp1", amount, phase)));
            player.sendMessage(new TextComponentTranslation(prefix + "srp1", amount, phase));
            changeDifficultyPointsActionGlobal(player, amount);
        }
    }

    // Sleep through night
    public static void changePlayerPointsByGlobal(EntityPlayerMP player, double amount, int sleepNumber, double amountForNextSleep, boolean shouldShowNextSleep) {
        changeDifficultyPointsActionGlobal(player, amount);
        if (shouldShowNextSleep) {
//            player.sendMessage(new TextComponentString(CustomTextManager.getText("sleep1", sleepNumber, amount, amountForNextSleep)));
            player.sendMessage(new TextComponentTranslation(prefix + "sleep1", sleepNumber, amount, amountForNextSleep));
        } else {
//            player.sendMessage(new TextComponentString(CustomTextManager.getText("sleep2", sleepNumber, amount)));
            player.sendMessage(new TextComponentTranslation(prefix + "sleep2", sleepNumber, amount));
        }
    }
}