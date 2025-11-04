package com.purplerupter.bacchanalianmobs.dynamicdifficulty.utils.access;

import com.purplerupter.bacchanalianmobs.content.EffectsAll;
import com.purplerupter.bacchanalianmobs.content.effects.EffectApogee;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.DifficultyConfig;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.DynamicDifficulty;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.utils.access.message.PacketDifficultyAction;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.utils.access.message.PacketDifficultyPassive;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.NETWORK;
import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.dynamicdifficulty.utils.access.GetDifficultyPoints.getDifficultyPoints;
import static com.purplerupter.bacchanalianmobs.aaalib.util.nbt.PlayerTag.getPersistent;

public class ChangeDifficultyPoints {

//    public static final Map<String, Long> LAST_ACTION_TIME_FOR_PLAYER = new HashMap<>();

    public static void changeDifficultyPointsAction(EntityPlayer player, double amount) {
        updateOnClient(player, amount, DifficultySyncMode.ACTION);
    }

    public static void changeDifficultyPointsActionGlobal(EntityPlayer player, double amount) {
        updateOnClient(player, amount, DifficultySyncMode.GLOBAL_ACTION);
    }

    public static void changeDifficultyPointsPassive(EntityPlayer player, double amount) {
        updateOnClient(player, amount, DifficultySyncMode.PASSIVE);
    }

    public static void syncOnClient(EntityPlayer player) {
        updateOnClient(player, DifficultySyncMode.SYNC);
    }

    private static void updateOnClient(EntityPlayer player, DifficultySyncMode mode) {
        if (mode == DifficultySyncMode.SYNC) {
            updateOnClient(player, Double.MIN_VALUE, DifficultySyncMode.SYNC);
        }
    }

    private static void updateOnClient(EntityPlayer player, double amount, DifficultySyncMode mode) {
        if (player == null) return;
        if (!(player instanceof EntityPlayerMP)) return;
        NBTTagCompound persistentData = getPersistent(player);
        if (persistentData == null) return;

        double oldDifficultyPoints = getDifficultyPoints(player);
        if (debug) { System.out.println("Points before update: " + oldDifficultyPoints); }

        double change;
        if (amount != Double.MIN_VALUE) {
            if (oldDifficultyPoints + amount >= DifficultyConfig.difficultyPointsMaximum) {
                change = DifficultyConfig.difficultyPointsMaximum - oldDifficultyPoints;
            } else if (oldDifficultyPoints + amount <= 0D) {
                change = 0D;
            } else {
                change = amount;
            }
            if (debug) { System.out.println("Difficulty points will change by " + change); }

        } else {
            change = Double.MIN_VALUE;
        }

        double newDifficultyPoints;
        if (mode != DifficultySyncMode.SYNC && mode != DifficultySyncMode.DEFAULT) {
            newDifficultyPoints = oldDifficultyPoints + change;
            persistentData.setDouble(DynamicDifficulty.DIFFICULTY_POINTS_NBT_TAG, newDifficultyPoints);

            /**
             * The Apogee effect
             */
            if (oldDifficultyPoints + amount >= DifficultyConfig.difficultyPointsMaximum) {
                player.addPotionEffect(new PotionEffect(EffectsAll.effectApogee, EffectApogee.DURATION_DEFAULT));
            }

        } else {
            newDifficultyPoints = Double.MIN_VALUE;
        }

        switch (mode) {
            case PASSIVE:
                persistentData.setDouble(DynamicDifficulty.RECENT_PASSIVE_DIFFICULTY_CHANGE, change);
                NETWORK.sendTo(new PacketDifficultyPassive(newDifficultyPoints, oldDifficultyPoints), (EntityPlayerMP) player);
                break;

            case ACTION:
//                LAST_ACTION_TIME_FOR_PLAYER.put(player.getName(), player.world.getTotalWorldTime());
//                double recentActionPoints = persistentData.getDouble(DynamicDifficulty.RECENT_ACTIVE_DIFFICULTY_CHANGE);
//                recentActionPoints += change;
//                persistentData.setDouble(DynamicDifficulty.RECENT_ACTIVE_DIFFICULTY_CHANGE, recentActionPoints);
                NETWORK.sendTo(new PacketDifficultyAction(change), (EntityPlayerMP) player);
                break;

            case GLOBAL_ACTION:
                NETWORK.sendTo(new PacketDifficultyAction(change, true), (EntityPlayerMP) player);
                break;

            case SYNC:
                double recentChange = persistentData.getDouble(DynamicDifficulty.RECENT_PASSIVE_DIFFICULTY_CHANGE);
                NETWORK.sendTo(new PacketDifficultyPassive(
                        oldDifficultyPoints,
                        oldDifficultyPoints - recentChange
                ), (EntityPlayerMP) player);
                break;

            default:
                break;
        }
    }

    private enum DifficultySyncMode{
        DEFAULT,
        PASSIVE,
        ACTION,
        GLOBAL_ACTION,
        SYNC
    }
}
