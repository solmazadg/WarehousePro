package com.warehousepro.exception;

/**
 * Thrown when a quantity is below the allowed minimum.
 */
public class InvalidQuantityException extends WarehouseRuntimeException {
    private static final long serialVersionUID = 1L;

    /** Creates the exception with a message. */
    public InvalidQuantityException(String message) {
        super(message);
    }
}