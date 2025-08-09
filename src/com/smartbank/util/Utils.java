package com.smartbank.util;

public final class Utils {
    private Utils() {}

    public static final String BANK_NAME = "SmartBank";
    public static final String IFSC_CODE = "SMRT0001234";

    // varargs utility
    public static void printMessages(String... messages) {
        if (messages == null || messages.length == 0) {
            System.out.println("(no messages)");
            return;
        }
        for (String m : messages) System.out.println(m);
    }
}

