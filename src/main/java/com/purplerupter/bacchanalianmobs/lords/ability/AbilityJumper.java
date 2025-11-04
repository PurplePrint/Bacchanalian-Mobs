package com.purplerupter.bacchanalianmobs.lords.ability;

import com.purplerupter.bacchanalianmobs.aiutils.motion.CalculateMotion;
import com.purplerupter.bacchanalianmobs.lords.ability.ai.AIJumperNew;
import com.purplerupter.bacchanalianmobs.lords.ability.ai.AIJumperNewFixed;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.List;

public class AbilityJumper extends AbilityBase {

    public short jumpHeight;
    public short maxFarDistance;
//    public short timeToFocus;
//    public short maxSightAngleToFocus;
//    public short maxMoveAngleToFocus;

    public short minimumInterval;
    public short maximumInterval;
    public byte chanceTo;

    public byte damageRadius;
    public static final byte verticalRadius = 2;
    public float damageAmount;
    public float jumpBoost;

//    public AIJumper jumperAI;
    public AIJumperNewFixed jumperAI;
//    public static final int TASK_PRIORITY = 1;

    public AbilityJumper() {
        super(AbilityJumper.class);
    }

    @Override
    public boolean applyAbility(EntityLiving mob, String targetPlayer) {
        if (!super.applyAbility(mob, targetPlayer)) {
            return false;
        }

        this.jumpHeight = this.abilityConfig.get("Jump height").getAsShort();
        this.maxFarDistance = this.abilityConfig.get("Max far distance").getAsShort();
        this.minimumInterval = this.abilityConfig.get("Minimum interval between jumps").getAsShort();
        this.maximumInterval = this.abilityConfig.get("Maximum interval between jumps").getAsShort();
        this.chanceTo = this.abilityConfig.get("Chance to jump per second").getAsByte();

        this.damageRadius = this.abilityConfig.get("Damage radius").getAsByte();
        this.damageAmount = this.abilityConfig.get("Damage amount").getAsFloat();
        this.jumpBoost = this.abilityConfig.get("Jump boost for victim").getAsFloat();

        this.jumperAI = new AIJumperNewFixed(this.entity, this.jumpHeight, this.maxFarDistance, this.minimumInterval, this.maximumInterval, this.chanceTo);
        this.entity.tasks.addTask(this.jumperAI.getTaskPriority(), this.jumperAI);

        return true;
    }

    public void onUpdate() {

    }

    @Override
    public void onHurtVictim(LivingHurtEvent event) {
        if (event.getSource() == DamageSource.FALL) {

            // TODO так же дружелюбные мобы
            if (this.entity.getAttackTarget() == null || !(this.entity.getAttackTarget() instanceof EntityPlayer)) {
                event.setCanceled(true);
                return;
            }

            event.setCanceled(true);

            List<Entity> list = this.entity.world.getEntitiesWithinAABBExcludingEntity(this.entity,
                    new AxisAlignedBB(
                            this.entity.posX - this.damageRadius, this.entity.posY - verticalRadius, this.entity.posZ - this.damageRadius,
                            this.entity.posX + this.damageRadius, this.entity.posY + verticalRadius, this.entity.posZ + this.damageRadius
                    )
            );

            this.entity.world.playSound(null, new BlockPos(this.entity),
                    SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.HOSTILE,
                    1F, 1F
            );

            if (this.entity.world instanceof WorldServer) {
                ((WorldServer) this.entity.world).spawnParticle(
                        EnumParticleTypes.EXPLOSION_LARGE,
                        this.entity.posX,
                        this.entity.posY,
                        this.entity.posZ,
                        10,    // count
                        0.1,   // offsetX
                        0.1,   // offsetY
                        0.1,   // offsetZ
                        0.01   // speed
                );
            }

            if (list.isEmpty())
                return;

            // TODO если сервер перезагрузится, и моб будет в прыжке, то присоединившийся игрок избежит урона
            //  (вероятно - игрок присоединяется позже, когда 'list' уже собран и пустой)
            for (Entity victim : list) {
                if (!(victim instanceof EntityLivingBase))
                    continue;
//                // TODO так же дружелюбные мобы на стороне игрока
//                if (!(victim instanceof EntityPlayer))
//                    continue;
                victim.attackEntityFrom(DamageSource.FLY_INTO_WALL, this.damageAmount);
//                victim.motionY += this.jumpBoost;
                victim.motionY = CalculateMotion.calculateMotionYForHeight(this.jumpBoost);
            }

        }
    }

    @Override
    public void onHurtAttacker(LivingHurtEvent event) {

    }

    public void onAttackVictim(LivingAttackEvent event) {

    }

    @Override
    public void onAttackAttacker(LivingAttackEvent event) {

    }

    public void onDeath(LivingDeathEvent event) {

    }

    @Override
    public void onProjectileHit(LivingHurtEvent event) {

    }

}
