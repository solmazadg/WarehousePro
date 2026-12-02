package com.warehousepro.exception;

/**
 * Base class of business failures that the caller must handle.
 */
public abstract class WarehouseException extends Exception {
    private static final long serialVersionUID = 1L;

    /** Creates an exception with a message. */
    protected WarehouseException(String message) {
        super(message);
    }

    /** Creates an exception with a message and the original cause. */
    protected WarehouseException(String message, Throwable cause) {
        super(message, cause);
    }
}