package com.warehousepro.model;

import com.warehousepro.enums.Category;
import com.warehousepro.exception.InvalidInputException;
import java.math.BigDecimal;

/**
 * Represents standard office and household merchandise with weight.
 */
public final class StandardProduct extends Product {

    public static final int OVERSTOCK_LIMIT = 100;
    public static final int OVERSTOCK_PERCENT = 5;

    private final double weightKg;

    /**
     * Constructs a StandardProduct with a warehouse location.
     */
    public StandardProduct(String id, String name, BigDecimal price, int quantity,
                           double weightKg, WarehouseLocation location) {
        super(id, name, price, quantity, Category.STANDARD, location);
        if (weightKg <= 0.0) {
            throw new InvalidInputException("Weight must be greater than 0: " + weightKg);
        }
        this.weightKg = weightKg;
    }

    /**
     * Constructs a StandardProduct without a warehouse location.
     */
    public StandardProduct(String id, String name, BigDecimal price, int quantity, double weightKg) {
        this(id, name, price, quantity, weightKg, null);
    }

    /**
     * Returns product weight in kilograms.
     */
    public double getWeightKg() {
        return weightKg;
    }

    @Override
    public BigDecimal getDiscountedPrice() {
        if (getQuantity() > OVERSTOCK_LIMIT) {
            return applyDiscountPercent(BigDecimal.valueOf(OVERSTOCK_PERCENT));
        }
        return getPrice();
    }

    @Override
    public String getDetails() {
        return String.format("Weight: %.2f kg", weightKg);
    }

    /**
     * Returns the static type label for StandardProduct.
     */
    public static String typeLabel() {
        return "Standard";
    }
}