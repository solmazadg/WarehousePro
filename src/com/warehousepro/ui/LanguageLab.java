package com.warehousepro.ui;

import com.warehousepro.enums.Category;
import com.warehousepro.model.Electronics;
import com.warehousepro.model.FrozenProduct;
import com.warehousepro.model.Product;
import com.warehousepro.util.HandlingFlags;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Interactive demonstrations of Java core semantics and tricky edge cases.
 */
public class LanguageLab {

    private static int labStaticCounter = 10;
    private int labInstanceField = 20;

    private final ConsoleInput in;

    /**
     * Creates a LanguageLab backed by ConsoleInput.
     */
    public LanguageLab(ConsoleInput in) {
        this.in = in;
    }

    /**
     * Runs the interactive Language Lab sub-menu.
     */
    public void run() {
        int choice;
        do {
            System.out.println("\n--- LANGUAGE LAB ---");
            System.out.println("1. Variable Scopes & Lifetime");
            System.out.println("2. Casting & Overflow");
            System.out.println("3. Bitwise & Short-Circuit Operators");
            System.out.println("4. String Pool vs Heap");
            System.out.println("5. StringBuilder vs String Concatenation");
            System.out.println("6. Autoboxing, Integer Cache & Null Unboxing");
            System.out.println("7. Call by Value Semantics");
            System.out.println("8. Initialization Order");
            System.out.println("9. Static Method Hiding vs Overriding");
            System.out.println("10. final References & Arrays");
            System.out.println("11. Floating-Point Trap & BigDecimal");
            System.out.println("12. Inner, Nested, Local & Anonymous Classes");
            System.out.println("13. ConcurrentModificationException");
            System.out.println("14. Generics: Raw vs Typed");
            System.out.println("15. equals & hashCode Contract");
            System.out.println("16. Overload Resolution Rules");
            System.out.println("0. Back to Main Menu");
            choice = in.readInt("Select demo (0-16): ", 0, 16);

            switch (choice) {
                case 1 -> showScopes();
                case 2 -> showCasting();
                case 3 -> showOperators();
                case 4 -> showStringPool();
                case 5 -> showStringBuilderVsString();
                case 6 -> showAutoboxing();
                case 7 -> showCallByValue();
                case 8 -> showInitOrder();
                case 9 -> showStaticHiding();
                case 10 -> showFinal();
                case 11 -> showFloatingPointTrap();
                case 12 -> showInnerClasses();
                case 13 -> showConcurrentModification();
                case 14 -> showGenericsRawVsTyped();
                case 15 -> showEqualsHashCode();
                case 16 -> showOverloadResolution();
                case 0 -> System.out.println("Returning to main menu.");
                default -> System.out.println("Unknown option.");
            }
        } while (choice != 0);
    }

    /**
     * Demo 1: Variable scopes and lifetime.
     */
    public void showScopes() {
        System.out.println("\n[1] Variable Scopes & Lifetime");
        int methodLocal = 30;
        {
            int blockLocal = 40;
            System.out.println("Static=" + labStaticCounter + ", Instance=" + labInstanceField
                    + ", MethodLocal=" + methodLocal + ", BlockLocal=" + blockLocal);
        }
        int lastLoopValue = 0;
        for (int loopVar = 1; loopVar <= 3; loopVar++) {
            lastLoopValue = loopVar;
        }
        System.out.println("Last loop value=" + lastLoopValue);
        System.out.println("Static lives for class lifetime, instance with object, method/block/loop locals on stack frames.");
    }

    /**
     * Demo 2: Primitive casting, division, char arithmetic, and overflow.
     */
    public void showCasting() {
        System.out.println("\n[2] Casting & Overflow");
        int truncated = (int) 9.99;
        byte wrappedByte = (byte) 130;
        int intDiv = 7 / 2;
        double doubleDiv = 7 / 2.0;
        char letterC = (char) ('A' + 2);
        int intVal = 42;
        long widened = intVal;
        int overflow = Integer.MAX_VALUE + 1;
        System.out.println("(int)9.99=" + truncated + ", (byte)130=" + wrappedByte
                + ", 7/2=" + intDiv + ", 7/2.0=" + doubleDiv + ", 'A'+2=" + letterC
                + ", widened=" + widened + ", MAX+1=" + overflow);
        System.out.println("Narrowing truncates or wraps bits, while widening preserves exact numeric value.");
    }

    /**
     * Demo 3: Bitwise operators and short-circuit evaluation.
     */
    public void showOperators() {
        System.out.println("\n[3] Bitwise & Short-Circuit Operators");
        int a = 5;  // 0101
        int b = 3;  // 0011
        int flags = HandlingFlags.with(HandlingFlags.FRAGILE, HandlingFlags.OVERSIZED);
        System.out.println("5&3=" + (a & b) + ", 5|3=" + (a | b) + ", 5^3=" + (a ^ b)
                + ", ~5=" + (~a) + ", 5<<1=" + (a << 1) + ", -8>>1=" + (-8 >> 1) + ", -8>>>1=" + (-8 >>> 1));
        System.out.println("Flags=" + flags + " (" + HandlingFlags.describe(flags) + ")");

        int[] counter = {0};
        boolean shortCircuit = false && (++counter[0] > 0);
        int afterShort = counter[0];
        boolean nonShortCircuit = false & (++counter[0] > 0);
        int afterNonShort = counter[0];
        System.out.println("&& result=" + shortCircuit + " (counter=" + afterShort
                + "), & result=" + nonShortCircuit + " (counter=" + afterNonShort + ")");
        System.out.println("Short-circuit && skips the right-hand side when the left-hand side is false.");
    }

    /**
     * Demo 4: String pool interning vs heap instances.
     */
    public void showStringPool() {
        System.out.println("\n[4] String Pool vs Heap");
        String lit1 = "WarehousePro";
        String lit2 = "WarehousePro";
        String heap = new String("WarehousePro");
        String interned = heap.intern();
        System.out.println("lit1 == lit2: " + (lit1 == lit2));
        System.out.println("lit1 == heap: " + (lit1 == heap) + ", equals: " + lit1.equals(heap));
        System.out.println("lit1 == interned: " + (lit1 == interned));
        System.out.println("String literals share one pooled reference, whereas new String allocates a distinct heap object.");
    }

    /**
     * Demo 5: String concatenation vs StringBuilder benchmark.
     */
    public void showStringBuilderVsString() {
        System.out.println("\n[5] StringBuilder vs String (20,000 iterations)");
        int iterations = 20_000;
        long t1 = System.nanoTime();
        String s = "";
        for (int i = 0; i < iterations; i++) {
            s += "x";
        }
        long strMs = (System.nanoTime() - t1) / 1_000_000L;

        long t2 = System.nanoTime();
        StringBuilder sb = new StringBuilder(iterations);
        for (int i = 0; i < iterations; i++) {
            sb.append('x');
        }
        String built = sb.toString();
        long sbMs = (System.nanoTime() - t2) / 1_000_000L;

        System.out.println("Lengths: " + s.length() + " & " + built.length()
                + " | String += : " + strMs + " ms | StringBuilder: " + sbMs + " ms");
        System.out.println("StringBuilder mutates an internal buffer in O(n), avoiding O(n^2) string copying.");
    }

    /**
     * Demo 6: Integer cache (127 vs 128), null unboxing, and List.remove overloads.
     */
    public void showAutoboxing() {
        System.out.println("\n[6] Autoboxing, Integer Cache & Null Unboxing");
        Integer x1 = 127;
        Integer x2 = 127;
        Integer y1 = 128;
        Integer y2 = 128;
        System.out.println("127 == 127: " + (x1 == x2) + ", equals: " + x1.equals(x2));
        System.out.println("128 == 128: " + (y1 == y2) + ", equals: " + y1.equals(y2));

        try {
            Integer missing = null;
            int unboxed = missing;
            System.out.println(unboxed);
        } catch (NullPointerException ex) {
            System.out.println("Caught NullPointerException when unboxing null Integer.");
        }

        List<Integer> nums = new ArrayList<>(List.of(10, 20, 30));
        nums.remove(1); // removes index 1 (value 20)
        nums.remove(Integer.valueOf(30)); // removes object 30
        System.out.println("List after remove(1) and remove(Integer.valueOf(30)): " + nums);
        System.out.println("Java caches Integer instances from -128 to 127 and resolves remove(int) as index removal.");
    }

    /**
     * Demo 7: Call-by-value behavior on primitives, object mutation, reassignment, and arrays.
     */
    public void showCallByValue() {
        System.out.println("\n[7] Call by Value Semantics");
        int num = 10;
        StringBuilder sbMutate = new StringBuilder("Hello");
        StringBuilder sbReassign = new StringBuilder("Original");
        int[] arr = {1, 2, 3};

        mutatePrimitive(num);
        mutateStringBuilder(sbMutate);
        reassignStringBuilder(sbReassign);
        mutateArray(arr);

        System.out.println("Primitive after: " + num);
        System.out.println("Mutated StringBuilder after: " + sbMutate);
        System.out.println("Reassigned StringBuilder after: " + sbReassign);
        System.out.println("Array after: " + Arrays.toString(arr));
        System.out.println("Java passes all arguments by value—references are copied, so mutation shows up but reassignment does not.");
    }

    private void mutatePrimitive(int v) {
        v = 999;
    }

    private void mutateStringBuilder(StringBuilder sb) {
        sb.append(" World");
    }

    private void reassignStringBuilder(StringBuilder sb) {
        sb = new StringBuilder("Replaced");
    }

    private void mutateArray(int[] data) {
        if (data.length > 0) {
            data[0] = 99;
        }
    }

    /**
     * Demo 8: Static blocks, instance blocks, and constructor chaining order.
     */
    public void showInitOrder() {
        System.out.println("\n[8] Initialization Order");
        int before = Product.getTotalProductsCreated();
        boolean prevDebug = Product.DEBUG_INIT;
        Product.DEBUG_INIT = true;
        try {
            new FrozenProduct("TMP-0001", "Temp Ice 1", new BigDecimal("5.00"), 10, 15, -18, null);
            new FrozenProduct("TMP-0002", "Temp Ice 2", new BigDecimal("6.00"), 10, 15, -20, null);
        } finally {
            Product.DEBUG_INIT = prevDebug;
        }
        System.out.println("totalProductsCreated went from " + before + " to " + Product.getTotalProductsCreated());
        System.out.println("Superclass instance blocks and constructors always execute before subclass instance blocks and constructors.");
    }

    /**
     * Demo 9: Static method hiding vs instance polymorphism.
     */
    public void showStaticHiding() {
        System.out.println("\n[9] Static Method Hiding vs Overriding");
        Product p = new Electronics("TMP-0100", "Demo Phone", new BigDecimal("500.00"), 5, "Vexa", 12);
        System.out.println("p.typeLabel() via Product ref: " + Product.typeLabel());
        System.out.println("Electronics.typeLabel(): " + Electronics.typeLabel());
        System.out.println("p.getCategory() (dynamic dispatch): " + p.getCategory());
        System.out.println("Static methods are bound at compile time to the reference type, not overridden at runtime.");
    }

    /**
     * Demo 10: final array and final object reference mutability.
     */
    public void showFinal() {
        System.out.println("\n[10] final References & Arrays");
        final int[] numbers = {10, 20, 30};
        numbers[0] = 99;
        // numbers = new int[]{1, 2}; // Compile error: cannot assign a value to final variable numbers

        final List<String> tags = new ArrayList<>();
        tags.add("FRAGILE");
        // tags = new ArrayList<>(); // Compile error: cannot assign a value to final variable tags

        System.out.println("final array mutated: " + Arrays.toString(numbers) + ", final list mutated: " + tags);
        System.out.println("final freezes the variable reference itself, not the internal contents of the array or object.");
    }

    /**
     * Demo 11: Floating-point trap vs BigDecimal.
     */
    public void showFloatingPointTrap() {
        System.out.println("\n[11] Floating-Point Trap & BigDecimal");
        double dSum = 0.1 + 0.2;
        BigDecimal fromDouble = new BigDecimal(0.1);
        BigDecimal fromString = new BigDecimal("0.1");
        BigDecimal fromValueOf = BigDecimal.valueOf(0.1);
        BigDecimal twoZero = new BigDecimal("2.0");
        BigDecimal twoZeroZero = new BigDecimal("2.00");

        System.out.println("double 0.1 + 0.2 = " + dSum);
        System.out.println("new BigDecimal(0.1) = " + fromDouble);
        System.out.println("new BigDecimal(\"0.1\") = " + fromString + ", valueOf(0.1) = " + fromValueOf);
        System.out.println("2.0.equals(2.00) = " + twoZero.equals(twoZeroZero)
                + ", compareTo = " + twoZero.compareTo(twoZeroZero));
        try {
            BigDecimal bad = BigDecimal.ONE.divide(BigDecimal.valueOf(3));
            System.out.println(bad);
        } catch (ArithmeticException ex) {
            System.out.println("Caught ArithmeticException on non-terminating BigDecimal division without scale: "
                    + BigDecimal.ONE.divide(BigDecimal.valueOf(3), 4, RoundingMode.HALF_UP));
        }
        System.out.println("Always construct BigDecimal from Strings or valueOf, and use compareTo for numeric equality.");
    }

    /**
     * Demo 12: Inner, static nested, local, and anonymous classes.
     */
    public void showInnerClasses() {
        System.out.println("\n[12] Inner, Nested, Local & Anonymous Classes");
        LabOuter outer = new LabOuter("Warehouse");
        LabOuter.Inner inner = outer.new Inner();
        LabOuter.StaticNested nested = new LabOuter.StaticNested();

        class LocalHelper {
            String describe() {
                return "LocalHelper inside showInnerClasses";
            }
        }
        LocalHelper local = new LocalHelper();

        Runnable anonymous = new Runnable() {
            @Override
            public void run() {
                System.out.println("Anonymous Runnable executed.");
            }
        };

        System.out.println(inner.greet() + " | " + nested.info() + " | " + local.describe());
        anonymous.run();
        System.out.println("Non-static inner classes hold an implicit reference to their enclosing outer instance.");
    }

    private static class LabOuter {
        private final String prefix;

        LabOuter(String prefix) {
            this.prefix = prefix;
        }

        class Inner {
            String greet() {
                return "Inner bound to " + prefix;
            }
        }

        static class StaticNested {
            String info() {
                return "StaticNested without outer instance";
            }
        }
    }

    /**
     * Demo 13: ConcurrentModificationException vs Iterator.remove and removeIf.
     */
    public void showConcurrentModification() {
        System.out.println("\n[13] ConcurrentModificationException");
        List<String> items = new ArrayList<>(List.of("A", "B", "C", "D"));
        try {
            for (String s : items) {
                if ("B".equals(s)) {
                    items.remove(s);
                }
            }
        } catch (ConcurrentModificationException ex) {
            System.out.println("Caught ConcurrentModificationException during enhanced-for structural removal.");
        }

        Iterator<String> it = items.iterator();
        while (it.hasNext()) {
            if ("B".equals(it.next())) {
                it.remove();
            }
        }
        items.removeIf(s -> "D".equals(s));
        System.out.println("Safely filtered list: " + items);
        System.out.println("Structural modification during iteration must go through Iterator.remove() or Collection.removeIf().");
    }

    /**
     * Demo 14: Raw List runtime ClassCastException vs compile-time generic safety.
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void showGenericsRawVsTyped() {
        System.out.println("\n[14] Generics: Raw vs Typed");
        List rawList = new ArrayList();
        rawList.add(Category.ELECTRONICS);
        rawList.add("NotACategory");

        // List<Category> typedList = new ArrayList<>();
        // typedList.add("NotACategory"); // Compile-time error: incompatible types

        try {
            Category second = (Category) rawList.get(1);
            System.out.println(second);
        } catch (ClassCastException ex) {
            System.out.println("Caught ClassCastException at runtime from raw List: " + ex.getMessage());
        }
        System.out.println("Parameterized generics catch type mismatches at compile time instead of failing at runtime.");
    }

    /**
     * Demo 15: BrokenKey overriding only equals vs FixedKey overriding both equals and hashCode.
     */
    public void showEqualsHashCode() {
        System.out.println("\n[15] equals & hashCode Contract");
        Set<BrokenKey> brokenSet = new HashSet<>();
        brokenSet.add(new BrokenKey("K1"));
        brokenSet.add(new BrokenKey("K1"));

        Map<BrokenKey, String> brokenMap = new HashMap<>();
        brokenMap.put(new BrokenKey("K1"), "Value1");

        Set<FixedKey> fixedSet = new HashSet<>();
        fixedSet.add(new FixedKey("K1"));
        fixedSet.add(new FixedKey("K1"));

        System.out.println("BrokenKey HashSet size (expected 1): " + brokenSet.size()
                + ", HashMap lookup with new equal key: " + brokenMap.get(new BrokenKey("K1")));
        System.out.println("FixedKey HashSet size: " + fixedSet.size());
        System.out.println("Equal objects must produce identical hashCodes so hash-based collections locate the same bucket.");
    }
    @SuppressWarnings("overrides")
    private static final class BrokenKey {
        private final String code;

        BrokenKey(String code) {
            this.code = code;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof BrokenKey other)) {
                return false;
            }
            return Objects.equals(code, other.code);
        }
    }

    private static final class FixedKey {
        private final String code;

        FixedKey(String code) {
            this.code = code;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof FixedKey other)) {
                return false;
            }
            return Objects.equals(code, other.code);
        }

        @Override
        public int hashCode() {
            return Objects.hash(code);
        }
    }

    /**
     * Demo 16: Overload resolution priority (exact, widening, boxing, Object, varargs).
     */
    public void showOverloadResolution() {
        System.out.println("\n[16] Overload Resolution Rules");
        OverloadTarget target = new OverloadTarget();
        System.out.println("5 -> " + target.show(5));
        System.out.println("5L -> " + target.show(5L));
        System.out.println("'a' -> " + target.show('a'));
        System.out.println("Integer.valueOf(5) -> " + target.show(Integer.valueOf(5)));
        System.out.println("\"x\" -> " + target.show("x"));
        System.out.println("5, 6 -> " + target.show(5, 6));
        System.out.println("Java resolves overloads in order: exact match, primitive widening, autoboxing, and finally varargs.");
    }

    private static final class OverloadTarget {
        String show(int x) {
            return "show(int)";
        }

        String show(long x) {
            return "show(long)";
        }

        String show(Integer x) {
            return "show(Integer)";
        }

        String show(Object x) {
            return "show(Object)";
        }

        String show(int... x) {
            return "show(int...)";
        }
    }
}