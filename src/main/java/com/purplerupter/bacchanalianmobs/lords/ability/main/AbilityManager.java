package com.purplerupter.bacchanalianmobs.lords.ability.main;

import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedPlayerData;
import com.purplerupter.bacchanalianmobs.etc.datastorage.RaidSpecificLordConfig;
import com.purplerupter.bacchanalianmobs.lords.ability.*;
import net.minecraft.entity.EntityLiving;

import javax.annotation.Nullable;
import java.util.*;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.aaalib.util.other.ProcessClassNameAndPrefix.processName;
import static com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase.processAbilityName;

public class AbilityManager {

    /**
     * TODO это хранилище нужно лишь потому, что Set<> для ключей настоящего хранилища не поддерживает индексы
     */
    private static final List< Class<? extends AbilityBase> > allAbilityClasses = new ArrayList<>();
//    public static final Map< Class<? extends AbilityBase>, List<AbilityCategory> > allAbilitiesWithCategories = new HashMap<>();
    public static final Map< Class<? extends AbilityBase>, List<AbilityCategory>> allAbilitiesWithCategories = new LinkedHashMap<>();

    public static final Map< Class<? extends AbilityBase>, Byte > abilityPriorities = new HashMap<>();
    public static final byte DEFAULT_PRIORITY = 1;

    public static void initAbilities() {
        allAbilitiesWithCategories.put(AbilityOmniscience.class,
                Arrays.asList(AbilityCategory.PASSIVE, AbilityCategory.AWARENESS, AbilityCategory.OVERPOWERED));
        allAbilitiesWithCategories.put(AbilityHunter.class,
                Arrays.asList(AbilityCategory.PASSIVE, AbilityCategory.AWARENESS));

        allAbilitiesWithCategories.put(AbilityVampire.class,
                Arrays.asList(AbilityCategory.OFFENSE, AbilityCategory.PASSIVE, AbilityCategory.PLAYER_AFFECT));
        allAbilitiesWithCategories.put(AbilityShield.class,
                Arrays.asList(AbilityCategory.DEFENSE, AbilityCategory.PASSIVE, AbilityCategory.IMMUNE_AND_SENSITIVE, AbilityCategory.OVERPOWERED));
        allAbilitiesWithCategories.put(AbilityPingpong.class,
                Arrays.asList(AbilityCategory.PASSIVE, AbilityCategory.PLAYER_AFFECT, AbilityCategory.IMMUNE_AND_SENSITIVE));
        allAbilitiesWithCategories.put(AbilityChorus.class,
                Arrays.asList(AbilityCategory.PASSIVE, AbilityCategory.DEFENSE, AbilityCategory.MOVE_PLAYER));
        allAbilitiesWithCategories.put(AbilityThorns.class,
                Arrays.asList(AbilityCategory.DEFENSE, AbilityCategory.PASSIVE, AbilityCategory.PLAYER_AFFECT));
        allAbilitiesWithCategories.put(AbilityTrickster.class,
                Arrays.asList(AbilityCategory.ACTIVE, AbilityCategory.PLAYER_AFFECT, AbilityCategory.DEFENSE, AbilityCategory.ANTI_ABUSE, AbilityCategory.MOVE_MOB));

        allAbilitiesWithCategories.put(AbilityMagnet.class,
                Arrays.asList(AbilityCategory.OFFENSE, AbilityCategory.PASSIVE, AbilityCategory.PLAYER_AFFECT, AbilityCategory.MOVE_PLAYER));
        allAbilitiesWithCategories.put(AbilityJumper.class,
                Arrays.asList(AbilityCategory.AI_REQUIRED, AbilityCategory.ACTIVE, AbilityCategory.OFFENSE, AbilityCategory.MOVE_MOB, AbilityCategory.MOVE_PLAYER));
        allAbilitiesWithCategories.put(AbilityFrisky.class,
                Arrays.asList(AbilityCategory.AI_REQUIRED, AbilityCategory.ACTIVE, AbilityCategory.OFFENSE, AbilityCategory.MOVE_MOB));

        allAbilitiesWithCategories.put(AbilityStrangler.class,
                Arrays.asList(AbilityCategory.OFFENSE, AbilityCategory.PASSIVE));
        allAbilitiesWithCategories.put(AbilitySapper.class,
                Arrays.asList(AbilityCategory.AI_REQUIRED, AbilityCategory.OFFENSE, AbilityCategory.ACTIVE));
        allAbilitiesWithCategories.put(AbilityAlchemist.class,
                Arrays.asList(AbilityCategory.OFFENSE, AbilityCategory.ACTIVE));

        allAbilitiesWithCategories.put(AbilityBlazeShoot.class,
                Arrays.asList(AbilityCategory.AI_REQUIRED, AbilityCategory.ACTIVE, AbilityCategory.OFFENSE, AbilityCategory.SHOOTING));
        allAbilitiesWithCategories.put(AbilityFrozenShoot.class,
                Arrays.asList(AbilityCategory.AI_REQUIRED, AbilityCategory.ACTIVE, AbilityCategory.OFFENSE, AbilityCategory.SHOOTING));

        allAbilitiesWithCategories.put(AbilityHydra.class,
                Arrays.asList(AbilityCategory.SUMMON, AbilityCategory.PLAYER_AFFECT));
        allAbilitiesWithCategories.put(AbilityMinions.class,
                Arrays.asList(AbilityCategory.SUMMON, AbilityCategory.PASSIVE, AbilityCategory.PLAYER_AFFECT));

        allAbilitiesWithCategories.put(AbilityBooster.class,
                Arrays.asList(AbilityCategory.PASSIVE, AbilityCategory.PLAYER_AFFECT, AbilityCategory.DEFENSE, AbilityCategory.MOVE_PLAYER));
        allAbilitiesWithCategories.put(AbilityOverheat.class,
                Arrays.asList(AbilityCategory.PASSIVE, AbilityCategory.ACTIVE, AbilityCategory.ENVIRONMENT, AbilityCategory.OFFENSE, AbilityCategory.DEFENSE, AbilityCategory.IMMUNE_AND_SENSITIVE, AbilityCategory.BUFF_AND_DEBUFF));
        allAbilitiesWithCategories.put(AbilityLumen.class,
                Arrays.asList(AbilityCategory.PASSIVE, AbilityCategory.BUFF_AND_DEBUFF, AbilityCategory.ENVIRONMENT));
        allAbilitiesWithCategories.put(AbilityHighway.class,
                Arrays.asList(AbilityCategory.PASSIVE, AbilityCategory.MOVE_MOB, AbilityCategory.BUFF_AND_DEBUFF));
        allAbilitiesWithCategories.put(AbilityKnockback.class,
                Arrays.asList(AbilityCategory.DEFENSE, AbilityCategory.PASSIVE, AbilityCategory.PLAYER_AFFECT, AbilityCategory.MOVE_PLAYER));

        allAbilityClasses.addAll(allAbilitiesWithCategories.keySet());

        for (Class<? extends AbilityBase> clazz : allAbilityClasses) {
            abilityPriorities.put(clazz, DEFAULT_PRIORITY);
        }
        // TODO настроить ручками, когда понадобится
    }

    public static List<AbilityCategory> getCategoriesForAbility(Class<? extends AbilityBase> abilityClass) {
        if (!allAbilitiesWithCategories.containsKey(abilityClass)) {
            return Arrays.asList(AbilityCategory.DEFAULT);
        }
        return allAbilitiesWithCategories.get(abilityClass);
    }


//    public static List<AbilityBase> getAbilitiesForLord(EntityLiving mob, int level, EntityPlayer targetPlayer)
//    public static List<AbilityBase> getAbilitiesForLord(EntityLiving mob, int level, EntityPlayer targetPlayer, RaidSpecificLordConfig raidConfig)
    public static List<AbilityBase> getAbilitiesForLord(EntityLiving mob, int level, CachedPlayerData targetPlayerData, RaidSpecificLordConfig raidConfig)
            throws InstantiationException, IllegalAccessException {

        List<AbilityBase> abilities;

        List<String> abilitiesNames = new ArrayList<>();
        List<String> forcedAbilities = new ArrayList<>();
        List<String> bannedAbilities = new ArrayList<>();

        boolean outOfLimit = false;
        boolean hideForced = false;
        if (raidConfig != null) {
            outOfLimit = raidConfig.forcedAbilitiesOutOfLimit;
            hideForced = raidConfig.hideForcedAbilities;
        }

        if (raidConfig != null) {
            if (raidConfig.bannedAbilities != null) {
                bannedAbilities = raidConfig.bannedAbilities;
            }
            if (raidConfig.forcedAbilities != null) {
                if (!outOfLimit) {

                    if (raidConfig.forcedAbilities.size() > level) {
                        if (debug) { System.out.println("List of forced abilities: " + raidConfig.forcedAbilities +
                                " is too big! It is more than level " + level + " for this lord. Only " + level + " first of them will be added."); }
                        for (int i = 0; i < level; i++) {
                            forcedAbilities.add( raidConfig.forcedAbilities.get(i) );
                        }

                    } else {
                        forcedAbilities.addAll(raidConfig.forcedAbilities);
                    }
                } else {
                    forcedAbilities.addAll(raidConfig.forcedAbilities);
                }
            }
        }

        // Учесть запреты, предусмотренные конфигом, и исключить из списка способности, которые конфликтуют вместе.
        // Затем заполнить пустое место в списке новыми случайно выбранными способностями
        boolean stopLoop = false;
        while ( !stopLoop && (abilitiesNames == null || abilitiesNames.isEmpty() || abilitiesNames.size() != level) ) {

            abilitiesNames = addForcedToAbilities(abilitiesNames, forcedAbilities);
            if (abilitiesNames.size() == level) {
                if (debug) { System.out.println("Enough. Exit the loop."); }
                stopLoop = true;
                continue;
            }

//            abilitiesNames = getRandomAbilitiesForLevel(level, mob, targetPlayerData, abilitiesNames, bannedAbilities, forcedAbilities);
            // 'targetPlayer' не используется внутри 'getRandomAbilitiesForLevel'.
            abilitiesNames = getRandomAbilitiesForLevel(level, mob, abilitiesNames, bannedAbilities, forcedAbilities);
            if (debug && abilitiesNames.size() < level) {
                System.out.println("WARNING: Abilities count is " + abilitiesNames.size() + " and it's not enough for this level " + level + "!!!");
            }
            abilitiesNames = processBannedCases(mob, abilitiesNames, bannedAbilities, forcedAbilities);
            if (abilitiesNames.size() == level) {
                if (debug) { System.out.println("Enough. Exit the loop."); }
                stopLoop = true;
                continue;
            }

            if (abilitiesNames.size() > level && !outOfLimit) {
                System.out.println("Size of abilities names list is more than level! Size: " + abilitiesNames.size() + ", level: " + level);
                abilitiesNames = null;
//                stopLoop = true;
                continue;
            }

        }

        if (abilitiesNames.isEmpty()) {
            if (debug) { System.out.println("Abilities list is empty! Something went wrong, cannot make this mob a lord!"); }
            return null;
        }

        abilities = getAbilityListByNames(abilitiesNames);

        if (hideForced) {
            for (AbilityBase ability : abilities) {
                if (forcedAbilities.contains(ability.abilityName)) {
                    ability.visibility = false;
                }
            }
        }

        return abilities;
    }

    // Сформировать список случайно выбранных способностей с нуля или добавить способности в уже имеющийся, но неполный список
    private static List<String> getRandomAbilitiesForLevel(int level, EntityLiving mob,
                                                           List<String> abilityList, List<String> bannedAbilities, List<String> forcedAbilities) {
        if (debug) { System.out.println("Get random abilities for level..."); }

        if (abilityList == null) {
            abilityList = new ArrayList<>();
        }

        //        int startFrom;

//        if (abilityList.isEmpty()) {
//            count = level;
//            startFrom = 0;
//        } else {
//            count = level - abilityList.size();
//            startFrom = abilityList.size();
//        }
        if (debug) { System.out.println("Required count is: " + level); }
        if (debug && !abilityList.isEmpty()) { System.out.println("Already existed abilities (forced abilities for raid): " + abilityList.size()); }
//        if (debug && startFrom > 0) { System.out.println("Filling in missing items in the list"); }

//        for (short i = 0; i < level; i++) {
        for (int i = abilityList.size(); i < level; i++) {
            // Выбрать способность случайно. Исключить дубликаты уже выбранных способностей
            String contender = null;
            int maxTries = allAbilityClasses.size() * 3;
            int currentTry = 0;
            while (contender == null
                    || abilityList.contains(contender)
                    || bannedAbilities.contains(contender)
                    || forcedAbilities.contains(contender))
            {
                contender = processName(
                        allAbilityClasses.get(
                                mob.world.rand.nextInt(allAbilityClasses.size())
                        ), AbilityBase.ABILITY_NAME_PREFIX);
                currentTry++;

                if (currentTry >= maxTries) {
                    if (debug) { System.out.println("Too many tries to gen new unique ability! Give up!"); }
                    break;
                }
            }

            if (contender != null && !forcedAbilities.contains(contender) && !bannedAbilities.contains(contender) &&!abilityList.contains(contender)) {
                abilityList.add(contender);
            }
        }

        if (debug) { System.out.println("The ability list is: " + abilityList); }
        return abilityList;
    }

    private static List<String> processBannedCases(EntityLiving lord, List<String> rawList, List<String> bannedAbilities, List<String> forcedAbilities) {
        if (debug) { System.out.println("Process banned cases..."); }

        for (String ability : rawList) {
            if (forcedAbilities.contains(ability)) {
                continue;
            }
            if (bannedAbilities.contains(ability)) {
                rawList.remove(ability);
                continue;
            }
        }

        // Unique cases
        if (rawList.contains(processAbilityName(AbilityHunter.class)) && rawList.contains(processAbilityName(AbilityOmniscience.class))) {
            rawList = processConflictedAbilities(rawList, forcedAbilities,
                    Arrays.asList(processAbilityName(AbilityHunter.class), processAbilityName(AbilityOmniscience.class)) );
        }

        if (rawList.contains(processAbilityName(AbilityJumper.class)) && rawList.contains(processAbilityName(AbilityFrisky.class))) {
            rawList = processConflictedAbilities(rawList, forcedAbilities,
                    Arrays.asList(processAbilityName(AbilityJumper.class), processAbilityName(AbilityFrisky.class)) );
        }

        return rawList;
    }

    private static List<String> processConflictedAbilities(List<String> rawList, List<String> forcedAbilities, List<String> conflictedAbilities) {
//        List<Integer> alreadyProcessed = new ArrayList<>();
        List<String> kicked = new ArrayList<>();
        for (int i = 0; i < conflictedAbilities.size(); i++) {
//            if (alreadyProcessed.contains(i)) {
//                continue;
//            }
            if (forcedAbilities.contains( conflictedAbilities.get(i) )) {
//                alreadyProcessed.add(i);
                continue;
            }
            kicked.add( conflictedAbilities.get(i) );
        }
        rawList.removeAll(kicked);
        return rawList;
    }

    private static List<String> addForcedToAbilities(List<String> rawList, List<String> forced) {
//        if (debug) { System.out.println("Process forced abilities..."); }
//        if (debug) { System.out.println("The list is: " + rawList + ", the forced list is: " + forced); }
        rawList.addAll(forced);
        return rawList;
    }

    public static List<AbilityBase> getAbilityListByNames(List<String> names)
            throws InstantiationException, IllegalAccessException {
        final List<AbilityBase> abilities = new ArrayList<>();

//        for (Class<? extends AbilityBase> clazz : allAbilitiesWithCategories.keySet()) {
        for (Class<? extends AbilityBase> clazz : getAllClasses()) {
            if (names.contains( processAbilityName(clazz) )) {
                AbilityBase ability = clazz.newInstance(); // TODO передать индивидуальные настройки. Надо ли?
                abilities.add(ability);
            }
        }

        if (debug) { System.out.println("Abilities total count is: " + abilities.size() + ", ability list is: "); }
        if (debug) {
            for (AbilityBase abilityBase : abilities) {
                System.out.println(abilityBase.toString());
            }
        }
        return abilities;
    }

    @Nullable
    public static AbilityBase getAbilityByName(final String abilityName) {
        for (final Class<? extends AbilityBase> clazz : getAllClasses()) {
            if (abilityName.equals(processAbilityName(clazz))) {
                try {
                    return clazz.newInstance();

                } catch (Exception e) {
                    return null;
                }
            }
        }

        return null;
    }

    public static final Set<Class<? extends AbilityBase>> getAllClasses() {
        return allAbilitiesWithCategories.keySet();
    }

}
