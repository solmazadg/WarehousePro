package com.warehousepro.service;

import com.warehousepro.enums.MovementType;
import com.warehousepro.exception.InvalidInputException;
import com.warehousepro.exception.InvalidQuantityException;
import com.warehousepro.model.Storable;
import com.warehousepro.model.StockMovement;
import com.warehousepro.util.TextUtil;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Audit log of every stock movement and lifetime outbound unit counter.
 */
public class StockLedger {

    private final List<StockMovement> movements = new ArrayList<>();
    private BigInteger totalUnitsShipped = BigInteger.ZERO;

    /**
     * Records a stock movement and updates totalUnitsShipped for OUTBOUND movements.
     */
    public void record(String productId, MovementType type, int quantity, String note) {
        if (TextUtil.isBlank(productId)) {
            throw new InvalidInputException("Product ID cannot be blank in ledger entry");
        }
        if (type == null) {
            throw new InvalidInputException("MovementType cannot be null");
        }
        if (!Storable.isValidQuantity(quantity)) {
            throw new InvalidQuantityException("Movement quantity must be at least 1: " + quantity);
        }
        String normId = TextUtil.normalizeId(productId);
        String cleanNote = (note == null) ? "" : note.trim();
        StockMovement movement = new StockMovement(normId, type, quantity, cleanNote, LocalDateTime.now());
        movements.add(movement);
        if (type == MovementType.OUTBOUND) {
            totalUnitsShipped = totalUnitsShipped.add(BigInteger.valueOf(quantity));
        }
    }

    /**
     * Returns an unmodifiable list of all stock movements.
     */
    public List<StockMovement> getMovements() {
        return Collections.unmodifiableList(movements);
    }

    /**
     * Returns all movements for a specific product ID.
     */
    public List<StockMovement> movementsFor(String productId) {
        String normId = TextUtil.normalizeId(productId);
        List<StockMovement> result = new ArrayList<>();
        for (StockMovement m : movements) {
            if (m.productId().equals(normId)) {
                result.add(m);
            }
        }
        return List.copyOf(result);
    }

    /**
     * Counts how many movements match the given MovementType using Collections.frequency.
     */
    public int countOf(MovementType type) {
        if (type == null) {
            return 0;
        }
        List<MovementType> types = new ArrayList<>();
        for (StockMovement m : movements) {
            types.add(m.type());
        }
        return Collections.frequency(types, type);
    }

    /**
     * Returns cumulative units shipped across OUTBOUND movements.
     */
    public BigInteger getTotalUnitsShipped() {
        return totalUnitsShipped;
    }

    /**
     * Utility helper returning supported movement types as a fixed list.
     */
    public List<MovementType> allMovementTypes() {
        return Collections.unmodifiableList(Arrays.asList(MovementType.values()));
    }
}