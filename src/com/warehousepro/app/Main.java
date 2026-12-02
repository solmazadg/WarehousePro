package com.warehousepro.app;

import com.warehousepro.model.Product;
import com.warehousepro.repository.CustomerRepository;
import com.warehousepro.repository.InventoryRepository;
import com.warehousepro.repository.OrderRepository;
import com.warehousepro.service.AuditLogListener;
import com.warehousepro.service.InventoryAnalytics;
import com.warehousepro.service.InventoryService;
import com.warehousepro.service.OrderProcessor;
import com.warehousepro.service.ReportService;
import com.warehousepro.service.ShelfMap;
import com.warehousepro.service.StockLedger;
import com.warehousepro.service.StockListener;
import com.warehousepro.service.StockMonitor;
import com.warehousepro.ui.ConsoleInput;
import com.warehousepro.ui.ConsoleMenu;
import com.warehousepro.util.OrderNumberGenerator;
import java.util.Scanner;

/**
 * Application entry point wiring repositories, services, listeners, sample data, and menu.
 */
public final class Main {

    private Main() {
    }

    /**
     * Starts WarehousePro console application.
     */
    public static void main(String[] args) {
        InventoryRepository<Product> inventory = new InventoryRepository<>();
        CustomerRepository customers = new CustomerRepository();
        OrderRepository orders = new OrderRepository();

        StockLedger ledger = new StockLedger();
        OrderNumberGenerator numbers = new OrderNumberGenerator();
        StockMonitor monitor = new StockMonitor();

        AuditLogListener auditListener = new AuditLogListener();
        StockListener consoleAlertListener = new StockListener() {
            @Override
            public void onLowStock(Product product) {
                System.out.println("[ALERT] Low stock: " + product.getId()
                        + " (" + product.getName() + ") qty=" + product.getQuantity());
            }

            @Override
            public void onOutOfStock(Product product) {
                System.out.println("[ALERT] Out of stock: " + product.getId()
                        + " (" + product.getName() + ")");
            }

            @Override
            public void onExpired(Product product) {
                System.out.println("[ALERT] Expired product: " + product.getId()
                        + " (" + product.getName() + ")");
            }
        };

        monitor.register(consoleAlertListener);
        monitor.register(auditListener);

        InventoryService inventoryService = new InventoryService(inventory, ledger, monitor);
        OrderProcessor processor = new OrderProcessor(inventory, customers, orders, ledger, monitor, numbers);
        InventoryAnalytics analytics = new InventoryAnalytics(inventory);
        ReportService reports = new ReportService();
        ShelfMap shelves = new ShelfMap();

        DataSeeder.seed(inventory, customers, shelves);

        Scanner scanner = new Scanner(System.in);
        ConsoleInput input = new ConsoleInput(scanner);
        ConsoleMenu menu = new ConsoleMenu(
                input, inventory, inventoryService, customers,
                orders, processor, analytics, reports, shelves, ledger
        );
        menu.run();
    }
}