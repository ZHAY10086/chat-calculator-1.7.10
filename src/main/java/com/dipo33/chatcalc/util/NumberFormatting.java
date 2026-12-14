package com.dipo33.chatcalc.util;

import java.math.BigInteger;

/**
 * Locale independent number helpers used by the chat output.
 */
public final class NumberFormatting {

    private NumberFormatting() {}

    /**
     * Adds {@code ,} as thousand separator to an integer string, keeping a leading minus sign in
     * front of the grouped digits.
     *
     * @param digits integer digits, optionally prefixed with {@code -}
     * @return grouped digits, e.g. {@code -1234567} becomes {@code -1,234,567}
     */
    public static String group(String digits) {
        if (digits == null || digits.isEmpty()) {
            return "";
        }

        boolean negative = digits.charAt(0) == '-';
        int start = negative ? 1 : 0;
        int length = digits.length() - start;
        StringBuilder grouped = new StringBuilder(digits.length() + length / 3);

        if (negative) {
            grouped.append('-');
        }
        for (int i = 0; i < length; i++) {
            if (i > 0 && (length - i) % 3 == 0) {
                grouped.append(',');
            }
            grouped.append(digits.charAt(start + i));
        }

        return grouped.toString();
    }

    public static String group(BigInteger value) {
        return group(value.toString());
    }
}
