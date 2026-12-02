package com.warehousepro.model;

import com.warehousepro.exception.InvalidInputException;
import com.warehousepro.util.TextUtil;

/**
 * Represents a physical warehouse shelf location such as "A-03-12".
 */
public record WarehouseLocation(String aisle, int shelf, int bin) {

    /**
     * Validates aisle (A-Z), shelf (1..99), and bin (1..99).
     */
    public WarehouseLocation {
        if (aisle == null || aisle.length() != 1 || aisle.charAt(0) < 'A' || aisle.charAt(0) > 'Z') {
            throw new InvalidInputException("Invalid aisle (must be single uppercase letter A-Z): " + aisle);
        }
        if (shelf < 1 || shelf > 99) {
            throw new InvalidInputException("Invalid shelf (must be 1..99): " + shelf);
        }
        if (bin < 1 || bin > 99) {
            throw new InvalidInputException("Invalid bin (must be 1..99): " + bin);
        }
    }

    /**
     * Formats this location as "A-03-12".
     */
    public String label() {
        return String.format("%s-%02d-%02d", aisle, shelf, bin);
    }

    /**
     * Parses a label like "A-03-12" into a WarehouseLocation record.
     */
    public static WarehouseLocation parse(String label) {
        if (TextUtil.isBlank(label)) {
            throw new InvalidInputException("Location label cannot be blank");
        }
        String normalized = TextUtil.normalizeId(label);
        String[] parts = normalized.split("-");
        if (parts.length != 3) {
            throw new InvalidInputException("Invalid location format (expected A-03-12): " + label);
        }
        try {
            int parsedShelf = Integer.parseInt(parts[1]);
            int parsedBin = Integer.parseInt(parts[2]);
            return new WarehouseLocation(parts[0], parsedShelf, parsedBin);
        } catch (NumberFormatException ex) {
            throw new InvalidInputException("Invalid numeric shelf or bin in location: " + label);
        }
    }

    @Override
    public String toString() {
        return label();
    }
}