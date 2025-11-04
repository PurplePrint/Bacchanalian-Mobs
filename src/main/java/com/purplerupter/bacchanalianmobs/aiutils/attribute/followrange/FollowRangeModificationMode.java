package com.purplerupter.bacchanalianmobs.aiutils.attribute.followrange;

import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.SerializableEnum;

public enum FollowRangeModificationMode implements SerializableEnum {
    INVALID, // TODO значение по умолчанию, нужно ли?
    AI_SIGHT,
    AI_FEATURES,
    GENERAL_ENHANCE,
    LORD_ABILITY,
    LORD_BUFF,
    RAID
    ;
}
