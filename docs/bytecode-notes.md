# Bytecode Notes

## 1. Command Used

```bash
javap -p out/com/warehousepro/model/Product.class
```

The `javap` command is used to inspect compiled Java class files. The `-p` option displays all class members, including private and protected fields and methods.

## 2. Output

```text
Compiled from "Product.java"
public abstract class com.warehousepro.model.Product implements com.warehousepro.model.Identifiable<java.lang.String>, com.warehousepro.model.Storable, com.warehousepro.model.Reportable, java.lang.Comparable<com.warehousepro.model.Product> {
  public static final java.math.BigDecimal MAX_PRICE;
  public static boolean DEBUG_INIT;
  private static int totalProductsCreated;
  private final java.lang.String id;
  private java.lang.String name;
  private java.math.BigDecimal price;
  private int quantity;
  private final com.warehousepro.enums.Category category;
  private com.warehousepro.model.WarehouseLocation location;
  private int handlingFlags;
  protected com.warehousepro.model.Product(java.lang.String, java.lang.String, java.math.BigDecimal, int, com.warehousepro.enums.Category, com.warehousepro.model.WarehouseLocation);
  protected com.warehousepro.model.Product(java.lang.String, java.lang.String, java.math.BigDecimal, int, com.warehousepro.enums.Category);
  public final java.lang.String getId();
  public java.lang.String getName();
  public void setName(java.lang.String);
  public java.math.BigDecimal getPrice();
  public void setPrice(java.math.BigDecimal);
  public int getQuantity();
  public com.warehousepro.enums.Category getCategory();
  public com.warehousepro.model.WarehouseLocation getLocation();
  public void setLocation(com.warehousepro.model.WarehouseLocation);
  public int getHandlingFlags();
  public void setHandlingFlags(int);
  public abstract java.math.BigDecimal getDiscountedPrice();
  public abstract java.lang.String getDetails();
  public com.warehousepro.enums.ProductStatus getStatus();
  protected final java.math.BigDecimal applyDiscountPercent(java.math.BigDecimal);
  public boolean isAvailable(int);
  public void reduceStock(int) throws com.warehousepro.exception.InsufficientStockException;
  public void increaseStock(int);
  public java.math.BigDecimal calculateTotalValue();
  public java.lang.String toReportRow();
  public int compareTo(com.warehousepro.model.Product);
  public boolean equals(java.lang.Object);
  public int hashCode();
  public java.lang.String toString();
  public static int getTotalProductsCreated();
  public static java.lang.String typeLabel();
  public java.lang.Object getId();
  public int compareTo(java.lang.Object);
  static {};
}
```

## 3. Explanation

- **Compiled from:** Shows that the class was compiled from `Product.java`.
- **public abstract class:** Product is an abstract class, so it cannot be instantiated directly.
- **implements:** Product implements Identifiable, Storable, Reportable and Comparable interfaces.
- **Fields:** The output shows the fields and their access modifiers.
- **Constructors:** There are two protected constructors.
- **Abstract methods:** `getDiscountedPrice()` and `getDetails()` must be implemented by concrete subclasses.
- **Access modifiers:** The `-p` option reveals private, protected and public members.
- **final:** Some members cannot be reassigned or overridden, depending on whether they are fields or methods.
- **static:** Static members belong to the class rather than individual objects.
- **equals(), hashCode(), toString():** These are overridden methods inherited from Object.
- **Bridge methods:** `Object getId()` and `compareTo(Object)` are compiler-generated bridge methods related to generics and type erasure.
- **static {}:** This represents the class initialization method (`<clinit>`), which runs when the class is initialized.

## 4. .java vs .class

A `.java` file contains human-readable Java source code. A `.class` file contains compiled bytecode that runs on the Java Virtual Machine (JVM).

The `javac` compiler converts `.java` files into `.class` files. The `javap` tool helps inspect the compiled class structure.
