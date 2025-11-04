package com.purplerupter.bacchanalianmobs.aaalib.util.i18n;

import net.minecraft.client.resources.I18n;

public class NormalFallback {
    public static String getI18nOrFallback(TranslationType type, String key) {
        String translateKey = type.getValue() + key;
        String i18n = I18n.format(translateKey);

        if (i18n.equals(translateKey)) {
            return key;
        } else {
            return i18n;
        }
    }
}
