package com.purplerupter.bacchanalianmobs.targetselection;

import com.purplerupter.bacchanalianmobs.aaalib.incapsulation.EntityContainer;
import com.purplerupter.bacchanalianmobs.aaalib.incapsulation.EntityContainerPool;
import com.purplerupter.bacchanalianmobs.aitemplate.EntityAITemplateReaching;
import com.purplerupter.bacchanalianmobs.reaching.ai.AdvancedReachingAI;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Set;

// TODO нужна ли здесь связь с системой 'Reaching'?
public class AdvancedTargetSelectionAI extends EntityAITemplateReaching {

    /**
     * При переходе между измерениями, все сохранённые цели сбрасываются
     * TODO Что если другой мод добавляет какого-нибудь "колдуна", который перемещается между обычным миром и своим "карманным измерением" в рамках сражения?
     */
    private int currentDimension;

    /**
    Кэш поля 'Entity#attackTarget'
     */
    protected @Nullable EntityLivingBase mainTarget;
    /**
    "Теневая" цель - это сущность, выбранная как цель для атаки внутри логики Bacchanalian Mobs,
    но не установленная в поле 'Entity#attackTarget', чтобы не нарушать работу других модов (чтобы не лишать моба
    возможности выбирать и атаковать существ, когда это будет нужным)
     */
    protected @Nullable EntityLivingBase shadowTarget;

    protected @Nullable EntityLivingBase utilityTarget_1_Major;
    protected @Nullable EntityLivingBase utilityTarget_2_Minor;
    protected @Nullable EntityLivingBase utilityTarget_3_Minor;
    protected @Nullable EntityLivingBase utilityTarget_4_Minor;

    protected final Set<EntityContainer> suitableEntities = new HashSet<>();
//    private Set<EntityContainer> clearingCollection = new HashSet<>();

    protected @Nullable EntityLivingBase fallbackTarget_1_Major;
    protected @Nullable EntityLivingBase fallbackTarget_2_Minor;
    protected @Nullable EntityLivingBase fallbackTarget_3_Minor;
    protected @Nullable EntityLivingBase fallbackTarget_4_Minor;

    @Nullable
    public EntityLivingBase getShadowTarget() {
        return this.shadowTarget;
    }

    public void setShadowTarget(final EntityLivingBase target) {
        this.shadowTarget = target;
    }

    public AdvancedTargetSelectionAI(final EntityLiving entity, final AdvancedReachingAI reachingLauncher) {
        super(entity, reachingLauncher);

        this.currentDimension = entity.dimension;
    }

    @Override
    public int getTaskPriority() {
        return 1;
    }

    @Override
    public int getMutexBit() {
        return 0;
    }

    @Override
    public int shouldContinueUpdateInterval() {
        return 10;
    }

    @Override
    public boolean shouldExecuteCustom() {
        return true;
    }

    @Override
    public boolean updateShouldContinue() {
        return true;
    }

    @Override
    protected void startExecutingCustom() {

    }

    @Override
    protected void updateTaskCustom() {
        if (this.tickTimerMain % 10 == 0) {
            // TODO
        }
    }

    @Override
    protected void resetTaskCustom() {

    }


    protected void resetAllTargets() {
        this.mainTarget = null;

        this.utilityTarget_1_Major = null;
        this.utilityTarget_2_Minor = null;
        this.utilityTarget_3_Minor = null;
        this.utilityTarget_4_Minor = null;

        this.fallbackTarget_1_Major = null;
        this.fallbackTarget_2_Minor = null;
        this.fallbackTarget_3_Minor = null;
        this.fallbackTarget_4_Minor = null;

        resetCollectionOfSuitable();
    }

    private void resetCollectionOfSuitable() {
        if (this.suitableEntities.isEmpty())
            return;

        final Set<EntityContainer> temp = new HashSet<>(this.suitableEntities);
        this.suitableEntities.clear();

        for (final EntityContainer container : temp) {
            EntityContainerPool.release(container);
        }

//        temp.clear();
    }
}