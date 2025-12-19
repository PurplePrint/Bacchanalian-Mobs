package com.purplerupter.bacchanalianmobs.lords.event;

import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKey;
import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKeyLong;
import com.purplerupter.bacchanalianmobs.lords.LordsMain;
import com.purplerupter.bacchanalianmobs.lords.ability.AbilityMinions;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import com.purplerupter.bacchanalianmobs.lords.buff.BuffDamage;
import com.purplerupter.bacchanalianmobs.lords.buff.BuffEnvironmentDamage;
import com.purplerupter.bacchanalianmobs.lords.buff.BuffRegeneration;
import com.purplerupter.bacchanalianmobs.lords.buff.main.LordBuff;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.purplerupter.bacchanalianmobs.etc.utils.entity.IsEntityProjectile.isEntityProjectile;
import static com.purplerupter.bacchanalianmobs.lords.LordsMain.isLord;
import static com.purplerupter.bacchanalianmobs.lords.buff.main.EnumBuffType.*;

public class LordEvents {

    public static final Map< EntityKey, List<AbilityBase> > abilitiesForLord = new HashMap<>(); // TODO удалять ненужные записи после смерти мобов
    public static final Map< EntityKey, List<LordBuff> > buffsForLord = new HashMap<>();

    public static final Map<String, List<EntityKey> > targetPlayerForLords = new HashMap<>();

    public static final List<DamageSource> environmentDamageSources = Arrays.asList(
            DamageSource.IN_FIRE, DamageSource.ON_FIRE, DamageSource.LAVA, DamageSource.HOT_FLOOR,
            DamageSource.FALL, DamageSource.IN_WALL, DamageSource.CACTUS,
            DamageSource.DROWN, DamageSource.FALLING_BLOCK, DamageSource.FLY_INTO_WALL
    );

    @SubscribeEvent
    public void onLivingUpdate(final LivingEvent.LivingUpdateEvent event) {
        if (event.getEntity().world.isRemote) return;
        if (!(event.getEntity() instanceof EntityLiving)) return; //
//        if (event.getEntity() instanceof EntityPlayer) return;
        if (isLord((EntityLiving) event.getEntity())) {

            EntityLiving lord = (EntityLiving) event.getEntity();
            EntityKey key = EntityKey.getKey(lord);

            if (abilitiesForLord.get(key) == null) return;
            for (AbilityBase ability : abilitiesForLord.get(key)) {
                ability.onUpdate();
            }

            if (buffsForLord.get(key) == null) return;
            for (LordBuff buff : buffsForLord.get(key)) {
                if (updateEveryTick(buff.type)) { // TODO pointless check?
                    ((BuffRegeneration) buff).onUpdate(lord, key);
                }
            }

        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST) // Highest priority because Techguns
    public void onLivingAttack(LivingAttackEvent event) {
        if (event.getEntity().world.isRemote) return;

//        if (event.getEntity() instanceof EntityPlayer) return; // TODO
        if (event.getSource().getTrueSource() == null) return;
        if (!(event.getSource().getTrueSource() instanceof EntityLivingBase)) return;

        if (event.getSource().getTrueSource() instanceof EntityLiving) {
            // Лорд атакует
            if (isLord( (EntityLiving) event.getSource().getTrueSource() )) {

                EntityLiving lord = (EntityLiving) event.getSource().getTrueSource();
                EntityKey key = EntityKey.getKey(lord);
                if (abilitiesForLord.get(key) == null) return;

                for (AbilityBase ability : abilitiesForLord.get(key)) {
                    ability.onAttackAttacker(event);
                }

                return;
            }
        }

        if (event.getEntity() instanceof EntityLiving) {
            // Лорда атакуют
            if (isLord((EntityLiving) event.getEntity())) {

                // Лорда атакует игрок
                // TODO остальные атаки по лорду не учитываются?
                if (event.getSource().getTrueSource() instanceof EntityPlayer) {

                    EntityLiving lord = (EntityLiving) event.getEntity();
                    EntityKey key = EntityKey.getKey(lord);
//                EntityPlayer attacker = (EntityPlayer) event.getSource().getTrueSource();
//                EntityDamageSource source = (EntityDamageSource) event.getSource();

                    if (abilitiesForLord.get(key) == null) return;
                    for (AbilityBase ability : abilitiesForLord.get(key)) {
//                    ability.onAttack(attacker, source);
                        ability.onAttackVictim(event);
                    }

                }

                return;
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST) // Highest priority because Techguns
    public void onLivingHurt(LivingHurtEvent event) {
        if (event.getEntity().world.isRemote)
            return;

//        // Лорд стреляет в игрока снарядом шалкера
////        if (event.getSource().getTrueSource() instanceof AbstractEntitySpark) {
//        if (event.getSource().getTrueSource() instanceof AbstractEntitySpark
//                || event.getSource().getImmediateSource() instanceof AbstractEntitySpark) {
//            if (event.getEntity() instanceof EntityPlayer) {
//
//            }
//            return;
//        }

        // В лорда попал снаряд
        if (event.getEntity() instanceof EntityLiving) {
            if ( isLord( (EntityLiving) event.getEntity()) ) {
                if ( isEntityProjectile(event.getSource().getImmediateSource()) ) {

                    EntityKey key = EntityKey.getKey(event.getEntity());
                    if (abilitiesForLord.get(key) != null) { // TODO '== null' это непредвиденное поведение, или норма?
                        for (AbilityBase ability : abilitiesForLord.get(key)) {
                            ability.onProjectileHit(event);
                        }
                    }

                }
            }
        }

        // Лорд атакует
        if (event.getSource().getTrueSource() instanceof EntityLiving) {
            if (isLord( (EntityLiving) event.getSource().getTrueSource())) {

                EntityKey key = EntityKey.getKey(event.getSource().getTrueSource());
                if (abilitiesForLord.get(key) != null) { // TODO '== null' это непредвиденное поведение, или норма?
                    for (AbilityBase ability : abilitiesForLord.get(key)) {
                        ability.onHurtAttacker(event);
                    }
                }

            }
        }

        // Лорд получает урон
//        if (!(event.getEntity() instanceof EntityPlayer)) {
        if (event.getEntity() instanceof EntityLiving) {
            if (isLord((EntityLiving) event.getEntity())) {

                EntityKey key = EntityKey.getKey(event.getEntity());

                if (abilitiesForLord.get(key) != null) { // TODO '== null' это непредвиденное поведение, или норма?
                    for (AbilityBase ability : abilitiesForLord.get(key)) {
                        ability.onHurtVictim(event);
                    }
                }
                // Способность "Jumper" может отменить событие урона от падения, в таком случае дальнейший код не должен выполниться
                // Способность "Overheat" отменяет все огненные и горячие источники урона
                if (event.isCanceled()) {
                    return;
                }

//                LORD_LAST_TIMESTAMP_DAMAGE_TOOK.put(
//                        key,
//                        (long) event.getEntity().ticksExisted / 20
//                );
                LordsMain.updateLastDamageTookTimeStamp(event.getEntity());

                if (buffsForLord.get(key) == null) return;
                for (LordBuff buff : buffsForLord.get(key)) {
                    if (buff.type == ENVIRONMENT_DAMAGE) {
                        if (environmentDamageSources.contains(event.getSource())) {
                            float newAmount = ((BuffEnvironmentDamage) buff).getNewAmount(event.getAmount());
                            event.setAmount(newAmount);
                        }
                        break;
                    }
                }

                return; // TODO

            }
        }

        // Лорд атакует игрока
        if (event.getSource().getTrueSource() == null) return;
        if (event.getSource().getTrueSource() instanceof EntityLiving) {
            if (event.getEntity() instanceof EntityPlayer
                    && isLord((EntityLiving) event.getSource().getTrueSource())) {

                EntityKey key = EntityKey.getKey(event.getSource().getTrueSource());

                if (buffsForLord.get(key) == null || buffsForLord.get(key).isEmpty()) return;
                for (LordBuff buff : buffsForLord.get(key)) {
                    if (buff.type == ATTACK_DAMAGE) {
                        float newAmount = ((BuffDamage) buff).getNewAmount(event.getAmount());
//                    ((EntityPlayer) event.getEntity()).sendMessage(new TextComponentString("Old amount: " + event.getAmount() + " // new amount: " + newAmount)); // TODO удалить
                        event.setAmount(newAmount);
                        return;
                    }
                }

                return;
            }
        }

    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {

        if (!(event.getEntity() instanceof EntityLivingBase)) return;

        if (event.getEntity() instanceof EntityPlayer) {
            if (targetPlayerForLords.containsKey( ((EntityPlayer) event.getEntity()).getName() )) {
                for (EntityKey lordKey : targetPlayerForLords.get( ((EntityPlayer) event.getEntity()).getName() )) {
                    if (abilitiesForLord.get(lordKey) == null) { // TODO '== null' это непредвиденное поведение, или норма?
                        return;
                    }
                    for (AbilityBase ability : abilitiesForLord.get(lordKey)) {
                        ability.onDeath(event);
                    }
                }
            }
            return;
        }

        if (isLord((EntityLiving) event.getEntity())) {
            EntityKey key = EntityKey.getKey(event.getEntity());
            if (abilitiesForLord.get(key) == null) { // TODO '== null' это непредвиденное поведение, или норма?
                return;
            }
            for (final AbilityBase ability : abilitiesForLord.get(key)) {
                ability.onDeath(event);

                if (ability.abilityName.equals("minions")) {
//                    for (EntityLiving minion : AbilityMinions.MINION_MOBS_FOR_LORDS.get(
//                            EntityKey.getKey(event.getEntity())
//                    )) {
//                        minion.attackEntityFrom(DamageSource.OUT_OF_WORLD, Integer.MAX_VALUE);
//                    }
                    try {
                        final NBTTagCompound tag = event.getEntity().getEntityData().getCompoundTag(AbilityMinions.LIST_OF_MINIONS_NBT_TAG);
                        for (final String nbtKey : tag.getKeySet()) {
                            final EntityKeyLong keyLong = EntityKeyLong.getKeyFromString(tag.getString(nbtKey));
                            final Entity minion = EntityKeyLong.getEntityFromKey(keyLong, event.getEntity().getServer());
                            if (minion == null) {
                                continue;
                            }
                            minion.attackEntityFrom(DamageSource.OUT_OF_WORLD, Integer.MAX_VALUE);
//                            for (EntityPlayer player : event.getEntity().world.playerEntities) {
//                                player.sendMessage(new TextComponentString("Minion " + minion + " with HP: " + ((EntityLiving) minion).getHealth()));
//                            }
                        }
                    }

                    catch (Exception e) {
                        e.printStackTrace();
                    }
                }

            }
        }

    }
}
