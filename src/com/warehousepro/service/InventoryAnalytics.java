package com.warehousepro.service;

import com.warehousepro.enums.Category;
import com.warehousepro.enums.OrderStatus;
import com.warehousepro.enums.ProductStatus;
import com.warehousepro.model.Order;
import com.warehousepro.model.OrderLine;
import com.warehousepro.model.PerishableProduct;
import com.warehousepro.model.Product;
import com.warehousepro.model.ProductComparators;
import com.warehousepro.repository.InventoryRepository;
import com.warehousepro.util.MoneyUtil;
import com.warehousepro.util.Pair;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.Comparator;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Provides Stream-based analytics and aggregations over inventory and orders.
 */
public class InventoryAnalytics {

    private final InventoryRepository<? extends Product> repository;

    /**
     * Creates an InventoryAnalytics instance over a repository of Product or subtypes.
     */
    public InventoryAnalytics(InventoryRepository<? extends Product> repository) {
        this.repository = repository;
    }

    /**
     * Returns products with quantity < threshold, sorted by quantity ascending then ID.
     */
    public List<Product> lowStock(int threshold) {
        return repository.findAll().stream()
                .filter(p -> p.getQuantity() < threshold)
                .sorted(ProductComparators.BY_QUANTITY_ASC)
                .collect(Collectors.toList());
    }

    /**
     * Computes total inventory worth across all products using reduce.
     */
    public BigDecimal totalInventoryWorth() {
        BigDecimal sum = repository.findAll().stream()
                .map(Product::calculateTotalValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return MoneyUtil.round(sum);
    }

    /**
     * Computes inventory worth per Category in a TreeMap.
     */
    public Map<Category, BigDecimal> worthByCategory() {
        return repository.findAll().stream()
                .collect(Collectors.groupingBy(
                        Product::getCategory,
                        TreeMap::new,
                        Collectors.mapping(
                                Product::calculateTotalValue,
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)
                        )
                ));
    }

    /**
     * Counts products per Category.
     */
    public Map<Category, Long> countByCategory() {
        return repository.findAll().stream()
                .collect(Collectors.groupingBy(
                        Product::getCategory,
                        Collectors.counting()
                ));
    }

    /**
     * Groups products by their current ProductStatus.
     */
    public Map<ProductStatus, List<Product>> groupByStatus() {
        return repository.findAll().stream()
                .collect(Collectors.groupingBy(Product::getStatus));
    }

    /**
     * Partitions products into available (for at least 1 unit) and unavailable.
     */
    public Map<Boolean, List<Product>> partitionByAvailability() {
        return repository.findAll().stream()
                .collect(Collectors.partitioningBy(p -> p.isAvailable(1)));
    }

    /**
     * Finds the product with the highest total stock value.
     */
    public Optional<Product> mostValuableStockLine() {
        return repository.findAll().stream()
                .map(p -> (Product) p)
                .max(new Comparator<Product>() {
                    @Override
                    public int compare(Product a, Product b) {
                        return a.calculateTotalValue().compareTo(b.calculateTotalValue());
                    }
                });
    }
    /**
     * Returns top n products ordered by total stock value descending.
     */
    public List<Product> topByValue(int n) {
        if (n <= 0) {
            return List.of();
        }
        return repository.findAll().stream()
                .sorted(ProductComparators.BY_STOCK_VALUE_DESC)
                .limit(n)
                .collect(Collectors.toList());
    }

    /**
     * Returns all products sorted by list price ascending or descending using an anonymous Comparator.
     */
    public List<Product> sortedByPrice(boolean ascending) {
        Comparator<Product> cmp = new Comparator<Product>() {
            @Override
            public int compare(Product a, Product b) {
                int res = ascending
                        ? a.getPrice().compareTo(b.getPrice())
                        : b.getPrice().compareTo(a.getPrice());
                return (res != 0) ? res : a.getId().compareTo(b.getId());
            }
        };
        return repository.findAll().stream()
                .sorted(cmp)
                .collect(Collectors.toList());
    }

    /**
     * Returns perishable products expiring within the given number of days, sorted by days remaining.
     */
    public List<PerishableProduct> expiringWithin(int days) {
        return repository.findAll().stream()
                .filter(p -> p instanceof PerishableProduct)
                .map(p -> (PerishableProduct) p)
                .filter(per -> per.getExpiryDaysRemaining() <= days)
                .sorted(new Comparator<PerishableProduct>() {
                    @Override
                    public int compare(PerishableProduct a, PerishableProduct b) {
                        int dCmp = Integer.compare(a.getExpiryDaysRemaining(), b.getExpiryDaysRemaining());
                        return (dCmp != 0) ? dCmp : a.getId().compareTo(b.getId());
                    }
                })
                .collect(Collectors.toList());
    }

    /**
     * Returns IntSummaryStatistics for product quantities.
     */
    public IntSummaryStatistics quantityStatistics() {
        return repository.findAll().stream()
                .mapToInt(Product::getQuantity)
                .summaryStatistics();
    }

    /**
     * Computes average list price for the given Category (HALF_UP, scale 2), or ZERO if none exist.
     */
    public BigDecimal averagePrice(Category category) {
        if (category == null) {
            return BigDecimal.ZERO;
        }
        List<Product> matching = repository.findAll().stream()
                .filter(p -> p.getCategory() == category)
                .collect(Collectors.toList());
        if (matching.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal sum = matching.stream()
                .map(Product::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(matching.size()), MoneyUtil.SCALE, MoneyUtil.ROUNDING);
    }

    /**
     * Joins all product names into a comma-separated string.
     */
    public String productNamesCsv() {
        return repository.findAll().stream()
                .map(Product::getName)
                .collect(Collectors.joining(","));
    }

    /**
     * Returns true if every product has a positive price.
     */
    public boolean allPricesPositive() {
        return repository.findAll().stream()
                .allMatch(p -> p.getPrice().compareTo(BigDecimal.ZERO) > 0);
    }

    /**
     * Returns true if at least one product is expired.
     */
    public boolean hasExpiredStock() {
        return repository.findAll().stream()
                .anyMatch(p -> p.getStatus() == ProductStatus.EXPIRED);
    }

    /**
     * Returns a 1-based page of products of size pageSize.
     */
    public List<Product> page(int pageNumber, int pageSize) {
        if (pageNumber < 1 || pageSize < 1) {
            return List.of();
        }
        long skipCount = (long) (pageNumber - 1) * pageSize;
        return repository.findAll().stream()
                .skip(skipCount)
                .limit(pageSize)
                .collect(Collectors.toList());
    }

    /**
     * Computes total units sold per product ID across CONFIRMED orders only.
     */
    public Map<String, Integer> unitsSoldByProduct(Collection<Order> orders) {
        if (orders == null) {
            return Map.of();
        }
        return orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.CONFIRMED)
                .flatMap(o -> o.getLines().stream())
                .collect(Collectors.groupingBy(
                        OrderLine::productId,
                        Collectors.summingInt(OrderLine::quantity)
                ));
    }

    /**
     * Returns top n best-selling (productId, unitsSold) pairs from CONFIRMED orders.
     */
    public List<Pair<String, Integer>> bestSellers(Collection<Order> orders, int n) {
        if (orders == null || n <= 0) {
            return List.of();
        }
        Map<String, Integer> soldMap = unitsSoldByProduct(orders);
        Comparator<String> byUnitsSold = new Comparator<String>() {
            @Override
            public int compare(String firstId, String secondId) {
                int firstQty = soldMap.get(firstId);
                int secondQty = soldMap.get(secondId);
                int diff = Integer.compare(secondQty, firstQty);
                return (diff != 0) ? diff : firstId.compareTo(secondId);
            }
        };
        return soldMap.keySet().stream()
                .sorted(byUnitsSold)
                .limit(n)
                .map(id -> Pair.of(id, soldMap.get(id)))
                .collect(Collectors.toList());
    }
}