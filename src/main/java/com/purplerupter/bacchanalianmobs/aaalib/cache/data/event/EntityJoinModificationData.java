package com.purplerupter.bacchanalianmobs.aaalib.cache.data.event;

import com.purplerupter.bacchanalianmobs.etc.datastorage.*;
import com.purplerupter.bacchanalianmobs.transport.config.TransportConfig;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

@Deprecated
public class EntityJoinModificationData {
    public final int entityId;
    public final UUID uuid; // Безопаснее, чем int entityId, потому что тот же ID не может быть назначен новой сущности

    public final @Nullable CustomMobLord mobLord;
    public final @Nullable CustomMobFeatures features;
    public final @Nullable TransportConfig transportConfig;
    public final @Nullable CustomMobEquipment equipment;
    public final @Nullable CustomMobBreaking breaking;
    public final @Nullable CustomMobPillaring pillaring;
    public final List<CustomMobEffect> effects;
    public final @Nullable CustomMobHealth health;
    public final float currentHP; // TODO нужно ли???

    public EntityJoinModificationData(
            final int entityId, final UUID uuid,
            final @Nullable CustomMobLord mobLord,
            final @Nullable CustomMobFeatures features,
            final @Nullable TransportConfig transportConfig, final @Nullable CustomMobEquipment equipment,
            final @Nullable CustomMobBreaking breaking, final @Nullable CustomMobPillaring pillaring,
            final List<CustomMobEffect> effects, final @Nullable CustomMobHealth health,
            float currentHP
    ) {
        this.entityId = entityId;
        this.uuid = uuid;

        this.mobLord = mobLord;
        this.features = features;
        this.transportConfig = transportConfig;
        this.equipment = equipment;
        this.breaking = breaking;
        this.pillaring = pillaring;
        this.effects = effects;
        this.health = health;
        this.currentHP = currentHP;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof EntityJoinModificationData)) return false;
        EntityJoinModificationData other = (EntityJoinModificationData) obj;
        return uuid.equals(other.uuid);
    }

    @Override
    public int hashCode() {
        return uuid.hashCode();
    }
}