package com.warehousepro.service;

import com.warehousepro.enums.MovementType;
import com.warehousepro.exception.InvalidInputException;
import com.warehousepro.exception.InvalidQuantityException;
import com.warehousepro.model.PerishableProduct;
import com.warehousepro.model.Product;
import com.warehousepro.model.Storable;
import com.warehousepro.model.WarehouseLocation;
import com.warehousepro.repository.InventoryRepository;
import java.math.BigDecimal;

/**
 * Coordinates inventory mutations, ledger logging, and stock status monitoring.
 */
public class InventoryService {

    private final InventoryRepository<Product> inventory;
    private final StockLedger ledger;
    private final StockMonitor monitor;

    /**
     * Creates an InventoryService backed by repository, ledger, and monitor.
     */
    public InventoryService(InventoryRepository<Product> inventory, StockLedger ledger,
                            StockMonitor monitor) {
        if (inventory == null || ledger == null || monitor == null) {
            throw new InvalidInputException("InventoryService dependencies cannot be null");
        }
        this.inventory = inventory;
        this.ledger = ledger;
        this.monitor = monitor;
    }

    /**
     * Registers a product, records initial stock if > 0, and monitors its status.
     */
    public Product registerProduct(Product product) {
        if (product == null) {
            throw new InvalidInputException("Product cannot be null");
        }
        inventory.add(product);
        if (product.getQuantity() > 0) {
            ledger.record(product.getId(), MovementType.INBOUND, product.getQuantity(), "Initial registration");
        }
        monitor.check(product);
        return product;
    }

    /**
     * Increases product stock, logs an INBOUND movement, and runs monitor check.
     */
    public void restock(String productId, int quantity) {
        if (!Storable.isValidQuantity(quantity)) {
            throw new InvalidQuantityException("Restock quantity must be at least 1: " + quantity);
        }
        Product product = inventory.findById(productId);
        product.increaseStock(quantity);
        ledger.record(product.getId(), MovementType.INBOUND, quantity, "Restock");
        monitor.check(product);
    }

    /**
     * Updates the list price of a product after validation.
     */
    public void changePrice(String productId, BigDecimal newPrice) {
        Product product = inventory.findById(productId);
        product.setPrice(newPrice);
    }

    /**
     * Assigns or updates the warehouse shelf location of a product.
     */
    public void moveProduct(String productId, WarehouseLocation newLocation) {
        if (newLocation == null) {
            throw new InvalidInputException("New location cannot be null");
        }
        Product product = inventory.findById(productId);
        product.setLocation(newLocation);
    }

    /**
     * Removes a product from inventory and returns it.
     */
    public Product removeProduct(String productId) {
        return inventory.remove(productId);
    }

    /**
     * Removes expired perishable products, records WRITE_OFF movements, and returns count removed.
     */
    public int purgeExpired() {
        int count = 0;
        for (Product p : inventory.findAll()) {
            if (p instanceof PerishableProduct perishable && perishable.isExpired()) {
                int qty = perishable.getQuantity();
                inventory.remove(p.getId());
                if (qty > 0) {
                    ledger.record(p.getId(), MovementType.WRITE_OFF, qty, "Purged expired product");
                }
                count++;
            }
        }
        return count;
    }

    /**
     * Advances the day by 1 for all perishable products and returns how many newly became EXPIRED.
     */
    public int advanceDay() {
        int newlyExpired = 0;
        for (Product p : inventory.findAll()) {
            if (p instanceof PerishableProduct perishable) {
                boolean wasExpired = perishable.isExpired();
                perishable.ageOneDay();
                boolean nowExpired = perishable.isExpired();
                if (!wasExpired && nowExpired) {
                    newlyExpired++;
                }
                monitor.check(perishable);
            }
        }
        return newlyExpired;
    }
}