package com.warehousepro.repository;

import com.warehousepro.model.Identifiable;
import java.util.List;

/**
 * Generic in-memory repository contract for entities identified by key K.
 */
public interface Repository<K, T extends Identifiable<K>> {

    /**
     * Adds a new item to the repository.
     */
    void add(T item);

    /**
     * Finds an item by ID or throws a domain not-found exception.
     */
    T findById(K id);

    /**
     * Returns all items in the repository.
     */
    List<T> findAll();

    /**
     * Removes and returns the item with the given ID, or throws if missing.
     */
    T remove(K id);

    /**
     * Returns the number of stored items.
     */
    int count();

    /**
     * Returns true when the repository has no items.
     */
    default boolean isEmpty() {
        return count() == 0;
    }
}