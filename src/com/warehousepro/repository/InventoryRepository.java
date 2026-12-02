package com.warehousepro.repository;

import com.warehousepro.enums.Category;
import com.warehousepro.enums.ProductStatus;
import com.warehousepro.exception.DuplicateProductException;
import com.warehousepro.exception.InvalidInputException;
import com.warehousepro.exception.ProductNotFoundException;
import com.warehousepro.model.PerishableProduct;
import com.warehousepro.model.Product;
import com.warehousepro.model.ProductComparators;
import com.warehousepro.util.TextUtil;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * In-memory inventory store maintaining ID, uniqueness set, and case-insensitive name index.
 */
public class InventoryRepository<T extends Product> implements Repository<String, T>, Iterable<T> {

    private final Map<String, T> byId = new HashMap<>();
    private final Set<T> unique = new HashSet<>();
    private final TreeMap<String, T> byNameIndex = new TreeMap<>();

    @Override
    public void add(T product) {
        if (product == null) {
            throw new InvalidInputException("Product cannot be null");
        }
        String normId = TextUtil.normalizeId(product.getId());
        String lowerName = product.getName().toLowerCase(Locale.ROOT);
        if (byId.containsKey(normId)) {
            throw new DuplicateProductException("Duplicate product ID: " + normId);
        }
        if (byNameIndex.containsKey(lowerName)) {
            throw new DuplicateProductException("Duplicate product name: " + product.getName());
        }
        if (!unique.add(product)) {
            throw new DuplicateProductException("Duplicate product in set: " + normId);
        }
        byId.put(normId, product);
        byNameIndex.put(lowerName, product);
    }

    @Override
    public T findById(String id) {
        String normId = TextUtil.normalizeId(id);
        T found = byId.get(normId);
        if (found == null) {
            throw new ProductNotFoundException(normId);
        }
        return found;
    }

    @Override
    public List<T> findAll() {
        List<T> result = new ArrayList<>(byId.values());
        result.sort(ProductComparators.BY_ID);
        return Collections.unmodifiableList(result);
    }

    @Override
    public T remove(String id) {
        String normId = TextUtil.normalizeId(id);
        T existing = byId.remove(normId);
        if (existing == null) {
            throw new ProductNotFoundException(normId);
        }
        unique.remove(existing);
        byNameIndex.remove(existing.getName().toLowerCase(Locale.ROOT));
        return existing;
    }

    @Override
    public int count() {
        return byId.size();
    }

    @Override
    public Iterator<T> iterator() {
        return new ProductIterator();
    }

    /**
     * Adds all products from a collection of T or any subtype of T.
     */
    public void addAll(Collection<? extends T> products) {
        if (products == null) {
            throw new InvalidInputException("Product collection cannot be null");
        }
        for (T p : products) {
            add(p);
        }
    }

    /**
     * Returns all products sorted using the given comparator (accepting supertypes of T).
     */
    public List<T> findAll(Comparator<? super T> order) {
        if (order == null) {
            throw new InvalidInputException("Comparator cannot be null");
        }
        List<T> copy = new ArrayList<>(byId.values());
        copy.sort(order);
        return Collections.unmodifiableList(copy);
    }

    /**
     * Returns products in their natural Comparable order using a TreeSet.
     */
    public TreeSet<T> sortedView() {
        TreeSet<T> set = new TreeSet<>();
        set.addAll(byId.values());
        return set;
    }

    /**
     * Searches products whose lower-case name starts with the given prefix.
     */
    public List<T> searchByNamePrefix(String prefix) {
        if (prefix == null || prefix.isEmpty()) {
            return Collections.emptyList();
        }
        String low = prefix.trim().toLowerCase(Locale.ROOT);
        String high = low + Character.MAX_VALUE;
        Map<String, T> sub = byNameIndex.subMap(low, true, high, true);
        return List.copyOf(sub.values());
    }

    /**
     * Checks whether a product with the given name (case-insensitive) already exists.
     */
    public boolean existsByName(String name) {
        if (TextUtil.isBlank(name)) {
            return false;
        }
        return byNameIndex.containsKey(name.trim().toLowerCase(Locale.ROOT));
    }

    /**
     * Removes all expired perishable products using Iterator.remove() and returns removed count.
     */
    public int purgeExpired() {
        int removedCount = 0;
        Iterator<T> it = iterator();
        while (it.hasNext()) {
            T current = it.next();
            boolean expired = false;
            if (current instanceof PerishableProduct perishable) {
                expired = perishable.isExpired();
            } else if (current.getStatus() == ProductStatus.EXPIRED) {
                expired = true;
            }
            if (expired) {
                it.remove();
                removedCount++;
            }
        }
        return removedCount;
    }

    /**
     * Returns all products belonging to the specified category.
     */
    public List<T> findByCategory(Category category) {
        if (category == null) {
            return Collections.emptyList();
        }
        List<T> matches = new ArrayList<>();
        for (T p : byId.values()) {
            if (p.getCategory() == category) {
                matches.add(p);
            }
        }
        matches.sort(ProductComparators.BY_ID);
        return List.copyOf(matches);
    }

    /**
     * Non-static inner iterator over repository products supporting safe removal across all maps/sets.
     */
    private class ProductIterator implements Iterator<T> {

        private final List<T> snapshot;
        private int cursor = 0;
        private T lastReturned = null;

        ProductIterator() {
            List<T> list = new ArrayList<>(byId.values());
            list.sort(ProductComparators.BY_ID);
            this.snapshot = list;
        }

        @Override
        public boolean hasNext() {
            return cursor < snapshot.size();
        }

        @Override
        public T next() {
            if (!hasNext()) {
                throw new NoSuchElementException("No more products in iterator");
            }
            lastReturned = snapshot.get(cursor);
            cursor++;
            return lastReturned;
        }

        @Override
        public void remove() {
            if (lastReturned == null) {
                throw new IllegalStateException("next() has not been called or element already removed");
            }
            String normId = TextUtil.normalizeId(lastReturned.getId());
            byId.remove(normId);
            unique.remove(lastReturned);
            byNameIndex.remove(lastReturned.getName().toLowerCase(Locale.ROOT));
            lastReturned = null;
        }
    }
}