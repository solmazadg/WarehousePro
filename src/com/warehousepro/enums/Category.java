package com.warehousepro.enums;

import java.math.BigDecimal;

/**
 * Product categories with their id prefix and VAT percent.
 */
public enum Category {
    ELECTRONICS("Electronics", "ELE", 18),
    PERISHABLE("Perishable Goods", "PER", 8),
    STANDARD("Standard Merchandise", "STD", 18);

    private final String displayName;
    private final String idPrefix;
    private final BigDecimal vatPercent;

    Category(String displayName, String idPrefix, int vatPercent) {
        this.displayName = displayName;
        this.idPrefix = idPrefix;
        this.vatPercent = BigDecimal.valueOf(vatPercent);
    }

    /** Returns the human-readable name of the category. */
    public String getDisplayName() {
        return displayName;
    }

    /** Returns the three-letter prefix used in product ids. */
    public String getIdPrefix() {
        return idPrefix;
    }

    /** Returns the VAT percent for this category. */
    public BigDecimal getVatPercent() {
        return vatPercent;
    }

    /**
     * Converts a menu number (1, 2 or 3) to a category.
     *
     * @throws IllegalArgumentException if the number is not 1, 2 or 3
     */
    public static Category fromMenuChoice(int choice) {
        switch (choice) {
            case 1:
                return ELECTRONICS;
            case 2:
                return PERISHABLE;
            case 3:
                return STANDARD;
            default:
                throw new IllegalArgumentException("Invalid category choice: " + choice);
        }
    }
}