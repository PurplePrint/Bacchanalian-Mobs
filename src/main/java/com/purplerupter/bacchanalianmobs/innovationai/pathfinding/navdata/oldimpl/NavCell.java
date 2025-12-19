package com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.oldimpl;

/**
 * Представление одного блока из мира игры со всеми необходимыми свойствами
 */
public class NavCell {
    private int x;
    private int y;
    private int z;

    /**
     * Абстракция, представляющая свойства клетки в формате "ответы на конкретные вопросы".
     */
    ICellProps properties;
}