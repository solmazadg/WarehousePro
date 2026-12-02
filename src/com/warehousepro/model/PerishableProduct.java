package com.warehousepro.model;

import com.warehousepro.enums.Category;
import com.warehousepro.enums.ProductStatus;
import com.warehousepro.exception.InvalidInputException;
import java.math.BigDecimal;

/**
 * Represents perishable food products with expiry countdown and refrigeration flag.
 */
public sealed class PerishableProduct extends Product permits FrozenProduct {

    static {
        if (DEBUG_INIT) {
            System.out.println("PerishableProduct: static block");
        }
    }

    private int expiryDaysRemaining;
    private final boolean requiresRefrigeration;

    {
        if (DEBUG_INIT) {
            System.out.println("PerishableProduct: instance block");
        }
    }

    /**
     * Constructs a PerishableProduct with a warehouse location.
     */
    public PerishableProduct(String id, String name, BigDecimal price, int quantity,
                             int expiryDaysRemaining, boolean requiresRefrigeration,
                             WarehouseLocation location) {
        super(id, name, price, quantity, Category.PERISHABLE, location);
        if (expiryDaysRemaining < 0) {
            throw new InvalidInputException("Expiry days remaining cannot be negative: " + expiryDaysRemaining);
        }
        this.expiryDaysRemaining = expiryDaysRemaining;
        this.requiresRefrigeration = requiresRefrigeration;
    }

    /**
     * Constructs a PerishableProduct without a warehouse location.
     */
    public PerishableProduct(String id, String name, BigDecimal price, int quantity,
                             int expiryDaysRemaining, boolean requiresRefrigeration) {
        this(id, name, price, quantity, expiryDaysRemaining, requiresRefrigeration, null);
    }

    /**
     * Returns whether refrigeration is required.
     */
    public boolean isRequiresRefrigeration() {
        return requiresRefrigeration;
    }

    /**
     * Returns remaining days until expiry.
     */
    public int getExpiryDaysRemaining() {
        return expiryDaysRemaining;
    }

    /**
     * Returns true when expiryDaysRemaining is 0 or less.
     */
    public boolean isExpired() {
        return expiryDaysRemaining <= 0;
    }

    /**
     * Decrements expiryDaysRemaining by 1, never below 0.
     */
    public void ageOneDay() {
        if (expiryDaysRemaining > 0) {
            expiryDaysRemaining--;
        }
    }

    /**
     * Returns expiry discount percentage according to Section 6.1.
     */
    protected BigDecimal expiryDiscountPercent() {
        if (expiryDaysRemaining <= 2) {
            return BigDecimal.valueOf(50);
        }
        if (expiryDaysRemaining <= 5) {
            return BigDecimal.valueOf(30);
        }
        if (expiryDaysRemaining <= 10) {
            return BigDecimal.valueOf(15);
        }
        return BigDecimal.ZERO;
    }

    @Override
    public BigDecimal getDiscountedPrice() {
        BigDecimal percent = expiryDiscountPercent();
        if (percent.compareTo(BigDecimal.ZERO) == 0) {
            return getPrice();
        }
        return applyDiscountPercent(percent);
    }

    @Override
    public String getDetails() {
        return "Expires in: " + expiryDaysRemaining + " days, Refrigerated: "
                + (requiresRefrigeration ? "yes" : "no");
    }

    @Override
    public boolean isAvailable(int requestedQuantity) {
        if (isExpired()) {
            return false;
        }
        return super.isAvailable(requestedQuantity);
    }

    @Override
    public ProductStatus getStatus() {
        if (isExpired()) {
            return ProductStatus.EXPIRED;
        }
        return super.getStatus();
    }

    /**
     * Returns the static type label for PerishableProduct.
     */
    public static String typeLabel() {
        return "Perishable";
    }
}