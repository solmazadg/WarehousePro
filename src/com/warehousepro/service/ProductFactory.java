package com.warehousepro.service;

import com.warehousepro.enums.Category;
import com.warehousepro.model.Electronics;
import com.warehousepro.model.FrozenProduct;
import com.warehousepro.model.PerishableProduct;
import com.warehousepro.model.StandardProduct;
import com.warehousepro.util.IdGenerator;
import java.math.BigDecimal;

/**
 * Factory creating Product instances with IDs assigned from IdGenerator.
 */
public final class ProductFactory {

    private ProductFactory() {
    }

    /**
     * Creates an Electronics product with a generated ID.
     */
    public static Electronics createElectronics(String name, BigDecimal price, int quantity,
                                                String brand, int warrantyMonths) {
        String id = IdGenerator.nextProductId(Category.ELECTRONICS);
        return new Electronics(id, name, price, quantity, brand, warrantyMonths);
    }

    /**
     * Creates a PerishableProduct with a generated ID.
     */
    public static PerishableProduct createPerishable(String name, BigDecimal price, int quantity,
                                                     int expiryDays) {
        String id = IdGenerator.nextProductId(Category.PERISHABLE);
        return new PerishableProduct(id, name, price, quantity, expiryDays, false);
    }

    /**
     * Creates a FrozenProduct with a generated ID.
     */
    public static FrozenProduct createFrozen(String name, BigDecimal price, int quantity,
                                             int expiryDays, int tempCelsius) {
        String id = IdGenerator.nextProductId(Category.PERISHABLE);
        return new FrozenProduct(id, name, price, quantity, expiryDays, tempCelsius, null);
    }

    /**
     * Creates a StandardProduct with a generated ID.
     */
    public static StandardProduct createStandard(String name, BigDecimal price, int quantity,
                                                 double weightKg) {
        String id = IdGenerator.nextProductId(Category.STANDARD);
        return new StandardProduct(id, name, price, quantity, weightKg);
    }
}