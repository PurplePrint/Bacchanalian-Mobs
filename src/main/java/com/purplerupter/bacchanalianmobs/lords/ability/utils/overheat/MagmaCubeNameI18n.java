package com.purplerupter.bacchanalianmobs.lords.ability.utils.overheat;

import com.purplerupter.bacchanalianmobs.aaalib.util.i18n.I18nUtils;
import com.purplerupter.bacchanalianmobs.aaalib.util.i18n.TranslationType;

public class MagmaCubeNameI18n {
    public static String getMagmaCubeName() {
        return I18nUtils.getI18nOrFallback(TranslationType.ABILITIES, "convertedMagmaCubeNamePrefix");
    }
}