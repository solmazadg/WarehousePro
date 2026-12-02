package com.warehousepro.repository;

import com.warehousepro.exception.CustomerNotFoundException;
import com.warehousepro.exception.InvalidInputException;
import com.warehousepro.model.Customer;
import com.warehousepro.util.TextUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * In-memory repository for Customer entities indexed by ID.
 */
public class CustomerRepository implements Repository<String, Customer> {

    private final Map<String, Customer> customersById = new HashMap<>();

    @Override
    public void add(Customer item) {
        if (item == null) {
            throw new InvalidInputException("Customer cannot be null");
        }
        String normId = TextUtil.normalizeId(item.getId());
        if (customersById.containsKey(normId)) {
            throw new InvalidInputException("Duplicate customer ID: " + normId);
        }
        if (existsByEmail(item.getEmail())) {
            throw new InvalidInputException("Email already registered: " + item.getEmail());
        }
        customersById.put(normId, item);
    }

    @Override
    public Customer findById(String id) {
        String normId = TextUtil.normalizeId(id);
        Customer found = customersById.get(normId);
        if (found == null) {
            throw new CustomerNotFoundException("Customer not found: " + normId);
        }
        return found;
    }

    @Override
    public List<Customer> findAll() {
        List<Customer> list = new ArrayList<>(customersById.values());
        list.sort(new Comparator<Customer>() {
            @Override
            public int compare(Customer a, Customer b) {
                return a.getId().compareTo(b.getId());
            }
        });
        return Collections.unmodifiableList(list);
    }

    @Override
    public Customer remove(String id) {
        String normId = TextUtil.normalizeId(id);
        Customer removed = customersById.remove(normId);
        if (removed == null) {
            throw new CustomerNotFoundException("Customer not found: " + normId);
        }
        return removed;
    }

    @Override
    public int count() {
        return customersById.size();
    }

    /**
     * Checks whether any customer already uses the given email address (case-insensitive).
     */
    public boolean existsByEmail(String email) {
        if (TextUtil.isBlank(email)) {
            return false;
        }
        String target = email.trim();
        for (Customer c : customersById.values()) {
            if (c.getEmail().equalsIgnoreCase(target)) {
                return true;
            }
        }
        return false;
    }
}