package com.purplerupter.bacchanalianmobs.raid.scheduler;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;

public class RaidSchedulerConfig {
    //      Интервал между рейдами (в днях)
    // Поскольку рейды начинаются ночью, все дни кроме последнего это полные сутки, а последний это световой день, в ночь после которого и начнётся рейд
    public static int intervalBetweenRaids = 3;

    //      Начало и длительность
    public static int raidNightPadding = 5; // Временной отступ (в тиках). Рейды начинаются ночью
    public static int raidDuration; // TODO из конфига, разное для разных пресетов

    //      Условия для начала рейда
    // Разрешённые измерения
    // TODO из конфига
//    public static List<Short> raidReadyDimensions = new ArrayList<>(Arrays.asList(
//            (short) 0,
//            (short) 10
//    ));
    public static final IntOpenHashSet raidReadyDimensions = new IntOpenHashSet(new int[] {
            0,
            10
    });
    // Насколько далеко игрок может отойти от точки домашнего спавна, чтобы считаться находящимся у себя дома.
    // (Множитель от дальности прорисовки.)
    /**
     * Однако, несмотря на хранение опций в формате чанков, код вычисления дальности работает с блоками
     */
    public static float homeAreaRadiusMult = 1.5F;
    // Минимальное расстояние (в чанках) от домашней точки спавна, чтобы считаться домашней областью. Множитель не может быть меньше.
    public static int homeAreaRadiusMinimum = 16;
    // Считать ли Якорь Путешественника точкой спавна. Контент из Better Player Respawn
    public static boolean isTravelersAnchorSuitable = true;
    // Для Якоря Путешественника - другой радиус (предполагается, что меньший)
    public static float travelersAnchorRadiusMult = 1;
    public static int travelersAnchorRadiusMinimum = 8;
    // Считать ли мировой спавн точкой спавна, чтобы находясь там рейд мог начаться
    public static boolean isWorldSpawnSuitable = true;
    // Мировой спавн считается подходящим только если у игрока нет никакой другой точки спавна
    public static boolean worldSpawnSuitableIfNothingElse = true;
    // по аналогии с параметрами выше
    public static float worldSpawnAreaRadiusMult = 1.5F;
    public static int worldSpawnAreaRadiusMin = 20;

    //      Отсроченные рейды
    /**
     Если игрок слишком долго находился вдали от точки спавна, то по возвращении домой рейд случится в ближайшую ночь.
     Даже если после возвращения игрок уйдёт далеко.
     */
    // Радиус вокруг домашней точки спавна, в который должен войти игрок после длительного отсутствия, чтобы это считалось возвращением домой
//    public static int returnHomeRadius = 0; // если 0 - используется два параметра ниже
    // Вместо жестко заданного количества чанков - масштабировать Домашний Радиус
    public static float returnHomeRadiusMult = 0.5F;
    // Множитель не может быть меньше этого количества чанков.
    public static int returnHomeRadiusMinimum = 10;
    /**
     Если игрок возрождается на Якоре Путешественника, он возвращается в его Радиус.
     Игрок должен покинуть Радиус вокруг Якоря за это время, чтобы отсроченный рейд не произошёл.
     Значение '0' отключает эту функцию.
     (Количество тиков) (совместимо с Extended Days)
     */
    public static int travelersAnchorSafeTimeAfterRespawn = 12000;

    //      Телепортация игрока из неподходящего измерения к точке спавна в оверворлде
    // Телепортировать игрока принудительно, если он во время рейда находится в неподходящем измерении дольше чем это количество секунд
    public static int secondsBeforeTeleport = 180;
}
