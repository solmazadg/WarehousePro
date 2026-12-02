package com.warehousepro.model;

import com.warehousepro.exception.InvalidInputException;
import java.math.BigDecimal;

/**
 * Represents frozen perishable products stored at or below 0 degrees Celsius.
 */
public final class FrozenProduct extends PerishableProduct {

    private static final BigDecimal MAX_FROZEN_DISCOUNT = BigDecimal.valueOf(30);

    static {
        if (DEBUG_INIT) {
            System.out.println("FrozenProduct: static block");
        }
    }

    private final int storageTempCelsius;

    {
        if (DEBUG_INIT) {
            System.out.println("FrozenProduct: instance block");
        }
    }

    /**
     * Constructs a FrozenProduct with mandatory refrigeration and storage temperature <= 0.
     */
    public FrozenProduct(String id, String name, BigDecimal price, int quantity,
                         int expiryDaysRemaining, int storageTempCelsius,
                         WarehouseLocation location) {
        super(id, name, price, quantity, expiryDaysRemaining, true, location);
        if (storageTempCelsius > 0) {
            throw new InvalidInputException("Frozen storage temperature must be 0 or below: " + storageTempCelsius);
        }
        this.storageTempCelsius = storageTempCelsius;
    }

    /**
     * Returns storage temperature in degrees Celsius.
     */
    public int getStorageTempCelsius() {
        return storageTempCelsius;
    }

    @Override
    protected BigDecimal expiryDiscountPercent() {
        BigDecimal base = super.expiryDiscountPercent();
        return base.min(MAX_FROZEN_DISCOUNT);
    }

    @Override
    public String getDetails() {
        return "Expires in: " + getExpiryDaysRemaining() + " days, Storage temp: " + storageTempCelsius + "C";
    }

    /**
     * Returns the static type label for FrozenProduct.
     */
    public static String typeLabel() {
        return "Frozen";
    }
}