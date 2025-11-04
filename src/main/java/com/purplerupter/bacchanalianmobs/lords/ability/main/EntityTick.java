package com.purplerupter.bacchanalianmobs.lords.ability.main;

import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKey;
import com.purplerupter.bacchanalianmobs.lords.ability.AbilityAlchemist;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;

public class EntityTick {

    public static final Map<EntityKey, AbilityAlchemist> lordsWithAlchemist = new HashMap<>();

    @SubscribeEvent
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {

    }
}
