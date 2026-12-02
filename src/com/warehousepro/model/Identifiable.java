package com.warehousepro.model;

/**
 * Defines an object that has a unique identifier.
 *
 * @param <K> the identifier type
 */
public interface Identifiable<K> {

    /**
     * Returns the object's unique identifier.
     *
     * @return the identifier
     */
    K getId();
}
