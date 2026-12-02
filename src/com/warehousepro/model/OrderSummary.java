package com.warehousepro.model;

import java.math.BigDecimal;

/**
 * Immutable financial breakdown of an order.
 */
public record OrderSummary(BigDecimal subtotal, BigDecimal loyaltyDiscount,
                           BigDecimal netAmount, BigDecimal vat, BigDecimal total) {
}