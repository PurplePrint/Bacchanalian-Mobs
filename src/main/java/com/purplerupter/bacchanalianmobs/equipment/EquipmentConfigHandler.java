package com.purplerupter.bacchanalianmobs.equipment;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedPlayerData;
import com.purplerupter.bacchanalianmobs.aaalib.config.PurpleConfigHandler;
import com.purplerupter.bacchanalianmobs.aaalib.config.ConfigConstants;
import com.purplerupter.bacchanalianmobs.aaalib.systems.multipliers.Multipliers;
import com.purplerupter.bacchanalianmobs.aaalib.util.math.IntFromFloatPlusOne;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.utils.DifficultyScale;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobEquipment;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.EntityLiving;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Loader;

import javax.annotation.Nullable;
import java.io.File;
import java.util.*;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.dynamicdifficulty.utils.NearbyDifficulty.getNearbyDifficulty;

public final class EquipmentConfigHandler extends PurpleConfigHandler {

    public static final String fileName = "equipment.json";

    public static EquipmentConfigHandler HANDLER;

    public static final String APPOINTMENTS = "Appointments";
    public static final String NONE = "NONE";
    public static final String ITEM_GROUP_NAME = "Item Group Name";
    public static final String ITEM_GROUPS = "Item Groups";
    public static final String BASIC_CHANCE = "Basic Chance";

    public static final int MAXIMUM_SLOTS = 6;

    public EquipmentConfigHandler(final File configDir) {
        super(configDir, fileName);
    }

    public static void setInstance(final File configDir) {
        setInstance(new EquipmentConfigHandler(configDir));
    }

    public static void setInstance(final EquipmentConfigHandler instance) {
        HANDLER = instance;
    }

//    public static boolean isRuleFor(final String mobID) {
//        return HANDLER.isAnyRuleForMob(mobID);
//    }

    public static CustomMobEquipment processEquipment(final EntityLiving livingEntity, final String entityID, final @Nullable CachedPlayerData playerData) {
        if (HANDLER.skipThisMob(livingEntity, entityID)) {
            return null;
        }

        ItemStack helmet = null;
        ItemStack chestplate = null;
        ItemStack leggings = null;
        ItemStack feet = null;
        ItemStack mainHand = null;
        ItemStack offHand = null;

//        final Set<EnumSlotType> slotTypes = createNewSet();
        final Map<EnumSlotType, String> appointments = new EnumMap<>(EnumSlotType.class); // TODO enum to primitive ???

        // Получить правила, содержащие 'Appointments' (Назначения) - назначение правила к слоту, в формате сырого JSON
        final Set<JsonObject> matchingRules = HANDLER.getMatchingRules(
                ConfigConstants.RULES, -1, livingEntity, entityID, playerData
        );
//        final Set<JsonObject> matchingRules = HANDLER.getMatchingRules(
//                ConfigConstants.RULES, livingEntity, entityID, playerData, slotTypes
//        );
        int rulesSize = matchingRules.size();

        if (matchingRules == null) {
            if (debug) { System.err.println("Something went wrong: set of matching rules is null"); }
            if (CommonConfig.debugCrashGame) {
                Crash.crashGame();
            }
            return null;
        }

        boolean stop = false;
        // Правил может быть несколько - нужен цикл
        while (!stop) {

            // Парсинг сырых строк JSON в удобный для работы enum, и также сохранение Назначений под ключом
            for (final JsonObject rule : matchingRules) {
                if (rulesSize <= 0) {
                    // Такой вот костыль, потому что удалять элементы из коллекции во время итерации нельзя
                    break;
                }
                rulesSize--;

                if (extractSlotsFromRule(rule, appointments)) { // Этот метод заполняет Map-у 'appointments', без return т.к. ссылка
                    // Если все 6 слотов уже выбраны - преждевременно завершить итерацию
                    break;
                }
            }

            int appointmentsSize = appointments.size();
            for (final EnumSlotType slotType : appointments.keySet()) {
//                System.out.println("Appointments size: " + appointmentsSize); // TODO remove debug
                if (appointmentsSize <= 0) {
                    // Такой вот костыль, потому что удалять элементы из коллекции во время итерации нельзя
                    stop = true; // Больше обрабатывать нечего - Завершить цикл
                    break;
                }

                appointmentsSize--;

                if (!applyAppointment(appointments.get(slotType), livingEntity, entityID, playerData)) {
                    // Если конфиг недействительный, или условие не пройдено - пропустить
                    continue;
                }
                final String appointmentName = appointments.get(slotType);

                // Сырой JSON-конфиг для выбранного Назначения
                final JsonObject appointment = getAppointment(appointmentName);
                if (appointment == null) {
                    // Недействительные - пропустить
                    continue;
                }

                final boolean apply; // Выбрать Назначение или нет

                boolean force = false;
                if (HANDLER.appliedByConditions(
                        appointment,
                        entityID, livingEntity, playerData, true
                )) {
                    // У этого назначения пройдены условия для принудительного выбора. Назначение будет выбрано вне зависимости от шанса и обычных условий.
                    force = true;
                }

                if (force) {
                    apply = true;

                } else {
                    // На этом этапе тоже есть условия
                    final boolean conditionsPassed = HANDLER.appliedByConditions(appointment, entityID, livingEntity, playerData);
                    if (!conditionsPassed) {
                        apply = false;

                    } else {

                        // Получить базовый шанс.
                        byte basicChance;
                        if (HANDLER.invalidContent(appointment, BASIC_CHANCE, JsonContentType.INT)) {
                            // Недействительный конфиг - значит шанс равен 0
                            // TODO add debug
//                            apply = false;
                            basicChance = 0;
                        } else {

//                            basicChance = (byte) Math.min(100, appointment.get(BASIC_CHANCE).getAsInt());
                            basicChance = processChanceCapHighest(appointment.get(BASIC_CHANCE).getAsInt());
                        }

                        // Множители от сложности
                        if (basicChance > 0) {
//                            if (!HANDLER.invalidConfigSection(appointment, ConfigConstants.DIFFICULTY_MULTIPLIER)) {
//                                final JsonObject multiplier = appointment.getAsJsonObject(ConfigConstants.DIFFICULTY_MULTIPLIER); // TODO излишняя нагрузка на память или нет?
//
//                                final double difficultyMax = multiplier.get(ConfigConstants.DIFFICULTY_MAX).getAsDouble();
//                                final double difficultyMin = multiplier.get(ConfigConstants.DIFFICULTY_MIN).getAsDouble();
//                                final double targetDifficulty = multiplier.get(ConfigConstants.TARGET_DIFFICULTY).getAsDouble();
//
//                                final double currentDifficulty = getNearbyDifficulty(livingEntity, (byte)1); // TODO заменить на новый!!!
//
//                                basicChance = DifficultyScale.scaleDifficulty(
//                                        difficultyMax, difficultyMin, targetDifficulty, basicChance, currentDifficulty
//                                );
//                            }

                            basicChance = (byte) IntFromFloatPlusOne.getIntFromDouble(
                                    basicChance * Multipliers.getMultiplierFromJsonRule(
                                            appointment, BASIC_CHANCE, livingEntity
                                    )
                            );
                        }

//                        if (basicChance > 0) {
//                            // Случайный выбор - да/нет, на основе шанса
//                            apply = livingEntity.getRNG().nextInt(100) < basicChance;
//
//                        } else {
//                            apply = false;
//                        }
                        apply = isPassedByChance(basicChance, livingEntity);

                    }
                }

                // Это Назначение выбрано!
                if (apply) {

                    // Имя для группы предметов
                    final String itemGroupName = getItemGroupName(appointmentName);
                    if (itemGroupName == null) {
                        // TODO add debug
                        // Группа предметов недействительна - значит, назначение тоже недействительно. Пропустить.
                        continue;
                    }

                    // Сырой JSON группы предметов
                    final JsonArray itemGroup = getItemGroup(itemGroupName);
                    if (itemGroup == null) {
                        // TODO add debug
                        continue;
                    }

                    ItemStack itemStack = null;

                    // Перебрать все предметы в текущей группе. Выбран может быть только один.
                    int itemGroupSize = itemGroup.size();
                    for (final JsonElement element : itemGroup) {
//                        System.out.println("Item group Size: " + itemGroupSize); // TODO remove debug
                        if (itemGroupSize <= 0) {
                            break;
                        }
                        itemGroupSize--;

                        // Каждый предмет - это JsonArray, где есть ID предмета, базовый шанс, так же могут быть множители сложности для шанса и данные о зачаровании.
                        if (!element.isJsonArray()) {
                            // TODO add debug
                            continue;
                        }

                        itemStack = getItemStackFromSingleArray(
                                element.getAsJsonArray(),
                                livingEntity, playerData
                        );
                        if (itemStack != null)
                            break;
                    }

                    if (itemStack != null && !itemStack.isEmpty()) {
                        // Положить в возвращаемый конфиг!
                        switch (slotType) {
                            case MAIN_HAND:
                                mainHand = itemStack;
                                break;
                            case OFF_HAND:
                                offHand = itemStack;
                                break;
                            case HEAD:
                                helmet = itemStack;
                                break;
                            case CHEST:
                                chestplate = itemStack;
                                break;
                            case LEGS:
                                leggings = itemStack;
                                break;
                            case FEET:
                                feet = itemStack;
                                break;
                        }
                    }
                }

                if (allSlotsFilled(
                        mainHand, offHand, helmet, chestplate, leggings, feet
                )) {
                    // Все слоты заполнены - больше нет смысла перебирать. Выход из цикла.
                    stop = true; // Больше обрабатывать нечего - Завершить цикл
                    break;
                }
            }

            if (stop) {
                break;
            }

            if (rulesSize <= 0) {
                // Правила кончились - выйти из цикла
                break;
            }

        }

        return new CustomMobEquipment(
                helmet, chestplate, leggings, feet,
                mainHand, offHand
        );
    }

//    private static boolean extractSlotsFromRule(final JsonObject rule, final Set<EnumSlotType> alreadyExistedSet) {
    private static boolean extractSlotsFromRule(final JsonObject rule, final Map<EnumSlotType, String> appointments) {
        // 'boolean' здесь - это сообщение остановиться, потому что назначения для всех слотов уже собраны, добавлять больше нечего

        if (HANDLER.invalidConfigSection(rule, APPOINTMENTS)) {
            return false;
        }

//        final Set<EnumSlotType> slotsInRule = createNewSet();

        for (final Map.Entry<String, JsonElement> entry : rule.getAsJsonObject(APPOINTMENTS).entrySet()) {
            final EnumSlotType slotType = EnumSlotType.getFromString(entry.getKey());
            if (slotType.invalid()) {
                // Ключ недействительный
                // TODO add debug
                continue;
            }
            if (entry.getValue().getAsString().equals(NONE)) {
                // В этом правиле, данному слоту ничего не назначено
                continue;
            }

//            appointments.add(slotType);
            appointments.put(slotType, entry.getValue().getAsString());

            if (appointments.size() >= MAXIMUM_SLOTS) {
                return true;
            }
        }

        return false;
    }

    private static boolean applyAppointment(
            final String appointmentName,
            final EntityLiving entity, final String mobID, final @Nullable CachedPlayerData targetPlayer
    ) {
        if (HANDLER.invalidConfigSection(
                HANDLER.getConfigData(), APPOINTMENTS
        )) {
            // TODO add debug
            if (CommonConfig.debugCrashGame) {
                Crash.crashGame();
            }
            return false;
        }
        if (HANDLER.invalidConfigSection(
                getAppointmentsSection(), appointmentName
        )) {
            // TODO add debug
            return false;
        }

        final JsonObject appointment = getAppointmentsSection().getAsJsonObject(appointmentName);
        if (!HANDLER.appliedByConditions(appointment, mobID, entity, targetPlayer)) {
            // TODO add debug
            return false;
        }

        return true;
    }

    private static JsonObject getAppointment(final String appointmentName) {
//        if (HANDLER.invalidConfigSection(APPOINTMENTS)) {
//            // TODO add debug
//            return null;
//        }
        if (HANDLER.invalidConfigSection(getAppointmentsSection(), appointmentName)) {
            // TODO add debug
            return null;
        }

        return getAppointmentsSection().getAsJsonObject(appointmentName);
    }

    private static String getItemGroupName(final String appointmentName) {
        // Излишняя проверка - уже была раньше
//        if (HANDLER.invalidConfigSection(getAppointmentsSection(), appointmentName)) {
//            return null;
//        }
        return getAppointmentsSection().getAsJsonObject(appointmentName).get(ITEM_GROUP_NAME).getAsString();
    }

    private static JsonArray getItemGroup(final String itemGroupName) {
        if (HANDLER.invalidConfigSection(getItemGroupsSection(), itemGroupName, true)) {
            // TODO add debug
            return null;
        }
        return getItemGroupsSection().getAsJsonArray(itemGroupName);
    }

    private static @Nullable ItemStack getItemStackFromSingleArray(
            final JsonArray singleItemArray,
            final EntityLiving entity, final @Nullable CachedPlayerData targetPlayer
    ) {
        if (singleItemArray == null) {
            return null;
        }

        final EnumItemArrayConfig itemConfigMode = EnumItemArrayConfig.getByLength(singleItemArray.size());
        if (itemConfigMode.invalid()) {
            // TODO add debug
            return null;
        }

        // На случай, если предмет отсутствует в игре (его мод отсутствует в сборке)
        try {
            if (!Loader.isModLoaded(
                    singleItemArray.get(0)
                            .getAsString()
                            .split(":")[0]
            )) {
                return null;
            }

        } catch (Exception e) {
            return null;
        }

        final ItemStack itemStack;
        // TODO Несколько зачарований на один предмет!!! Пока что - может быть только одно.
        //  Задачи на будущее
        final Enchantment enchantment;

//        final int chance = Math.max(0,
//                getItemChance(singleItemArray, itemConfigMode, entity, targetPlayer)
//        );
        final byte chance = processChanceCapLowest(getItemChance(singleItemArray, itemConfigMode, entity, targetPlayer));
        // TODO debug print chance
//        final boolean passedByChance = entity.getRNG().nextInt(100) < chance;
//        final boolean passedByChance;
//        if (chance >= 100) {
//            passedByChance = true;
//        } else if (chance <= 0) {
//            passedByChance = false;
//        } else {
//            passedByChance = entity.getRNG().nextInt(100) < chance;
//        }
        final boolean passedByChance = isPassedByChance(chance, entity);

        if (passedByChance) {
            try {
                itemStack = new ItemStack(Item.getByNameOrId(singleItemArray.get(0).getAsString()));

                if (itemConfigMode.enchant()) {
                    // TODO Несколько зачарований на один предмет!!! Пока что - может быть только одно.
                    //  Задачи на будущее
                    enchantment = Enchantment.getEnchantmentByLocation(
                            singleItemArray.get(itemConfigMode.getEnchantIdIndex()).getAsString()
                    );
                    itemStack.addEnchantment(
                            enchantment, singleItemArray.get(itemConfigMode.getEnchantLevelIndex()).getAsInt()
                    );
                }

                return itemStack;

            } catch (Exception e) {
                // TODO add debug
                e.printStackTrace();
                if (CommonConfig.debugCrashGame) {
                    Crash.crashGame();
                }
                return null;
            }

        }

        return null;
    }

    private static JsonObject getAppointmentsSection() {
        return HANDLER.getConfigData().getAsJsonObject(APPOINTMENTS);
    }

    private static JsonObject getItemGroupsSection() {
        return HANDLER.getConfigData().getAsJsonObject(ITEM_GROUPS);
    }

    private static int getItemChance(
            final JsonArray singleItemArray, final EnumItemArrayConfig itemConfigMode,
            final EntityLiving entity,
            final @Nullable CachedPlayerData targetPlayer
    ) {
        boolean difficultyScale = false;

        byte chance = 0;

        // TODO индексы, отсчет от 0 или от 1
        switch (itemConfigMode) {
            case SIMPLE:
            case SIMPLE_ENCHANT:
//                return singleItemArray.get(1).getAsInt();
                return processChanceCapHighest(singleItemArray.get(1).getAsInt());
            case DIFFICULTY_SCALE:
            case DIFFICULTY_SCALE_ENCHANT:
                difficultyScale = true;
                break;
        }

        // Невозможно получить сложность, если нет данных целевого игрока
        if (difficultyScale && targetPlayer == null) {
//            return singleItemArray.get(1).getAsInt();
            return processChanceCapHighest(singleItemArray.get(1).getAsInt());
        }

        if (difficultyScale) {
            final double difficultyMin = singleItemArray.get(2).getAsDouble();
            final double difficultyMax = singleItemArray.get(3).getAsDouble();
            final double targetDifficulty = singleItemArray.get(4).getAsDouble();
//            final byte targetChance = (byte) Math.min(singleItemArray.get(5).getAsByte(), 100);
            final byte targetChance = processChanceCapHighest(singleItemArray.get(5).getAsByte());

            final double nearbyDifficulty = getNearbyDifficulty(entity, (byte)1); // TODO переделать метод полностью. А может, я уже его переделал?

            return DifficultyScale.scaleDifficulty(difficultyMax, difficultyMin, targetDifficulty, targetChance, nearbyDifficulty);
        }

        return Integer.MIN_VALUE;
    }

    private static byte processChanceCapHighest(final int input) {
        return (byte) Math.min(100, input);
    }

    private static byte processChanceCapLowest(final int input) {
        return (byte) Math.max(0, input);
    }

    private static boolean isPassedByChance(final byte chance, final EntityLiving entity) {
        return isPassedByChance(chance, entity.getRNG());
    }

    private static boolean isPassedByChance(final byte chance, final Random random) {
        if (chance >= 100) {
            return true;
        } else if (chance <= 0) {
            return false;
        } else {
            return random.nextInt(100) < chance;
        }
    }

    private static boolean allSlotsFilled(
            final ItemStack mainHand, final ItemStack offHand,
            final ItemStack head, final ItemStack chest, final ItemStack legs, final ItemStack feet
    ) {
        return slotFilled(mainHand) && slotFilled(offHand)
                && slotFilled(head) && slotFilled(chest) && slotFilled(legs) && slotFilled(feet);
    }

    private static boolean slotFilled(final ItemStack slot) {
        return slot != null && !slot.isEmpty();
    }

    public enum EnumSlotType {
        HEAD,
        CHEST,
        LEGS,
        FEET,
        MAIN_HAND,
        OFF_HAND,

        INVALID
        ;

        public boolean valid() {
            return this != INVALID;
        }

        public boolean invalid() {
            return this == INVALID;
        }

        public static EnumSlotType getFromString(final String string) {
            // TODO remove
//            for (E constant : EnumSlotType.getEnumConstants()) {
//                if (constant.name().equals(value)) {
//                    return constant;
//                }
//            }

            for (final EnumSlotType value : EnumSlotType.values()) {
                if (value.name().equals(string)) {
                    return value;
                }
            }

            return INVALID;
        }
    }

    private static Set<EnumSlotType> createNewSet() {
        return EnumSet.noneOf(EnumSlotType.class);
    }

    public enum EnumItemArrayConfig{
        SIMPLE,
        SIMPLE_ENCHANT,
        DIFFICULTY_SCALE,
        DIFFICULTY_SCALE_ENCHANT,

        INVALID
        ;

        public boolean invalid() {
            return this == INVALID;
        }

        public boolean enchant() {
            return this == SIMPLE_ENCHANT || this == DIFFICULTY_SCALE_ENCHANT;
        }

        public byte getEnchantIdIndex() {
            switch (this) {
                case SIMPLE_ENCHANT:
                    return (byte) 2;
                case DIFFICULTY_SCALE_ENCHANT:
                    return (byte) 6;
            }

            return Byte.MIN_VALUE;
        }

        public byte getEnchantLevelIndex() {
            switch (this) {
                case SIMPLE_ENCHANT:
                    return (byte) 3;
                case DIFFICULTY_SCALE_ENCHANT:
                    return (byte) 7;
            }

            return Byte.MIN_VALUE;
        }

        public static EnumItemArrayConfig getByLength(final int arrayLength) {
            switch (arrayLength) {
                case 2:
                    return SIMPLE;
                case 4:
                    return SIMPLE_ENCHANT;
                case 6:
                    return DIFFICULTY_SCALE;
                case 8:
                    return DIFFICULTY_SCALE_ENCHANT;

                default:
                    return INVALID;
            }
        }
    }

}