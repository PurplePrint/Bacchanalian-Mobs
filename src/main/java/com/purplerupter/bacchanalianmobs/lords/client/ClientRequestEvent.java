package com.purplerupter.bacchanalianmobs.lords.client;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.lords.ability.AbilityShield;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import com.purplerupter.bacchanalianmobs.lords.client.data.ClientLordData;
import com.purplerupter.bacchanalianmobs.lords.network.shield.RequestShieldState;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.purplerupter.bacchanalianmobs.lords.client.data.ClientDataStorage.getClientLordData;
import static com.purplerupter.bacchanalianmobs.lords.client.particles.RenderParticles.makeParticlesForLord;
import static com.purplerupter.bacchanalianmobs.lords.client.utils.HealthBarUtils.getColorByLevel;

public class ClientRequestEvent {

    private static String abilityShieldActualName = null;

    @SubscribeEvent
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        if (!event.getEntity().world.isRemote) return; // Абсолютный BRUH для встроенного сервера (singleplayer). Очень нелепое дерьмо.
        if (!(event.getEntity() instanceof EntityLiving)) return;

        ClientLordData lordData = getClientLordData((EntityLiving) event.getEntity());
        if (lordData == null) {
            if (event.getEntity().world.getTotalWorldTime() % 5 == 0) {
                lordData = getClientLordData((EntityLiving) event.getEntity());
            }
        }

        if (lordData != null) {
            if (lordData.level == -99) {
                return;
            }

            if (lordData.isOnlyParticles()) {
                makeParticlesForLord(
                        (EntityLiving) event.getEntity(),
                        getColorByLevel(lordData.level)
                );
                return;
            }

            if (abilityShieldActualName == null) {
                abilityShieldActualName = AbilityBase.processAbilityName(AbilityShield.class);
            }

            if (lordData.abilities.contains(abilityShieldActualName)) {
//                int entityId = event.getEntity().getEntityId();
//                if (!RenderShield.SHIELD_ENTITIES.containsKey(entityId) ||
//                        event.getEntity().world.getTotalWorldTime() % 5 == 0) {
//                    BacchanalianMobs.NETWORK.sendToServer(new RequestShieldState(entityId));
//                }
                if (event.getEntity().world.getTotalWorldTime() % 5 == 0) {
                    BacchanalianMobs.NETWORK.sendToServer(new RequestShieldState(
                            (short) Minecraft.getMinecraft().player.dimension,
                            event.getEntity().getEntityId()
                    ));
                }
            }

            makeParticlesForLord(
                    (EntityLiving) event.getEntity(),
                    getColorByLevel(lordData.level)
            );
        }
    }
}