package com.purplerupter.bacchanalianmobs.aitemplate.asequence;

import com.purplerupter.bacchanalianmobs.aaalib.exec.IAsyncExecutor;
import com.purplerupter.bacchanalianmobs.aitemplate.EntityAITemplate;
import net.minecraft.entity.EntityLiving;

import java.util.HashSet;
import java.util.Set;

public abstract class SequencedEntityAI extends EntityAITemplate {

    protected final IAsyncExecutor executor;
    protected boolean asyncMode;

//    private final Set<AsyncSequence<?>> sequences = new HashSet<>();
    protected final Set<AsyncSequence<?>> sequences = new HashSet<>(); // TODO temporary

    public SequencedEntityAI(final EntityLiving entity, final IAsyncExecutor executor, final boolean asyncMode) {
        super(entity);
        this.executor = executor;
        this.asyncMode = asyncMode;
        initSequences(this.sequences);
    }

    /**
     * Создать последовательности и добавить их в
     * @param sequences список всех последовательностей для этой ИИ задачи.
     */
    protected abstract void initSequences(final Set<AsyncSequence<?>> sequences);
}