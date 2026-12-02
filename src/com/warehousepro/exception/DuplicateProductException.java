package com.warehousepro.exception;

/**
 * Thrown when a product id or name is already used.
 */
public class DuplicateProductException extends WarehouseRuntimeException {
    private static final long serialVersionUID = 1L;

    /** Creates the exception with a message. */
    public DuplicateProductException(String message) {
        super(message);
    }
}