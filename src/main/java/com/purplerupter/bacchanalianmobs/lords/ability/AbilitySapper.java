package com.purplerupter.bacchanalianmobs.lords.ability;

import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityDataProvider;
import com.purplerupter.bacchanalianmobs.aiutils.positionfinder.ClosestFreeSpot;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import com.purplerupter.bacchanalianmobs.lords.ability.utils.sapper.EntityTNTNonDestructive;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.*;

public class AbilitySapper extends AbilityBase {

    public byte minimumDistanceBetween;
    public byte chanceToSpawnNewTNT;
    public byte activationRadius;
    public boolean preventGriefing;
    public boolean noDamageToMonsters;

    public static final Map< Short, List<BlockPos> > sapperTNTsInDimensions = new HashMap<>();

//    public final Int2ObjectOpenHashMap<Set<EntityTNTNonDestructive>> ownedTNTs = new Int2ObjectOpenHashMap<>();

    public AbilitySapper() {
        super(AbilitySapper.class);
    }

    public boolean applyAbility(EntityLiving mob, String targetPlayer) {
        if (!super.applyAbility(mob, targetPlayer)) {
            return false;
        }

        this.minimumDistanceBetween = this.abilityConfig.get("Minimum distance between 2 TNTs").getAsByte();
        this.chanceToSpawnNewTNT = this.abilityConfig.get("Chance to spawn TNT per second").getAsByte();
        this.activationRadius = this.abilityConfig.get("Activation radius").getAsByte();
        this.preventGriefing = this.abilityConfig.get("Prevent griefing").getAsBoolean();
        this.noDamageToMonsters = this.abilityConfig.get("No damage for other monsters").getAsBoolean();

        return true;
    }

    public void onUpdate() {
        // Спавн нового TNT
        if (this.entity.ticksExisted % 20 == 0) {
            // TODO дружелюбные мобы
            if (this.entity.getAttackTarget() == null || !(this.entity.getAttackTarget() instanceof EntityPlayer)) {
                return;
            }
            if (this.entity.getRNG().nextInt(100) < this.chanceToSpawnNewTNT) {

                BlockPos behindMob = this.entity.getPosition().offset(this.entity.getHorizontalFacing().getOpposite());
                if (!this.entity.world.getEntitiesWithinAABB(EntityTNTNonDestructive.class, new AxisAlignedBB(
                        behindMob.getX() - minimumDistanceBetween, behindMob.getY() - minimumDistanceBetween, behindMob.getZ() - minimumDistanceBetween,
                        behindMob.getX() + minimumDistanceBetween, behindMob.getY() + minimumDistanceBetween, behindMob.getZ() + minimumDistanceBetween
                )).isEmpty()) {
                    return;
                }

                BlockPos processed = ClosestFreeSpot.get(this.entity.world, behindMob);
                if (processed == null) {
                    // Рядом с мобом нет подходящего места, чтобы разместить TNT
                    return;
                }

                World world = this.entity.getEntityWorld();
                EntityTNTNonDestructive tnt = new EntityTNTNonDestructive(
                        world,
                        behindMob.getX() + 0.5, behindMob.getY(), behindMob.getZ() + 0.5,
                        null,
                        this.entity,
                        this.activationRadius, this.preventGriefing, this.noDamageToMonsters
                );
                tnt.setOwner(this.entity);
//                tnt.setFuse(Integer.MAX_VALUE); // Устанавливаем нулевой таймер, чтобы TNT оставался неактивным
                world.spawnEntity(tnt);

                sapperTNTsInDimensions.computeIfAbsent((short) world.provider.getDimension()
                        , k -> new ArrayList<>()).add(new BlockPos(tnt));

//                if (!this.ownedTNTs.containsKey(this.entity.dimension)) {
//                    this.ownedTNTs.put(this.entity.dimension, new HashSet<>());
//                }
//                this.ownedTNTs.get(this.entity.dimension).add(tnt);

            }
        }
    }

    @Override
    public void onAttackVictim(LivingAttackEvent event) {

    }

    @Override
    public void onAttackAttacker(LivingAttackEvent event) {

    }

    @Override
    public void onHurtVictim(LivingHurtEvent event) {

    }

    @Override
    public void onHurtAttacker(LivingHurtEvent event) {

    }

    @Override
    public void onDeath(LivingDeathEvent event) {

    }

    @Override
    public void onProjectileHit(LivingHurtEvent event) {

    }

    public static boolean isOwnerOf(EntityTNTNonDestructive tnt, Entity mob) {
        return tnt.getOwner() == EntityDataProvider.getProvider(mob).getTBUK();
    }
}
