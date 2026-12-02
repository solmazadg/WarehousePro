package com.warehousepro.model;

import com.warehousepro.enums.Category;
import com.warehousepro.exception.InvalidInputException;
import com.warehousepro.util.TextUtil;
import java.math.BigDecimal;

/**
 * Represents consumer electronics products with brand and warranty period.
 */
public final class Electronics extends Product {

    public static final int SHORT_WARRANTY_LIMIT = 12;
    public static final int CLEARANCE_PERCENT = 10;

    private final String brand;
    private final int warrantyMonths;

    /**
     * Constructs an Electronics product with a warehouse location.
     */
    public Electronics(String id, String name, BigDecimal price, int quantity,
                       String brand, int warrantyMonths, WarehouseLocation location) {
        super(id, name, price, quantity, Category.ELECTRONICS, location);
        if (TextUtil.isBlank(brand)) {
            throw new InvalidInputException("Brand cannot be blank");
        }
        if (warrantyMonths < 0) {
            throw new InvalidInputException("Warranty months cannot be negative: " + warrantyMonths);
        }
        this.brand = brand.trim();
        this.warrantyMonths = warrantyMonths;
    }

    /**
     * Constructs an Electronics product without a warehouse location.
     */
    public Electronics(String id, String name, BigDecimal price, int quantity,
                       String brand, int warrantyMonths) {
        this(id, name, price, quantity, brand, warrantyMonths, null);
    }

    /**
     * Returns the manufacturer brand.
     */
    public String getBrand() {
        return brand;
    }

    /**
     * Returns warranty duration in months.
     */
    public int getWarrantyMonths() {
        return warrantyMonths;
    }

    @Override
    public BigDecimal getDiscountedPrice() {
        if (warrantyMonths < SHORT_WARRANTY_LIMIT) {
            return applyDiscountPercent(BigDecimal.valueOf(CLEARANCE_PERCENT));
        }
        return getPrice();
    }

    @Override
    public String getDetails() {
        return "Brand: " + brand + ", Warranty: " + warrantyMonths + " months";
    }

    /**
     * Returns the static type label for Electronics.
     */
    public static String typeLabel() {
        return "Electronics";
    }
}