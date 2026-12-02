package com.warehousepro.exception;

/**
 * Thrown when a customer id is unknown.
 */
public class CustomerNotFoundException extends WarehouseRuntimeException {
    private static final long serialVersionUID = 1L;

    /** Creates the exception for the given customer id. */
    public CustomerNotFoundException(String customerId) {
        super("Customer not found: " + customerId);
    }
}