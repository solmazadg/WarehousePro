package com.warehousepro.model;

import com.warehousepro.enums.MovementType;
import java.time.LocalDateTime;

/**
 * Immutable audit record of a single stock movement.
 */
public record StockMovement(String productId, MovementType type, int quantity,
                            String note, LocalDateTime timestamp) {
}