package com.warehousepro.exception;

/**
 * Base class of programming and input errors (unchecked).
 */
public abstract class WarehouseRuntimeException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /** Creates an exception with a message. */
    protected WarehouseRuntimeException(String message) {
        super(message);
    }

    /** Creates an exception with a message and the original cause. */
    protected WarehouseRuntimeException(String message, Throwable cause) {
        super(message, cause);
    }
}