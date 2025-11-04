package com.purplerupter.bacchanalianmobs.lords;

import com.purplerupter.bacchanalianmobs.aaa.TemporaryDebug;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedPlayerData;
import com.purplerupter.bacchanalianmobs.aaalib.identifier.TimeBasedUniqueKey;
import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.SerializableEnum;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobLord;
import com.purplerupter.bacchanalianmobs.etc.datastorage.RaidSpecificLordConfig;
import com.purplerupter.bacchanalianmobs.etc.events.MobSpawnEventHandler;
import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKey;
import com.purplerupter.bacchanalianmobs.lords.ability.AbilityHydra;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityManager;
import com.purplerupter.bacchanalianmobs.lords.buff.main.EnumBuffType;
import com.purplerupter.bacchanalianmobs.lords.buff.main.LordBuff;
import com.purplerupter.bacchanalianmobs.lords.event.LordEvents;
import com.purplerupter.bacchanalianmobs.lords.network.ClientLordDataPacket;
import com.purplerupter.bacchanalianmobs.lords.spawn.data.LordLevelMode;
import com.purplerupter.bacchanalianmobs.lords.spawn.data.LordSpawnType;
import it.unimi.dsi.fastutil.bytes.Byte2ByteOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.text.TextComponentString;

import javax.annotation.Nullable;
import java.lang.reflect.Constructor;
import java.util.*;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.*;
import static com.purplerupter.bacchanalianmobs.lords.Lord.*;
import static com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase.processAbilityName;
import static com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityManager.*;
import static com.purplerupter.bacchanalianmobs.lords.buff.main.BuffManager.allBuffClasses;
import static com.purplerupter.bacchanalianmobs.lords.buff.main.BuffManager.getBuffsForLord;
import static com.purplerupter.bacchanalianmobs.lords.config.LordsConfigHandler_NEW.getBuffMultipliersForLevels;
import static com.purplerupter.bacchanalianmobs.lords.event.LordEvents.buffsForLord;

public class LordsMain {

    // Все мобы-лорды во всех измерениях. Чтобы быстро узнать, является ли моб лордом или нет, без чтения NBT каждый раз.
//    private static final Int2ObjectOpenHashMap<IntOpenHashSet> ALL_LORDS = new Int2ObjectOpenHashMap<>();
    private static final Int2ObjectOpenHashMap<LongOpenHashSet> ALL_LORDS = new Int2ObjectOpenHashMap<>();

//    public static final String RESTORE_LORD_DATA_NBT_TAG = "BacchanalianMobs_RestoreLordData";
    public static final String LORD_NBT_PREFIX = NBT_PREFIX + "LORD_";
    public static final String LORD_DATA_NBT_TAG = LORD_NBT_PREFIX + "LordDataAll";

    public static final String HIDE_FOR_CLIENTS_NBT_TAG = LORD_NBT_PREFIX + "HideForClients";
    public static final String SHOW_ONLY_PARTICLES_NBT_TAG = LORD_NBT_PREFIX + "OnlyParticles";

    /**
     * TODO
     * Стоит ли сохранять эти структуры данных между сессиями?
     * Это влияет на регенерацию ХП, так что - да
     */
    public static final Map<EntityKey, Float> LORDS_WITH_REGENERATION = new HashMap<>();
    public static final Map<EntityKey, Long> LORD_LAST_TIMESTAMP_DAMAGE_TOOK = new HashMap<>();

    public static final String LORD_LAST_TIMESTAMP_DAMAGE_TOOK_NBT_TAG = LORD_NBT_PREFIX + "LastTimeStampDamageTook";

//    public static final int MAX_LORD_LEVEL = 6;
    public static final byte MAX_LORD_LEVEL = 6;

//    public static boolean isLord(EntityLiving mob) {
//        if (!mob.getEntityData().hasKey(LORD_DATA_NBT_TAG)) {
//            return false;
//        }
//
//        // Бесполезные проверки
////        NBTTagCompound lordData = mob.getEntityData().getCompoundTag(LORD_DATA_NBT_TAG);
////        if (!lordData.hasKey(LORD_LEVEL_NBT_TAG)) return false;
////        if (!lordData.hasKey(LORD_SPAWN_TYPE_NBT_TAG)) return false;
////        if (!lordData.hasKey(LORD_LEVEL_MODE_NBT_TAG)) return false;
////        if (!lordData.hasKey(LORD_TARGET_PLAYER_NBT_TAG)) return false;
//
//        return true;
//    }

    public static boolean isLordDataHiddenForClients(final EntityLiving mob) {
        final NBTTagCompound lordTag = getLordTag(mob);
        return lordTag.hasKey(HIDE_FOR_CLIENTS_NBT_TAG) && lordTag.getBoolean(HIDE_FOR_CLIENTS_NBT_TAG);
//        boolean a = lordTag.hasKey(HIDE_FOR_CLIENTS_NBT_TAG) && lordTag.getBoolean(HIDE_FOR_CLIENTS_NBT_TAG);
//        System.out.println("Lord tag is: " + lordTag);
//        System.out.println("[1/2] Is lord data hidden for this mob? " + a); // TODO remove debug
//        return a;
    }

    public static boolean isLordDataHiddenForClients(final EntityLiving mob, final Lord lordData) {
        final NBTTagCompound lordTag = getLordTag(mob);
        return lordTag.hasKey(HIDE_FOR_CLIENTS_NBT_TAG) && lordTag.getBoolean(HIDE_FOR_CLIENTS_NBT_TAG);
////        boolean a = lordTag.hasKey(HIDE_FOR_CLIENTS_NBT_TAG) && lordTag.getBoolean(HIDE_FOR_CLIENTS_NBT_TAG);
//        boolean a = lordData.hideLordData;
//        System.out.println("[2/2] Is lord data hidden for this mob? " + a); // TODO remove debug
//        return a;
    }

    public static boolean showOnlyParticlesForClients(final EntityLiving mob) {
        final NBTTagCompound lordTag = getLordTag(mob);
        return lordTag.hasKey(SHOW_ONLY_PARTICLES_NBT_TAG) && lordTag.getBoolean(SHOW_ONLY_PARTICLES_NBT_TAG);
    }

    // TODO спагетти-код
    public static void hideLordDataForMob(final EntityLiving mob) {
//        System.out.println("Set hide lord data for mob: " + mob); // TODO remove debug
        final NBTTagCompound lordTag = getLordTag(mob);
//        System.out.println("Tag was: " + lordTag);
//        final NBTTagCompound lordTag;
//        if (mob.getEntityData().hasKey(LORD_DATA_NBT_TAG)) {
//            lordTag = getLordTag(mob);
//        } else {
//            lordTag = new NBTTagCompound();
//            mob.getEntityData().setTag(LORD_DATA_NBT_TAG, lordTag);
//        }
        lordTag.setBoolean(HIDE_FOR_CLIENTS_NBT_TAG, true);
//        System.out.println("Tag now: " + lordTag);
    }

    // TODO спагетти-код
    public static void markShowParticlesWhenHiddenForMob(final EntityLiving mob) {
        final NBTTagCompound lordTag = getLordTag(mob);
//        final NBTTagCompound lordTag;
//        if (mob.getEntityData().hasKey(LORD_DATA_NBT_TAG)) {
//            lordTag = getLordTag(mob);
//        } else {
//            lordTag = new NBTTagCompound();
//            mob.getEntityData().setTag(LORD_DATA_NBT_TAG, lordTag);
//        }
        lordTag.setBoolean(SHOW_ONLY_PARTICLES_NBT_TAG, true);
    }

    public static NBTTagCompound getLordTag(final EntityLiving mob) {
        return mob.getEntityData().getCompoundTag(LORD_DATA_NBT_TAG);
//        if (mob.getEntityData().hasKey(LORD_DATA_NBT_TAG)) {
//            return mob.getEntityData().getCompoundTag(LORD_DATA_NBT_TAG);
//        } else {
//            final NBTTagCompound tagCompound = new NBTTagCompound();
//            mob.getEntityData().setTag(LORD_DATA_NBT_TAG, tagCompound);
//            return tagCompound;
//        }
    }

    public static boolean isLord(final EntityLiving mob) {
        if (ALL_LORDS.containsKey(mob.dimension)) {
            return ALL_LORDS
                    .get(mob.dimension)
//                    .contains(mob.getEntityId());
                    .contains(TimeBasedUniqueKey.getTBUK(mob));
        }
        return false;
    }

    public static byte getLordLevel(EntityLiving mob) {
        return mob.getEntityData().getCompoundTag(LORD_DATA_NBT_TAG).getByte(LORD_LEVEL_NBT_TAG);
    }

    public static void makeSpecificLord(final EntityLiving mob, final EntityPlayer targetPlayer, final String[] abilities) {
        final CustomMobLord lordData = makeLordData(
                mob,
                abilities.length,
                CachedPlayerData.getDataForPlayer(targetPlayer),
                LordSpawnType.DEBUG_SPECIFIC, LordLevelMode.DEBUG_SPECIFIC, Float.MIN_VALUE, Float.MIN_VALUE,
                false, false,
                false, null, null, true, abilities
        );
        applyLordDataToMob(mob, lordData);
    }

    public static void makeRandomLordRandomLevel(final EntityLiving mob, final EntityPlayer targetPlayer) {
        final CustomMobLord lordData = makeLordData(
                mob,
                mob.world.rand.nextInt(MAX_LORD_LEVEL),
//                targetPlayer,
//                new CachedPlayerData(targetPlayer), // TODO использовать уже имеющиеся данные
                CachedPlayerData.getDataForPlayer(targetPlayer),
                LordSpawnType.DEBUG, LordLevelMode.DEBUG, Float.MIN_VALUE, Float.MIN_VALUE,
                false, false,
                false, null, null,  true
        );
        applyLordDataToMob(mob, lordData);
    }

//    public static void makeRandomLord(EntityLiving mob, int level, EntityPlayer targetPlayer)
//            throws InstantiationException, IllegalAccessException {
//        makeRandomLord(mob, level, targetPlayer, false);
//    }

//    public static CustomMobLord makeLordData(EntityLiving mob, int level, EntityPlayer targetPlayer, LordSpawnType spawnType, LordLevelMode levelMode,
    public static CustomMobLord makeLordData(
            EntityLiving mob, int level, CachedPlayerData targetPlayerData, LordSpawnType spawnType, LordLevelMode levelMode,
            float levelMultiplied, float spawnMultiplied,
            final boolean hideLordData, final boolean showParticlesWhenHidden,
            boolean dynamicCompressionEnabled, @Nullable String dynamicCompressionRule,
            @Nullable RaidSpecificLordConfig raidConfig
    ) {
//        System.out.println("Hide lord data? " + hideLordData + " || Show particles? " + showParticlesWhenHidden); // TODO remove debug
        return makeLordData(mob, level, targetPlayerData, spawnType, levelMode, levelMultiplied, spawnMultiplied,
                hideLordData, showParticlesWhenHidden,
                dynamicCompressionEnabled, dynamicCompressionRule, raidConfig, false);
    }

//    public static CustomMobLord makeLordData(EntityLiving mob, int level, EntityPlayer targetPlayer, LordSpawnType spawnType, LordLevelMode levelMode,
    public static CustomMobLord makeLordData(
            EntityLiving mob, int level, CachedPlayerData targetPlayerData, LordSpawnType spawnType, LordLevelMode levelMode,
            float spawnMultiplier, float levelMultiplier,
            final boolean hideLordData, final boolean showParticlesWhenHidden,
            boolean dynamicCompressionEnabled, @Nullable String dynamicCompressionRule,
            @Nullable RaidSpecificLordConfig raidConfig, boolean debugSpawn
    ) {
//        System.out.println("Hide lord data? " + hideLordData + " || Show particles? " + showParticlesWhenHidden); // TODO remove debug
        return makeLordData(
                mob, level, targetPlayerData, spawnType, levelMode, spawnMultiplier, levelMultiplier,
                hideLordData, showParticlesWhenHidden,
                dynamicCompressionEnabled, dynamicCompressionRule, raidConfig,
                debugSpawn, null
        );
    }

    public static CustomMobLord makeLordData(
            EntityLiving mob, int level, CachedPlayerData targetPlayerData, LordSpawnType spawnType, LordLevelMode levelMode,
            float spawnMultiplier, float levelMultiplier,
            final boolean hideLordData, final boolean showParticlesWhenHidden,
            boolean dynamicCompressionEnabled, @Nullable String dynamicCompressionRule,
            @Nullable RaidSpecificLordConfig raidConfig,
            boolean debugSpawn, @Nullable String[] specificAbilities
    ) {
//        System.out.println("Hide lord data? " + hideLordData + " || Show particles? " + showParticlesWhenHidden); // TODO remove debug

        if (spawnType == LordSpawnType.DEBUG_SPECIFIC) {
            if (debug) { System.out.println("This is specific lord spawn!"); }
        }

        if (mob.getEntityData().hasKey(LORD_DATA_NBT_TAG)) {
//            if (debug) { targetPlayerData.sendMessage(new TextComponentString("This mob is already a lord!")); }
            if (debug) {
                final EntityPlayer player = mob.world.getPlayerEntityByUUID(targetPlayerData.uuid);
                if (player != null) {
                    player.sendMessage(new TextComponentString("This mob is already a lord!"));
                }
            }
            return null;
        }

        if (level <= 0) {
            if (debug) { System.out.println("Error - level is 0 or less! It is " + level); }
            return null;
        }

        if (spawnType == LordSpawnType.DEBUG)
            level += 1; // random.nextInt() уменьшает результат на 1 (включает 0 и не включает максимальное значение)
        if (level > MAX_LORD_LEVEL)
            level = MAX_LORD_LEVEL;

        if (debug) { System.out.println("makeRandomLord called."); }
//        if (debug) { System.out.println("Mob: " + mob + " // level: " + level + " // target player: " + targetPlayer.getName()); }
        if (debug) { System.out.println("Mob: " + mob + " // level: " + level + " // target player: " + (targetPlayerData != null ? targetPlayerData.name : "NULL")); }

        // Список способностей, количество равно уровню лорда
        List<AbilityBase> abilities;
        if (spawnType == LordSpawnType.DEBUG_SPECIFIC && specificAbilities != null) {
            abilities = new ArrayList<>();

            try {
                for (final Class<? extends AbilityBase> clazz : getAllClasses()) {
                    for (final String abilityName : specificAbilities) {
//                        System.out.println("Ability name from class: " + processAbilityName(clazz)
//                                + " || Ability name from specific spawn: " + abilityName); // TODO remove debug
                        if (abilityName.toLowerCase(Locale.ROOT).equals( processAbilityName(clazz)) ) {
                            AbilityBase ability = clazz.newInstance(); // TODO передать индивидуальные настройки. Надо ли?
                            abilities.add(ability);
                        }
                    }
                }

            } catch (Exception e) {
                System.err.println("Unable to get specific abilities! See below:");
                e.printStackTrace();
            }

        } else {
            try {
                abilities = getAbilitiesForLord(mob, level, targetPlayerData, raidConfig);

            } catch (Exception e) {
                System.err.println("Unable to get abilities for lord! See below:");
                e.printStackTrace();
                abilities = null;
            }
        }

        // Бафы
        List<LordBuff> buffs = null;
        if (spawnType == LordSpawnType.DEBUG_SPECIFIC) {
            buffs = new ArrayList<>();

        } else {
            try {
//            buffs = getBuffsForLord(mob, level, targetPlayer);
                buffs = getBuffsForLord(mob, level, targetPlayerData, abilities);
            } catch (Exception e) {
                System.err.println("Unable to get buffs for lord! See below:");
                e.printStackTrace();
            }
        }

        // Создать лорда
//        Lord lordForMob = new Lord(level, abilities, buffs, targetPlayer.getName(), spawnType, levelMode);
//        applyLord(lordForMob, mob, false);
//        saveLordDataToNBT(lordForMob, mob);
//        syncDataOnClient(lordForMob, mob);
        return new CustomMobLord((byte) level, abilities, buffs, spawnType, levelMode, spawnMultiplier, levelMultiplier,
                hideLordData, showParticlesWhenHidden,
                dynamicCompressionEnabled, dynamicCompressionRule, raidConfig, targetPlayerData.name); // TODO NPE here
    }

    public static void applyLordDataToMob(final EntityLiving mob, final CustomMobLord lordData) {
//        Lord lordForMob = new Lord(level, abilities, buffs, targetPlayer.getName(), spawnType, levelMode);
        if (lordData == null) {
            return;
        }

        if (lordData.abilities == null || lordData.buffs == null) {
            TemporaryDebug.invalidCustomMobLord(lordData, mob);
            return;
        }

        lordData.abilities = sortLordAbilities(lordData.abilities, mob);
        Lord lordForMob = new Lord(
                lordData.level, lordData.abilities, lordData.buffs,
                lordData.targetPlayerName, lordData.spawnType, lordData.levelMode,
                lordData.hideLordData, lordData.showParticlesWhenHidden
        );

//        System.out.println("Hide lord data? " + lordData.hideLordData + " || Show particles? " + lordData.showParticlesWhenHidden); // TODO remove debug

//        processHiddenData(lordForMob, mob);
//
//        applyLord(lordForMob, mob, false);
//        saveLordDataToNBT(lordForMob, mob);
//        addLordToCollection(lordForMob, mob);
//        syncDataOnClient(lordForMob, mob);

        applyLord(lordForMob, mob, false);
        saveLordDataToNBT(lordForMob, mob);
        processHiddenData(lordForMob, mob);
        addLordToCollection(lordForMob, mob);
        syncDataOnClient(lordForMob, mob);
    }

    private static void processHiddenData(final Lord lordForMob, final EntityLiving mob) {
        if (lordForMob.hideLordData) {
            hideLordDataForMob(mob);
        }
        if (lordForMob.showParticlesWhenHidden) {
            markShowParticlesWhenHiddenForMob(mob);
        }
    }

    // Восстановить поведение лорда на основе данных из NBT при повторном запуске сервера после выключения
    public static void restoreLord(NBTTagCompound lordTag, EntityLiving mob) {
        restoreLord(lordTag, mob, false);
    }

    public static void restoreLord(final NBTTagCompound lordTag, final EntityLiving mob, final boolean isHydraClone) {
        int level = lordTag.getInteger(LORD_LEVEL_NBT_TAG);
//        EntityPlayer targetPlayer =
//                FMLCommonHandler.instance().getMinecraftServerInstance().getPlayerList().getPlayerByUsername(
//                        lordTag.getString(LORD_TARGET_PLAYER_NBT_TAG)
//                );
        final String targetPlayerName = lordTag.getString(LORD_TARGET_PLAYER_NBT_TAG);
        final LordSpawnType spawnType = SerializableEnum.fromByte(LordSpawnType.class, lordTag.getByte(LORD_SPAWN_TYPE_NBT_TAG));
        final LordLevelMode levelMode = SerializableEnum.fromByte(LordLevelMode.class, lordTag.getByte(LORD_LEVEL_MODE_NBT_TAG));

        List<AbilityBase> abilities;
        try {
            List<String> abilityNames = new ArrayList<>();
            for (String key : lordTag.getCompoundTag(LORD_ABILITIES_NBT_TAG).getKeySet()) {
                abilityNames.add(AbilityBase.fromNBT(
                        lordTag.getCompoundTag(LORD_ABILITIES_NBT_TAG).getCompoundTag(key)
                ));
            }
            abilities = getAbilityListByNames(abilityNames);

        } catch (InstantiationException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }

        List<LordBuff> buffs = new ArrayList<>();
        try {
            for (String key : lordTag.getCompoundTag(LORD_BUFFS_NBT_TAG).getKeySet()) {
                int buffLevel = lordTag.getCompoundTag(LORD_BUFFS_NBT_TAG).getCompoundTag(key).getInteger("Level");
                EnumBuffType buffType = SerializableEnum.fromByte(
                        EnumBuffType.class,
                        lordTag.getCompoundTag(LORD_BUFFS_NBT_TAG).getCompoundTag(key).getByte("Type")
                );

                for (Class<? extends LordBuff> buffClass : allBuffClasses.keySet()) {
                    if (allBuffClasses.get(buffClass) == buffType) {
                        Constructor<? extends LordBuff> constructor = buffClass.getConstructor(int.class);
                        LordBuff buff = constructor.newInstance( buffLevel );
                        buffs.add(buff);
                        break;
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        if (isHydraClone) {
            for (AbilityBase ability : abilities) {
                if (ability instanceof AbilityHydra) {
                    ((AbilityHydra) ability).isClone = true;
                    break;
                }
            }
        }

        abilities = sortLordAbilities(abilities, mob);
        Lord lordForMob = new Lord(level, abilities, buffs, targetPlayerName, spawnType, levelMode, isLordDataHiddenForClients(mob), showOnlyParticlesForClients(mob));
        applyLord(
                lordForMob,
                mob,
//                true
                !isHydraClone
        );
        if (isHydraClone) {
            saveLordDataToNBT(lordForMob, mob);
            addLordToCollection(lordForMob, mob);
            processHiddenData(lordForMob, mob);
            syncDataOnClient(lordForMob, mob);
        }
        else {
            addLordToCollection(lordForMob, mob);
            processHiddenData(lordForMob, mob);
            syncDataOnClient(lordForMob, mob);
        }

        // restore the last damage took timestamp (required for the 'Regeneration' buff)
        if (!LORD_LAST_TIMESTAMP_DAMAGE_TOOK.containsKey( EntityKey.getKey(mob) )
                && mob.getEntityData().hasKey(LORD_LAST_TIMESTAMP_DAMAGE_TOOK_NBT_TAG)
        ) {
            LORD_LAST_TIMESTAMP_DAMAGE_TOOK.put(
                    EntityKey.getKey(mob),
                    mob.getEntityData().getLong(LORD_LAST_TIMESTAMP_DAMAGE_TOOK_NBT_TAG)
            );
        }
    }

    private static void applyLord(Lord lordData, EntityLiving mob, boolean restoreMode) {

        EntityKey key = EntityKey.getKey(mob);
        if (!MobSpawnEventHandler.LORD_DATA_FOR_MOBS.containsKey(key)) {
            MobSpawnEventHandler.LORD_DATA_FOR_MOBS.put(
                    key,
                    lordData.toNBT()
            );
        }

        if (lordData == null) {
            if (debug) { System.out.println("Lord data is null!"); }
            return;
        }

        if (debug) { System.out.println("Apply lord called. Lord level: " + lordData.level
                + " // target player: " + (lordData.targetPlayer != null ? lordData.targetPlayer : "NULL!")
                + " // spawn type: " + lordData.spawnType.toString() + " // level mode: " + lordData.levelMode.toString()
                + " buffs: " + Arrays.toString(lordData.buffs.toArray()) + " // abilities: "
                + Arrays.toString(lordData.abilities.toArray())); }

        int i = 0;
        for (LordBuff buff : lordData.buffs) {
//            System.out.println("Buff type is: " + buff.type + " (" + buff.type.toString() + ")"); // TODO remove debug
            switch (buff.type) {
                case HEALTH:
//                    System.out.println(EnumBuffType.HEALTH);
                    if (restoreMode)
                        break;
                    double baseMaxHealth = mob.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).getBaseValue();
                    float mult = 1F;
                    for (float eachLevel : getBuffMultipliersForLevels(buff.type)) {
                        if (i >= buff.buffLevel)
                            break;
                        mult *= eachLevel;
                        i++;
                    }
                    float newHealth = (float) (baseMaxHealth * mult);
                    mob.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(newHealth);
                    mob.setHealth(newHealth);
                    i = 0;
                    break;

//                case REGENERATION:
////                    System.out.println(EnumBuffType.REGENERATION);
//                    float regenerationAmount = getBaseRegenerationValue();
//                    float regenerationAmountForLevel = 1F;
//                    for (float eachLevel : getBuffMultipliersForLevels(buff.type)) {
//                        if (i >= buff.buffLevel)
//                            break;
//                        regenerationAmountForLevel *= eachLevel;
//                        i++;
//                    }
//                    regenerationAmount *= regenerationAmountForLevel;
//                    LORDS_WITH_REGENERATION.put(
//                            EntityKey.getKey(mob),
//                            regenerationAmount
//                    );
//                    i = 0;
//                    break;

//                case ENVIRONMENT_DAMAGE:
////                    System.out.println(EnumBuffType.ENVIRONMENT_DAMAGE);
//                    float environmentDamage = 1F;
//                    float environmentTemp = 1F;
//                    for (float eachLevel : getBuffMultipliersForLevels(buff.type)) {
//                        environmentTemp *= eachLevel;
//                        i++;
//                        if (i >= buff.buffLevel)
//                            break;
//                    }
//                    environmentDamage *= environmentTemp;
//                    LORDS_WITH_ENVIRONMENT_DAMAGE_MULT.put(
//                            EntityKey.getKey(mob),
//                            environmentDamage
//                    );
//                    i = 0;
//                    break;

//                case ATTACK_DAMAGE:
////                    System.out.println(EnumBuffType.ATTACK_DAMAGE);
//                    float attackDamage = 1F;
//                    float attackDamageTemp = 1F;
//                    for (float eachLevel : getBuffMultipliersForLevels(buff.type)) {
//                        if (i >= buff.buffLevel)
//                            break;
//                        attackDamageTemp *= eachLevel;
//                        i++;
//                    }
//                    attackDamage *= attackDamageTemp;
//                    LORDS_WITH_ATTACK_DAMAGE_MULT.put(
//                            EntityKey.getKey(mob),
//                            attackDamage
//                    );
//                    i = 0;
//                    break;

                case MOVEMENT_SPEED:
//                    System.out.println(EnumBuffType.MOVEMENT_SPEED);
                    if (restoreMode)
                        break;
                    float newMovementSpeed = 1F;
                    float movementSpeedTemp = 1F;
                    for (float eachLevel : getBuffMultipliersForLevels(buff.type)) {
                        if (i >= buff.buffLevel)
                            break;
                        movementSpeedTemp *= eachLevel;
                        i++;
                    }
                    newMovementSpeed *= movementSpeedTemp;
                    double defaultSpeed = mob.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).getBaseValue();
                    mob.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(defaultSpeed * newMovementSpeed);
                    IAttributeInstance flyingSpeedAttribute = mob.getEntityAttribute(SharedMonsterAttributes.FLYING_SPEED);
                    if (flyingSpeedAttribute != null) {
                        double defaultSpeedFlight = flyingSpeedAttribute.getBaseValue();
                        mob.getEntityAttribute(SharedMonsterAttributes.FLYING_SPEED).setBaseValue(defaultSpeedFlight * newMovementSpeed);
                    }
                    i = 0;
                    break;

                case SIGHT:
//                    System.out.println(EnumBuffType.SIGHT);
                    // TODO в некоторых сценариях механика зрения может зависеть и от других параметров, не только от этого атрибута
                    if (restoreMode)
                        break;
                    double baseSight = mob.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).getBaseValue();
                    float sightMultTemp = 1F;
                    for (float eachLevel : getBuffMultipliersForLevels(buff.type)) {
                        if (i >= buff.buffLevel)
                            break;
                        sightMultTemp *= eachLevel;
                        i++;
                    }
                    mob.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(baseSight * sightMultTemp);
                    i = 0;
                    break;
            }
        }

        for (AbilityBase ability : lordData.abilities) {
//            if (ability.abilityName.equals("sapper")) {
//                playersContactedWithSapper.add(lordData.targetPlayer);
//            }
            ability.applyAbility(mob, lordData.targetPlayer);
        }
//        initAbilityAITask(mob, lordData.abilities);

        for (LordBuff buff : lordData.buffs) {
            buffsForLord.computeIfAbsent(
                    EntityKey.getKey(mob)
                    , k -> new ArrayList<>()
            ).add(buff);
        }

//        ShieldInitPacket shieldInitPacket = new ShieldInitPacket(
//                (short) mob.dimension,
//                mob.getEntityId()
//        );
//        System.out.println("Shield init packet is: " + shieldInitPacket);
//        NETWORK.sendTo(shieldInitPacket, mob.getServer().getPlayerList().getPlayerByUsername(lordData.targetPlayer));
    }

    public static List<AbilityBase> sortLordAbilities(List<AbilityBase> abilities, EntityLiving mob) {
        List<AbilityBase> sorting = new ArrayList<>();

        for (AbilityBase ability : abilities) {
            List< Class<? extends AbilityBase> > orderedKeys = new ArrayList<>(AbilityManager.allAbilitiesWithCategories.keySet());
            for (Class<? extends AbilityBase> clazz : orderedKeys) {
                if (clazz.isAssignableFrom(ability.getClass())) {
                    sorting.add(ability);
                    break;
                }
            }
        }

        LordEvents.abilitiesForLord.put(
                EntityKey.getKey(mob),
                sorting
        );

        return sorting;
    }

    private static void saveLordDataToNBT(Lord lordData, EntityLiving mob) {
        mob.getEntityData().setTag(LORD_DATA_NBT_TAG, lordData.toNBT());

//        ALL_LORDS.computeIfAbsent(
//                mob.dimension,
//                k -> new IntOpenHashSet()
//        ).add(mob.getEntityId());
    }

    private static void addLordToCollection(final Lord lordData, final EntityLiving mob) {
        ALL_LORDS.computeIfAbsent(
                mob.dimension,
                k -> new LongOpenHashSet()
//        ).add(mob.getEntityId());
        ).add(TimeBasedUniqueKey.getTBUK(mob));
    }

    public static void syncDataOnClient(Lord lordData, EntityLiving lord) {
        if (lord.world.isRemote) {
            return;
        }

        List<String> abilities = new ArrayList<>();
        for (AbilityBase ability : lordData.abilities) {
            abilities.add(ability.abilityName);
        }

//        Map<Byte, Byte> buffs = new HashMap<>();
        Byte2ByteOpenHashMap buffs = new Byte2ByteOpenHashMap();
        for (LordBuff buff : lordData.buffs) {
            buffs.put(
                    buff.type.getByteValue(),
                    (byte) buff.buffLevel
            );
        }

        final ClientLordDataPacket syncResponse;
        if (isLordDataHiddenForClients(lord, lordData)) {
//            syncResponse = ; // TODO опция - специальные данные, чтобы показать только часть
            if (showOnlyParticlesForClients(lord)) {
                syncResponse = ClientLordDataPacket.SHOW_ONLY_PARTICLES(lord.getEntityId(), lordData.level);
            } else {
                syncResponse = null;
            }

        } else {
            syncResponse = new ClientLordDataPacket(
                    lord.getEntityId(),
                    lordData.level,
                    abilities,
                    buffs
            );
//        if (debug) { System.out.println("syncResponse is: " + syncResponse); }
        }

        // TODO Если передавать данные о каждом лорде каждому игроку на сервере, это создаст излишний трафик
        // TODO Если передавать данные только ближайшим игрокам - лорд станет невидимым для игроков, которые позже переместились близко к нему
//        for (EntityPlayerMP playerMP : FMLCommonHandler.instance().getMinecraftServerInstance().getPlayerList().getPlayers()) {
//        for (EntityPlayerMP player : getNearbyPlayers(lord)) {
        if (syncResponse != null) {
            for (EntityPlayerMP player : lord.getServer().getPlayerList().getPlayers()) {
                NETWORK.sendTo(syncResponse, player);
            }
        }
    }

//    public static void restoreLordFeaturesFromNBT(EntityLiving mob) {
//        //
//    }

    public static void updateLastDamageTookTimeStamp(Entity entity) {
        long timeStamp = (long) entity.ticksExisted / 20;
        LORD_LAST_TIMESTAMP_DAMAGE_TOOK.put(
                EntityKey.getKey(entity),
                timeStamp
        );
        entity.getEntityData().setLong(LORD_LAST_TIMESTAMP_DAMAGE_TOOK_NBT_TAG, timeStamp);
    }

}