package com.warehousepro.model;

import com.warehousepro.enums.Category;
import com.warehousepro.enums.ProductStatus;
import com.warehousepro.exception.InsufficientStockException;
import com.warehousepro.exception.InvalidInputException;
import com.warehousepro.exception.InvalidPriceException;
import com.warehousepro.exception.InvalidQuantityException;
import com.warehousepro.util.MoneyUtil;
import com.warehousepro.util.TextUtil;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Abstract sealed base class for all warehouse products.
 */
public abstract sealed class Product
        implements Identifiable<String>, Storable, Reportable, Comparable<Product>
        permits Electronics, PerishableProduct, StandardProduct {

    public static final BigDecimal MAX_PRICE = new BigDecimal("1000000.00");
    public static boolean DEBUG_INIT = false;
    private static int totalProductsCreated = 0;

    static {
        if (DEBUG_INIT) {
            System.out.println("Product: static block");
        }
    }

    private final String id;
    private String name;
    private BigDecimal price;
    private int quantity;
    private final Category category;
    private WarehouseLocation location;
    private int handlingFlags;

    {
        if (DEBUG_INIT) {
            System.out.println("Product: instance block");
        }
    }

    /**
     * Constructs a Product with full attributes including location.
     */
    protected Product(String id, String name, BigDecimal price, int quantity,
                      Category category, WarehouseLocation location) {
        if (TextUtil.isBlank(id)) {
            throw new InvalidInputException("Product ID cannot be blank");
        }
        if (category == null) {
            throw new InvalidInputException("Product category cannot be null");
        }
        if (quantity < 0) {
            throw new InvalidQuantityException("Initial product quantity cannot be negative: " + quantity);
        }
        this.id = TextUtil.normalizeId(id);
        setName(name);
        setPrice(price);
        this.quantity = quantity;
        this.category = category;
        this.location = location;
        this.handlingFlags = 0;
        totalProductsCreated++;
    }

    /**
     * Constructs a Product without a shelf location.
     */
    protected Product(String id, String name, BigDecimal price, int quantity, Category category) {
        this(id, name, price, quantity, category, null);
    }

    /**
     * Returns the immutable product ID.
     */
    @Override
    public final String getId() {
        return id;
    }

    /**
     * Returns the product name.
     */
    public String getName() {
        return name;
    }

    /**
     * Updates the product name after validating non-blank and max 30 characters.
     */
    public void setName(String name) {
        if (TextUtil.isBlank(name)) {
            throw new InvalidInputException("Product name cannot be blank");
        }
        String trimmed = name.trim();
        if (trimmed.length() > 30) {
            throw new InvalidInputException("Product name must be at most 30 characters");
        }
        this.name = trimmed;
    }

    /**
     * Returns the list price.
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * Updates the list price after validating range (0, MAX_PRICE].
     */
    public void setPrice(BigDecimal price) {
        if (price == null) {
            throw new InvalidPriceException("Price cannot be null");
        }
        if (price.compareTo(BigDecimal.ZERO) <= 0 || price.compareTo(MAX_PRICE) > 0) {
            throw new InvalidPriceException("Price must be > 0 and <= " + MAX_PRICE + ": " + price);
        }
        this.price = MoneyUtil.round(price);
    }

    /**
     * Returns current stock quantity.
     */
    @Override
    public int getQuantity() {
        return quantity;
    }

    /**
     * Returns the product category.
     */
    public Category getCategory() {
        return category;
    }

    /**
     * Returns the assigned warehouse location, or null if unassigned.
     */
    public WarehouseLocation getLocation() {
        return location;
    }

    /**
     * Sets the warehouse shelf location.
     */
    public void setLocation(WarehouseLocation location) {
        this.location = location;
    }

    /**
     * Returns bitwise handling flags.
     */
    public int getHandlingFlags() {
        return handlingFlags;
    }

    /**
     * Sets bitwise handling flags.
     */
    public void setHandlingFlags(int flags) {
        this.handlingFlags = flags;
    }

    /**
     * Computes the unit price after category-specific discount rules.
     */
    public abstract BigDecimal getDiscountedPrice();

    /**
     * Returns a concise summary of subclass-specific attributes.
     */
    public abstract String getDetails();

    /**
     * Computes stock status according to Section 6.2.
     */
    public ProductStatus getStatus() {
        if (quantity == 0) {
            return ProductStatus.OUT_OF_STOCK;
        }
        if (quantity < Storable.LOW_STOCK_THRESHOLD) {
            return ProductStatus.LOW_STOCK;
        }
        return ProductStatus.IN_STOCK;
    }

    /**
     * Reduces the list price by the given percentage using HALF_UP rounding.
     */
    protected final BigDecimal applyDiscountPercent(BigDecimal percent) {
        BigDecimal discountAmount = MoneyUtil.percentOf(price, percent);
        return MoneyUtil.round(price.subtract(discountAmount));
    }

    @Override
    public boolean isAvailable(int requestedQuantity) {
        return Storable.isValidQuantity(requestedQuantity) && quantity >= requestedQuantity;
    }

    @Override
    public void reduceStock(int requestedQuantity) throws InsufficientStockException {
        if (!Storable.isValidQuantity(requestedQuantity)) {
            throw new InvalidQuantityException("Quantity to reduce must be at least 1: " + requestedQuantity);
        }
        if (quantity < requestedQuantity) {
            throw new InsufficientStockException(id, requestedQuantity, quantity);
        }
        this.quantity -= requestedQuantity;
    }

    @Override
    public void increaseStock(int addedQuantity) {
        if (!Storable.isValidQuantity(addedQuantity)) {
            throw new InvalidQuantityException("Quantity to increase must be at least 1: " + addedQuantity);
        }
        this.quantity += addedQuantity;
    }

    @Override
    public BigDecimal calculateTotalValue() {
        return MoneyUtil.round(price.multiply(BigDecimal.valueOf(quantity)));
    }

    @Override
    public String toReportRow() {
        return TextUtil.pad(id, 10) + " "
                + TextUtil.pad(TextUtil.truncate(name, 24), 24) + " "
                + TextUtil.padLeft(String.valueOf(quantity), 5) + " "
                + TextUtil.padLeft(MoneyUtil.format(price), 10) + " "
                + TextUtil.pad(getStatus().getLabel(), 14);
    }

    @Override
    public int compareTo(Product other) {
        int byName = this.name.compareToIgnoreCase(other.name);
        if (byName != 0) {
            return byName;
        }
        return this.id.compareTo(other.id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Product other)) {
            return false;
        }
        return Objects.equals(this.id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("%s [%s] %s - %s AZN (qty=%d, %s)",
                typeLabel(), id, name, MoneyUtil.format(price), quantity, getStatus().getLabel());
    }

    /**
     * Returns total number of Product instances created.
     */
    public static int getTotalProductsCreated() {
        return totalProductsCreated;
    }

    /**
     * Returns the static type label for Product.
     */
    public static String typeLabel() {
        return "Generic product";
    }
}