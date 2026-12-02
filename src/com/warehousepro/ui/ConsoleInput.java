package com.warehousepro.ui;

import com.warehousepro.exception.InvalidInputException;
import com.warehousepro.exception.InvalidPriceException;
import com.warehousepro.util.MoneyUtil;
import com.warehousepro.util.TextUtil;
import java.math.BigDecimal;
import java.util.Locale;
import java.util.Scanner;

/**
 * Single point of console input reading using one Scanner on System.in.
 */
public class ConsoleInput {

    private final Scanner scanner;

    /**
     * Wraps the application's single Scanner instance.
     */
    public ConsoleInput(Scanner scanner) {
        if (scanner == null) {
            throw new InvalidInputException("Scanner cannot be null");
        }
        this.scanner = scanner;
    }

    /**
     * Prints prompt and reads a full line of text.
     */
    public String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return "";
        }
        return scanner.nextLine();
    }

    /**
     * Repeats until the user enters non-blank text.
     */
    public String readNonBlank(String prompt) {
        while (true) {
            String line = readLine(prompt);
            if (!TextUtil.isBlank(line)) {
                return line.trim();
            }
            System.out.println("Input cannot be blank. Please try again.");
        }
    }

    /**
     * Repeats until a valid integer is entered.
     */
    public int readInt(String prompt) {
        while (true) {
            String raw = readLine(prompt).trim();
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    /**
     * Repeats until an integer within [min, max] is entered.
     */
    public int readInt(String prompt, int min, int max) {
        while (true) {
            int val = readInt(prompt);
            if (val >= min && val <= max) {
                return val;
            }
            System.out.println("Please enter a number between " + min + " and " + max + ".");
        }
    }

    /**
     * Reads and parses a BigDecimal money value, repeating on InvalidPriceException.
     */
    public BigDecimal readMoney(String prompt) {
        while (true) {
            String raw = readLine(prompt);
            try {
                BigDecimal val = MoneyUtil.parse(raw);
                if (val.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new InvalidPriceException("Price must be greater than 0");
                }
                return val;
            } catch (InvalidPriceException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }

    /**
     * Reads y/yes or n/no (case-insensitive), repeating until valid.
     */
    public boolean readYesNo(String prompt) {
        while (true) {
            String raw = readLine(prompt).trim().toLowerCase(Locale.ROOT);
            if ("y".equals(raw) || "yes".equals(raw)) {
                return true;
            }
            if ("n".equals(raw) || "no".equals(raw)) {
                return false;
            }
            System.out.println("Please enter y/yes or n/no.");
        }
    }

    /**
     * Lists enum constants and accepts either 1-based number or constant name.
     */
    public <E extends Enum<E>> E readEnum(String prompt, Class<E> type) {
        E[] constants = type.getEnumConstants();
        for (int i = 0; i < constants.length; i++) {
            System.out.println("  " + (i + 1) + ". " + constants[i].name());
        }
        while (true) {
            String raw = readLine(prompt).trim();
            if (raw.isEmpty()) {
                System.out.println("Please choose an option from the list.");
                continue;
            }
            try {
                int idx = Integer.parseInt(raw);
                if (idx >= 1 && idx <= constants.length) {
                    return constants[idx - 1];
                }
            } catch (NumberFormatException ignored) {
                // Try matching by enum constant name below
            }
            String upper = raw.toUpperCase(Locale.ROOT);
            for (E constant : constants) {
                if (constant.name().equals(upper)) {
                    return constant;
                }
            }
            System.out.println("Invalid choice. Enter a number (1-" + constants.length + ") or exact name.");
        }
    }
}