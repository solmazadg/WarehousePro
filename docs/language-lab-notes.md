# Language Lab Notes

## Demo 1: Variable Scopes & Lifetime

**Prediction:**

The output will show the values of static, instance, method-local and block-local variables. The last loop value will be 3.

**Actual Output:**

```text
[1] Variable Scopes & Lifetime
Static=10, Instance=20, MethodLocal=30, BlockLocal=40
Last loop value=3
Static lives for class lifetime, instance with object, method/block/loop locals on stack frames.
```

**Explanation:**

Static variables belong to the class, instance variables belong to an object, and local variables exist within their method or block scope.

## Demo 2: Casting & Overflow

**Prediction:**

Casting 9.99 to int will give 9. Casting 130 to byte will cause overflow. Integer division will give 3, while double division will give 3.5.

**Actual Output:**

```text
[2] Casting & Overflow
(int)9.99=9, (byte)130=-126, 7/2=3, 7/2.0=3.5, 'A'+2=C, widened=42, MAX+1=-2147483648
Narrowing truncates or wraps bits, while widening preserves exact numeric value.
```

**Explanation:**

Narrowing conversion can lose information. Integer division removes the fractional part. Integer overflow happens when a value exceeds the maximum int value.

## Demo 3: Bitwise & Short-Circuit Operators

**Prediction:**

Bitwise operators will perform operations on binary values. The `&&` operator will skip the second expression when the first is false, but `&` will evaluate it.

**Actual Output:**

```text
[3] Bitwise & Short-Circuit Operators
5&3=1, 5|3=7, 5^3=6, ~5=-6, 5<<1=10, -8>>1=-4, -8>>>1=2147483644
Flags=9 (FRAGILE, OVERSIZED)
&& result=false (counter=0), & result=false (counter=1)
Short-circuit && skips the right-hand side when the left-hand side is false.
```

**Explanation:**

Bitwise operators work with binary representations. `&&` uses short-circuit evaluation, while `&` evaluates both sides.

## Demo 4: String Pool vs Heap

**Prediction:**

The two string literals will refer to the same pooled object. The object created with `new String()` will be different, but its content will be equal.

**Actual Output:**

```text
[4] String Pool vs Heap
lit1 == lit2: true
lit1 == heap: false, equals: true
lit1 == interned: true
String literals share one pooled reference, whereas new String allocates a distinct heap object.
```

**Explanation:**

String literals are stored in the String Pool. The `new String()` expression creates a separate object. The `equals()` method compares content, while `==` compares references.

# Language Lab Notes

## Demo 1: Variable Scopes & Lifetime

**Prediction:**

The output will show the values of static, instance, method-local and block-local variables. The last loop value will be 3.

**Actual Output:**

```text
[1] Variable Scopes & Lifetime
Static=10, Instance=20, MethodLocal=30, BlockLocal=40
Last loop value=3
Static lives for class lifetime, instance with object, method/block/loop locals on stack frames.
```

**Explanation:**

Static variables belong to the class, instance variables belong to an object, and local variables exist within their method or block scope.

## Demo 2: Casting & Overflow

**Prediction:**

Casting 9.99 to int will give 9. Casting 130 to byte will cause overflow. Integer division will give 3, while double division will give 3.5.

**Actual Output:**

```text
[2] Casting & Overflow
(int)9.99=9, (byte)130=-126, 7/2=3, 7/2.0=3.5, 'A'+2=C, widened=42, MAX+1=-2147483648
Narrowing truncates or wraps bits, while widening preserves exact numeric value.
```

**Explanation:**

Narrowing conversion can lose information. Integer division removes the fractional part. Integer overflow happens when a value exceeds the maximum int value.

## Demo 3: Bitwise & Short-Circuit Operators

**Prediction:**

Bitwise operators will perform operations on binary values. The `&&` operator will skip the second expression when the first is false, but `&` will evaluate it.

**Actual Output:**

```text
[3] Bitwise & Short-Circuit Operators
5&3=1, 5|3=7, 5^3=6, ~5=-6, 5<<1=10, -8>>1=-4, -8>>>1=2147483644
Flags=9 (FRAGILE, OVERSIZED)
&& result=false (counter=0), & result=false (counter=1)
Short-circuit && skips the right-hand side when the left-hand side is false.
```

**Explanation:**

Bitwise operators work with binary representations. `&&` uses short-circuit evaluation, while `&` evaluates both sides.

## Demo 4: String Pool vs Heap

**Prediction:**

The two string literals will refer to the same pooled object. The object created with `new String()` will be different, but its content will be equal.

**Actual Output:**

```text
[4] String Pool vs Heap
lit1 == lit2: true
lit1 == heap: false, equals: true
lit1 == interned: true
String literals share one pooled reference, whereas new String allocates a distinct heap object.
```

**Explanation:**

String literals are stored in the String Pool. The `new String()` expression creates a separate object. The `equals()` method compares content, while `==` compares references.

## Demo 5: StringBuilder vs String

**Prediction:**

Both approaches will produce strings with a length of 20,000. StringBuilder is expected to be faster because it avoids creating a new String object during every concatenation.

**Actual Output:**

```text
[5] StringBuilder vs String (20,000 iterations)
Lengths: 20000 & 20000 | String += : 43 ms | StringBuilder: 0 ms
StringBuilder mutates an internal buffer in O(n), avoiding O(n^2) string copying.
```

**Explanation:**

String is immutable, so each concatenation creates a new String object. StringBuilder is mutable and modifies its internal buffer. Therefore, StringBuilder is generally more efficient for repeated concatenation.

## Demo 6: Autoboxing, Integer Cache & Null Unboxing

**Prediction:**

Integer values within the cache range will share references. Values outside the cache range may have different references. Unboxing null will cause a NullPointerException.

**Actual Output:**

```text
[6] Autoboxing, Integer Cache & Null Unboxing
127 == 127: true, equals: true
128 == 128: false, equals: true
Caught NullPointerException when unboxing null Integer.
List after remove(1) and remove(Integer.valueOf(30)): [10]
Java caches Integer instances from -128 to 127 and resolves remove(int) as index removal.
```

**Explanation:**

Autoboxing automatically converts primitive values into wrapper objects. Java caches Integer instances from -128 to 127. Unboxing a null Integer causes a NullPointerException. In a List, remove(1) removes the element at index 1, while remove(Integer.valueOf(30)) removes the element with value 30.

## Demo 7: Call by Value Semantics

**Prediction:**

Changing a primitive parameter will not affect the original variable. Mutating an object through a copied reference will affect the original object, but reassigning the reference will not.

**Actual Output:**

```text
[7] Call by Value Semantics
Primitive after: 10
Mutated StringBuilder after: Hello World
Reassigned StringBuilder after: Original
Array after: [99, 2, 3]
Java passes all arguments by value—references are copied, so mutation shows up but reassignment does not.
```

**Explanation:**

Java always passes arguments by value. For primitive types, a copy of the value is passed. For objects, a copy of the reference is passed. This allows object mutation to be visible outside the method, but reassignment does not change the original reference.

## Demo 8: Initialization Order

**Prediction:**

When creating a FrozenProduct object, superclass initialization blocks will execute before subclass initialization blocks. This order will repeat for each object created.

**Actual Output:**

```text
[8] Initialization Order
Product: instance block
PerishableProduct: instance block
FrozenProduct: instance block
Product: instance block
PerishableProduct: instance block
FrozenProduct: instance block
totalProductsCreated went from 12 to 14
Superclass instance blocks and constructors always execute before subclass instance blocks and constructors.
```

**Explanation:**

Java initializes superclass parts of an object before subclass parts. Therefore, Product initializes first, followed by PerishableProduct and FrozenProduct. Creating two objects increases totalProductsCreated from 12 to 14.

## Demo 9: Static Method Hiding vs Overriding

**Prediction:**

Calling a static method through a Product reference will use the method defined in Product. Calling the method directly through Electronics will use the Electronics version. An overridden instance method will use dynamic dispatch.

**Actual Output:**

```text
[9] Static Method Hiding vs Overriding
p.typeLabel() via Product ref: Generic product
Electronics.typeLabel(): Electronics
p.getCategory() (dynamic dispatch): ELECTRONICS
Static methods are bound at compile time to the reference type, not overridden at runtime.
```

**Explanation:**

Static methods are hidden, not overridden. Their selection depends on the reference type at compile time. Instance methods can be overridden and are selected at runtime according to the actual object type.

## Demo 10: final References & Arrays

**Prediction:**

The contents of a final array and final list can be modified, but their references cannot be reassigned.

**Actual Output:**

```text
[10] final References & Arrays
final array mutated: [99, 20, 30], final list mutated: [FRAGILE]
final freezes the variable reference itself, not the internal contents of the array or object.
```

**Explanation:**

The final keyword prevents a variable from being reassigned to another object. However, it does not make the contents of an array or collection immutable.

## Demo 11: Floating-Point Trap & BigDecimal

**Prediction:**

Adding 0.1 and 0.2 using double may produce a small precision error. BigDecimal created from a String will preserve the intended decimal value. Comparing 2.0 and 2.00 with equals will return false, while compareTo will return 0.

**Actual Output:**

```text
[11] Floating-Point Trap & BigDecimal
double 0.1 + 0.2 = 0.30000000000000004
new BigDecimal(0.1) = 0.1000000000000000055511151231257827021181583404541015625
new BigDecimal("0.1") = 0.1, valueOf(0.1) = 0.1
2.0.equals(2.00) = false, compareTo = 0
Caught ArithmeticException on non-terminating BigDecimal division without scale: 0.3333
Always construct BigDecimal from Strings or valueOf, and use compareTo for numeric equality.
```

**Explanation:**

Floating-point types cannot represent every decimal value exactly. BigDecimal provides precise decimal arithmetic. Constructing BigDecimal from a String or using valueOf avoids unexpected binary floating-point representations. The compareTo method compares numerical values without requiring equal scales.

## Demo 12: Inner, Nested, Local & Anonymous Classes

**Prediction:**

The program will demonstrate four class types: inner, static nested, local and anonymous classes. The anonymous Runnable will execute its task.

**Actual Output:**

```text
[12] Inner, Nested, Local & Anonymous Classes
Inner bound to Warehouse | StaticNested without outer instance | LocalHelper inside showInnerClasses
Anonymous Runnable executed.
Non-static inner classes hold an implicit reference to their enclosing outer instance.
```

**Explanation:**

An inner class is associated with an instance of its enclosing class. A static nested class does not require an outer instance. A local class is declared inside a method, while an anonymous class has no explicit name and can implement an interface or extend a class.

## Demo 13: ConcurrentModificationException

**Prediction:**

Removing an element directly from a collection during enhanced-for iteration will cause a ConcurrentModificationException. Using Iterator.remove() or removeIf() will allow safe structural modification.

**Actual Output:**

```text
[13] ConcurrentModificationException
Caught ConcurrentModificationException during enhanced-for structural removal.
Safely filtered list: [A, C]
Structural modification during iteration must go through Iterator.remove() or Collection.removeIf().
```

**Explanation:**

Modifying a collection structurally while iterating over it with an enhanced-for loop can cause ConcurrentModificationException. Iterator.remove() and Collection.removeIf() are safer ways to remove elements during iteration.

## Demo 14: Generics: Raw vs Typed

**Prediction:**

A raw List will allow an incorrect object type to be inserted, causing a ClassCastException at runtime. A parameterized List will prevent incompatible types at compile time.

**Actual Output:**

```text
[14] Generics: Raw vs Typed
Caught ClassCastException at runtime from raw List: class java.lang.String cannot be cast to class com.warehousepro.enums.Category (java.lang.String is in module java.base of loader 'bootstrap'; com.warehousepro.enums.Category is in unnamed module of loader 'app')
Parameterized generics catch type mismatches at compile time instead of failing at runtime.
```

**Explanation:**

Raw types do not provide compile-time type safety. Parameterized generics, such as List<Category>, restrict the collection to the specified type and help detect incompatible assignments during compilation.

## Demo 15: equals & hashCode Contract

**Prediction:**

Two objects considered equal by equals() should have the same hashCode(). If this contract is broken, HashSet and HashMap may behave unexpectedly.

**Actual Output:**

```text
[15] equals & hashCode Contract
BrokenKey HashSet size (expected 1): 2, HashMap lookup with new equal key: null
FixedKey HashSet size: 1
Equal objects must produce identical hashCodes so hash-based collections locate the same bucket.
```

**Explanation:**

When two objects are equal according to equals(), they must return the same hashCode(). BrokenKey overrides equals() but does not correctly override hashCode(). FixedKey implements both methods consistently, allowing hash-based collections to work correctly.

## Demo 16: Overload Resolution Rules

**Prediction:**

Java will select the most suitable overloaded method based on the argument type. Exact matches will be preferred over widening, boxing and varargs alternatives.

**Actual Output:**

```text
[16] Overload Resolution Rules
5 -> show(int)
5L -> show(long)
'a' -> show(int)
Integer.valueOf(5) -> show(Integer)
"x" -> show(Object)
5, 6 -> show(int...)
Java resolves overloads in order: exact match, primitive widening, autoboxing, and finally varargs.
```

**Explanation:**

Method overloading allows multiple methods to have the same name but different parameter lists. Java selects the most specific applicable method during compile time. Exact matches are preferred, followed by applicable conversions and varargs when necessary.