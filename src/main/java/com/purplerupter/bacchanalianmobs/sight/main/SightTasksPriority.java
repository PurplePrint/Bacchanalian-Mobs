package com.purplerupter.bacchanalianmobs.sight.main;

public class SightTasksPriority {

    public static final int LOWEST_NORMAL_TARGET_SELECTION_PRIORITY = 3;

    // Точный вариант X-Ray'я в приоритете над неточным
    public static final int XRAY_EXACT_PRIORITY_FOR_ABILITY_HUNTER = LOWEST_NORMAL_TARGET_SELECTION_PRIORITY + 1;

    public static final int XRAY_CACHED_PRIORITY_BASE = LOWEST_NORMAL_TARGET_SELECTION_PRIORITY + 2; // ability hunter + new lower
    public static final int XRAY_CACHED_PRIORITY_FOR_ABILITY_OMNISCIENCE = XRAY_CACHED_PRIORITY_BASE;
    public static final int XRAY_CACHED_PRIORITY_FOR_BEACON = XRAY_CACHED_PRIORITY_BASE + 1;

    // Поиск нового игрока-маяка только если реальные X-Ray задачи не смоги выбрать цель для атаки
    public static final int BEACON_FINDER_TASK_PRIORITY = LOWEST_NORMAL_TARGET_SELECTION_PRIORITY + 1 + 2 + 1; // ability hunter + 2 for xray cached + new lower

}
