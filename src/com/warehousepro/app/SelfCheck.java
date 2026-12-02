package com.warehousepro.app;

import com.warehousepro.enums.Category;
import com.warehousepro.enums.LoyaltyTier;
import com.warehousepro.enums.MovementType;
import com.warehousepro.enums.OrderStatus;
import com.warehousepro.enums.PaymentMethod;
import com.warehousepro.enums.ProductStatus;
import com.warehousepro.exception.DuplicateProductException;
import com.warehousepro.exception.ExpiredProductException;
import com.warehousepro.exception.InsufficientStockException;
import com.warehousepro.exception.InvalidInputException;
import com.warehousepro.exception.InvalidPriceException;
import com.warehousepro.exception.InvalidQuantityException;
import com.warehousepro.exception.ProductNotFoundException;
import com.warehousepro.model.Customer;
import com.warehousepro.model.Order;
import com.warehousepro.model.OrderSummary;
import com.warehousepro.model.PerishableProduct;
import com.warehousepro.model.Product;
import com.warehousepro.model.WarehouseLocation;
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
import com.warehousepro.service.StockMonitor;
import com.warehousepro.util.ArrayUtil;
import com.warehousepro.util.HandlingFlags;
import com.warehousepro.util.OrderNumberGenerator;
import com.warehousepro.util.Pair;
import com.warehousepro.util.TextUtil;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Automated verification suite for WarehousePro acceptance checks without Scanner.
 */
public final class SelfCheck {

    private static int passed = 0;
    private static int failed = 0;

    private SelfCheck() {
    }

    private static void check(String id, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS " + id);
        } else {
            failed++;
            System.out.println("FAIL " + id);
        }
    }

    /**
     * Runs automated acceptance checks and prints PASS/FAIL summary.
     */
    public static void main(String[] args) {
        InventoryRepository<Product> inv = new InventoryRepository<>();
        CustomerRepository cus = new CustomerRepository();
        OrderRepository ord = new OrderRepository();
        StockLedger ledger = new StockLedger();
        StockMonitor monitor = new StockMonitor();
        monitor.register(new AuditLogListener());
        OrderNumberGenerator nums = new OrderNumberGenerator();
        ShelfMap shelves = new ShelfMap();

        DataSeeder.seed(inv, cus, shelves);
        InventoryService invSvc = new InventoryService(inv, ledger, monitor);
        OrderProcessor proc = new OrderProcessor(inv, cus, ord, ledger, monitor, nums);
        InventoryAnalytics analytics = new InventoryAnalytics(inv);
        ReportService reports = new ReportService();

        // AT-01
        check("AT-01", inv.count() == 12 && cus.count() == 5 && Product.getTotalProductsCreated() == 12);

        // AT-02
        BigDecimal sum03 = new BigDecimal("0.10").add(new BigDecimal("0.20"));
        check("AT-02", sum03.compareTo(new BigDecimal("0.30")) == 0);

        // AT-03
        boolean at03Ok = inv.findById("ELE-0001").getDiscountedPrice().compareTo(new BigDecimal("1080.00")) == 0
                && inv.findById("ELE-0002").getDiscountedPrice().compareTo(new BigDecimal("850.00")) == 0
                && inv.findById("ELE-0003").getDiscountedPrice().compareTo(new BigDecimal("35.50")) == 0
                && inv.findById("PER-0001").getDiscountedPrice().compareTo(new BigDecimal("1.75")) == 0
                && inv.findById("PER-0002").getDiscountedPrice().compareTo(new BigDecimal("2.72")) == 0
                && inv.findById("PER-0003").getDiscountedPrice().compareTo(new BigDecimal("9.80")) == 0
                && inv.findById("STD-0001").getDiscountedPrice().compareTo(new BigDecimal("3.99")) == 0
                && inv.findById("STD-0002").getDiscountedPrice().compareTo(new BigDecimal("189.90")) == 0
                && inv.findById("STD-0004").getDiscountedPrice().compareTo(new BigDecimal("11.40")) == 0;
        check("AT-03", at03Ok);

        // AT-04
        Map<ProductStatus, List<Product>> statusGroups = analytics.groupByStatus();
        int inStock = statusGroups.getOrDefault(ProductStatus.IN_STOCK, List.of()).size();
        int lowStock = statusGroups.getOrDefault(ProductStatus.LOW_STOCK, List.of()).size();
        int outStock = statusGroups.getOrDefault(ProductStatus.OUT_OF_STOCK, List.of()).size();
        int expired = statusGroups.getOrDefault(ProductStatus.EXPIRED, List.of()).size();
        check("AT-04", inStock == 7 && lowStock == 3 && outStock == 1 && expired == 1);

        // AT-05 (Worked example)
        Map<String, Integer> workedItems = new LinkedHashMap<>();
        workedItems.put("ELE-0001", 2);
        workedItems.put("PER-0001", 40);
        workedItems.put("STD-0001", 10);
        Order workedOrder = null;
        try {
            workedOrder = proc.placeOrder("CUS-003", workedItems, PaymentMethod.CARD);
        } catch (InsufficientStockException | ExpiredProductException ex) {
            System.out.println("Unexpected AT-05 error: " + ex.getMessage());
        }
        Customer leyla = cus.findById("CUS-003");
        OrderSummary ws = (workedOrder != null) ? workedOrder.getSummary() : null;
        boolean at05Ok = workedOrder != null && ws != null
                && ws.subtotal().compareTo(new BigDecimal("2269.90")) == 0
                && ws.loyaltyDiscount().compareTo(new BigDecimal("113.50")) == 0
                && ws.netAmount().compareTo(new BigDecimal("2156.40")) == 0
                && ws.vat().compareTo(new BigDecimal("381.50")) == 0
                && ws.total().compareTo(new BigDecimal("2537.90")) == 0
                && inv.findById("ELE-0001").getQuantity() == 23
                && inv.findById("PER-0001").getQuantity() == 80
                && inv.findById("STD-0001").getQuantity() == 140
                && leyla.getTotalSpent().compareTo(new BigDecimal("8737.90")) == 0
                && leyla.getTier() == LoyaltyTier.GOLD
                && workedOrder.getStatus() == OrderStatus.CONFIRMED;
        check("AT-05", at05Ok);

        // AT-06
        boolean at06Caught = false;
        Order rej6 = null;
        try {
            rej6 = proc.placeOrder("CUS-001", "ELE-0001", 30);
        } catch (InsufficientStockException ex) {
            at06Caught = ex.getRequested() == 30 && ex.getAvailable() == 23;
        } catch (ExpiredProductException ignored) {
        }
        List<Order> allOrdersAfter06 = ord.findAll();
        if (!allOrdersAfter06.isEmpty()) {
            rej6 = allOrdersAfter06.get(allOrdersAfter06.size() - 1);
        }
        check("AT-06", at06Caught && inv.findById("ELE-0001").getQuantity() == 23
                && rej6 != null && rej6.getStatus() == OrderStatus.REJECTED);

        // AT-07
        Map<String, Integer> twoLine = new LinkedHashMap<>();
        twoLine.put("ELE-0001", 1);
        twoLine.put("STD-0003", 99);
        boolean at07Caught = false;
        try {
            proc.placeOrder("CUS-001", twoLine, PaymentMethod.CASH);
        } catch (InsufficientStockException ex) {
            at07Caught = true;
        } catch (ExpiredProductException ignored) {
        }
        check("AT-07", at07Caught && inv.findById("ELE-0001").getQuantity() == 23);

        // AT-08
        boolean at08Caught = false;
        try {
            proc.placeOrder("CUS-001", "PER-0004", 1);
        } catch (ExpiredProductException ex) {
            at08Caught = true;
        } catch (InsufficientStockException ignored) {
        }
        check("AT-08", at08Caught);

        // AT-09
        boolean at09Caught = false;
        try {
            inv.findById("XYZ-9999");
        } catch (ProductNotFoundException ex) {
            at09Caught = true;
        }
        check("AT-09", at09Caught);

        // AT-10
        boolean at10PriceNeg = false;
        boolean at10PriceZero = false;
        boolean at10QtyNeg = false;
        BigDecimal origChairPrice = inv.findById("STD-0002").getPrice();
        try {
            invSvc.changePrice("STD-0002", new BigDecimal("-5"));
        } catch (InvalidPriceException ex) {
            at10PriceNeg = true;
        }
        try {
            invSvc.changePrice("STD-0002", BigDecimal.ZERO);
        } catch (InvalidPriceException ex) {
            at10PriceZero = true;
        }
        try {
            new PerishableProduct("PER-9001", "Bad Milk", new BigDecimal("2.00"), -1, 5, false);
        } catch (InvalidQuantityException ex) {
            at10QtyNeg = true;
        }
        check("AT-10", at10PriceNeg && at10PriceZero && at10QtyNeg
                && inv.findById("STD-0002").getPrice().compareTo(origChairPrice) == 0);

        // AT-11
        int countBefore11 = inv.count();
        boolean at11DupId = false;
        boolean at11DupName = false;
        try {
            inv.add(new PerishableProduct("ELE-0001", "Unique Name", new BigDecimal("5.00"), 1, 5, false));
        } catch (DuplicateProductException ex) {
            at11DupId = true;
        }
        try {
            inv.add(new PerishableProduct("PER-9002", "orion laptop 15\"", new BigDecimal("5.00"), 1, 5, false));
        } catch (DuplicateProductException ex) {
            at11DupName = true;
        }
        check("AT-11", at11DupId && at11DupName && inv.count() == countBefore11);

        // AT-12
        boolean at12DoubleCancel = false;
        if (workedOrder != null) {
            proc.cancelOrder(workedOrder.getId());
            try {
                proc.cancelOrder(workedOrder.getId());
            } catch (IllegalStateException ex) {
                at12DoubleCancel = true;
            }
        }
        check("AT-12", at12DoubleCancel
                && inv.findById("ELE-0001").getQuantity() == 25
                && inv.findById("PER-0001").getQuantity() == 120
                && inv.findById("STD-0001").getQuantity() == 150
                && leyla.getTotalSpent().compareTo(new BigDecimal("6200.00")) == 0
                && leyla.getTier() == LoyaltyTier.GOLD
                && ledger.countOf(MovementType.RETURN) == 3);

        // AT-13
        BigInteger n13 = new BigInteger("1000000000001");
        int chk13 = OrderNumberGenerator.checkDigits(n13);
        check("AT-13", chk13 == 42
                && OrderNumberGenerator.isValid(n13, 42)
                && !OrderNumberGenerator.isValid(n13, 43));

        // AT-14
        List<Product> natural = List.copyOf(inv.sortedView());
        check("AT-14", !natural.isEmpty()
                && "STD-0004".equals(natural.get(0).getId())
                && "ELE-0002".equals(natural.get(natural.size() - 1).getId()));

        // AT-15
        List<Product> ascPrice = analytics.sortedByPrice(true);
        List<Product> descPrice = analytics.sortedByPrice(false);
        check("AT-15", "PER-0004".equals(ascPrice.get(0).getId())
                && "ELE-0001".equals(ascPrice.get(ascPrice.size() - 1).getId())
                && "ELE-0001".equals(descPrice.get(0).getId()));

        // AT-16
        List<Product> low10 = analytics.lowStock(10);
        check("AT-16", low10.size() == 4
                && "ELE-0004".equals(low10.get(0).getId())
                && "STD-0003".equals(low10.get(1).getId())
                && "PER-0002".equals(low10.get(2).getId())
                && "ELE-0003".equals(low10.get(3).getId()));

        // AT-17
        Map<Category, BigDecimal> worthMap = analytics.worthByCategory();
        check("AT-17", analytics.totalInventoryWorth().compareTo(new BigDecimal("71841.45")) == 0
                && worthMap.get(Category.ELECTRONICS).compareTo(new BigDecimal("64284.00")) == 0
                && worthMap.get(Category.PERISHABLE).compareTo(new BigDecimal("923.70")) == 0
                && worthMap.get(Category.STANDARD).compareTo(new BigDecimal("6633.75")) == 0);

        // AT-18
        check("AT-18", analytics.averagePrice(Category.ELECTRONICS).compareTo(new BigDecimal("626.38")) == 0);

        // AT-19
        var stats = analytics.quantityStatistics();
        List<Product> allProds = inv.findAll();
        int[] qtys = new int[allProds.size()];
        for (int i = 0; i < allProds.size(); i++) {
            qtys[i] = allProds.get(i).getQuantity();
        }
        double med19 = ArrayUtil.median(qtys);
        check("AT-19", stats.getCount() == 12 && stats.getSum() == 741
                && stats.getMin() == 0 && stats.getMax() == 300
                && Math.abs(stats.getAverage() - 61.75) < 0.001
                && Math.abs(med19 - 20.0) < 0.001);

        // AT-20
        List<PerishableProduct> exp5 = analytics.expiringWithin(5);
        check("AT-20", exp5.size() == 2
                && "PER-0004".equals(exp5.get(0).getId())
                && "PER-0001".equals(exp5.get(1).getId()));

        // AT-21
        int d1 = invSvc.advanceDay();
        int d2 = invSvc.advanceDay();
        Product milkAfter2 = inv.findById("PER-0001");
        boolean milkOkAfter2 = milkAfter2 instanceof PerishableProduct perMilk
                && perMilk.getExpiryDaysRemaining() == 1
                && milkAfter2.getDiscountedPrice().compareTo(new BigDecimal("1.25")) == 0;
        int d3 = invSvc.advanceDay();
        check("AT-21", d1 == 0 && d2 == 0 && d3 == 1
                && milkOkAfter2
                && inv.findById("PER-0001").getStatus() == ProductStatus.EXPIRED);

        // AT-22
        int purged = inv.purgeExpired();
        check("AT-22", purged == 2 && inv.count() == 10 && !inv.existsByName("Fresh Milk 1L"));

        // AT-23
        check("AT-23", "FRAGILE, OVERSIZED".equals(HandlingFlags.describe(9))
                && HandlingFlags.without(9, HandlingFlags.FRAGILE) == 8
                && HandlingFlags.toggle(8, HandlingFlags.OVERSIZED) == 0
                && !HandlingFlags.has(9, HandlingFlags.HAZARDOUS));

        // AT-24
        boolean at24Bad = false;
        try {
            WarehouseLocation.parse("Z-00-01");
        } catch (InvalidInputException ex) {
            at24Bad = true;
        }
        WarehouseLocation parsedLoc = WarehouseLocation.parse("A-03-12");
        check("AT-24", parsedLoc.equals(new WarehouseLocation("A", 3, 12))
                && "A-03-12".equals(parsedLoc.label())
                && at24Bad);

        // AT-27
        Map<String, Integer> qItem1 = new LinkedHashMap<>();
        qItem1.put("STD-0002", 1);
        Map<String, Integer> qItem2 = new LinkedHashMap<>();
        qItem2.put("STD-0004", 2);
        proc.submitOrder("CUS-002", qItem1, PaymentMethod.CASH);
        proc.submitOrder("CUS-004", qItem2, PaymentMethod.CARD);
        int pendingBefore = proc.getPendingCount();
        int confirmedBatch = proc.processAllPending();
        check("AT-27", pendingBefore == 2 && proc.getPendingCount() == 0 && confirmedBatch == 2);

        // AT-28
        List<Pair<String, Integer>> topSellers = analytics.bestSellers(ord.findAll(), 3);
        check("AT-28", !topSellers.isEmpty()
                && "STD-0004".equals(topSellers.get(0).getFirst())
                && Integer.valueOf(2).equals(topSellers.get(0).getSecond()));

        // AT-29
        ShelfMap freshMap = new ShelfMap();
        DataSeeder.seed(new InventoryRepository<>(), new CustomerRepository(), freshMap);
        WarehouseLocation emptyShelf = freshMap.findEmptyShelf();
        check("AT-29", freshMap.busiestAisle() == 0
                && emptyShelf != null && "A-03-01".equals(emptyShelf.label()));

        // Sample report usage so ReportService is exercised in SelfCheck
        String tablePreview = reports.productTable(inv.findAll());
        check("REPORT-TABLE", !TextUtil.isBlank(tablePreview));

        System.out.println("\nSummary: " + passed + " PASSED, " + failed + " FAILED");
    }
}