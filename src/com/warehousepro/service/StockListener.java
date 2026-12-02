package com.warehousepro.service;

import com.warehousepro.model.Product;

/**
 * Observer contract for stock level and expiration notifications.
 */
public interface StockListener {

    /**
     * Called when a product enters low stock or out of stock state.
     */
    void onLowStock(Product product);

    /**
     * Called when a product is completely out of stock.
     */
    default void onOutOfStock(Product product) {
        onLowStock(product);
    }

    /**
     * Called when a perishable product becomes expired.
     */
    default void onExpired(Product product) {
    }
}