package com.purplerupter.bacchanalianmobs.etc.mixinetc;

import net.darkhax.gamestages.GameStageHelper;
import net.minecraft.entity.player.EntityPlayer;

import java.util.Collection;

public class GameStagesForEarlyMixin {
    public static Collection<String> getPlayerStages(final EntityPlayer player) {
        try {
            return GameStageHelper.getPlayerData(player).getStages();

        } catch (Exception e) {
            return null;
        }
    }
}