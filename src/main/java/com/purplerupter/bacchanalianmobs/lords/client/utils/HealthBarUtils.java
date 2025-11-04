package com.purplerupter.bacchanalianmobs.lords.client.utils;

import static com.purplerupter.bacchanalianmobs.lords.client.config.ClientConfig.levelColors;

public class HealthBarUtils {

    public static int getColorByLevel(int level) {
        level -= 1;
        if (level < 0 || level > levelColors.size()) {
            return 0x000000;
        }
        return levelColors.get(level);
//        return 0x776960;
    }

}
