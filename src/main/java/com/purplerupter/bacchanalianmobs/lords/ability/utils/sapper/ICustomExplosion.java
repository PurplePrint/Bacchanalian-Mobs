package com.purplerupter.bacchanalianmobs.lords.ability.utils.sapper;

import net.minecraft.entity.EntityLiving;

public interface ICustomExplosion {
    default void setSapper(final EntityLiving sapper) {
        this.setSapperClass(sapper.getClass());
    }
    void setSapperClass(final Class<? extends EntityLiving> clazz);

    Class<? extends EntityLiving> getSapperClass();

    void setNoDamageToMonsters(boolean flag);
    boolean isNoDamageToMonsters();
}