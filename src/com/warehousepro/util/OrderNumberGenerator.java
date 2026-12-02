package com.warehousepro.util;

import java.math.BigInteger;

/**
 * Generates sequential BigInteger order numbers and IBAN-style check digits.
 */
public class OrderNumberGenerator {

    private static final BigInteger INITIAL_NUMBER = new BigInteger("1000000000001");
    private static final BigInteger HUNDRED = BigInteger.valueOf(100);
    private static final BigInteger NINETY_SEVEN = BigInteger.valueOf(97);
    private static final BigInteger NINETY_EIGHT = BigInteger.valueOf(98);

    private BigInteger current;

    /**
     * Creates a generator starting at 1000000000001.
     */
    public OrderNumberGenerator() {
        this.current = INITIAL_NUMBER.subtract(BigInteger.ONE);
    }

    /**
     * Returns the next sequential order number.
     */
    public BigInteger nextNumber() {
        current = current.add(BigInteger.ONE);
        return current;
    }

    /**
     * Computes the two-digit check value: 98 - ((number * 100) mod 97).
     */
    public static int checkDigits(BigInteger number) {
        if (number == null) {
            throw new IllegalArgumentException("Order number cannot be null");
        }
        BigInteger mod = number.multiply(HUNDRED).mod(NINETY_SEVEN);
        return NINETY_EIGHT.subtract(mod).intValue();
    }

    /**
     * Checks whether ((number * 100) + checkDigits) mod 97 == 1.
     */
    public static boolean isValid(BigInteger number, int checkDigits) {
        if (number == null || checkDigits < 0) {
            return false;
        }
        BigInteger combined = number.multiply(HUNDRED).add(BigInteger.valueOf(checkDigits));
        return combined.mod(NINETY_SEVEN).equals(BigInteger.ONE);
    }

    /**
     * Returns the next formatted order ID: "ORD-<number>-<two-digit check>".
     */
    public String nextOrderId() {
        BigInteger num = nextNumber();
        int check = checkDigits(num);
        return String.format("ORD-%s-%02d", num.toString(), check);
    }
}