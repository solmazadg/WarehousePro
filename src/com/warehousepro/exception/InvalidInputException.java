package com.warehousepro.exception;

/**
 * Thrown for blank names, bad locations, bad e-mails, empty orders and similar.
 */
public class InvalidInputException extends WarehouseRuntimeException {
    private static final long serialVersionUID = 1L;

    /** Creates the exception with a message. */
    public InvalidInputException(String message) {
        super(message);
    }
}