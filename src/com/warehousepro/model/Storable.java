package com.warehousepro.model;

import com.warehousepro.exception.InsufficientStockException;
import com.warehousepro.exception.InvalidQuantityException;

import java.math.BigDecimal;

/**
 * Defines the stock-related operations of a product.
 */
public interface Storable {

    int LOW_STOCK_THRESHOLD = 10;

    int getQuantity();

    boolean isAvailable(int requestedQuantity);

    void reduceStock(int quantity) throws InsufficientStockException;

    void increaseStock(int quantity) throws InvalidQuantityException;

    BigDecimal calculateTotalValue();

    /**
     * Checks whether the product has low stock.
     */
    default boolean isLowStock() {
        return getQuantity() < LOW_STOCK_THRESHOLD;
    }

    /**
     * Checks whether a quantity is valid.
     */
    static boolean isValidQuantity(int quantity) {
        return quantity > 0;
    }
}
