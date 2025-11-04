package com.purplerupter.bacchanalianmobs.aaalib.provider.entity;

import net.minecraft.entity.Entity;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE) // применять к интерфейсу или классу
public @interface TargetEntityClass {
    Class<? extends Entity> value();
}