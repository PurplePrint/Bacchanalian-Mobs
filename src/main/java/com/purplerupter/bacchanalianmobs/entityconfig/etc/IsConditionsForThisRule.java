package com.purplerupter.bacchanalianmobs.entityconfig.etc;

public class IsConditionsForThisRule {
    public static boolean isConditionsForThisRule(String ruleName) {
        String[] array = ruleName.split(":");
        if (array.length >= 2) {
            if (array[array.length - 1].equals("Conditions")) {
                return true;
            }
        }

        return false;
    }

    public static String processRuleName(String ruleName) {
        String[] array = ruleName.split(":");
        if (array.length >= 2) {
            if (array.length == 2) {
                return array[0];
            } else {
                StringBuilder result = new StringBuilder();
                for (int i = 0; i < array.length - 1; i++) {
                    if (i > 0) {
                        result.append(":");
                    }
                    result.append(array[i]);
                }
                return result.toString();
            }
        }

        return ruleName;
    }
}
