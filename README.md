# WarehousePro Management System

## 1. Project Overview

WarehousePro is a Java 17 console-based warehouse and inventory management application. It is designed to help manage products, customers, inventory operations, and sales orders.

The application provides product management, order processing, stock monitoring, pricing calculations, and receipt generation through an interactive menu.

## 2. Main Features

- Add new products to the inventory.
- View all available products.
- Search for products using their identifiers.
- Place customer orders.
- Validate product availability and stock quantities.
- Calculate order subtotals, discounts, VAT, and final totals.
- Generate formatted sales receipts.
- Display low-stock reports.
- Calculate total inventory worth.
- Sort products by price.
- Handle invalid user input.
- Track inventory-related operations.

## 3. Technologies and Tools

- **Programming Language:** Java 17
- **IDE:** IntelliJ IDEA
- **Build Tool:** Java Compiler (`javac`)
- **Version Control:** Git and GitHub
- **Concepts:** Object-Oriented Programming, Collections, Generics, Exception Handling

## 4. Project Structure

```text
WarehousePro/
├── src/
│   └── com/warehousepro/
│       ├── app/
│       ├── model/
│       ├── repository/
│       ├── service/
│       ├── ui/
│       └── util/
├── docs/
│   ├── uml/
│   │   ├── class-diagram.png
│   │   └── place-order-sequence.png
│   ├── bytecode-notes.md
│   ├── language-lab-notes.md
│   └── concept-answers.md
├── .gitignore
└── README.md
```

## 5. Installation and Execution

### Requirements

- Java Development Kit (JDK) 17 or later
- IntelliJ IDEA or another Java-compatible IDE

### Compile the Project

Open the terminal in the project root directory and execute:

```bash
javac -Xlint:all -encoding UTF-8 -d out $(find src -name "*.java")
```

### Run the Application

```bash
java -cp out com.warehousepro.app.Main
```

### Run SelfCheck

```bash
java -cp out com.warehousepro.app.SelfCheck
```

## 6. Object-Oriented Programming Concepts

The project demonstrates several important Java and OOP concepts:

- **Encapsulation:** Protecting object data through controlled access.
- **Inheritance:** Reusing and extending existing classes.
- **Abstraction:** Defining common behavior through abstract classes.
- **Polymorphism:** Supporting different implementations through common types.
- **Interfaces:** Defining contracts for classes.
- **Generics:** Creating reusable and type-safe components.
- **Enums:** Representing fixed sets of constants.
- **Records:** Representing data-focused objects.
- **Exception Handling:** Managing invalid operations and exceptional situations.
- **Collections Framework:** Managing groups of objects.

## 7. Design and Architecture

The application is organized into separate packages to improve code organization and maintainability.

- **app:** Application entry point and startup logic.
- **model:** Domain entities and data structures.
- **repository:** Data storage and retrieval operations.
- **service:** Business logic and application operations.
- **ui:** Console interaction and menu handling.
- **util:** Supporting utility classes.

This separation helps keep user interaction, business logic, and data management organized.

## 8. Testing and Validation

The application was tested through automated checks and manual test scenarios.

### SelfCheck Results

| Result | Count |
|---|---:|
| Passed | 28 |
| Failed | 0 |

### Manual Testing

The following scenarios were tested:

- Searching for a non-existing product.
- Processing customer orders.
- Calculating discounts and VAT.
- Generating sales receipts.
- Handling invalid menu input.
- Handling out-of-range menu selections.
- Handling empty input.

The tested scenarios produced the expected results.

## 9. UML Diagrams

The project includes the following UML diagrams in `docs/uml/`:

1. **Class Diagram:** Illustrates the main classes and their relationships.
2. **Sequence Diagram:** Illustrates the Place Order process and interactions between application components.

## 10. Additional Documentation

The `docs/` directory contains additional technical documentation:

- `bytecode-notes.md` — Java bytecode-related observations.
- `language-lab-notes.md` — Practical Java language demonstrations.
- `concept-answers.md` — Explanations of important programming concepts.
- `uml/` — Project UML diagrams.

## 11. Conclusion

WarehousePro demonstrates the practical application of Java programming, object-oriented design, inventory management, and order processing.

The project combines several Java concepts into a structured console application while providing documentation, UML diagrams, and testing results.