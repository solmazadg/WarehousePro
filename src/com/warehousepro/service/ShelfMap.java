package com.warehousepro.service;

import com.warehousepro.exception.InvalidInputException;
import com.warehousepro.model.Product;
import com.warehousepro.model.WarehouseLocation;
import com.warehousepro.util.ArrayUtil;
import java.util.Arrays;
import java.util.Collection;

/**
 * Jagged multi-dimensional warehouse shelf map across aisles A..D.
 */
public class ShelfMap {

    private static final int[] SHELVES_PER_AISLE = {6, 6, 4, 4};

    private final int[][] binCounts;
    private final String[][] firstProductId;

    /**
     * Initializes jagged arrays matching shelf counts per aisle.
     */
    public ShelfMap() {
        this.binCounts = new int[SHELVES_PER_AISLE.length][];
        this.firstProductId = new String[SHELVES_PER_AISLE.length][];
        for (int i = 0; i < SHELVES_PER_AISLE.length; i++) {
            this.binCounts[i] = new int[SHELVES_PER_AISLE[i]];
            this.firstProductId[i] = new String[SHELVES_PER_AISLE[i]];
        }
    }

    /**
     * Places a product onto the map according to its WarehouseLocation.
     */
    public void place(Product product) {
        if (product == null || product.getLocation() == null) {
            return;
        }
        WarehouseLocation loc = product.getLocation();
        int row = loc.aisle().charAt(0) - 'A';
        int col = loc.shelf() - 1;
        if (row < 0 || row >= SHELVES_PER_AISLE.length || col < 0 || col >= SHELVES_PER_AISLE[row]) {
            throw new InvalidInputException("Location outside ShelfMap bounds: " + loc.label());
        }
        if (binCounts[row][col] == 0) {
            firstProductId[row][col] = product.getId();
        }
        binCounts[row][col]++;
    }

    /**
     * Clears the shelf map and places all products from the given collection.
     */
    public void rebuild(Collection<? extends Product> products) {
        for (int i = 0; i < SHELVES_PER_AISLE.length; i++) {
            Arrays.fill(binCounts[i], 0);
            Arrays.fill(firstProductId[i], null);
        }
        if (products == null) {
            return;
        }
        for (Product p : products) {
            place(p);
        }
    }

    /**
     * Finds the first shelf location (aisle A..D, shelf 1..N, bin 1) with 0 products, or null.
     */
    public WarehouseLocation findEmptyShelf() {
        for (int row = 0; row < binCounts.length; row++) {
            for (int col = 0; col < binCounts[row].length; col++) {
                if (binCounts[row][col] == 0) {
                    char aisleChar = (char) ('A' + row);
                    return new WarehouseLocation(String.valueOf(aisleChar), col + 1, 1);
                }
            }
        }
        return null;
    }

    /**
     * Returns the index (0..3) of the aisle with the highest total product count; ties go to lower index.
     */
    public int busiestAisle() {
        int bestRow = 0;
        int bestSum = ArrayUtil.sum(binCounts[0]);
        for (int row = 1; row < binCounts.length; row++) {
            int rowSum = ArrayUtil.sum(binCounts[row]);
            if (rowSum > bestSum) {
                bestSum = rowSum;
                bestRow = row;
            }
        }
        return bestRow;
    }

    /**
     * Renders the shelf map as a formatted multi-line string.
     */
    public String render() {
        StringBuilder sb = new StringBuilder(256);
        sb.append("SHELF MAP (products per shelf, '.' = empty)\n");
        sb.append("         S1 S2 S3 S4 S5 S6\n");
        for (int row = 0; row < binCounts.length; row++) {
            char aisleLetter = (char) ('A' + row);
            sb.append("Aisle ").append(aisleLetter).append("  ");
            for (int col = 0; col < binCounts[row].length; col++) {
                if (binCounts[row][col] == 0) {
                    sb.append(" . ");
                } else {
                    sb.append(" ").append(binCounts[row][col]).append(" ");
                }
            }
            sb.append('\n');
        }
        return sb.toString().stripTrailing();
    }
}