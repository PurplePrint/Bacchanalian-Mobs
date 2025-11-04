package com.purplerupter.bacchanalianmobs.aaalib.config.util;

import com.google.gson.JsonElement;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class ProcessArray {
    public static int getNumberByIndexOrAsIs(JsonElement number, byte index) {
        if (number.isJsonPrimitive()) {
            return number.getAsInt();
        } else {

            if (number.isJsonArray()) {
                return number.getAsJsonArray().get(index + 2).getAsInt();
            }
        }

        if (debug) { System.out.println("Error! Unable to parse " + number + "as integer or as integers JsonArray."); }
        return 0;
    }
}
