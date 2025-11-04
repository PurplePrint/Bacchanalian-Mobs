package com.purplerupter.bacchanalianmobs.aaalib.datastructures.set;

import net.minecraft.entity.EntityLiving;

import java.util.Iterator;
import java.util.Random;
import java.util.Set;

public class RandomElement {
    public static <T> T getRandomElement(final Set<T> set, final EntityLiving entityLiving) {
        return getRandomElement(set, entityLiving.getRNG());
    }

    public static <T> T getRandomElement(final Set<T> set, final Random random) {
        if (set == null)
            return null;
        if (set.isEmpty())
            return null;

        if (random == null)
            return null;

        if (set.size() == 1) {
            for (final T onlyEntry : set) {
                return onlyEntry;
            }
        }

        final int index = random.nextInt(set.size()); // случайный индекс
        Iterator<T> iter = set.iterator();
        for (int i = 0; i < index; i++) {
            iter.next(); // просто пропускаем элементы
        }
        return iter.next(); // возвращаем нужный
    }
}