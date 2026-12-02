package com.warehousepro.exception;

/**
 * Thrown when a product id is not in the inventory.
 */
public class ProductNotFoundException extends WarehouseRuntimeException {
    private static final long serialVersionUID = 1L;

    private final String productId;

    /** Creates the exception for the given product id. */
    public ProductNotFoundException(String productId) {
        super("Product not found: " + productId);
        this.productId = productId;
    }

    /** Returns the id that was not found. */
    public String getProductId() {
        return productId;
    }
}