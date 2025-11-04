package com.purplerupter.bacchanalianmobs.lords.client.utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.purplerupter.bacchanalianmobs.etc.proxy.ClientProxy.client;
import static com.purplerupter.bacchanalianmobs.lords.client.utils.ArabicToRoman.arabicToRoman;

public class TextMaxWidth {

    private static final List<String> ALPHABET = Arrays.asList(
            "A", "B", "C", "D", "E", "F",
            "G", "H", "I", "J", "K", "L",
            "M", "N", "O", "P", "Q", "R",
            "S", "T", "U", "V", "W", "X",
            "Y", "Z"
    );

    public static int getMaxTextWidth(int maxValue, byte mode) {

        if (client == null) {
            return 0;
        }

        int oldMaxValue = 0;
        for (int i = 1; i <= maxValue; i++) {
            int newTextWidth = client.fontRenderer.getStringWidth(getTextForMode(i, maxValue, mode));
            if (oldMaxValue < newTextWidth) {
                oldMaxValue = newTextWidth;
            }
        }
        return oldMaxValue;
    }

    private static String getTextForMode(int number, int maxValue, byte mode) {
        switch (mode) {
            case 1:
                // Roman numerals
                return arabicToRoman(number);
            case 2:
                // Arabic numbers
                return String.valueOf(number);
            case 3:
                // Alphabet
                List<String> range = ALPHABET.subList(0, maxValue - 1);
                List<String> reverse = new ArrayList<>();
                for (int i = range.size() - 1; i == 0; i--) {
                    reverse.add(range.get(i));
                }
                return reverse.get(number);
            default:
                return "0";
        }
    }
}
