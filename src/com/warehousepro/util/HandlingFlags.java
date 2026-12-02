package com.warehousepro.util;

import java.util.ArrayList;
import java.util.List;

/**
 * Bit flags describing how a product must be handled.
 */
public final class HandlingFlags {
    /** Product breaks easily. */
    public static final int FRAGILE = 1 << 0;
    /** Product is dangerous. */
    public static final int HAZARDOUS = 1 << 1;
    /** Product must be kept cold. */
    public static final int REFRIGERATED = 1 << 2;
    /** Product is very large. */
    public static final int OVERSIZED = 1 << 3;

    private static final String NONE_TEXT = "none";
    private static final String SEPARATOR = ", ";

    private HandlingFlags() {
    }

    /** Returns true when the flag is set. */
    public static boolean has(int flags, int flag) {
        return (flags & flag) == flag;
    }

    /** Returns the flags with the given flag switched on. */
    public static int with(int flags, int flag) {
        return flags | flag;
    }

    /** Returns the flags with the given flag switched off. */
    public static int without(int flags, int flag) {
        return flags & ~flag;
    }

    /** Returns the flags with the given flag flipped. */
    public static int toggle(int flags, int flag) {
        return flags ^ flag;
    }

    /** Returns a readable list such as "FRAGILE, OVERSIZED", or "none". */
    public static String describe(int flags) {
        List<String> names = new ArrayList<>();
        if (has(flags, FRAGILE)) {
            names.add("FRAGILE");
        }
        if (has(flags, HAZARDOUS)) {
            names.add("HAZARDOUS");
        }
        if (has(flags, REFRIGERATED)) {
            names.add("REFRIGERATED");
        }
        if (has(flags, OVERSIZED)) {
            names.add("OVERSIZED");
        }
        return names.isEmpty() ? NONE_TEXT : String.join(SEPARATOR, names);
    }
}