package com.warehousepro.exception;

/**
 * Thrown when a product does not have enough units for a request.
 */
public class InsufficientStockException extends WarehouseException {
    private static final long serialVersionUID = 1L;

    private final String productId;
    private final int requested;
    private final int available;

    /** Creates the exception for the given product and quantities. */
    public InsufficientStockException(String productId, int requested, int available) {
        super(String.format("Insufficient stock for %s: requested %d, available %d",
                productId, requested, available));
        this.productId = productId;
        this.requested = requested;
        this.available = available;
    }

    /** Returns the id of the product. */
    public String getProductId() {
        return productId;
    }

    /** Returns the requested quantity. */
    public int getRequested() {
        return requested;
    }

    /** Returns the available quantity. */
    public int getAvailable() {
        return available;
    }

    /** Returns how many units are missing. */
    public int getShortfall() {
        return requested - available;
    }
}