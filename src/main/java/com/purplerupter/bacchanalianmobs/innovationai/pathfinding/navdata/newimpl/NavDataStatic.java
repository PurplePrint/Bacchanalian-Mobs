//package com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.newimpl;
//
//public class NavDataStatic {
//    // Высота потолков вычисляется иначе
////    /**
////     * Расстояние между этой клеткой и клеткой над ней,
////     * непосредственное количество пустых блоков "где можно стоять"
////     */
////    public static float ceilingHeight(long data) {
////
////    }
//
//
//    // Набор проходимых клеток хранится отдельно
////    /**
////     * Можно ли пройти
////     * Дополнительные состояния клетки возможны, даже если клетка проходима
////     */
////    public static boolean isWalkable(long data) {
////
////    }
//
//
//    /**
//     * Полностью ли пустая
//     * Не противоречит isWalkable() - если клетка завалена мусором, снегом, кустами,
//     * она не будет пустой, но будет проходимой
//     */
//    public static boolean isEmpty(long data) {
//
//    }
//
//    /**
//     * "Да" если занята однородной бесформенной массой как бы мелких частиц (снег, пепел),
//     * "Нет" если занята небольшим предметом, мусором.
//     */
//    public static boolean isFilledByBulk(long data) {
//
//    }
//
//    /**
//     * Загромождена ли эта клетка мусором (хлам, препятствие, мелкий предмет, куст).
//     * Это не то же самое что и масса (см. выше)
//     */
//    public static boolean isOccupied(long data) {
//
//    }
//
//    /**
//     * Полная пустота, без опоры (пола) снизу
//     */
//    public static boolean isVoid(long data) {
//
//    }
//
//    // Набор занятых клеток хранится отдельно
////    /**
////     * Заблокирована ли эта клетка полностью
////     * (скала, стена)
////     */
////    public static boolean isBlocked(long data) {
////
////    }
//
//
//    /**
//     * Любая жидкость в любом состоянии
//     */
//    public static boolean isAnyLiquid(long data) {
//
//    }
//
//    /**
//     * Стоит разделять жидкость на потоки и источники
//     */
//    public static boolean isLiquidSource(long data) {
//
//    }
//
//    public static boolean isLiquidFlow(long data) {
//
//    }
//
//    /**
//     * Глубоко под поверхностью жидкости, в её толще
//     * TODO чёткие определения глубины, которой достаточно
//     */
//    public static boolean isDeepLiquid(long data) {
//
//    }
//
//    /**
//     * Поверхность жидкости.
//     * То есть - блок воздуха непосредственно над блоком жидкости
//     */
//    public static boolean isLiquidSurface(long data) {
//
//    }
//
//
//    public static boolean isDoor(long data) {
//
//    }
//
//    public static boolean isDoorOpen(long data) {
//
//    }
//
//    /**
//     * Есть или нет на двери "замок", мешающий открывать её нежеланным посетителям, или нет
//     */
//    public static boolean isPossibleToOpenDoor(long data) {
//
//    }
//
//
//    /**
//     * Опасности
//     */
//
//    public static boolean isAnyDanger(long data) {
//        // Проверяет наличие 'ture' для любого бита опасности
//    }
//
//    public static boolean isDangerHot(long data) {
//
//    }
//
//    public static boolean isDangerCryo(long data) {
//
//    }
//
//    public static boolean isDangerSharp(long data) {
//
//    }
//
//    public static boolean isAnyNegativeSplashPotion(long data) {
//
//    }
//
//    public static boolean isDangerForUndeadPositiveSplashPotion(long data) {
//        // Некоторые зелья могут оказывать положительный эффект на обычных мобов и игрока,
//        // но негативный эффект на монстров (нежить)
//    }
//
//    public static boolean isDangerWither(long data) {
//
//    }
//
//    public static boolean isDangerVenom(long data) {
//
//    }
//
//    public static boolean isDangerBioHazard(long data) {
//
//    }
//
//    public static boolean isDangerVirus(long data) {
//
//    }
//
//    public static boolean isDangerRadiation(long data) {
//
//    }
//
//    public static boolean isDangerIndustrialPollution(long data) {
//
//    }
//
//    public static boolean isDangerEntropy(long data) {
//
//    }
//
//    public static boolean isDangerMagic(long data) {
//
//    }
//
//    /**
//     * Отдельные флаги для каждой фракции чужих захватчиков
//     */
//    public static boolean isDangerInvasiveXenos$SRParasites(long data) {
//
//    }
//
//    public static boolean isDangerInvasiveXenos$Other(long data) {
//
//    }
//
//    public static boolean isAnyInvasiveXenos(long data) {
//        // Проверяет 'true' для любой опасности чужих захватчиков
//    }
//}