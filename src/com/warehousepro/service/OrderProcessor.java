package com.warehousepro.service;

import com.warehousepro.enums.MovementType;
import com.warehousepro.enums.OrderStatus;
import com.warehousepro.enums.PaymentMethod;
import com.warehousepro.exception.ExpiredProductException;
import com.warehousepro.exception.InsufficientStockException;
import com.warehousepro.exception.InvalidInputException;
import com.warehousepro.exception.InvalidQuantityException;
import com.warehousepro.model.Customer;
import com.warehousepro.model.Order;
import com.warehousepro.model.OrderLine;
import com.warehousepro.model.OrderSummary;
import com.warehousepro.model.PerishableProduct;
import com.warehousepro.model.Product;
import com.warehousepro.model.Storable;
import com.warehousepro.repository.CustomerRepository;
import com.warehousepro.repository.InventoryRepository;
import com.warehousepro.repository.OrderRepository;
import com.warehousepro.util.MoneyUtil;
import com.warehousepro.util.OrderNumberGenerator;
import com.warehousepro.util.TextUtil;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

/**
 * Handles order submission, FIFO queue processing, cancellation, pricing, and receipt formatting.
 */
public class OrderProcessor {

    private static final int RECEIPT_WIDTH = 43;
    private static final DateTimeFormatter RECEIPT_DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final InventoryRepository<Product> inventory;
    private final CustomerRepository customers;
    private final OrderRepository orders;
    private final StockLedger ledger;
    private final StockMonitor monitor;
    private final OrderNumberGenerator numbers;
    private final Queue<Order> pendingOrders = new LinkedList<>();

    private int attempts = 0;
    private int confirmedCount = 0;

    /**
     * Constructs an OrderProcessor with all required repositories, services, and generator.
     */
    public OrderProcessor(InventoryRepository<Product> inventory, CustomerRepository customers,
                          OrderRepository orders, StockLedger ledger, StockMonitor monitor,
                          OrderNumberGenerator numbers) {
        if (inventory == null || customers == null || orders == null
                || ledger == null || monitor == null || numbers == null) {
            throw new InvalidInputException("OrderProcessor dependencies cannot be null");
        }
        this.inventory = inventory;
        this.customers = customers;
        this.orders = orders;
        this.ledger = ledger;
        this.monitor = monitor;
        this.numbers = numbers;
    }

    /**
     * Builds a PENDING order from customer ID, product-quantity map, and payment method,
     * saves it to OrderRepository, and enqueues it in FIFO order.
     */
    public Order submitOrder(String customerId, Map<String, Integer> items, PaymentMethod method) {
        if (items == null || items.isEmpty()) {
            throw new InvalidInputException("Order items cannot be null or empty");
        }
        if (method == null) {
            throw new InvalidInputException("PaymentMethod cannot be null");
        }
        Customer customer = customers.findById(customerId);
        String orderId = numbers.nextOrderId();
        Order.Builder builder = new Order.Builder(orderId, customer).payment(method);

        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            String prodId = entry.getKey();
            Integer qtyObj = entry.getValue();
            if (qtyObj == null || !Storable.isValidQuantity(qtyObj)) {
                throw new InvalidQuantityException("Order quantity must be at least 1 for product: " + prodId);
            }
            int qty = qtyObj;
            Product product = inventory.findById(prodId);
            OrderLine line = new OrderLine(
                    product.getId(),
                    product.getName(),
                    product.getCategory(),
                    qty,
                    product.getDiscountedPrice()
            );
            builder.addLine(line);
        }

        Order order = builder.build();
        orders.add(order);
        pendingOrders.offer(order);
        return order;
    }

    /**
     * Submits and immediately processes a single-item order paid with CASH.
     */
    public Order placeOrder(String customerId, String productId, int quantity)
            throws InsufficientStockException, ExpiredProductException {
        if (TextUtil.isBlank(productId)) {
            throw new InvalidInputException("Product ID cannot be blank");
        }
        Map<String, Integer> singleItem = new LinkedHashMap<>();
        singleItem.put(productId, quantity);
        return placeOrder(customerId, singleItem, PaymentMethod.CASH);
    }

    /**
     * Submits and immediately processes a multi-line order.
     */
    public Order placeOrder(String customerId, Map<String, Integer> items, PaymentMethod method)
            throws InsufficientStockException, ExpiredProductException {
        submitOrder(customerId, items, method);
        return processNext();
    }

    /**
     * Polls and processes the next pending order using two-phase validation and deduction.
     */
    public Order processNext() throws InsufficientStockException, ExpiredProductException {
        Order order = pendingOrders.poll();
        if (order == null) {
            throw new IllegalStateException("No pending orders in queue");
        }
        try {
            // Phase 1: validate every line before mutating any stock
            for (OrderLine line : order.getLines()) {
                Product product = inventory.findById(line.productId());
                if (product instanceof PerishableProduct perishable && perishable.isExpired()) {
                    throw new ExpiredProductException(product.getId());
                }
                if (!product.isAvailable(line.quantity())) {
                    throw new InsufficientStockException(product.getId(), line.quantity(), product.getQuantity());
                }
            }

            // Phase 2: deduct stock, record movements, calculate summary, update customer
            for (OrderLine line : order.getLines()) {
                Product product = inventory.findById(line.productId());
                product.reduceStock(line.quantity());
                ledger.record(product.getId(), MovementType.OUTBOUND, line.quantity(),
                        "Order " + order.getId());
                monitor.check(product);
            }

            OrderSummary summary = calculateSummary(order);
            order.confirm(summary);
            order.getCustomer().recordPurchase(summary.total());
            confirmedCount++;
            return order;
        } catch (InsufficientStockException | ExpiredProductException ex) {
            order.reject();
            throw ex;
        } catch (RuntimeException ex) {
            order.reject();
            throw ex;
        } finally {
            attempts++;
        }
    }

    /**
     * Processes all queued orders; catches business exceptions per order and returns confirmed count.
     */
    public int processAllPending() {
        int batchConfirmed = 0;
        while (!pendingOrders.isEmpty()) {
            try {
                processNext();
                batchConfirmed++;
            } catch (InsufficientStockException | ExpiredProductException ignored) {
                // Order is already marked REJECTED; continue processing remaining queued orders
            }
        }
        return batchConfirmed;
    }

    /**
     * Cancels a CONFIRMED order, restores stock, logs RETURN entries, and adjusts customer spending.
     */
    public Order cancelOrder(String orderId) {
        Order order = orders.findById(orderId);
        if (order.getStatus() != OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Cannot cancel order with status: " + order.getStatus());
        }
        order.cancel();
        for (OrderLine line : order.getLines()) {
            Product product = inventory.findById(line.productId());
            product.increaseStock(line.quantity());
            ledger.record(product.getId(), MovementType.RETURN, line.quantity(),
                    "Cancelled order " + order.getId());
            monitor.check(product);
        }
        if (order.getSummary() != null) {
            order.getCustomer().reversePurchase(order.getSummary().total());
        }
        return order;
    }

    /**
     * Delegates financial calculation to PricingCalculator.
     */
    public OrderSummary calculateSummary(Order order) {
        if (order == null) {
            throw new InvalidInputException("Order cannot be null");
        }
        return PricingCalculator.summarize(order.getLines(), order.getCustomer().getTier());
    }

    /**
     * Formats a 43-character sales receipt using StringBuilder.
     */
    public String buildReceipt(Order order) {
        if (order == null) {
            throw new InvalidInputException("Order cannot be null");
        }
        OrderSummary sum = (order.getSummary() != null) ? order.getSummary() : calculateSummary(order);
        StringBuilder sb = new StringBuilder(512);
        sb.append(TextUtil.center("WAREHOUSEPRO", RECEIPT_WIDTH)).append('\n');
        sb.append(TextUtil.center("Sales Receipt", RECEIPT_WIDTH)).append('\n');
        sb.append(TextUtil.repeat('-', RECEIPT_WIDTH)).append('\n');
        sb.append(formatReceiptRow("Order", order.getId())).append('\n');
        sb.append(formatReceiptRow("Date", order.getCreatedAt().format(RECEIPT_DATE_FMT))).append('\n');
        sb.append(formatReceiptRow("Customer", order.getCustomer().getName()
                + " (" + order.getCustomer().getTier().name() + ")")).append('\n');
        sb.append(formatReceiptRow("Payment", order.getPaymentMethod().name())).append('\n');
        sb.append(TextUtil.repeat('-', RECEIPT_WIDTH)).append('\n');
        sb.append(TextUtil.pad("Item", 20))
                .append(TextUtil.padLeft("Qty", 4))
                .append(TextUtil.padLeft("Unit", 9))
                .append(TextUtil.padLeft("Total", 10)).append('\n');
        sb.append(TextUtil.repeat('-', RECEIPT_WIDTH)).append('\n');

        for (OrderLine line : order.getLines()) {
            sb.append(TextUtil.pad(TextUtil.truncate(line.productName(), 20), 20))
                    .append(TextUtil.padLeft(String.valueOf(line.quantity()), 4))
                    .append(TextUtil.padLeft(MoneyUtil.format(line.unitPrice()), 9))
                    .append(TextUtil.padLeft(MoneyUtil.format(line.lineTotal()), 10)).append('\n');
        }

        sb.append(TextUtil.repeat('-', RECEIPT_WIDTH)).append('\n');
        sb.append(formatReceiptRow("Subtotal", MoneyUtil.format(sum.subtotal()))).append('\n');
        sb.append(formatReceiptRow("Loyalty discount (" + order.getCustomer().getTier().getDiscountPercent() + "%)",
                "-" + MoneyUtil.format(sum.loyaltyDiscount()))).append('\n');
        sb.append(formatReceiptRow("Net amount", MoneyUtil.format(sum.netAmount()))).append('\n');
        sb.append(formatReceiptRow("VAT", MoneyUtil.format(sum.vat()))).append('\n');
        sb.append(TextUtil.repeat('=', RECEIPT_WIDTH)).append('\n');
        sb.append(formatReceiptRow("TOTAL (AZN)", MoneyUtil.format(sum.total()))).append('\n');
        sb.append(TextUtil.repeat('=', RECEIPT_WIDTH)).append('\n');
        sb.append(TextUtil.center("Thank you for your business.", RECEIPT_WIDTH));
        return sb.toString();
    }

    private String formatReceiptRow(String label, String value) {
        int maxLabel = RECEIPT_WIDTH - value.length() - 1;
        if (maxLabel < 1) {
            maxLabel = 1;
        }
        String left = TextUtil.pad(TextUtil.truncate(label, maxLabel), maxLabel);
        return left + " " + value;
    }

    /**
     * Returns the number of queued orders waiting to be processed.
     */
    public int getPendingCount() {
        return pendingOrders.size();
    }

    /**
     * Returns total number of order processing attempts.
     */
    public int getAttempts() {
        return attempts;
    }

    /**
     * Returns total number of confirmed orders.
     */
    public int getConfirmedCount() {
        return confirmedCount;
    }
}