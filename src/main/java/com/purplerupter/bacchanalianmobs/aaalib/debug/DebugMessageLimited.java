package com.purplerupter.bacchanalianmobs.aaalib.debug;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

public class DebugMessageLimited {

    private static final Map<String, Long> messagesTimeoutMap = new HashMap<>();
    private static final Map<String, Integer> messagesRepeatsMap = new HashMap<>();
    private static final int DEFAULT_MESSAGE_INTERVAL = 20_000; // milliseconds

    public static void sendLimitedDebugMessage(final String message, final boolean useDebugMode, final EnumSOutMode mode) {
        if (message == null || message.isEmpty()) {
            return;
        }

        if (!useDebugMode || BacchanalianMobs.debug) {
            final @Nullable String processedMessage = messageLimitedRate(message);
            if (processedMessage == null) {
                return;
            }

            if (mode == EnumSOutMode.OUT) {
                System.out.println( processedMessage );

            } else if (mode == EnumSOutMode.ERR) {
                System.err.println( processedMessage );
            }
        }
    }

    @Nullable
    private static String messageLimitedRate(final String message) {
        final long currentTime = System.currentTimeMillis();
        final long lastTime = messagesTimeoutMap.computeIfAbsent(message, k -> 0L);
        if (currentTime - lastTime >= DEFAULT_MESSAGE_INTERVAL) { // TODO individual interval
            return "[This message was repeated " + getRepetitions(message) + " times, repetitions were hidden]   " + message;

        } else {
            increaseRepetitions(message);
            return null;
        }
    }

    private static int getRepetitions(final String message) {
        return messagesRepeatsMap.computeIfAbsent(message, k -> 0);
    }

    private static void increaseRepetitions(final String message) {
        messagesRepeatsMap.put(
                message,
                messagesRepeatsMap.computeIfAbsent(message, k -> 0) + 1
        );
    }

    public enum EnumSOutMode {
        OUT,
        ERR
        ;
    }
}