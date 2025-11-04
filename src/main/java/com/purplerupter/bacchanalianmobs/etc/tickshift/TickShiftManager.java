package com.purplerupter.bacchanalianmobs.etc.tickshift;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 Этот код определяет подходящую задержку перед выполнением методов, которые должны выполняться раз в N тиков.
 Таким образом, дорогие методы будут выполняться в разное время. Это значит, что нагрузка на процессор будет распределена равномерно,
 и получится избежать лагов, происходящих из-за бутылочного горлышка.
 */

public class TickShiftManager {
    private static final int shiftDefault = 3;
    public int shiftPerEachObject;

    public TickShiftManager() {
        this.shiftPerEachObject = shiftDefault;
    }
    public TickShiftManager(int shiftPerEachObject) {
        if (shiftPerEachObject <= 0) {
            shiftPerEachObject = 1;
        }
        this.shiftPerEachObject = shiftPerEachObject;
    }

    public Map<String, Integer> shiftMapping;
    private List<String> cachedMapping;

    public int getShiftForPlayer(String nickname) {
        return shiftMapping.get(nickname);
    }

    public void updateShiftMapping(List<String> playersToAdd, List<String> playersToRemove) {
        if (shiftMapping == null) {
            shiftMapping = new HashMap<>();
        }
        if (cachedMapping == null) {
            cachedMapping = new ArrayList<>();
        }

        if (playersToAdd != null) {
            for (String nickname : playersToAdd) {
                if (shiftMapping != null) {
                    if (shiftMapping.containsKey(nickname)) {
                        continue;
                    }
                }
                cachedMapping.add(nickname);
            }
        }

        if (playersToRemove != null) {
            for (String nickname : playersToRemove) {
                if (shiftMapping != null) {
                    shiftMapping.remove(nickname);
                }
                cachedMapping.remove(nickname);
            }
        }

        if (shiftMapping != null) {
            for (String nickname : shiftMapping.keySet()) {
                if (!cachedMapping.contains(nickname)) {
                    cachedMapping.add(nickname);
                }
            }

            shiftMapping.clear();
        }

        int totalCount = cachedMapping.size();
        for (int i = 0; i < totalCount; i++) {
            int shift = i * shiftPerEachObject;
            shiftMapping.put(cachedMapping.get(i), shift);
        }
    }
}
