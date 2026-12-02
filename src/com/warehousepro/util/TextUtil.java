package com.warehousepro.util;

import java.util.Locale;

/**
 * Text helpers used for aligned console output and input cleaning.
 */
public final class TextUtil {
    private static final String TRUNCATION_MARK = "..";

    private TextUtil() {
    }

    /** Pads on the right with spaces; cuts the text when it is longer than width. */
    public static String pad(String text, int width) {
        return pad(text, width, ' ');
    }

    /** Pads on the right with the fill character; cuts the text when longer than width. */
    public static String pad(String text, int width, char fill) {
        String safe = text == null ? "" : text;
        int target = Math.max(width, 0);
        if (safe.length() >= target) {
            return safe.substring(0, target);
        }
        return safe + repeat(fill, target - safe.length());
    }

    /** Pads on the left with spaces; a longer text is returned unchanged. */
    public static String padLeft(String text, int width) {
        String safe = text == null ? "" : text;
        if (safe.length() >= width) {
            return safe;
        }
        return repeat(' ', width - safe.length()) + safe;
    }

    /** Centers the text inside the given width; a longer text is returned unchanged. */
    public static String center(String text, int width) {
        String safe = text == null ? "" : text;
        int total = width - safe.length();
        if (total <= 0) {
            return safe;
        }
        int left = total / 2;
        return repeat(' ', left) + safe + repeat(' ', total - left);
    }

    /** Repeats a character the given number of times. */
    public static String repeat(char c, int times) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < times; i++) {
            builder.append(c);
        }
        return builder.toString();
    }

    /** Cuts the text to max characters and ends it with ".." when something was removed. */
    public static String truncate(String text, int max) {
        String safe = text == null ? "" : text;
        if (safe.length() <= max) {
            return safe;
        }
        if (max <= TRUNCATION_MARK.length()) {
            return safe.substring(0, Math.max(max, 0));
        }
        return safe.substring(0, max - TRUNCATION_MARK.length()) + TRUNCATION_MARK;
    }

    /** Trims the text and converts it to upper case (used for ids). */
    public static String normalizeId(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.trim().toUpperCase(Locale.ROOT);
    }

    /** Returns true when the text is null, empty or contains only whitespace. */
    public static boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    /** Returns "1 item" or "2 items" style text. */
    public static String plural(int count, String singular) {
        return count + " " + (count == 1 ? singular : singular + "s");
    }
}