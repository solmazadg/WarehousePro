package com.warehousepro.model;

import java.util.Comparator;

/**
 * Provides anonymous-class Comparators for sorting Product instances.
 */
public final class ProductComparators {

    private ProductComparators() {
    }

    public static final Comparator<Product> BY_ID = new Comparator<Product>() {
        @Override
        public int compare(Product a, Product b) {
            return a.getId().compareTo(b.getId());
        }
    };

    public static final Comparator<Product> BY_NAME = new Comparator<Product>() {
        @Override
        public int compare(Product a, Product b) {
            int cmp = a.getName().compareToIgnoreCase(b.getName());
            return (cmp != 0) ? cmp : a.getId().compareTo(b.getId());
        }
    };

    public static final Comparator<Product> BY_PRICE_ASC = new Comparator<Product>() {
        @Override
        public int compare(Product a, Product b) {
            int cmp = a.getPrice().compareTo(b.getPrice());
            return (cmp != 0) ? cmp : a.getId().compareTo(b.getId());
        }
    };

    public static final Comparator<Product> BY_PRICE_DESC = new Comparator<Product>() {
        @Override
        public int compare(Product a, Product b) {
            int cmp = b.getPrice().compareTo(a.getPrice());
            return (cmp != 0) ? cmp : a.getId().compareTo(b.getId());
        }
    };

    public static final Comparator<Product> BY_QUANTITY_ASC = new Comparator<Product>() {
        @Override
        public int compare(Product a, Product b) {
            int cmp = Integer.compare(a.getQuantity(), b.getQuantity());
            return (cmp != 0) ? cmp : a.getId().compareTo(b.getId());
        }
    };

    public static final Comparator<Product> BY_STOCK_VALUE_DESC = new Comparator<Product>() {
        @Override
        public int compare(Product a, Product b) {
            int cmp = b.calculateTotalValue().compareTo(a.calculateTotalValue());
            return (cmp != 0) ? cmp : a.getId().compareTo(b.getId());
        }
    };

    /**
     * Returns an anonymous Comparator sorting by category ordinal first, then name.
     */
    public static Comparator<Product> byCategoryThenName() {
        return new Comparator<Product>() {
            @Override
            public int compare(Product a, Product b) {
                int catCmp = Integer.compare(a.getCategory().ordinal(), b.getCategory().ordinal());
                if (catCmp != 0) {
                    return catCmp;
                }
                int nameCmp = a.getName().compareToIgnoreCase(b.getName());
                return (nameCmp != 0) ? nameCmp : a.getId().compareTo(b.getId());
            }
        };
    }
}