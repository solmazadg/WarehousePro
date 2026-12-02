package com.warehousepro.model;

/**
 * Defines reporting operations for an object.
 */
public interface Reportable {

    String toReportRow();

    /**
     * Returns the header used in reports.
     */
    default String reportHeader() {
        return String.format("%-12s %-25s %8s", "ID", "NAME", "QTY");
    }
}