package com.purplerupter.bacchanalianmobs.etc.events;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.EnumHand;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.dynamicdifficulty.passive.guns.multiplier.logic.AddDistanceToNBT.*;
import static com.purplerupter.bacchanalianmobs.aaalib.util.item.IsItemGun.isItemGun;

public class HandleEntityAttack {
    public static final byte recentEntitiesCount = 5;
//    private static float[] recentDistancesList = new float[recentEntitiesCount]; // TODO индивидуально для каждого игрока
//    private static float[] recentWidthList = new float[recentEntitiesCount]; // TODO индивидуально для каждого игрока
//    private static byte index = 0;
    private static Map<String, Byte> indexMap = new HashMap<>();
    private static Map<String, Boolean> cachedIndexStateMap = new HashMap<>();

    @SubscribeEvent
    public void onLivingAttack(LivingAttackEvent event) {

        Entity source = event.getSource().getTrueSource();
        Entity target = event.getEntity();
//        if (debug) { System.out.println(target); }
        if (source == null || target == null) {
//            if (debug) { System.out.println("Source is null or target is null. Cancel event handling."); }
            return;
        }

        // Techguns
        if (BacchanalianMobs.techgunsIntegration && CommonConfig.enableDifficultyModule) {
            if (source instanceof EntityPlayerMP) {
                EntityPlayerMP player = (EntityPlayerMP) source;

                // TODO Потенциальный баг: игрок атакует ближним оружием в левой руке, держа пистолет в правой руке
                if ( isItemGun(player.getHeldItem(EnumHand.MAIN_HAND)) || isItemGun(player.getHeldItem(EnumHand.OFF_HAND)) ) {
                    if (debug) { System.out.println("Player attack an entity with a gun."); }
                    String playerName = player.getName();
                    if (!cachedIndexStateMap.containsKey(playerName)) {
                        cachedIndexStateMap.put(playerName, false);
                    }

                    byte index = indexMap.getOrDefault(playerName, (byte) 0);
                    if (index == 0 && !cachedIndexStateMap.getOrDefault(playerName, false)) {
                        // Возможный случай: сервер перезагрузился, данные в ОЗУ очистились
                        index = getActualIndexForPlayer(player);
                        cachedIndexStateMap.put(playerName, true);
                    }

                    float[] recentDistancesList = getOrDefaultFloatArray(player, DISTANCES_TAG);
                    float distance = source.getDistance(target); // TODO как на счёт getDistanceSq()???
                    if (debug) { System.out.println("The attack distance is: " + distance); }
                    recentDistancesList[index] = distance;

                    float[] recentWidthList = getOrDefaultFloatArray(player, WIDTH_TAG);
                    float width = target.width;
                    if (debug) { System.out.println("The attacked entity width is: " + width); }
                    recentWidthList[index] = width;

                    index++;
                    if (index >= recentEntitiesCount) {
                        index = 0;
                    }
                    indexMap.put(playerName, index);

                    addDistanceAndWidthToNBT((EntityPlayerMP) source, recentDistancesList, recentWidthList);
                }
            } else {
//                if (source instanceof EntityPlayerSP) {
//                    if (debug) { System.out.println("EntityPlayerSP..."); }
//                }
            }
        }

    }
}