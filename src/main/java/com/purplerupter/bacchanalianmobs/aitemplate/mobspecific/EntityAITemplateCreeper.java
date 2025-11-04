package com.purplerupter.bacchanalianmobs.aitemplate.mobspecific;

import com.purplerupter.bacchanalianmobs.aitemplate.EntityAITemplate;
import net.minecraft.entity.monster.EntityCreeper;

public abstract class EntityAITemplateCreeper extends EntityAITemplate {

    /**
     * Field hiding: плохая практика, но иного выхода нет. ООП в Java (в особенности для Minecraft) - говно.
     */
    protected final EntityCreeper entity;

    public EntityAITemplateCreeper(final EntityCreeper entity) {
        super(entity);
        this.entity = entity;
    }
}