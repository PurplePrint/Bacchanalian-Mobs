package com.purplerupter.bacchanalianmobs.aaalib.util.enumutils;

import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public interface SerializableEnum {
    /**
     * Получает индекс enum в массиве его значений.
     *
     * @return индекс значения enum.
     */
    default byte getByteValue() {
        try {
            return (byte) ((Enum<?>) this).ordinal();

        } catch (Exception e) {
            if (debug) {
                System.err.println("Invalid use of " + SerializableEnum.class.getSimpleName() + " interface!");
                e.printStackTrace();
            }
            Crash.crashGame();
            return Byte.MIN_VALUE;
        }
    }

    /**
     * Получает enum по индексу из массива его значений.
     *
     * @param <E>   тип enum.
     * @param clazz класс enum.
     * @param value байтовое значение.
     * @return enum, соответствующий байтовому значению.
     * @throws IllegalArgumentException если индекс вне диапазона.
     */
    static <E extends Enum<E> & SerializableEnum> E fromByte(Class<E> clazz, byte value) {
        E[] constants = clazz.getEnumConstants();
        if (value < 0 || value >= constants.length) {
            throw new IllegalArgumentException("Invalid byte value for " + clazz.getSimpleName() + ": " + value);
        }
        return constants[value];
    }


    /**
     * Возвращает строковое представление enum.
     * По умолчанию — имя константы.
     */
    default String toJsonString() {
        return ((Enum<?>) this).name();
    }

    /**
     * Универсальный метод десериализации строки в enum.
     *
     * @param <E>   тип enum
     * @param clazz класс enum
     * @param value строка (обычно из JSON)
     * @return соответствующий enum
     * @throws IllegalArgumentException если значение не найдено
     */
//    static <E extends Enum<E> & SerializableEnum> E fromJsonString(Class<E> clazz, String value) {
//        for (E constant : clazz.getEnumConstants()) {
//            if (constant.name().equals(value)) {
//                return constant;
//            }
//        }
//        throw new IllegalArgumentException("Unexpected value: " + value);
//    }

    static <E extends Enum<E> & SerializableEnum> E fromJsonString(final Class<E> clazz, final String value) {
        for (final E constant : clazz.getEnumConstants()) {
            final String actualName;

            if (constant instanceof NamedEnum) {
                actualName = ((NamedEnum) constant).getActualName();
            } else {
                actualName = constant.name();
            }

            if (actualName.equals(value)) {
                return constant;
            }
        }
        throw new IllegalArgumentException("Unexpected value: " + value);
    }
}