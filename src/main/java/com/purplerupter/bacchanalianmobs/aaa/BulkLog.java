package com.purplerupter.bacchanalianmobs.aaa;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

public class BulkLog {
    private static final Map<String, Long> messageRepeatMap = new HashMap<>();
    private static final Map<String, Long> messageTimestampMap = new HashMap<>();

    private static final Logger LOGGER = LogManager.getLogger(getName());

    private static String getName() {
        return BulkLog.class.getSimpleName();
    }

    public static void log(final String string) {
        if (!messageRepeatMap.containsKey(string)) {
            messageRepeatMap.put(string, 0L);
        }
        messageRepeatMap.put(
                string,
                messageRepeatMap.get(string) + 1
        );

        if (!messageTimestampMap.containsKey(string)) {
            messageTimestampMap.put(string, time());
        }

        if (messageTimestampMap.containsKey(string)) {
            final long timeDiff = time() - messageRepeatMap.get(string).longValue();
            if (timeDiff >= 1_000) {
                LOGGER.info(prefix(string) + string);
                messageTimestampMap.remove(string);
                messageRepeatMap.remove(string);
            }
        }
    }

    private static long time() {
        return System.currentTimeMillis();
    }

    private static String prefix(final String string) {
        return "[Repeated " + messageRepeatMap.get(string) + " times]";
    }
}