package com.purplerupter.bacchanalianmobs.lords.buff.main;

import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedPlayerData;
import com.purplerupter.bacchanalianmobs.lords.ability.AbilityHighway;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import com.purplerupter.bacchanalianmobs.lords.buff.*;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.FMLCommonHandler;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.*;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

import static com.purplerupter.bacchanalianmobs.aaalib.util.other.ProcessClassNameAndPrefix.*;

public class BuffManager {
    private static final String BUFF_PREFIX_NAME = "Buff";

    public static final int BUFF_POINTS_PER_LEVEL = 6;

    public static final int NEW_BUFF_COST = 4;
    public static final float NEW_BUFF_CHANCE_MULTIPLIER = 1.2F;
    public static final int ALL_BUFF_VARIANTS = EnumBuffType.values().length; // 6

    public static final int BUFF_LEVELS_FROM_POINT = 2;
    public static final int MAX_BUFF_LEVEL = 10;

    public static final Map< Class<? extends LordBuff>, EnumBuffType > allBuffClasses = new HashMap<>();

    public static void loadBuffClasses() {
        allBuffClasses.put(BuffHealth.class, EnumBuffType.HEALTH);
        allBuffClasses.put(BuffRegeneration.class, EnumBuffType.REGENERATION);
        allBuffClasses.put(BuffEnvironmentDamage.class, EnumBuffType.ENVIRONMENT_DAMAGE);
        allBuffClasses.put(BuffDamage.class, EnumBuffType.ATTACK_DAMAGE);
        allBuffClasses.put(BuffMovementSpeed.class, EnumBuffType.MOVEMENT_SPEED);
        allBuffClasses.put(BuffSight.class, EnumBuffType.SIGHT);
    }

//    public static List<LordBuff> getBuffsForLord(EntityLiving mob, int level, EntityPlayer targetPlayer) {
//    public static List<LordBuff> getBuffsForLord(EntityLiving mob, int level, EntityPlayer targetPlayer, List<AbilityBase> abilities) {
    public static List<LordBuff> getBuffsForLord(EntityLiving mob, int level, CachedPlayerData targetPlayer, List<AbilityBase> abilities) {
        int buffPoints = level * BUFF_POINTS_PER_LEVEL;

        // Как минимум один баф обязателен (если достаточно очков)
        int buffsCount = 0;
        if (buffPoints >= NEW_BUFF_COST) {
            buffsCount += 1;
            buffPoints -= NEW_BUFF_COST;
        }

        int totalBuffLevels = 1; // The minimum

        if (buffsCount > 0 && buffPoints > 0) {
            // Увеличить уровень одного из уже имеющихся бафов, или, с малым шансом, добавить новый баф
            while (buffPoints > 0) {

                if (buffPoints >= NEW_BUFF_COST && buffsCount < ALL_BUFF_VARIANTS) {
                    int rnd = mob.world.rand.nextInt(100);
                    int threshold = (int) ( 100F / (ALL_BUFF_VARIANTS - 1) * NEW_BUFF_CHANCE_MULTIPLIER * getMultiplierForNewBuff(buffsCount) );
                    if (rnd <= threshold) {
                        // Добавить новый баф
                        buffsCount += 1;
                        buffPoints -= NEW_BUFF_COST;
                        continue;
                    }
                }

                totalBuffLevels += BUFF_LEVELS_FROM_POINT;
                buffPoints -= 1;

            }
        } else {
            if (debug) { System.out.println("Amount of buff points for level " + level + " is: " + buffPoints +
                    " and it's not enough to give any another buff for this lord"); }
        }

        if (debug) { System.out.println("All buffs: " + buffsCount + ", all buff levels: " + totalBuffLevels); }

        // Выбрать случайные бафы в нужном количестве
//        List<String> buffNames = getRandomBuffs(buffsCount, mob, targetPlayer, abilities);
        // 'targetPlayer' не используется в 'getRandomBuffs'.
        List<String> buffNames = getRandomBuffs(buffsCount, mob, abilities);
        if (buffNames == null || buffNames.isEmpty()) {
            System.err.println("Buff names is null or empty!");
            return null;
        }

        if (buffNames.size() < buffsCount) {
            if (debug) { System.out.println("One or more buffs were not added. The freed points will be redistributed among the remaining ones."); }
            totalBuffLevels += NEW_BUFF_COST * (buffsCount - buffNames.size());
        }

        List<LordBuff> buffList = null;
        try {
            // Получить бафы по их именам и случайно распределить очки уровней между всеми бафами
            buffList = getBuffsAndLevels(buffNames, totalBuffLevels, mob.world.rand);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return buffList;
    }

//    public static void processUnavailableBuffTypes() {
//
//    }

    public static float getMultiplierForNewBuff(int buffsCount) {
        if (buffsCount == 1)
            return 1;

        float mult = 1;
        for (int i = 0; i < buffsCount; i++) {
//            mult *= 0.8F;
            mult *= 0.7F;
        }
        return mult;
    }

////    private static List<String> getRandomBuffs(int buffsCount, EntityLiving mob, EntityPlayer targetPlayer, List<AbilityBase> abilities) {
//    private static List<String> getRandomBuffs(int buffsCount, EntityLiving mob, List<AbilityBase> abilities) {
//        if (debug) { System.out.println("Get random buffs..."); }
//        if (debug) { System.out.println("Required count is: " + buffsCount); }
//        List<String> buffList = new ArrayList<>();
//
//        for (short i = 0; i < buffsCount; i++) {
//            // Выбрать баф случайно. Исключить дубликаты уже выбранных способностей. Исключить бафы, конфликтные для некоторых способностей/мобов
//            String contender = null;
//            int tries = allBuffClasses.keySet().size() * 8;
//            while (contender == null || buffList.contains(contender)) {
//                contender = processName(
//                        new ArrayList<>(allBuffClasses.keySet()).get(
//                                mob.world.rand.nextInt(allBuffClasses.size())
//                        ), BUFF_PREFIX_NAME);
//
//                if (kickByConflictedAbility(contender, abilities, mob)) {
//                    contender = null;
//                }
//                tries--;
//                if (tries <= 0) {
//                    if (debug) { System.out.println("Unable to select Buff. Probably too many buffs have already been selected," +
//                            "and the 'kick' method cannot avoid excluding a buff due to a conflicting ability."); }
//                    break;
//                }
//            }
//
//            if (contender != null) {
//                buffList.add(contender);
//            }
//        }
//
//        if (buffList.size() != buffsCount) {
//            if (debug) { System.out.println("Invalid buffs count! " + buffList.size() + " instead of " + buffsCount); }
////            return null;
//            return buffList;
//        }
//
//        if (debug) { System.out.println("The buff list is: " + buffList); }
//        return buffList;
//    }

    private static List<String> getRandomBuffs(int buffsCount, EntityLiving mob, List<AbilityBase> abilities) {
        if (debug) { System.out.println("Get random buffs... Required count is: " + buffsCount); }
        List<String> buffList = new ArrayList<>();

        for (short i = 0; i < buffsCount; i++) {
            // Выбрать баф случайно. Исключить дубликаты уже выбранных способностей. Исключить бафы, конфликтные для некоторых способностей/мобов
//            String contender = null;
//            int tries = allBuffClasses.keySet().size() * 8;
//            while (contender == null || buffList.contains(contender)) {
//                contender = processName(
//                        new ArrayList<>(allBuffClasses.keySet()).get(
//                                mob.world.rand.nextInt(allBuffClasses.size())
//                        ), BUFF_PREFIX_NAME);
//
//                if (kickByConflictedAbility(contender, abilities, mob)) {
//                    contender = null;
//                }
//                tries--;
//                if (tries <= 0) {
//                    if (debug) { System.out.println("Unable to select Buff. Probably too many buffs have already been selected," +
//                            "and the 'kick' method cannot avoid excluding a buff due to a conflicting ability."); }
//                    break;
//                }
//            }
//
//            if (contender != null) {
//                buffList.add(contender);
//            }

            String contender = null;
            int tries = allBuffClasses.size() * 8;
            List<Class<? extends LordBuff>> availableClasses = new ArrayList<>(allBuffClasses.keySet());

            while (tries-- > 0 && contender == null) {
                if (availableClasses.isEmpty())
                    break;

                int idx = mob.world.rand.nextInt(availableClasses.size());
                Class<? extends LordBuff> clazz = availableClasses.get(idx);
                String name = processName(clazz, BUFF_PREFIX_NAME);

                if (buffList.contains(name)) {
                    availableClasses.remove(idx);
                    continue;
                }

                if (!kickByConflictedAbility(name, abilities, mob)) {
                    contender = name;
                }
                // иначе — пробуем снова
            }

            if (contender != null) {
                buffList.add(contender);
            }
        }

        if (buffList.size() != buffsCount) {
            if (debug) { System.out.println("Invalid buffs count! " + buffList.size() + " instead of " + buffsCount); }
//            return null;
            return buffList;
        }

        if (debug) { System.out.println("The buff list is: " + buffList); }
        return buffList;
    }

    private static boolean kickByConflictedAbility(String lordBuffContender, List<AbilityBase> abilities, EntityLiving mob) {
        // TODO запрет на повышение FOLLOW_RANGE для мобов у которых он и так большой

        if (lordBuffContender.equals(processName(BuffMovementSpeed.class, BUFF_PREFIX_NAME))) {
            for (AbilityBase ability : abilities) {
                if (ability instanceof AbilityHighway) {
                    return true;
                }
            }
        }

        return false;
    }

    private static List<LordBuff> getBuffsAndLevels(List<String> names, int totalBuffLevels, Random random)
            throws NoSuchMethodException, InstantiationException, IllegalAccessException, InvocationTargetException {
        // TODO remove debug
        if (names.size() != new HashSet<>(names).size()) {
            String debugString = "[Bacchanalian Mobs] A problem report: Some mob has duplicate Buff names. List of all buffs: " + names;

            try {
                System.err.println(debugString);

                for (World world : FMLCommonHandler.instance().getMinecraftServerInstance().worlds) {
                    for (EntityPlayer player : world.playerEntities) {
                        player.sendMessage(new TextComponentString(debugString));
                    }
                }

            } catch (Exception e) {

            }
        }

        List<LordBuff> buffs = new ArrayList<>();

//        Map<String, Integer> levelsPerBuff = new HashMap<>();
//        Map<Integer, Integer> levelsPerBuffRaw = new HashMap<>();
        Object2IntOpenHashMap<String> levelsPerBuff = new Object2IntOpenHashMap<>();
        Int2IntOpenHashMap levelsPerBuffRaw = new Int2IntOpenHashMap();
        for (String element : names) {
//            levelsPerBuffRaw.put(names.indexOf(element), 0);
            levelsPerBuffRaw.put(names.indexOf(element), 1);
            totalBuffLevels -= 1;
        }
        if (totalBuffLevels < 0) {
            if (debug) { System.out.println("WARNING: Total levels less than zero after initiating all buffs with level 1!"); }
        }

        int buffCount = names.size();
        if (totalBuffLevels > MAX_BUFF_LEVEL * buffCount) {
            if (debug) { System.out.println("The total number of levels exceeds the allowed number for this amount of buffs."); }
            totalBuffLevels = MAX_BUFF_LEVEL * buffCount;
        }

//        List<Integer> completedBuffs = new ArrayList<>();
//        List<Integer> alreadyProcessed = new ArrayList<>();
        IntArrayList completedBuffs = new IntArrayList();
        IntArrayList alreadyProcessed = new IntArrayList();
        boolean exitLoop = false;
        while (totalBuffLevels > 0) {
            int rnd = random.nextInt(buffCount);

            if (!levelsPerBuffRaw.containsKey(rnd)) {
                /*
                Предотвращение NullPointerException (комментарий ниже), которое приводит к fallback на 'buffs = null'.
                TODO это не решение проблемы, а минимизация ущерба.
                 Насколько я могу судить, по=хорошему, не должно быть ситуаций, когда мапа не содержит этого 'rnd'.
                 */
                continue;
            }

            while (completedBuffs.contains(rnd)) {
                alreadyProcessed.add(rnd);
                rnd = random.nextInt(buffCount);

                if (alreadyProcessed.size() == completedBuffs.size()) {
                    exitLoop = true;
                    break;
                }
            }
            if (exitLoop) {
                break;
            }
            if (levelsPerBuffRaw.get(rnd) == MAX_BUFF_LEVEL) { // TODO java.lang.NullPointerException: Cannot invoke "java.lang.Integer.intValue()" because the return value of "java.util.Map.get(Object)" is null
                completedBuffs.add(rnd);
                continue;
            }

            levelsPerBuffRaw.put(
                    rnd,
                    levelsPerBuffRaw.get(rnd) + 1
            );
            totalBuffLevels--;
        }

        if (debug && totalBuffLevels > 0) {
            System.out.println("Some levels were not added to the buffs. Probably - all existing buffs are already at max level.");
        }

        for (int key : levelsPerBuffRaw.keySet()) {
            if (levelsPerBuffRaw.get(key) <= 0) {
                if (debug) { System.out.println("Buff with index " + key + " has too low level (x <= 0). Remove it."); }
                levelsPerBuffRaw.remove(key);
            }
        }

        for (int index : levelsPerBuffRaw.keySet()) {
            levelsPerBuff.put(
                    names.get(index),
                    levelsPerBuffRaw.get(index)
            );
        }
        levelsPerBuffRaw.clear(); // нужно ли?
        completedBuffs.clear(); // нужно ли?

        for (Class<? extends LordBuff> clazz : allBuffClasses.keySet()) {
            String name = processName(clazz, BUFF_PREFIX_NAME);
            if (names.contains(name)) {
                Constructor<? extends LordBuff> constructor = clazz.getConstructor(int.class);
                LordBuff buff = constructor.newInstance( levelsPerBuff.get(name) );
                buffs.add(buff);
            }
        }

        if (debug) { System.out.println("Buff list is: " + Arrays.toString( buffs.toArray() )); }
        return buffs;
    }

}
