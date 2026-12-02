package com.warehousepro.service;

import com.warehousepro.model.Product;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Records stock alert events into an in-memory audit log.
 */
public class AuditLogListener implements StockListener {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final List<String> entries = new ArrayList<>();

    @Override
    public void onLowStock(Product product) {
        entries.add(stamp() + " LOW_STOCK: " + product.getId() + " (" + product.getName()
                + "), qty=" + product.getQuantity());
    }

    @Override
    public void onOutOfStock(Product product) {
        entries.add(stamp() + " OUT_OF_STOCK: " + product.getId() + " (" + product.getName() + ")");
    }

    @Override
    public void onExpired(Product product) {
        entries.add(stamp() + " EXPIRED: " + product.getId() + " (" + product.getName() + ")");
    }

    /**
     * Returns an unmodifiable view of recorded audit log entries.
     */
    public List<String> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    private String stamp() {
        return LocalDateTime.now().format(FMT);
    }
}