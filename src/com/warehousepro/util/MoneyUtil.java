package com.warehousepro.util;

import com.warehousepro.exception.InvalidPriceException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * Helpers for money calculations: rounding, percentages, parsing, formatting.
 */
public final class MoneyUtil {
    /** Number of decimal places for money. */
    public static final int SCALE = 2;
    /** Rounding mode for all money calculations. */
    public static final RoundingMode ROUNDING = RoundingMode.HALF_UP;
    /** The number 100 as BigDecimal. */
    public static final BigDecimal HUNDRED = new BigDecimal("100");

    private MoneyUtil() {
    }

    /** Rounds a value to two decimals using HALF_UP. */
    public static BigDecimal round(BigDecimal value) {
        return value.setScale(SCALE, ROUNDING);
    }

    /** Returns the given percent of an amount, rounded to two decimals. */
    public static BigDecimal percentOf(BigDecimal amount, BigDecimal percent) {
        return round(amount.multiply(percent).divide(HUNDRED));
    }

    /**
     * Converts text to money.
     *
     * @throws InvalidPriceException if the text is blank or not a number
     */
    public static BigDecimal parse(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new InvalidPriceException("Price must not be empty");
        }
        try {
            return round(new BigDecimal(text.trim()));
        } catch (NumberFormatException e) {
            throw new InvalidPriceException("Price is not a valid number: " + text, e);
        }
    }

    /** Formats money with thousands separators, for example 2,537.90. */
    public static String format(BigDecimal value) {
        return String.format(Locale.US, "%,.2f", value);
    }
}