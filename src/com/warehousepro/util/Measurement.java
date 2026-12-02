package com.warehousepro.util;

/**
 * Labeled numeric measurement using a generic constructor bounded by Number.
 */
public class Measurement {

    private final String label;
    private final double value;

    /**
     * Creates a Measurement from any Number subtype.
     */
    public <N extends Number> Measurement(String label, N value) {
        if (value == null) {
            throw new IllegalArgumentException("Measurement value cannot be null");
        }
        this.label = label;
        this.value = value.doubleValue();
    }

    /**
     * Returns the measurement label.
     */
    public String getLabel() {
        return label;
    }

    /**
     * Returns the numeric measurement value as a double.
     */
    public double getValue() {
        return value;
    }
}