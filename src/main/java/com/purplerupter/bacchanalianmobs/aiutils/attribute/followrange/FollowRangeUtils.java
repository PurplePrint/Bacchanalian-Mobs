package com.purplerupter.bacchanalianmobs.aiutils.attribute.followrange;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.aiutils.main.OtherConstants;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;

public class FollowRangeUtils {

    public static final String NORMAL_FOLLOW_RANGE_TAG_NAME = OtherConstants.DEFAULT_VALUE_TAG_PREFIX + "FollowRange";
    public static final String modified = "Modified";
    public static final String MODIFIED_FOLLOW_RANGE_TAG_NAME = BacchanalianMobs.NBT_PREFIX + modified + "FollowRange";

    /**
     * Выполняется раньше всех в событии EntityJoinWorldEvent. Оригинальное значение 'FOLLOW_RANGE', не изменённое никаким кодом этого мода
     */
    public static void setNormalFollowRangeForEntity(EntityLiving entity) {
        if (entity.getEntityData().hasKey(NORMAL_FOLLOW_RANGE_TAG_NAME)) {

            try {
                entity.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(
                        entity.getEntityData().getDouble(NORMAL_FOLLOW_RANGE_TAG_NAME)
                );
                entity.getEntityData().removeTag(NORMAL_FOLLOW_RANGE_TAG_NAME);

            } catch (Exception e) {
                e.printStackTrace();
            }

        }
    }

    public static double getAndSaveNormalFollowRange(EntityLiving entity) {
        if (entity == null) {
            return 0D;
        }

        IAttributeInstance followRange = entity.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE);
        if (followRange == null) {
            return 0D;
        }

        final double attributeValue = followRange.getAttributeValue();
        final double baseValue = followRange.getBaseValue();

        if (!entity.getEntityData().hasKey(NORMAL_FOLLOW_RANGE_TAG_NAME)) {
            // Потому что другие элементы игры (моды и пр.), вносящие изменения в итоговое значение атрибута, будут вызваны повторно после перезапуска сервера,
            // Они должны менять исходное значение, а не модифицированное.
            entity.getEntityData().setDouble(NORMAL_FOLLOW_RANGE_TAG_NAME, baseValue);
        }

        // Потому что 'return' этого метода будет вызван после того, как другие элементы игры (моды и пр.) внесут изменения.
        return attributeValue;
    }

    public static void changeFollowRange(EntityLiving entity, double newValue) {
        if (entity == null) {
            return;
        }

        IAttributeInstance followRange = entity.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE);
        if (followRange == null) {
            return;
        }

        followRange.setBaseValue(newValue);

        // TODO нужно ли, и зачем?
        entity.getEntityData().setDouble(MODIFIED_FOLLOW_RANGE_TAG_NAME, newValue);
    }
}
