package com.warehousepro.model;

import com.warehousepro.enums.Category;
import com.warehousepro.exception.InvalidInputException;
import com.warehousepro.exception.InvalidPriceException;
import com.warehousepro.exception.InvalidQuantityException;
import com.warehousepro.util.MoneyUtil;
import com.warehousepro.util.TextUtil;
import java.math.BigDecimal;

/**
 * Immutable line item within an Order.
 */
public record OrderLine(String productId, String productName, Category category,
                        int quantity, BigDecimal unitPrice) {

    /**
     * Validates order line fields.
     */
    public OrderLine {
        if (TextUtil.isBlank(productId) || TextUtil.isBlank(productName) || category == null) {
            throw new InvalidInputException("OrderLine product fields cannot be blank or null");
        }
        if (quantity < 1) {
            throw new InvalidQuantityException("OrderLine quantity must be at least 1: " + quantity);
        }
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidPriceException("OrderLine unitPrice must be greater than 0");
        }
    }

    /**
     * Computes exact line total (unitPrice * quantity) rounded to 2 decimal places.
     */
    public BigDecimal lineTotal() {
        return MoneyUtil.round(unitPrice.multiply(BigDecimal.valueOf(quantity)));
    }
}