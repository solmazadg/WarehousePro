package com.warehousepro.ui;

/**
 * Enumerates all main console menu actions and their numeric codes.
 */
public enum MenuOption {
    ADD_PRODUCT(1, "Add New Product"),
    VIEW_PRODUCTS(2, "View All Products"),
    SEARCH_PRODUCT(3, "Search Product"),
    PLACE_ORDER(4, "Place Order"),
    LOW_STOCK(5, "Low Stock Report"),
    INVENTORY_WORTH(6, "Total Inventory Worth"),
    SORT_BY_PRICE(7, "Sort Products by Price"),
    MANAGE_INVENTORY(8, "Inventory Management"),
    CUSTOMERS(9, "Customers"),
    ORDERS(10, "Order History, Cancel, Process Queue"),
    ANALYTICS(11, "Analytics Dashboard"),
    SHELF_MAP(12, "Shelf Map"),
    LANGUAGE_LAB(13, "Language Lab"),
    EXIT(0, "Exit");

    private final int code;
    private final String label;

    MenuOption(int code, String label) {
        this.code = code;
        this.label = label;
    }

    /**
     * Returns the numeric selection code.
     */
    public int getCode() {
        return code;
    }

    /**
     * Returns the human-readable menu label.
     */
    public String getLabel() {
        return label;
    }

    /**
     * Looks up a MenuOption by numeric code, returning null when unknown.
     */
    public static MenuOption fromCode(int code) {
        for (MenuOption option : values()) {
            if (option.code == code) {
                return option;
            }
        }
        return null;
    }
}