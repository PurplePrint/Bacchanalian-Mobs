package com.purplerupter.bacchanalianmobs.sight.tracking;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.sight.main.EnumXRayMode;
import com.purplerupter.bacchanalianmobs.sight.main.SightTags;
import com.purplerupter.bacchanalianmobs.sight.tracking.network.ChangeHUDVisibilityPacket;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static com.purplerupter.bacchanalianmobs.aaalib.util.nbt.PlayerTag.getPersistent;

public class TrackXRayAttackers {

    private static final Map<UUID, Long> LAST_VISIBILITY_CACHED_UPDATE_TIME = new HashMap<>();
    private static final Map<UUID, Long> LAST_VISIBILITY_EXACT_UPDATE_TIME = new HashMap<>();
    private static final int MINIMUM_INTERVAL_BETWEEN_UPDATES = 1_000; // milliseconds
    private static final Map<UUID, Boolean> X_RAY_CACHED_VISIBILITY_STATE = new HashMap<>();
    private static final Map<UUID, Boolean> X_RAY_EXACT_VISIBILITY_STATE = new HashMap<>();

    public static void checkAttackersForPlayer(EntityPlayer player, EnumXRayMode xRayMode) {
        NBTTagCompound persistentData = getPersistent(player);
        NBTTagCompound tagList = null;
        if (xRayMode == EnumXRayMode.CACHED) {
            tagList = SightTags.getCachedAttackersList(persistentData);
        } else if (xRayMode == EnumXRayMode.EXACT) {
            tagList = SightTags.getExactAttackersList(persistentData);
        }
        checkAttackersForPlayer(player, tagList, xRayMode);
    }

    public static void checkAttackersForPlayer(final EntityPlayer player, final @Nullable NBTTagCompound tagList, final EnumXRayMode xRayMode) {
        checkAttackersForPlayer(player, tagList, xRayMode, true);
    }

    // Показать значок (продолжить показывать), если хотя бы один атакующий, и скрыть (продолжать скрывать), если нет ни одного
    public static void checkAttackersForPlayer(final EntityPlayer player, final @Nullable NBTTagCompound tagList, final EnumXRayMode xRayMode, final boolean optimization) {
        if (tagList == null) {
            return;
        }

        final boolean isEmpty = tagList.getKeySet().isEmpty();
//        boolean currentVisibilityState = getHUDVisibilityState(persistentData, xRayMode);
//        player.sendMessage(new TextComponentString("Is empty? " + isEmpty));

        if (optimization) {
            if (xRayMode == EnumXRayMode.CACHED) {
                final long lastTime = LAST_VISIBILITY_CACHED_UPDATE_TIME.computeIfAbsent(player.getUniqueID(), k -> 0L);
                if (lastTime != 0 && X_RAY_CACHED_VISIBILITY_STATE.containsKey(player.getUniqueID())) {
                    // Предотвратить слишком частую отправку пакетов на клиент, если их результат тот же что и был.
                    if (isEmpty == X_RAY_CACHED_VISIBILITY_STATE.get(player.getUniqueID())) {
                        if (System.currentTimeMillis() - lastTime < MINIMUM_INTERVAL_BETWEEN_UPDATES) {
                            return;
                        }
                    }
                }

            } else if (xRayMode == EnumXRayMode.EXACT) {
                final long lastTime = LAST_VISIBILITY_EXACT_UPDATE_TIME.computeIfAbsent(player.getUniqueID(), k -> 0L);
                if (lastTime != 0 && X_RAY_EXACT_VISIBILITY_STATE.containsKey(player.getUniqueID())) {
                    // Предотвратить слишком частую отправку пакетов на клиент, если их результат тот же что и был.
                    if (isEmpty == X_RAY_EXACT_VISIBILITY_STATE.get(player.getUniqueID())) {
                        if (System.currentTimeMillis() - lastTime < MINIMUM_INTERVAL_BETWEEN_UPDATES) {
                            return;
                        }
                    }
                }
            }
        }

        if (optimization) {
            LAST_VISIBILITY_CACHED_UPDATE_TIME.put(
                    player.getUniqueID(),
                    System.currentTimeMillis()
            );
        }
        X_RAY_CACHED_VISIBILITY_STATE.put(
                player.getUniqueID(),
                isEmpty
        );

        if (optimization) {
            LAST_VISIBILITY_EXACT_UPDATE_TIME.put(
                    player.getUniqueID(),
                    System.currentTimeMillis()
            );
        }
        X_RAY_EXACT_VISIBILITY_STATE.put(
                player.getUniqueID(),
                isEmpty
        );

        final NBTTagCompound persistentData = getPersistent(player);

//        if (isEmpty && currentVisibilityState) {
        if (isEmpty) {
            // Если список атакующих пуст, и значок видим, скрыть его
            ChangeHUDVisibilityPacket packet = new ChangeHUDVisibilityPacket(xRayMode.getByteValue(), false);
            BacchanalianMobs.NETWORK.sendTo(packet, (EntityPlayerMP) player);
            persistentData.setBoolean(SightTags.X_RAY_MODE_CACHED_HUD_STATE_TAG, false); // Обновляем состояние на сервере
//        } else if (!isEmpty && !currentVisibilityState) {
        } else if (!isEmpty) {
            // Если есть атакующие, и значок скрыт, показать его
            ChangeHUDVisibilityPacket packet = new ChangeHUDVisibilityPacket(xRayMode.getByteValue(), true);
            BacchanalianMobs.NETWORK.sendTo(packet, (EntityPlayerMP) player);
            persistentData.setBoolean(SightTags.X_RAY_MODE_CACHED_HUD_STATE_TAG, true); // Обновляем состояние на сервере
        }

//        StackTraceElement[] stack = Thread.currentThread().getStackTrace();
//        for (int i = 2; i < stack.length; i++) {
//            System.out.println(stack[i]);
//        }
    }

    public static boolean getHUDVisibilityState(NBTTagCompound persistentData, EnumXRayMode xRayMode) {
        if (xRayMode == EnumXRayMode.CACHED) {
            if (persistentData.hasKey(SightTags.X_RAY_MODE_CACHED_HUD_STATE_TAG)) {
                return persistentData.getBoolean(SightTags.X_RAY_MODE_CACHED_HUD_STATE_TAG);
            }

        } else if (xRayMode == EnumXRayMode.EXACT) {
            if (persistentData.hasKey(SightTags.X_RAY_MODE_EXACT_HUD_STATE_TAG)) {
                return persistentData.getBoolean(SightTags.X_RAY_MODE_EXACT_HUD_STATE_TAG);
            }
        }

        return false;
    }


    public static void removeAttackerFromPlayerList(final EntityPlayer player, final EntityLivingBase attacker, final EnumXRayMode xRayMode) {
        final NBTTagCompound persistent = getPersistent(player);
        final NBTTagCompound tagList;
        if (xRayMode == EnumXRayMode.CACHED) {
            tagList = SightTags.getCachedAttackersList(persistent);
        } else if (xRayMode == EnumXRayMode.EXACT) {
            tagList = SightTags.getExactAttackersList(persistent);
        } else {
            if (CommonConfig.debugCrashGame) {
                Crash.crashGame();
            }
            return;
        }

//        tagList.removeTag(String.valueOf(attacker.getEntityId()));
        tagList.removeTag(attacker.getUniqueID().toString());

//        StackTraceElement[] stack = Thread.currentThread().getStackTrace();
//        for (int i = 2; i < stack.length; i++) {
//            System.out.println(stack[i]);
//        }

        checkAttackersForPlayer(player, tagList, xRayMode);
    }
}
