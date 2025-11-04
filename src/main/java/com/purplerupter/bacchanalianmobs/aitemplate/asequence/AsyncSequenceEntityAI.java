package com.purplerupter.bacchanalianmobs.aitemplate.asequence;

import com.purplerupter.bacchanalianmobs.aaalib.cache.data.world.WorldImitation;
import com.purplerupter.bacchanalianmobs.aaalib.event.WorldLoadEventHandler;
import com.purplerupter.bacchanalianmobs.aaalib.exec.IAsyncExecutor;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingDataProvider;
import net.minecraft.entity.EntityLiving;
import net.minecraft.world.World;

import java.util.Random;

public abstract class AsyncSequenceEntityAI<R> extends AsyncSequence<R> {
    protected final EntityLiving entity;
    protected final World world;

    protected final EntityLivingDataProvider entityData;
    protected final WorldImitation worldImitation;

    protected final Random random;

    public AsyncSequenceEntityAI(final IAsyncExecutor executor, final boolean asyncMode, final EntityLiving entity) {
        this(
                executor, asyncMode,
                entity, entity.getEntityWorld(),
                EntityLivingDataProvider.getProvider(entity),
                WorldLoadEventHandler.getWorldImitation(entity.getEntityWorld()),
                entity.getRNG()
        );
    }

    public AsyncSequenceEntityAI(
            final IAsyncExecutor executor, final boolean asyncMode,
            final EntityLiving entity, final World world,
            final EntityLivingDataProvider entityData, final WorldImitation worldImitation,
            final Random random
    ) {
        super(executor, asyncMode);

        this.entity = entity;
        this.world = world;
        this.entityData = entityData;
        this.worldImitation = worldImitation;
        this.random = random;
    }
}