package com.purplerupter.bacchanalianmobs.dynamicdifficulty.event;

import com.purplerupter.bacchanalianmobs.dynamicdifficulty.DynamicDifficulty;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.utils.access.ChangeDifficultyPoints;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

import static com.purplerupter.bacchanalianmobs.aaalib.util.nbt.PlayerTag.getPersistent;

public class PlayerLoginEvent {
    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.player == null) return;
        if (!(event.player instanceof EntityPlayerMP)) return;
        NBTTagCompound persistentData = getPersistent(event.player);
        if (persistentData == null) return;

        if (!persistentData.hasKey(DynamicDifficulty.DIFFICULTY_POINTS_NBT_TAG)) {
            persistentData.setDouble(DynamicDifficulty.DIFFICULTY_POINTS_NBT_TAG, 0D);
        }

//        DynamicDifficulty.sendDifficultyPointsToClient((EntityPlayerMP) event.player);
        ChangeDifficultyPoints.syncOnClient(event.player);
    }
}
