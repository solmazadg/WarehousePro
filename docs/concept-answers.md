## A1. Constructor vs Method

1. A constructor has the same name as its class, while a method can have any valid name.
2. A constructor does not have a return type, while a method must have a return type, such as `void`, `int`, or `String`.
3. A constructor is called automatically when an object is created using `new`, while a method must be called explicitly.

Constructors are mainly used to initialize objects, while methods are used to perform operations.

## A2. Static Fields

A static field belongs to the class, not to individual objects. It has only one shared copy, regardless of how many objects are created. Therefore, when 12 Product objects are created, there is still only one copy of the static field, and all objects share it.

## A3. Final Method

Product.getId() is declared final to prevent subclasses from overriding it. This ensures that every Product subclass uses the same implementation to return the product ID. It protects the consistency of product identification throughout the application.

## A4. equals() and hashCode()

When two objects are equal according to equals(), they must return the same hashCode(). If hashCode() is not overridden, equal objects may have different hash codes. This can cause problems in hash-based collections such as HashSet and HashMap. Therefore, both methods should be overridden consistently.

## A5. Generic Type Restrictions

Java uses type erasure for generics, so the actual generic type information is not fully available at runtime. For this reason, Java does not allow creating objects with new T() or generic arrays with new T[10]. The exact type of T is not known at runtime.

## A6. Generic Invariance

Java generics are invariant. Although Electronics is a subclass of Product, List<Electronics> is not a subtype of List<Product>. If this assignment were allowed, we could add another type of Product to the list, even though it only accepts Electronics. This would cause a type safety problem.

## A7. Wildcards: extends vs super

The `? extends T` wildcard accepts T or its subclasses. It is mainly used when reading data from a collection. The `? super T` wildcard accepts T or its superclasses. It is mainly used when adding data to a collection.

This follows the PECS rule: Producer Extends, Consumer Super.

## A8. Checked vs Unchecked Exceptions

InsufficientStockException is a checked exception because insufficient stock is a situation that the application should handle explicitly. The compiler requires the programmer to catch or declare it. ProductNotFoundException is unchecked because it extends RuntimeException. It represents an error that does not require mandatory handling at compile time.

## A9. Method Overloading and Overriding

In my project, method overloading is demonstrated in LanguageLab through several show() methods with different parameter types, such as int, long, Integer, Object, and int....

Method overriding is demonstrated by the getCategory() method in the Electronics class. It provides its own implementation of the method inherited from Product. When an Electronics object is referenced through a Product variable, the Electronics implementation is called at runtime.

Overloading is resolved at compile time, while overriding uses dynamic dispatch at runtime.