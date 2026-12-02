package com.warehousepro.service;

import com.warehousepro.model.Product;
import com.warehousepro.model.StandardProduct;
import com.warehousepro.util.MoneyUtil;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * Generic collection helpers using bounded wildcards and Collections utilities.
 */
public final class ProductCollections {

    private ProductCollections() {
    }

    /**
     * Returns the maximum element according to natural ordering from a non-empty collection.
     */
    public static <T extends Comparable<? super T>> T maxOf(Collection<? extends T> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Collection must not be null or empty");
        }
        return Collections.max(items);
    }

    /**
     * Sums list prices across a collection of Product or subtypes.
     */
    public static BigDecimal sumPrices(Collection<? extends Product> products) {
        if (products == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal total = BigDecimal.ZERO;
        for (Product p : products) {
            total = total.add(p.getPrice());
        }
        return MoneyUtil.round(total);
    }

    /**
     * Adds count sample StandardProduct instances into a list accepting supertypes of StandardProduct.
     */
    public static void fillWithStandard(List<? super StandardProduct> target, int count) {
        if (target == null || count <= 0) {
            return;
        }
        List<StandardProduct> samples = Collections.nCopies(
                count,
                new StandardProduct("STD-9999", "Sample Pad", new BigDecimal("5.00"), 10, 0.5)
        );
        target.addAll(samples);
    }

    /**
     * Returns the key associated with the maximum Comparable value in the map, or null if empty.
     */
    public static <K, V extends Comparable<V>> K keyOfMaxValue(Map<K, V> map) {
        if (map == null || map.isEmpty()) {
            return null;
        }
        K bestKey = null;
        V bestVal = null;
        for (Map.Entry<K, V> entry : map.entrySet()) {
            if (bestVal == null || entry.getValue().compareTo(bestVal) > 0) {
                bestVal = entry.getValue();
                bestKey = entry.getKey();
            }
        }
        return bestKey;
    }

    /**
     * Returns a new reversed copy of the source list without modifying source.
     */
    public static <T> List<T> reversedCopy(List<T> source) {
        if (source == null) {
            return Collections.emptyList();
        }
        List<T> copy = new ArrayList<>(source);
        Collections.reverse(copy);
        return copy;
    }

    /**
     * Moves item to the front of a LinkedList (removing any prior occurrence).
     */
    public static <T> void moveToFront(LinkedList<T> list, T item) {
        if (list == null || item == null) {
            return;
        }
        list.remove(item);
        list.addFirst(item);
    }
}