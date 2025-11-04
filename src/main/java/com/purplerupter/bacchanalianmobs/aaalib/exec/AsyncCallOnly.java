package com.purplerupter.bacchanalianmobs.aaalib.exec;

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

/**
 * Указывает - "Этот код выполняется только асинхронно"
 */
@Target({ElementType.CONSTRUCTOR, ElementType.METHOD})
public @interface AsyncCallOnly {

}