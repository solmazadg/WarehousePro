package com.warehousepro.exception;

/**
 * Thrown when an order line refers to an expired perishable product.
 */
public class ExpiredProductException extends WarehouseException {
    private static final long serialVersionUID = 1L;

    private final String productId;

    /** Creates the exception for the given product id. */
    public ExpiredProductException(String productId) {
        super("Product " + productId + " is expired");
        this.productId = productId;
    }

    /** Returns the id of the expired product. */
    public String getProductId() {
        return productId;
    }
}