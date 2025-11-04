package com.purplerupter.bacchanalianmobs.sight.tracking.event;

import com.purplerupter.bacchanalianmobs.sight.main.EnumXRayMode;
import com.purplerupter.bacchanalianmobs.sight.main.SightTags;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.EnumDifficulty;
import net.minecraftforge.event.DifficultyChangeEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.purplerupter.bacchanalianmobs.aaalib.util.nbt.PlayerTag.getPersistent;
import static com.purplerupter.bacchanalianmobs.sight.tracking.TrackXRayAttackers.checkAttackersForPlayer;

public class DifficultyChange {
    // TODO предполагается, что все мобы с X-Ray - враждебные, и смена сложности на мирную очистит список всех атакующих мобов в любом случае
    @SubscribeEvent(priority = EventPriority.LOW) // TODO priority
    public void onDifficultyChanged(DifficultyChangeEvent event) {
        if (event.getDifficulty() == EnumDifficulty.PEACEFUL) {
            try {
                for (final EntityPlayer player : FMLCommonHandler.instance().getMinecraftServerInstance().getPlayerList().getPlayers()) {
                    final NBTTagCompound persistentData = getPersistent(player);

                    final NBTTagCompound attackersExact = SightTags.getExactAttackersList(persistentData);
                    for (final String key : attackersExact.getKeySet()) {
                        attackersExact.removeTag(key);
                    }
                    /*
                    Отключить оптимизацию (сокращение отправки сетевых пакетов) для изменений, вызванных сменой сложности.
                    Иначе - видимость значков не переключается.
                    Отладка показала, что сообщения, отправляемые из этой подписки,
                    отправляются два раза вместо одного - возможно, это и есть причина.
                     */
                    checkAttackersForPlayer(player, attackersExact, EnumXRayMode.EXACT, false);

                    final NBTTagCompound attackersCached = SightTags.getCachedAttackersList(persistentData);
                    for (final String key : attackersCached.getKeySet()) {
                        attackersCached.removeTag(key);
                    }
                    checkAttackersForPlayer(player, attackersCached, EnumXRayMode.CACHED, false);
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
