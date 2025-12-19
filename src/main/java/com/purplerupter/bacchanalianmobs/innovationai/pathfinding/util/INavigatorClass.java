package com.purplerupter.bacchanalianmobs.innovationai.pathfinding.util;

import net.minecraft.pathfinding.PathNavigate;

import javax.annotation.Nonnull;

/**
 * Продвинутый навигатор не является прямой альтернативой ванильным наследникам PathNavigate,
 * однако, разные экземпляры могут иметь разные настройки и свойства,
 * что делает их примерно сопоставимыми с ванильной классификацией.
 */
public interface INavigatorClass {
    void setSimilarNavigatorClass(@Nonnull Class<? extends PathNavigate> navigatorClass);

    @Nonnull
    Class<? extends PathNavigate> getSimilarNavigatorClass();
}