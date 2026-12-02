package com.warehousepro.repository;

import com.warehousepro.enums.OrderStatus;
import com.warehousepro.exception.InvalidInputException;
import com.warehousepro.exception.OrderNotFoundException;
import com.warehousepro.model.Order;
import com.warehousepro.util.TextUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * In-memory repository preserving order creation history alongside an ID lookup map.
 */
public class OrderRepository implements Repository<String, Order> {

    private final List<Order> history = new ArrayList<>();
    private final Map<String, Order> byId = new HashMap<>();

    @Override
    public void add(Order item) {
        if (item == null) {
            throw new InvalidInputException("Order cannot be null");
        }
        String normId = TextUtil.normalizeId(item.getId());
        if (byId.containsKey(normId)) {
            throw new InvalidInputException("Duplicate order ID: " + normId);
        }
        byId.put(normId, item);
        history.add(item);
    }

    @Override
    public Order findById(String id) {
        String normId = TextUtil.normalizeId(id);
        Order found = byId.get(normId);
        if (found == null) {
            throw new OrderNotFoundException("Order not found: " + normId);
        }
        return found;
    }

    @Override
    public List<Order> findAll() {
        return Collections.unmodifiableList(history);
    }

    @Override
    public Order remove(String id) {
        String normId = TextUtil.normalizeId(id);
        Order found = byId.remove(normId);
        if (found == null) {
            throw new OrderNotFoundException("Order not found: " + normId);
        }
        history.remove(found);
        return found;
    }

    @Override
    public int count() {
        return history.size();
    }

    /**
     * Returns all orders belonging to the specified customer ID in creation order.
     */
    public List<Order> findByCustomer(String customerId) {
        String normCusId = TextUtil.normalizeId(customerId);
        List<Order> result = new ArrayList<>();
        for (Order order : history) {
            if (TextUtil.normalizeId(order.getCustomer().getId()).equals(normCusId)) {
                result.add(order);
            }
        }
        return List.copyOf(result);
    }

    /**
     * Returns all orders matching the given OrderStatus in creation order.
     */
    public List<Order> findByStatus(OrderStatus status) {
        if (status == null) {
            return Collections.emptyList();
        }
        List<Order> result = new ArrayList<>();
        for (Order order : history) {
            if (order.getStatus() == status) {
                result.add(order);
            }
        }
        return List.copyOf(result);
    }
}