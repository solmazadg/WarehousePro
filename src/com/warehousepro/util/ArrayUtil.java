package com.warehousepro.util;

import java.math.BigDecimal;
import java.util.Arrays;

/**
 * Hand-written array algorithms, varargs helpers, and Arrays wrappers.
 */
public final class ArrayUtil {

    private ArrayUtil() {
    }

    /**
     * Returns the maximum value in a non-empty int array.
     */
    public static int max(int[] values) {
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException("Array must not be null or empty");
        }
        int best = values[0];
        for (int i = 1; i < values.length; i++) {
            if (values[i] > best) {
                best = values[i];
            }
        }
        return best;
    }

    /**
     * Finds the first index of target in values, or -1 when absent.
     */
    public static int indexOf(int[] values, int target) {
        if (values == null) {
            return -1;
        }
        for (int i = 0; i < values.length; i++) {
            if (values[i] == target) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Reverses the given int array in place.
     */
    public static void reverse(int[] values) {
        if (values == null || values.length <= 1) {
            return;
        }
        int left = 0;
        int right = values.length - 1;
        while (left < right) {
            int temp = values[left];
            values[left] = values[right];
            values[right] = temp;
            left++;
            right--;
        }
    }

    /**
     * Sorts the given int array in place using bubble sort.
     */
    public static void bubbleSort(int[] values) {
        if (values == null || values.length <= 1) {
            return;
        }
        int n = values.length;
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - 1 - i; j++) {
                if (values[j] > values[j + 1]) {
                    int temp = values[j];
                    values[j] = values[j + 1];
                    values[j + 1] = temp;
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }
    }

    /**
     * Performs binary search on a sorted int array; returns index or -1 if not found.
     */
    public static int binarySearch(int[] sortedValues, int target) {
        if (sortedValues == null || sortedValues.length == 0) {
            return -1;
        }
        int low = 0;
        int high = sortedValues.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            int midVal = sortedValues[mid];
            if (midVal == target) {
                return mid;
            } else if (midVal < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -1;
    }

    /**
     * Computes the median of values without mutating the caller's array.
     */
    public static double median(int[] values) {
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException("Array must not be null or empty");
        }
        int[] copy = Arrays.copyOf(values, values.length);
        Arrays.sort(copy);
        int mid = copy.length / 2;
        if (copy.length % 2 == 1) {
            return (double) copy[mid];
        }
        return ((double) copy[mid - 1] + (double) copy[mid]) / 2.0;
    }

    /**
     * Sums zero or more integer arguments.
     */
    public static int sum(int... values) {
        if (values == null) {
            return 0;
        }
        int total = 0;
        for (int v : values) {
            total += v;
        }
        return total;
    }

    /**
     * Counts how many values fall into each upper bound band.
     */
    public static int[] histogram(BigDecimal[] values, BigDecimal[] upperBounds) {
        if (upperBounds == null) {
            throw new IllegalArgumentException("Upper bounds must not be null");
        }
        int[] counts = new int[upperBounds.length];
        if (values == null) {
            return counts;
        }
        for (BigDecimal val : values) {
            if (val == null) {
                continue;
            }
            for (int i = 0; i < upperBounds.length; i++) {
                if (val.compareTo(upperBounds[i]) <= 0) {
                    counts[i]++;
                    break;
                }
            }
        }
        return counts;
    }

    /**
     * Swaps two elements in a generic array.
     */
    public static <T> void swap(T[] items, int i, int j) {
        if (items == null) {
            throw new IllegalArgumentException("Array must not be null");
        }
        if (i < 0 || i >= items.length || j < 0 || j >= items.length) {
            throw new IndexOutOfBoundsException("Invalid swap indices: " + i + ", " + j);
        }
        T temp = items[i];
        items[i] = items[j];
        items[j] = temp;
    }

    /**
     * Returns a string representation of an int array using Arrays.toString.
     */
    public static String describe(int[] values) {
        return Arrays.toString(values);
    }
}