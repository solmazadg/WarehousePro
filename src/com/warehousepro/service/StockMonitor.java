package com.warehousepro.service;

import com.warehousepro.enums.ProductStatus;
import com.warehousepro.model.PerishableProduct;
import com.warehousepro.model.Product;
import java.util.ArrayList;
import java.util.List;

/**
 * Evaluates product status after stock or day changes and dispatches listener events.
 */
public class StockMonitor {

    private final List<StockListener> listeners = new ArrayList<>();

    /**
     * Registers a StockListener.
     */
    public void register(StockListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    /**
     * Unregisters a StockListener.
     */
    public void unregister(StockListener listener) {
        listeners.remove(listener);
    }

    /**
     * Checks product status and notifies registered listeners accordingly.
     */
    public void check(Product product) {
        if (product == null) {
            return;
        }
        ProductStatus status = product.getStatus();
        if (status == ProductStatus.EXPIRED || (product instanceof PerishableProduct p && p.isExpired())) {
            for (StockListener listener : listeners) {
                listener.onExpired(product);
            }
            return;
        }
        if (status == ProductStatus.OUT_OF_STOCK) {
            for (StockListener listener : listeners) {
                listener.onOutOfStock(product);
            }
            return;
        }
        if (status == ProductStatus.LOW_STOCK) {
            for (StockListener listener : listeners) {
                listener.onLowStock(product);
            }
        }
    }
}