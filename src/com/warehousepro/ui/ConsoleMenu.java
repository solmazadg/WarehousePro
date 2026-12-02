package com.warehousepro.ui;

import com.warehousepro.enums.Category;
import com.warehousepro.enums.OrderStatus;
import com.warehousepro.enums.PaymentMethod;
import com.warehousepro.exception.ExpiredProductException;
import com.warehousepro.exception.InsufficientStockException;
import com.warehousepro.exception.WarehouseException;
import com.warehousepro.exception.WarehouseRuntimeException;
import com.warehousepro.model.Customer;
import com.warehousepro.model.Order;
import com.warehousepro.model.OrderLine;
import com.warehousepro.model.OrderSummary;
import com.warehousepro.model.PerishableProduct;
import com.warehousepro.model.Product;
import com.warehousepro.model.Storable;
import com.warehousepro.model.WarehouseLocation;
import com.warehousepro.repository.CustomerRepository;
import com.warehousepro.repository.InventoryRepository;
import com.warehousepro.repository.OrderRepository;
import com.warehousepro.service.InventoryAnalytics;
import com.warehousepro.service.InventoryService;
import com.warehousepro.service.OrderProcessor;
import com.warehousepro.service.PricingCalculator;
import com.warehousepro.service.ProductCollections;
import com.warehousepro.service.ProductFactory;
import com.warehousepro.service.ReportService;
import com.warehousepro.service.ShelfMap;
import com.warehousepro.service.StockLedger;
import com.warehousepro.util.ArrayUtil;
import com.warehousepro.util.HandlingFlags;
import com.warehousepro.util.IdGenerator;
import com.warehousepro.util.MoneyUtil;
import com.warehousepro.util.Pair;
import com.warehousepro.util.TextUtil;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.IntSummaryStatistics;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Interactive terminal menu driving all WarehousePro workflows.
 */
public class ConsoleMenu {

    private static final int MAX_RECENTLY_VIEWED = 5;

    private final ConsoleInput in;
    private final InventoryRepository<Product> inventory;
    private final InventoryService inventoryService;
    private final CustomerRepository customers;
    private final OrderRepository orders;
    private final OrderProcessor processor;
    private final InventoryAnalytics analytics;
    private final ReportService reports;
    private final ShelfMap shelves;
    private final StockLedger ledger;
    private final LanguageLab languageLab;

    private final Set<String> recentlyViewedSet = new LinkedHashSet<>();
    private final LinkedList<String> recentlyViewedOrder = new LinkedList<>();

    /**
     * Constructs ConsoleMenu with all injected repositories, services, and ConsoleInput.
     */
    public ConsoleMenu(ConsoleInput in, InventoryRepository<Product> inventory,
                       InventoryService inventoryService, CustomerRepository customers,
                       OrderRepository orders, OrderProcessor processor,
                       InventoryAnalytics analytics, ReportService reports,
                       ShelfMap shelves, StockLedger ledger) {
        this.in = in;
        this.inventory = inventory;
        this.inventoryService = inventoryService;
        this.customers = customers;
        this.orders = orders;
        this.processor = processor;
        this.analytics = analytics;
        this.reports = reports;
        this.shelves = shelves;
        this.ledger = ledger;
        this.languageLab = new LanguageLab(in);
    }

    /**
     * Runs the main do-while console menu loop until EXIT is selected.
     */
    public void run() {
        MenuOption selected = null;
        do {
            printMainMenu();
            String raw = in.readLine("Select an option: ").trim();
            if (raw.isEmpty()) {
                System.out.println("Please enter a number from the menu.");
                continue;
            }
            int code;
            try {
                code = Integer.parseInt(raw);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a number from the menu.");
                continue;
            }
            selected = MenuOption.fromCode(code);
            if (selected == null) {
                System.out.println("Please enter a number from the menu.");
                continue;
            }

            switch (selected) {
                case ADD_PRODUCT -> handleAddProduct();
                case VIEW_PRODUCTS -> handleViewProducts();
                case SEARCH_PRODUCT -> handleSearchProduct();
                case PLACE_ORDER -> handlePlaceOrder();
                case LOW_STOCK -> handleLowStock();
                case INVENTORY_WORTH -> handleInventoryWorth();
                case SORT_BY_PRICE -> handleSortByPrice();
                case MANAGE_INVENTORY -> handleManageInventory();
                case CUSTOMERS -> handleCustomers();
                case ORDERS -> handleOrders();
                case ANALYTICS -> handleAnalytics();
                case SHELF_MAP -> handleShelfMap();
                case LANGUAGE_LAB -> languageLab.run();
                case EXIT -> System.out.println("Exiting WarehousePro. Goodbye!");
                default -> System.out.println("Please enter a number from the menu.");
            }
        } while (selected != MenuOption.EXIT);
    }

    private void printMainMenu() {
        System.out.println("\nWAREHOUSEPRO MANAGEMENT SYSTEM");
        for (MenuOption opt : MenuOption.values()) {
            System.out.println(opt.getCode() + ". " + opt.getLabel());
        }
    }

    private void handleAddProduct() {
        try {
            System.out.println("Product kind: 1. Electronics  2. Perishable  3. Standard");
            int kindChoice = in.readInt("Choose kind (1-3): ", 1, 3);
            Category category = Category.fromMenuChoice(kindChoice);

            boolean frozen = false;
            if (category == Category.PERISHABLE) {
                frozen = in.readYesNo("Is it frozen? (y/n): ");
            }

            String name;
            while (true) {
                name = in.readNonBlank("Product name (max 30 chars): ");
                if (name.length() <= 30) {
                    break;
                }
                System.out.println("Product name must be at most 30 characters.");
            }

            BigDecimal price;
            while (true) {
                price = in.readMoney("List price (AZN): ");
                if (price.compareTo(Product.MAX_PRICE) <= 0) {
                    break;
                }
                System.out.println("Price cannot exceed " + Product.MAX_PRICE);
            }

            int quantity = in.readInt("Initial quantity (>= 0): ", 0, 1_000_000);

            Product created;
            if (category == Category.ELECTRONICS) {
                String brand = in.readNonBlank("Brand: ");
                int warranty = in.readInt("Warranty months (>= 0): ", 0, 120);
                created = ProductFactory.createElectronics(name, price, quantity, brand, warranty);
            } else if (category == Category.PERISHABLE) {
                int expiryDays = in.readInt("Expiry days remaining (>= 0): ", 0, 3650);
                if (frozen) {
                    int temp = in.readInt("Storage temperature Celsius (<= 0): ", -100, 0);
                    created = ProductFactory.createFrozen(name, price, quantity, expiryDays, temp);
                } else {
                    boolean refrig = in.readYesNo("Requires refrigeration? (y/n): ");
                    PerishableProduct base = ProductFactory.createPerishable(name, price, quantity, expiryDays);
                    // Recreate with exact refrigeration choice while preserving generated ID
                    created = new PerishableProduct(base.getId(), name, price, quantity, expiryDays, refrig);
                }
            } else {
                double weight;
                while (true) {
                    String wStr = in.readNonBlank("Weight (kg > 0): ");
                    try {
                        weight = Double.parseDouble(wStr);
                        if (weight > 0.0) {
                            break;
                        }
                    } catch (NumberFormatException ignored) {
                    }
                    System.out.println("Please enter a valid positive weight.");
                }
                created = ProductFactory.createStandard(name, price, quantity, weight);
            }

            String locStr = in.readLine("Shelf location (e.g. A-03-12, or Enter to skip): ").trim();
            if (!locStr.isEmpty()) {
                try {
                    WarehouseLocation loc = WarehouseLocation.parse(locStr);
                    created.setLocation(loc);
                } catch (WarehouseRuntimeException ex) {
                    System.out.println(ex.getMessage() + " (location skipped)");
                }
            }

            inventoryService.registerProduct(created);
            shelves.rebuild(inventory.findAll());
            System.out.println("Registered: " + created.getId() + " | " + created.getDetails());
        } catch (WarehouseRuntimeException | IllegalArgumentException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    private void handleViewProducts() {
        System.out.println(reports.productTable(inventory.findAll()));
        String next = in.readLine("Press 'n' for natural-order view, or Enter to return: ").trim();
        if ("n".equalsIgnoreCase(next)) {
            System.out.println(reports.productTable(inventory.sortedView()));
        }
    }

    private void handleSearchProduct() {
        System.out.println("1. Search by exact ID   2. Search by name prefix");
        int mode = in.readInt("Choice (1-2): ", 1, 2);
        if (mode == 1) {
            String rawId = in.readNonBlank("Product ID: ");
            try {
                Product p = inventory.findById(rawId);
                recordRecentlyViewed(p.getId());
                System.out.println("ID: " + p.getId() + " | Name: " + p.getName());
                System.out.println("Details: " + p.getDetails());
                System.out.println("Status: " + p.getStatus().getLabel()
                        + " | Discounted price: " + MoneyUtil.format(p.getDiscountedPrice()) + " AZN");
                System.out.println("Location: " + (p.getLocation() != null ? p.getLocation().label() : "unassigned")
                        + " | Flags: " + HandlingFlags.describe(p.getHandlingFlags()));
            } catch (WarehouseRuntimeException ex) {
                System.out.println(ex.getMessage());
            }
        } else {
            String prefix = in.readNonBlank("Name prefix: ");
            List<Product> matches = inventory.searchByNamePrefix(prefix);
            System.out.println(reports.productTable(matches));
        }
        System.out.println("Recently viewed: " + recentlyViewedOrder);
    }

    private void recordRecentlyViewed(String productId) {
        if (recentlyViewedSet.contains(productId)) {
            ProductCollections.moveToFront(recentlyViewedOrder, productId);
        } else {
            if (recentlyViewedOrder.size() >= MAX_RECENTLY_VIEWED) {
                String oldest = recentlyViewedOrder.removeLast();
                recentlyViewedSet.remove(oldest);
            }
            recentlyViewedSet.add(productId);
            recentlyViewedOrder.addFirst(productId);
        }
    }

    private void handlePlaceOrder() {
        try {
            String customerId = in.readNonBlank("Customer ID: ");
            Customer customer = customers.findById(customerId);

            Map<String, Integer> items = readOrderItemsMap();
            if (items.isEmpty()) {
                System.out.println("Order cancelled (no items entered).");
                return;
            }

            PaymentMethod method = in.readEnum("Select payment method:", PaymentMethod.class);
            List<OrderLine> previewLines = new ArrayList<>();
            for (Map.Entry<String, Integer> entry : items.entrySet()) {
                Product prod = inventory.findById(entry.getKey());
                previewLines.add(new OrderLine(prod.getId(), prod.getName(), prod.getCategory(),
                        entry.getValue(), prod.getDiscountedPrice()));
            }
            OrderSummary preview = PricingCalculator.summarize(previewLines, customer.getTier());
            System.out.println("Preview -> Subtotal: " + MoneyUtil.format(preview.subtotal())
                    + ", Discount: -" + MoneyUtil.format(preview.loyaltyDiscount())
                    + ", VAT: " + MoneyUtil.format(preview.vat())
                    + ", Total: " + MoneyUtil.format(preview.total()) + " AZN");

            if (!in.readYesNo("Confirm order? (y/n): ")) {
                System.out.println("Order aborted by user.");
                return;
            }

            Order confirmed = processor.placeOrder(customer.getId(), items, method);
            System.out.println(processor.buildReceipt(confirmed));
        } catch (WarehouseException | WarehouseRuntimeException ex) {
            System.out.println("Order failed: " + ex.getMessage());
        }
    }

    private Map<String, Integer> readOrderItemsMap() {
        Map<String, Integer> items = new LinkedHashMap<>();
        while (true) {
            String prodId = in.readLine("Product ID (or Enter to finish): ").trim();
            if (prodId.isEmpty()) {
                break;
            }
            String normId = TextUtil.normalizeId(prodId);
            // Validate product exists early
            inventory.findById(normId);
            int qty = in.readInt("Quantity: ", 1, 100_000);
            items.merge(normId, qty, Integer::sum);
        }
        return items;
    }

    private void handleLowStock() {
        String raw = in.readLine("Low stock threshold (Enter for default " + Storable.LOW_STOCK_THRESHOLD + "): ").trim();
        int threshold = Storable.LOW_STOCK_THRESHOLD;
        if (!raw.isEmpty()) {
            try {
                threshold = Integer.parseInt(raw);
            } catch (NumberFormatException ex) {
                System.out.println("Invalid number; using default " + threshold);
            }
        }
        List<Product> low = analytics.lowStock(threshold);
        System.out.println(reports.lowStockReport(low, threshold));
    }

    private void handleInventoryWorth() {
        System.out.println(reports.worthReport(analytics.worthByCategory(), analytics.totalInventoryWorth()));
    }

    private void handleSortByPrice() {
        boolean asc = in.readYesNo("Sort ascending? (y for ascending, n for descending): ");
        System.out.println(reports.productTable(analytics.sortedByPrice(asc)));
    }

    private void handleManageInventory() {
        System.out.println("1. Restock   2. Change Price   3. Move Location   4. Remove Product   5. Purge Expired   6. Advance One Day   7. View Ledger");
        int sub = in.readInt("Choice (1-7): ", 1, 7);
        try {
            switch (sub) {
                case 1 -> {
                    String id = in.readNonBlank("Product ID: ");
                    int qty = in.readInt("Quantity to add: ", 1, 1_000_000);
                    inventoryService.restock(id, qty);
                    System.out.println("Restocked " + TextUtil.normalizeId(id));
                }
                case 2 -> {
                    String id = in.readNonBlank("Product ID: ");
                    BigDecimal newPrice = in.readMoney("New price (AZN): ");
                    inventoryService.changePrice(id, newPrice);
                    System.out.println("Price updated for " + TextUtil.normalizeId(id));
                }
                case 3 -> {
                    String id = in.readNonBlank("Product ID: ");
                    String locStr = in.readNonBlank("New location (e.g. A-03-12): ");
                    WarehouseLocation loc = WarehouseLocation.parse(locStr);
                    inventoryService.moveProduct(id, loc);
                    shelves.rebuild(inventory.findAll());
                    System.out.println("Moved " + TextUtil.normalizeId(id) + " to " + loc.label());
                }
                case 4 -> {
                    String id = in.readNonBlank("Product ID: ");
                    Product removed = inventoryService.removeProduct(id);
                    shelves.rebuild(inventory.findAll());
                    System.out.println("Removed: " + removed.getId());
                }
                case 5 -> {
                    int purged = inventoryService.purgeExpired();
                    shelves.rebuild(inventory.findAll());
                    System.out.println("Purged expired products: " + purged);
                }
                case 6 -> {
                    int expiredNow = inventoryService.advanceDay();
                    System.out.println("Day advanced. Newly expired products: " + expiredNow);
                }
                case 7 -> System.out.println(reports.ledgerReport(ledger.getMovements()));
                default -> System.out.println("Unknown option.");
            }
        } catch (WarehouseRuntimeException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    private void handleCustomers() {
        System.out.println("1. Register Customer   2. List All Customers   3. Show Customer Details");
        int sub = in.readInt("Choice (1-3): ", 1, 3);
        try {
            switch (sub) {
                case 1 -> {
                    String name = in.readNonBlank("Customer name: ");
                    String email = in.readNonBlank("Customer email: ");
                    String id = IdGenerator.nextCustomerId();
                    Customer c = new Customer(id, name, email);
                    customers.add(c);
                    System.out.println("Registered: " + c);
                }
                case 2 -> {
                    for (Customer c : customers.findAll()) {
                        System.out.println(c);
                    }
                }
                case 3 -> {
                    String id = in.readNonBlank("Customer ID: ");
                    Customer c = customers.findById(id);
                    System.out.println(c);
                }
                default -> System.out.println("Unknown option.");
            }
        } catch (WarehouseRuntimeException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    private void handleOrders() {
        System.out.println("1. List All Orders   2. List by Customer   3. Show Receipt   4. Cancel Order   5. Submit to Queue   6. Process Next Queued   7. Process All Queued");
        int sub = in.readInt("Choice (1-7): ", 1, 7);
        try {
            switch (sub) {
                case 1 -> {
                    List<Order> all = orders.findAll();
                    if (all.isEmpty()) {
                        System.out.println("No orders recorded.");
                    } else {
                        for (Order o : all) {
                            System.out.println(o);
                        }
                    }
                }
                case 2 -> {
                    String cid = in.readNonBlank("Customer ID: ");
                    for (Order o : orders.findByCustomer(cid)) {
                        System.out.println(o);
                    }
                }
                case 3 -> {
                    String oid = in.readNonBlank("Order ID: ");
                    Order o = orders.findById(oid);
                    System.out.println(processor.buildReceipt(o));
                }
                case 4 -> {
                    String oid = in.readNonBlank("Order ID to cancel: ");
                    Order cancelled = processor.cancelOrder(oid);
                    System.out.println("Cancelled: " + cancelled.getId());
                }
                case 5 -> {
                    String cid = in.readNonBlank("Customer ID: ");
                    Map<String, Integer> items = readOrderItemsMap();
                    if (items.isEmpty()) {
                        System.out.println("No items entered.");
                        return;
                    }
                    PaymentMethod method = in.readEnum("Select payment method:", PaymentMethod.class);
                    Order queued = processor.submitOrder(cid, items, method);
                    System.out.println("Queued order " + queued.getId() + " (pending: " + processor.getPendingCount() + ")");
                }
                case 6 -> {
                    Order processed = processor.processNext();
                    System.out.println(processor.buildReceipt(processed));
                }
                case 7 -> {
                    int confirmed = processor.processAllPending();
                    System.out.println("Processed queue. Confirmed orders: " + confirmed);
                }
                default -> System.out.println("Unknown option.");
            }
        } catch (WarehouseException | WarehouseRuntimeException | IllegalStateException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    private void handleAnalytics() {
        System.out.println("=== ANALYTICS DASHBOARD ===");
        System.out.println("Count by category: " + analytics.countByCategory());
        System.out.println("Worth by category: " + analytics.worthByCategory());
        System.out.println("Status groups: " + analytics.groupByStatus().keySet());
        Map<Boolean, List<Product>> avail = analytics.partitionByAvailability();
        System.out.println("Available products: " + avail.get(Boolean.TRUE).size()
                + ", Unavailable: " + avail.get(Boolean.FALSE).size());

        Optional<Product> topLine = analytics.mostValuableStockLine();
        System.out.println("Most valuable stock line: "
                + topLine.map(p -> p.getId() + " (" + MoneyUtil.format(p.calculateTotalValue()) + " AZN)").orElse("none"));

        System.out.println("Top 3 by value:");
        for (Product p : analytics.topByValue(3)) {
            System.out.println("  " + p.getId() + " - " + p.getName() + " : " + MoneyUtil.format(p.calculateTotalValue()) + " AZN");
        }

        List<PerishableProduct> expiring = analytics.expiringWithin(5);
        System.out.println("Expiring within 5 days: " + expiring.size());
        for (PerishableProduct per : expiring) {
            System.out.println("  " + per.getId() + " (" + per.getExpiryDaysRemaining() + " days)");
        }

        List<Product> all = inventory.findAll();
        int[] qtys = new int[all.size()];
        for (int i = 0; i < all.size(); i++) {
            qtys[i] = all.get(i).getQuantity();
        }
        IntSummaryStatistics stats = analytics.quantityStatistics();
        System.out.println(reports.statisticsReport(stats, qtys));

        List<Pair<String, Integer>> best = analytics.bestSellers(orders.findAll(), 3);
        System.out.println("Best 3 sellers: " + best);
        System.out.println("Has expired stock: " + analytics.hasExpiredStock()
                + " | All prices positive: " + analytics.allPricesPositive());
        System.out.println("Total units shipped (lifetime): " + ledger.getTotalUnitsShipped());
        System.out.println("Confirmed orders count: " + orders.findByStatus(OrderStatus.CONFIRMED).size());
    }

    private void handleShelfMap() {
        shelves.rebuild(inventory.findAll());
        System.out.println(shelves.render());
        int busiest = shelves.busiestAisle();
        char aisleLetter = (char) ('A' + busiest);
        System.out.println("Busiest aisle: " + aisleLetter);
        WarehouseLocation empty = shelves.findEmptyShelf();
        System.out.println("First empty shelf: " + (empty != null ? empty.label() : "none"));
    }
}