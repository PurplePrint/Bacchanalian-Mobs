package com.purplerupter.bacchanalianmobs.aaalib.exec;

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

/**
 * Обозначает, что метод может быть вызван асинхронно
 */
@Target({ElementType.CONSTRUCTOR, ElementType.METHOD})
public @interface AsyncCallIsPossible {

}