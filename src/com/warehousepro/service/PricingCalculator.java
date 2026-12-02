package com.warehousepro.service;

import com.warehousepro.enums.LoyaltyTier;
import com.warehousepro.exception.InvalidInputException;
import com.warehousepro.model.OrderLine;
import com.warehousepro.model.OrderSummary;
import com.warehousepro.util.MoneyUtil;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Calculates order subtotals, loyalty discounts, VAT, and final totals.
 */
public final class PricingCalculator {

    private static final BigDecimal CALC_SCALE_DIVISOR = MoneyUtil.HUNDRED;

    private PricingCalculator() {
    }

    /**
     * Computes an OrderSummary for the given order lines and customer LoyaltyTier.
     */
    public static OrderSummary summarize(List<OrderLine> lines, LoyaltyTier tier) {
        if (lines == null || lines.isEmpty()) {
            throw new InvalidInputException("Order lines cannot be null or empty");
        }
        LoyaltyTier effectiveTier = (tier == null) ? LoyaltyTier.BASIC : tier;

        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderLine line : lines) {
            subtotal = subtotal.add(line.lineTotal());
        }
        subtotal = MoneyUtil.round(subtotal);

        BigDecimal tierPercent = BigDecimal.valueOf(effectiveTier.getDiscountPercent());
        BigDecimal loyaltyDiscount = MoneyUtil.percentOf(subtotal, tierPercent);
        BigDecimal netAmount = MoneyUtil.round(subtotal.subtract(loyaltyDiscount));

        BigDecimal oneMinusDiscountFactor = BigDecimal.ONE.subtract(
                tierPercent.divide(CALC_SCALE_DIVISOR, 8, RoundingMode.HALF_UP));

        BigDecimal rawVatSum = BigDecimal.ZERO;
        for (OrderLine line : lines) {
            BigDecimal vatRateFactor = line.category().getVatPercent()
                    .divide(CALC_SCALE_DIVISOR, 8, RoundingMode.HALF_UP);
            BigDecimal lineVat = line.lineTotal()
                    .multiply(oneMinusDiscountFactor)
                    .multiply(vatRateFactor);
            rawVatSum = rawVatSum.add(lineVat);
        }

        BigDecimal vat = MoneyUtil.round(rawVatSum);
        BigDecimal total = MoneyUtil.round(netAmount.add(vat));

        return new OrderSummary(subtotal, loyaltyDiscount, netAmount, vat, total);
    }
}