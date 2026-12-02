package com.warehousepro.enums;

import java.math.BigDecimal;

/**
 * Customer loyalty tiers with their order discount and spending threshold.
 */
public enum LoyaltyTier {
    BASIC(0, "0"),
    SILVER(3, "1000"),
    GOLD(5, "5000"),
    PLATINUM(10, "20000");

    private final int discountPercent;
    private final BigDecimal minSpending;

    LoyaltyTier(int discountPercent, String minSpending) {
        this.discountPercent = discountPercent;
        this.minSpending = new BigDecimal(minSpending);
    }

    /** Returns the order discount percent of this tier. */
    public int getDiscountPercent() {
        return discountPercent;
    }

    /** Returns the minimum total spending needed for this tier. */
    public BigDecimal getMinSpending() {
        return minSpending;
    }

    /**
     * Returns the highest tier whose minimum is not above the given spending.
     */
    public static LoyaltyTier forSpending(BigDecimal totalSpent) {
        LoyaltyTier result = BASIC;
        for (LoyaltyTier tier : values()) {
            if (totalSpent.compareTo(tier.minSpending) >= 0) {
                result = tier;
            }
        }
        return result;
    }
}