package com.warehousepro.enums;

/**
 * Stock status of a product.
 */
public enum ProductStatus {
    IN_STOCK("In stock"),
    LOW_STOCK("Low stock"),
    OUT_OF_STOCK("Out of stock"),
    EXPIRED("Expired");

    private final String label;

    ProductStatus(String label) {
        this.label = label;
    }

    /** Returns a human-readable label for the status. */
    public String getLabel() {
        return label;
    }
}