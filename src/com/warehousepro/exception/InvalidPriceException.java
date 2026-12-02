package com.warehousepro.exception;

/**
 * Thrown when a price is missing, out of range or not a number.
 */
public class InvalidPriceException extends WarehouseRuntimeException {
    private static final long serialVersionUID = 1L;

    /** Creates the exception with a message. */
    public InvalidPriceException(String message) {
        super(message);
    }

    /** Creates the exception with a message and the original cause. */
    public InvalidPriceException(String message, Throwable cause) {
        super(message, cause);
    }
}