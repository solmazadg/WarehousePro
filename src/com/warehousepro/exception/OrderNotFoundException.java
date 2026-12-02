package com.warehousepro.exception;

/**
 * Thrown when an order id is unknown.
 */
public class OrderNotFoundException extends WarehouseRuntimeException {
    private static final long serialVersionUID = 1L;

    /** Creates the exception for the given order id. */
    public OrderNotFoundException(String orderId) {
        super("Order not found: " + orderId);
    }
}