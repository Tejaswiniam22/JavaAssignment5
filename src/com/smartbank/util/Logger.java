package com.smartbank.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

    public interface Logger {
        default void logInfo(String message) {
            System.out.println(format(message));
        }

        static String format(String message) {
            String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            return "[" + ts + "] " + message;
        }
    }