package com.warehousepro.app;

import com.warehousepro.model.Customer;
import com.warehousepro.model.Electronics;
import com.warehousepro.model.FrozenProduct;
import com.warehousepro.model.PerishableProduct;
import com.warehousepro.model.Product;
import com.warehousepro.model.StandardProduct;
import com.warehousepro.model.WarehouseLocation;
import com.warehousepro.repository.CustomerRepository;
import com.warehousepro.repository.InventoryRepository;
import com.warehousepro.service.ShelfMap;
import com.warehousepro.util.HandlingFlags;
import com.warehousepro.util.IdGenerator;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Seeds the 12 sample products and 5 sample customers defined in Section 9.
 */
public final class DataSeeder {

    private DataSeeder() {
    }

    /**
     * Populates inventory, customers, ID reservations, and shelf map.
     */
    public static void seed(InventoryRepository<Product> inventory, CustomerRepository customers,
                            ShelfMap shelves) {
        List<Product> sampleProducts = new ArrayList<>();

        Electronics e1 = new Electronics("ELE-0001", "Orion Laptop 15\"", new BigDecimal("1200.00"),
                25, "Orion", 6, WarehouseLocation.parse("A-01-01"));
        e1.setHandlingFlags(HandlingFlags.FRAGILE);
        sampleProducts.add(e1);

        Electronics e2 = new Electronics("ELE-0002", "Vexa Smartphone X", new BigDecimal("850.00"),
                40, "Vexa", 24, WarehouseLocation.parse("A-01-02"));
        e2.setHandlingFlags(HandlingFlags.FRAGILE);
        sampleProducts.add(e2);

        Electronics e3 = new Electronics("ELE-0003", "Orion Wireless Mouse", new BigDecimal("35.50"),
                8, "Orion", 12, WarehouseLocation.parse("A-02-01"));
        e3.setHandlingFlags(0);
        sampleProducts.add(e3);

        Electronics e4 = new Electronics("ELE-0004", "Vexa 27\" Monitor", new BigDecimal("420.00"),
                0, "Vexa", 36, WarehouseLocation.parse("A-02-03"));
        e4.setHandlingFlags(HandlingFlags.with(HandlingFlags.FRAGILE, HandlingFlags.OVERSIZED));
        sampleProducts.add(e4);

        PerishableProduct p1 = new PerishableProduct("PER-0001", "Fresh Milk 1L", new BigDecimal("2.50"),
                120, 3, true, WarehouseLocation.parse("B-01-01"));
        p1.setHandlingFlags(HandlingFlags.REFRIGERATED);
        sampleProducts.add(p1);

        PerishableProduct p2 = new PerishableProduct("PER-0002", "Greek Yogurt 400g", new BigDecimal("3.20"),
                6, 9, true, WarehouseLocation.parse("B-01-02"));
        p2.setHandlingFlags(HandlingFlags.REFRIGERATED);
        sampleProducts.add(p2);

        FrozenProduct f1 = new FrozenProduct("PER-0003", "Frozen Chicken 1kg", new BigDecimal("9.80"),
                60, 30, -18, WarehouseLocation.parse("B-02-01"));
        f1.setHandlingFlags(HandlingFlags.REFRIGERATED);
        sampleProducts.add(f1);

        PerishableProduct p4 = new PerishableProduct("PER-0004", "Fresh Bread", new BigDecimal("1.10"),
                15, 0, false, WarehouseLocation.parse("B-03-01"));
        p4.setHandlingFlags(0);
        sampleProducts.add(p4);

        StandardProduct s1 = new StandardProduct("STD-0001", "Notebook A5", new BigDecimal("4.20"),
                150, 0.25, WarehouseLocation.parse("C-01-01"));
        s1.setHandlingFlags(0);
        sampleProducts.add(s1);

        StandardProduct s2 = new StandardProduct("STD-0002", "Office Chair", new BigDecimal("189.90"),
                12, 11.5, WarehouseLocation.parse("C-02-02"));
        s2.setHandlingFlags(HandlingFlags.OVERSIZED);
        sampleProducts.add(s2);

        StandardProduct s3 = new StandardProduct("STD-0003", "Desk Lamp", new BigDecimal("24.99"),
                5, 0.9, WarehouseLocation.parse("C-03-01"));
        s3.setHandlingFlags(HandlingFlags.FRAGILE);
        sampleProducts.add(s3);

        StandardProduct s4 = new StandardProduct("STD-0004", "Cardboard Boxes (pack)", new BigDecimal("12.00"),
                300, 2.0, WarehouseLocation.parse("D-01-01"));
        s4.setHandlingFlags(HandlingFlags.OVERSIZED);
        sampleProducts.add(s4);

        inventory.addAll(sampleProducts);
        for (Product p : sampleProducts) {
            IdGenerator.reserve(p.getId());
        }

        customers.add(new Customer("CUS-001", "Aysel Mammadova", "aysel.m@example.com", new BigDecimal("0.00")));
        customers.add(new Customer("CUS-002", "Murad Aliyev", "murad.a@example.com", new BigDecimal("1500.00")));
        customers.add(new Customer("CUS-003", "Leyla Hasanova", "leyla.h@example.com", new BigDecimal("6200.00")));
        customers.add(new Customer("CUS-004", "Rashad Quliyev", "rashad.q@example.com", new BigDecimal("25000.00")));
        customers.add(new Customer("CUS-005", "Nigar Ismayilova", "nigar.i@example.com", new BigDecimal("0.00")));

        for (int i = 1; i <= 5; i++) {
            IdGenerator.reserve(String.format("CUS-%03d", i));
        }

        if (shelves != null) {
            shelves.rebuild(inventory.findAll());
        }
    }
}