package com.purplerupter.bacchanalianmobs.sight.tracking;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.sight.main.EnumXRayMode;
import com.purplerupter.bacchanalianmobs.sight.tracking.network.ChangeHUDVisibilityPacket;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;

public class SightMessageSender {
    public static void sendXRayNotificationMessage(final EntityPlayer target, final EnumXRayTracking modeCached, final EnumXRayTracking modeExact) {
        if (target == null) {
            return;
        }

        // Отправить пакет только если состояние изменилось
        if (modeCached.isValid()) {
            ChangeHUDVisibilityPacket packet = new ChangeHUDVisibilityPacket(EnumXRayMode.CACHED.getByteValue(), modeCached.getVisibilityState());
            BacchanalianMobs.NETWORK.sendTo(packet, (EntityPlayerMP) target);
        }

        // Отправить пакет только если состояние изменилось
        if (modeExact.isValid()) {
            ChangeHUDVisibilityPacket packet = new ChangeHUDVisibilityPacket(EnumXRayMode.EXACT.getByteValue(), modeExact.getVisibilityState());
            BacchanalianMobs.NETWORK.sendTo(packet, (EntityPlayerMP) target);
        }
    }
}
