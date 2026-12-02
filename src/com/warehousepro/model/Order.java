package com.warehousepro.model;

import com.warehousepro.enums.OrderStatus;
import com.warehousepro.enums.PaymentMethod;
import com.warehousepro.exception.InvalidInputException;
import com.warehousepro.util.TextUtil;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents a customer order built via Order.Builder.
 */
public class Order implements Identifiable<String> {

    private final String id;
    private final Customer customer;
    private final List<OrderLine> lines;
    private final PaymentMethod paymentMethod;
    private final LocalDateTime createdAt;
    private OrderStatus status;
    private OrderSummary summary;

    private Order(Builder builder) {
        this.id = builder.id;
        this.customer = builder.customer;
        this.lines = List.copyOf(builder.lines);
        this.paymentMethod = builder.paymentMethod;
        this.createdAt = LocalDateTime.now();
        this.status = OrderStatus.PENDING;
        this.summary = null;
    }

    @Override
    public String getId() {
        return id;
    }

    /**
     * Returns an unmodifiable view of the order lines.
     */
    public List<OrderLine> getLines() {
        return Collections.unmodifiableList(lines);
    }

    /**
     * Returns the customer who placed the order.
     */
    public Customer getCustomer() {
        return customer;
    }

    /**
     * Returns the chosen payment method.
     */
    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    /**
     * Returns order creation timestamp.
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Returns current order status.
     */
    public OrderStatus getStatus() {
        return status;
    }

    /**
     * Returns confirmed pricing summary, or null if not yet confirmed.
     */
    public OrderSummary getSummary() {
        return summary;
    }

    /**
     * Returns total quantity across all lines.
     */
    public int totalUnits() {
        int total = 0;
        for (OrderLine line : lines) {
            total += line.quantity();
        }
        return total;
    }

    /**
     * Marks a PENDING order as CONFIRMED with its calculated summary.
     */
    public void confirm(OrderSummary summary) {
        if (this.status != OrderStatus.PENDING) {
            throw new IllegalStateException("Only PENDING orders can be confirmed; current: " + status);
        }
        if (summary == null) {
            throw new InvalidInputException("OrderSummary cannot be null when confirming");
        }
        this.summary = summary;
        this.status = OrderStatus.CONFIRMED;
    }

    /**
     * Marks a PENDING order as REJECTED.
     */
    public void reject() {
        if (this.status != OrderStatus.PENDING) {
            throw new IllegalStateException("Only PENDING orders can be rejected; current: " + status);
        }
        this.status = OrderStatus.REJECTED;
    }

    /**
     * Marks a CONFIRMED order as CANCELLED; throws IllegalStateException otherwise.
     */
    public void cancel() {
        if (this.status != OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Only CONFIRMED orders can be cancelled; current: " + status);
        }
        this.status = OrderStatus.CANCELLED;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Order other)) {
            return false;
        }
        return Objects.equals(this.id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("%s | Customer: %s | Lines: %d | Status: %s",
                id, customer.getName(), lines.size(), status);
    }

    /**
     * Static nested builder for constructing valid Order instances.
     */
    public static class Builder {

        private final String id;
        private final Customer customer;
        private final List<OrderLine> lines = new ArrayList<>();
        private PaymentMethod paymentMethod = PaymentMethod.CASH;

        /**
         * Creates a Builder with required order ID and customer.
         */
        public Builder(String id, Customer customer) {
            if (TextUtil.isBlank(id)) {
                throw new InvalidInputException("Order ID cannot be blank");
            }
            if (customer == null) {
                throw new InvalidInputException("Customer cannot be null");
            }
            this.id = TextUtil.normalizeId(id);
            this.customer = customer;
        }

        /**
         * Adds a line item to the order.
         */
        public Builder addLine(OrderLine line) {
            if (line == null) {
                throw new InvalidInputException("OrderLine cannot be null");
            }
            this.lines.add(line);
            return this;
        }

        /**
         * Sets the payment method for the order.
         */
        public Builder payment(PaymentMethod method) {
            if (method == null) {
                throw new InvalidInputException("PaymentMethod cannot be null");
            }
            this.paymentMethod = method;
            return this;
        }

        /**
         * Builds the Order after verifying at least one line was added.
         */
        public Order build() {
            if (lines.isEmpty()) {
                throw new InvalidInputException("Order must contain at least one line");
            }
            return new Order(this);
        }
    }
}