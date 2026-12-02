package com.warehousepro.model;

import com.warehousepro.enums.LoyaltyTier;
import com.warehousepro.exception.InvalidInputException;
import com.warehousepro.util.MoneyUtil;
import com.warehousepro.util.TextUtil;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Represents a registered customer with cumulative spending and loyalty tier.
 */
public class Customer implements Identifiable<String> {

    private final String id;
    private String name;
    private String email;
    private LoyaltyTier tier;
    private BigDecimal totalSpent;

    /**
     * Creates a new BASIC customer with 0.00 spending.
     */
    public Customer(String id, String name, String email) {
        this(id, name, email, BigDecimal.ZERO);
    }

    /**
     * Creates a customer with initial totalSpent and derives the corresponding LoyaltyTier.
     */
    public Customer(String id, String name, String email, BigDecimal totalSpent) {
        if (TextUtil.isBlank(id)) {
            throw new InvalidInputException("Customer ID cannot be blank");
        }
        if (TextUtil.isBlank(name)) {
            throw new InvalidInputException("Customer name cannot be blank");
        }
        if (totalSpent == null || totalSpent.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidInputException("Total spent cannot be null or negative");
        }
        this.id = TextUtil.normalizeId(id);
        this.name = name.trim();
        setEmail(email);
        this.totalSpent = MoneyUtil.round(totalSpent);
        this.tier = LoyaltyTier.forSpending(this.totalSpent);
    }

    @Override
    public String getId() {
        return id;
    }

    /**
     * Returns customer full name.
     */
    public String getName() {
        return name;
    }

    /**
     * Returns customer email address.
     */
    public String getEmail() {
        return email;
    }

    /**
     * Validates and sets customer email (must contain one '@' with text on both sides and a dot after '@').
     */
    public void setEmail(String email) {
        if (TextUtil.isBlank(email)) {
            throw new InvalidInputException("Email cannot be blank");
        }
        String trimmed = email.trim();
        int atIndex = trimmed.indexOf('@');
        int lastAtIndex = trimmed.lastIndexOf('@');
        if (atIndex <= 0 || atIndex != lastAtIndex || atIndex == trimmed.length() - 1) {
            throw new InvalidInputException("Invalid email address: " + email);
        }
        String domain = trimmed.substring(atIndex + 1);
        int dotIndex = domain.indexOf('.');
        if (dotIndex <= 0 || dotIndex == domain.length() - 1) {
            throw new InvalidInputException("Invalid email domain: " + email);
        }
        this.email = trimmed;
    }

    /**
     * Returns current loyalty tier.
     */
    public LoyaltyTier getTier() {
        return tier;
    }

    /**
     * Returns cumulative total spent.
     */
    public BigDecimal getTotalSpent() {
        return totalSpent;
    }

    /**
     * Adds a confirmed order total to spending and recalculates tier.
     */
    public void recordPurchase(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidInputException("Purchase amount cannot be null or negative");
        }
        this.totalSpent = MoneyUtil.round(this.totalSpent.add(amount));
        this.tier = LoyaltyTier.forSpending(this.totalSpent);
    }

    /**
     * Subtracts a cancelled order total from spending (clamped at 0.00) and recalculates tier.
     */
    public void reversePurchase(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidInputException("Reversal amount cannot be null or negative");
        }
        BigDecimal updated = this.totalSpent.subtract(amount);
        if (updated.compareTo(BigDecimal.ZERO) < 0) {
            updated = BigDecimal.ZERO;
        }
        this.totalSpent = MoneyUtil.round(updated);
        this.tier = LoyaltyTier.forSpending(this.totalSpent);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Customer other)) {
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
        return String.format("%s - %s (%s) | Tier: %s | Spent: %s AZN",
                id, name, email, tier.name(), MoneyUtil.format(totalSpent));
    }
}