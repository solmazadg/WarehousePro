package com.warehousepro.util;

import com.warehousepro.enums.Category;
import com.warehousepro.exception.InvalidInputException;

import java.util.EnumMap;
import java.util.Map;

/**
 * Creates product and customer ids such as ELE-0001 and CUS-006.
 */
public final class IdGenerator {
    private static final String CUSTOMER_PREFIX = "CUS";
    private static final char SEPARATOR = '-';

    private static final Map<Category, Integer> productCounters = new EnumMap<>(Category.class);
    private static int customerCounter;

    private IdGenerator() {
    }

    /** Returns the next product id of the given category, for example ELE-0001. */
    public static String nextProductId(Category category) {
        int next = productCounters.getOrDefault(category, 0) + 1;
        productCounters.put(category, next);
        return String.format("%s-%04d", category.getIdPrefix(), next);
    }

    /** Returns the next customer id, for example CUS-006. */
    public static String nextCustomerId() {
        customerCounter++;
        return String.format("%s-%03d", CUSTOMER_PREFIX, customerCounter);
    }

    /**
     * Raises the matching counter so that new ids continue after an existing id.
     *
     * @throws InvalidInputException if the id has an unknown format
     */
    public static void reserve(String existingId) {
        int dash = existingId.indexOf(SEPARATOR);
        if (dash < 0) {
            throw new InvalidInputException("Invalid id format: " + existingId);
        }
        String prefix = existingId.substring(0, dash);
        int number;
        try {
            number = Integer.parseInt(existingId.substring(dash + 1));
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Invalid id number: " + existingId);
        }
        if (prefix.equals(CUSTOMER_PREFIX)) {
            customerCounter = Math.max(customerCounter, number);
            return;
        }
        for (Category category : Category.values()) {
            if (category.getIdPrefix().equals(prefix)) {
                productCounters.merge(category, number, Integer::max);
                return;
            }
        }
        throw new InvalidInputException("Unknown id prefix: " + prefix);
    }
}