# FreshMart Grocery Delivery System

A Java console application for managing a grocery catalogue, customer orders, delivery status, and invoices.

## Features

### Administrator

- Log in with the built-in administrator credentials.
- Add, update, and remove products.
- View inventory by category or view all products.
- View all orders and their statuses.
- Advance an order through its delivery statuses.
- View the full invoice for any order.

### Customer

- Register and log in.
- Browse products by category or view the full catalogue.
- Search products by name or product ID.
- Place an order by selecting products and quantities, a delivery date, and a time slot.
- Track order status and view order history.
- Cancel an order while it is still `PLACED`.
- View an invoice and the notification inbox.
- Update the account name, contact number, or delivery address.

### Invoice

An invoice shows the product total, any eligible discount, the delivery fee, tax, and final payable amount. A discount applies only when the product total is **greater than LKR 10,000**. For a multi-category order, the delivery fee is the highest fee among the included categories. Tax is calculated on each item's discounted base when the order qualifies for a discount.

## Prerequisites

- Java JDK 17 or later (both `java` and `javac` must be available).
- Choose one way to run the application:
  - Visual Studio Code with the **Extension Pack for Java**.
  - NetBeans 17 or later.
  - A terminal.

The application uses the Java standard library, including `java.util` and `java.time`; it has no external library or database requirement.

## Project structure

```text
FreshMartSystem/
├── src/
│   └── com/
│       └── freshmart/
│           ├── K2703400_Main.java
│           ├── builder/
│           │   ├── K2703400_DeliveryOrderBuilder.java
│           │   └── K2703400_OrderBuilder.java
│           ├── decorator/
│           │   ├── K2703400_BillComponent.java
│           │   ├── K2703400_BillDecorator.java
│           │   ├── K2703400_DeliveryFeeDecorator.java
│           │   ├── K2703400_DiscountDecorator.java
│           │   ├── K2703400_ProductTotal.java
│           │   └── K2703400_TaxDecorator.java
│           ├── model/
│           │   ├── K2703400_Category.java
│           │   ├── K2703400_Customer.java
│           │   ├── K2703400_DeliveryOrder.java
│           │   ├── K2703400_Invoice.java
│           │   ├── K2703400_OrderItem.java
│           │   ├── K2703400_Product.java
│           │   └── K2703400_StockStatus.java
│           ├── observer/
│           │   ├── K2703400_AuditLogObserver.java
│           │   ├── K2703400_OrderObserver.java
│           │   └── K2703400_OrderSubject.java
│           ├── repository/
│           │   ├── K2703400_CustomerRepository.java
│           │   ├── K2703400_OrderRepository.java
│           │   └── K2703400_ProductRepository.java
│           ├── service/
│           │   ├── K2703400_CustomerService.java
│           │   ├── K2703400_InventoryService.java
│           │   ├── K2703400_InvoiceService.java
│           │   └── K2703400_OrderService.java
│           ├── state/
│           │   ├── K2703400_CancelledState.java
│           │   ├── K2703400_DeliveredState.java
│           │   ├── K2703400_OrderState.java
│           │   ├── K2703400_OutForDeliveryState.java
│           │   └── K2703400_PlacedState.java
│           ├── strategy/
│           │   ├── K2703400_DairyPricingStrategy.java
│           │   ├── K2703400_FruitPricingStrategy.java
│           │   ├── K2703400_HouseholdPricingStrategy.java
│           │   ├── K2703400_PricingRules.java
│           │   ├── K2703400_PricingStrategy.java
│           │   ├── K2703400_PricingStrategyFactory.java
│           │   └── K2703400_VegetablePricingStrategy.java
│           └── util/
│               └── K2703400_InputValidator.java
├── test/
├── build.xml
└── nbproject/
```

### Java source file roles

| Package | File | Role |
|---|---|---|
| `com.freshmart` | `K2703400_Main.java` | Application entry point, console menus, input prompts, and startup product seeding. |
| `builder` | `K2703400_OrderBuilder.java` | Builder interface for setting order details and constructing an order. |
| `builder` | `K2703400_DeliveryOrderBuilder.java` | Collects order data, validates it, generates an order ID, and builds a `DeliveryOrder`. |
| `decorator` | `K2703400_BillComponent.java` | Defines the bill amount and description operations. |
| `decorator` | `K2703400_BillDecorator.java` | Base wrapper that delegates bill operations to another component. |
| `decorator` | `K2703400_ProductTotal.java` | Provides the order's product subtotal as the base bill. |
| `decorator` | `K2703400_DiscountDecorator.java` | Calculates and subtracts category discounts when the order qualifies. |
| `decorator` | `K2703400_DeliveryFeeDecorator.java` | Adds the highest applicable category delivery fee. |
| `decorator` | `K2703400_TaxDecorator.java` | Calculates per-item tax, using the discounted base for eligible orders, and adds it to the bill. |
| `model` | `K2703400_Category.java` | Defines product categories and the view-only `ALL` filter. |
| `model` | `K2703400_Customer.java` | Holds customer details, order history, and notifications; also receives order events. |
| `model` | `K2703400_DeliveryOrder.java` | Holds order items, delivery details, invoice, current state, and registered observers. |
| `model` | `K2703400_Invoice.java` | Stores invoice totals and formats the printable invoice. |
| `model` | `K2703400_OrderItem.java` | Captures product details and quantity for an order line and computes its line total. |
| `model` | `K2703400_Product.java` | Holds product data and derives stock status from its quantity. |
| `model` | `K2703400_StockStatus.java` | Defines `IN_STOCK`, `LOW_STOCK`, and `OUT_OF_STOCK`. |
| `observer` | `K2703400_OrderObserver.java` | Observer base type that receives an update and delegates event processing. |
| `observer` | `K2703400_OrderSubject.java` | Keeps the observer list and broadcasts order status notifications. |
| `observer` | `K2703400_AuditLogObserver.java` | Prints order status events to the console as audit-log messages. |
| `repository` | `K2703400_CustomerRepository.java` | Stores customers in memory and looks them up by NIC or email. |
| `repository` | `K2703400_OrderRepository.java` | Stores orders in memory and looks them up by order ID. |
| `repository` | `K2703400_ProductRepository.java` | Stores products in memory and supports ID, name, and category queries. |
| `service` | `K2703400_CustomerService.java` | Validates registration, performs email/password login, looks up customers, and updates account details. |
| `service` | `K2703400_InventoryService.java` | Applies product-management rules and coordinates catalogue changes with the product repository. |
| `service` | `K2703400_InvoiceService.java` | Composes the bill decorators, creates an invoice, and attaches it to an order. |
| `service` | `K2703400_OrderService.java` | Coordinates order validation and creation, stock changes, cancellation, status advancement, search, and category browsing. |
| `state` | `K2703400_OrderState.java` | Defines status name, next transition, cancellation, and cancellation eligibility operations. |
| `state` | `K2703400_PlacedState.java` | Allows cancellation and advances an order to `OUT_FOR_DELIVERY`. |
| `state` | `K2703400_OutForDeliveryState.java` | Prevents cancellation and advances an order to `DELIVERED`. |
| `state` | `K2703400_DeliveredState.java` | Represents a delivered terminal state. |
| `state` | `K2703400_CancelledState.java` | Represents a cancelled terminal state. |
| `strategy` | `K2703400_PricingStrategy.java` | Defines category-specific delivery fee, minimum order, discount, and tax values. |
| `strategy` | `K2703400_VegetablePricingStrategy.java` | Supplies pricing rules for vegetables. |
| `strategy` | `K2703400_FruitPricingStrategy.java` | Supplies pricing rules for fruits. |
| `strategy` | `K2703400_DairyPricingStrategy.java` | Supplies pricing rules for dairy. |
| `strategy` | `K2703400_HouseholdPricingStrategy.java` | Supplies pricing rules for household essentials. |
| `strategy` | `K2703400_PricingStrategyFactory.java` | Selects the pricing strategy registered for a category. |
| `strategy` | `K2703400_PricingRules.java` | Holds the shared LKR 10,000 discount threshold. |
| `util` | `K2703400_InputValidator.java` | Centralizes validation for customer fields, dates, numeric input, and delivery slots. |

## Run the application

### In Visual Studio Code

1. Install the **Extension Pack for Java** from the VS Code Extensions view.
2. Verify that a JDK is installed and available in the integrated terminal:

   ```text
   java -version
   javac -version
   ```

   Use JDK 17 or later.
3. In VS Code, choose **File > Open Folder...** and open the project folder containing `src`.
4. Open `src/com/freshmart/K2703400_Main.java`.
5. Click **Run** displayed above `main()`. If prompted, allow VS Code to configure the Java project.
6. Enter menu choices and other responses in the terminal panel at the bottom of VS Code. Click the terminal first if input appears to be ignored.

### In NetBeans

1. Choose **File > New Project > Java with Ant > Java Application**.
2. Name the project `FreshMart`.
3. In the generated project, delete the auto-generated `Main.java`.
4. Copy the project's `src/com/freshmart` folder into the new project's `src` folder, preserving the package paths.
5. Right-click the project and select **Properties > Run**. Set **Main Class** to:

   ```text
   com.freshmart.K2703400_Main
   ```

6. Click **OK**, then right-click the project and choose **Run**. Use the output/terminal window for console input.

### From a terminal

Run these commands from the project root. Compile all Java source files into an `out` directory, then launch the fully qualified main class.

**macOS/Linux (or a shell with `find`):**

```sh
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out com.freshmart.K2703400_Main
```

**Windows PowerShell:**

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$sources = Get-ChildItem -Path .\src -Filter *.java -Recurse | ForEach-Object { $_.FullName }
javac -d out $sources
java -cp out com.freshmart.K2703400_Main
```

If compilation reports errors, resolve them before running the `java` command.

## Default administrator credentials

```text
Username: admin
Password: admin123
```

These credentials are hard-coded in the application.

## Example usage walkthrough

1. Start the application and choose **3. Register New Customer**. Enter a NIC, name, 10-digit contact number, address, email, and non-blank password.
2. Return to the main menu and choose **2. Customer Login**. Sign in with the email and password just registered.
3. Choose **1. Browse by category** or **2. View ALL Products**. Use **3. Search products** to find by name or ID.
4. Choose **4. Place order**. Select one or more product IDs and quantities. For example, a vegetables-only order of 20 kg of Carrot at the seeded price of LKR 120/kg has a product total of LKR 2,400, meeting the vegetables minimum of LKR 2,000. Enter a date after today, select one of the displayed time slots, and confirm.
5. The system shows the new order ID and invoice. Choose **8. View Invoice** to view it again, or **5. Track Order Status** to confirm that the order is `PLACED`.
6. To demonstrate cancellation, choose **7. Cancel an order** while the order is still `PLACED`. The system changes its status to `CANCELLED` and restores the ordered quantity to stock. A cancelled order cannot later be advanced.
7. To demonstrate delivery status advancement as an administrator, place a second order that meets the minimum, then log out. Choose **1. Administrator Login** and sign in as `admin` / `admin123`.
8. Choose **5. View ALL Orders & Statuses** to find the second order, then **7. Advance Order Status** and enter its ID. Confirm once to move it to `OUT_FOR_DELIVERY`. Repeat to move it to `DELIVERED`. Those status changes generate customer notifications and audit-log messages.

## Troubleshooting

| Problem | What to check |
|---|---|
| JDK not found / `java` not recognised | Install JDK 17 or later. In a new terminal, check `java -version` and `javac -version`. If either is not found, add the JDK's `bin` directory to `PATH`, or configure the installed JDK in your IDE, then reopen the terminal/IDE. |
| `package does not match expected package` | Keep each source file in the matching package directory under `src`. For example, a `package com.freshmart.model;` class belongs under `src/com/freshmart/model/`. In NetBeans, copy the complete `com/freshmart` tree into `src`, not its files into the `src` root. |
| `cannot find symbol` | Confirm that all project source files were copied and that package declarations and folder names were preserved. Compile from the project root with the complete source tree; check the first compiler error for a missing class or typo. |
| Program hangs waiting for input | This is usually `Scanner` waiting for console input. Focus the VS Code terminal panel or the NetBeans output/terminal window, type the requested response, and press Enter. |
| Build stuck on `Building...` | Check the IDE's Java/build output for the first error, wait for the initial project import to finish, and ensure the IDE is using JDK 17 or later. If needed, stop the current build, reopen/reload the project, and build again. Avoid running overlapping builds. |

## How the program works

### Architecture overview

FreshMart uses a small layered design:

```text
K2703400_Main (entry point and composition root)
        |
        v
Services (application and business logic)
        |
        v
Repositories (in-memory data access)
        |
        v
Domain model (Product, Customer, DeliveryOrder, OrderItem, Invoice)

Builder / State / Strategy / Decorator / Observer packages
support order construction, lifecycle, pricing, billing, and notifications.
```

`K2703400_Main` creates the repositories and services, seeds products, collects console input, and dispatches menu actions. Services coordinate operations and enforce core rules. Repositories own the in-memory collections. Model classes represent customers, products, order lines, orders, stock status, categories, and invoices. The pattern packages are used by the services and models rather than forming another persistence layer.

### Application flow

- `main()` seeds the product catalogue and displays the main menu repeatedly until the user chooses **0. Exit**.
- Administrator login opens an administrator menu loop; choosing **0. Logout** returns to the main menu.
- Customer login opens that customer's menu loop; choosing **0. Logout** returns to the main menu.
- Registration validates the entered details, creates a `Customer` through `CustomerService`, and adds it to `CustomerRepository`.
- Products, registered customers, orders, stock quantities, notifications, and order states exist only in memory for the lifetime of the running process.

### Data flow and lifetime

- `seedProducts()` adds the demonstration catalogue at startup through `InventoryService`. IDs are generated as `P001`, `P002`, and so on.
- Registered customers are added to `CustomerRepository`.
- Orders are assembled by `DeliveryOrderBuilder` and coordinated by `OrderService.placeOrder()`.
- After successful order creation, stock is decremented by the requested quantities. Cancelling an eligible order restores its line quantities through `OrderService.cancelOrder()`.
- The product, customer, and order repositories use `LinkedHashMap`, keyed respectively by product ID, customer NIC, and order ID. This preserves insertion order and gives average O(1) keyed lookups. Customer email lookup is a scan, not a keyed lookup.
- Because there is no file or database storage, all runtime changes are lost when the process exits.

### Order placement: main algorithm

1. `K2703400_Main.placeOrder()` shows the catalogue and lets the customer select product IDs and quantities.
2. For each chosen product, the UI rejects products with `OUT_OF_STOCK` status and quantities greater than the currently available stock. Zero quantity skips that product; a blank ID or `0` ends selection.
3. The customer enters a delivery date. It must parse as a `LocalDate` and be strictly after today.
4. The customer selects a delivery slot from `K2703400_InputValidator.VALID_TIME_SLOTS`.
5. On confirmation, `OrderService.placeOrder()` aggregates duplicate product IDs and validates the combined requested quantity against current stock. It also checks the product still exists and is orderable.
6. The service passes the customer, items, date, and slot to `DeliveryOrderBuilder`. The builder validates that a customer and at least one item are present, the date is in the future, the slot is allowed, and the product total meets the minimum order value of the highest-minimum category present.
7. The builder generates the next order ID (`ORD-001`, `ORD-002`, ...) and creates the order in the initial `PLACED` state.
8. `InvoiceService.generateInvoice()` creates the invoice by composing the bill decorator chain: `ProductTotal` → `Discount` → `DeliveryFee` → `Tax`.
9. `OrderService` registers the customer and an `AuditLogObserver` with the order.
10. The order is added to `OrderRepository` and the customer's order history.
11. Stock is decremented for each aggregated product quantity.
12. The order notifies observers of its initial `PLACED` status. The customer receives an inbox notification and the audit observer prints a log message.
13. `Main.placeOrder()` prints the order ID and invoice.

### Bill calculation: decorator chain

`InvoiceService` wraps the base `ProductTotal` component in this order:

1. **ProductTotal** — sums each line's unit price multiplied by quantity.
2. **DiscountDecorator** — applies no discount unless product total is strictly greater than LKR 10,000. Above that threshold, it sums each line total multiplied by its category's discount rate.
3. **DeliveryFeeDecorator** — adds the maximum category delivery fee among the order's items (not the sum of category fees).
4. **TaxDecorator** — for each item, applies the category tax rate to its line total after its category discount if the order qualified for a discount; otherwise it taxes the full line total.

The resulting calculation is:

```text
final payable = round2(product total - discount + delivery fee + tax)
```

`round2` rounds the final amount to two decimal places. The invoice also records and displays the separate product total, discount, delivery fee, and tax amounts.

Category values used by the pricing strategies:

| Category | Delivery fee | Minimum order | Discount rate when eligible | Tax rate |
|---|---:|---:|---:|---:|
| Vegetables | LKR 300 | LKR 2,000 | 5% | 5% |
| Fruits | LKR 350 | LKR 2,500 | 5% | 5% |
| Dairy | LKR 400 | LKR 3,000 | 8% | 8% |
| Household essentials | LKR 500 | LKR 4,000 | 10% | 10% |

### Order lifecycle: state transitions

```text
PLACED ──advance──> OUT_FOR_DELIVERY ──advance──> DELIVERED
   └─────cancel───> CANCELLED
```

- Only `PLACED` orders can be cancelled.
- `OUT_FOR_DELIVERY` and `DELIVERED` orders cannot be cancelled.
- `DELIVERED` and `CANCELLED` are terminal states. Attempting another transition from a terminal state throws `IllegalStateException`.
- `OrderService.cancelOrder()` asks the current state to perform cancellation, then restores stock for the order's items.
- State changes notify registered observers.

### Design patterns

#### Builder

- **Classes:** `K2703400_OrderBuilder`, `K2703400_DeliveryOrderBuilder`.
- **Problem solved:** An order has multiple required fields and validation rules; constructing it directly in the console flow would mix object construction with input handling.
- **Justification:** The builder collects order details, checks them together before creation, generates the ID, and supplies the default initial state.

#### Observer

- **Classes:** `K2703400_OrderSubject`, `K2703400_OrderObserver`, `K2703400_AuditLogObserver`, `K2703400_Customer`.
- **Problem solved:** Status changes must reach both the customer and the audit output without the state classes having to know the concrete recipient implementations.
- **Justification:** An order broadcasts status events to its registered observers, which add a customer notification or print an audit message.

#### Strategy

- **Classes:** `K2703400_PricingStrategy`, `K2703400_VegetablePricingStrategy`, `K2703400_FruitPricingStrategy`, `K2703400_DairyPricingStrategy`, `K2703400_HouseholdPricingStrategy`, `K2703400_PricingStrategyFactory`.
- **Problem solved:** Delivery fee, minimum order, discount, and tax rules vary by product category.
- **Justification:** The factory selects a category strategy, so order validation and invoice calculations use the correct rules without embedding category rates throughout those operations.

#### State

- **Classes:** `K2703400_OrderState`, `K2703400_PlacedState`, `K2703400_OutForDeliveryState`, `K2703400_DeliveredState`, `K2703400_CancelledState`.
- **Problem solved:** Valid transitions and cancellation eligibility depend on an order's current status.
- **Justification:** Each state defines its own allowed operations and rejects invalid transitions, keeping lifecycle rules explicit.

#### Decorator

- **Classes:** `K2703400_BillComponent`, `K2703400_BillDecorator`, `K2703400_ProductTotal`, `K2703400_DiscountDecorator`, `K2703400_DeliveryFeeDecorator`, `K2703400_TaxDecorator`.
- **Problem solved:** Invoice totals have a base product amount and several composable adjustments.
- **Justification:** Bill wrappers add discount, delivery fee, and tax calculations in sequence while maintaining the same bill-component interface.

### Package-by-package explanation

#### `com.freshmart`

`K2703400_Main` is the console entry point and composition root. It creates shared repositories and services, seeds the catalogue, runs the login and role-specific menu loops, reads user input, and prints results.

#### `com.freshmart.model`

- `K2703400_Category` and `K2703400_StockStatus` define the product classification and stock labels.
- `K2703400_Product` holds mutable catalogue and stock data; its status is derived from quantity (`0` or less is out of stock, `1`–`10` is low, and above `10` is in stock).
- `K2703400_Customer` holds account details, notifications, and order history, and implements customer-side observer behavior.
- `K2703400_OrderItem` captures the product's ID, name, category, and unit price at order time along with quantity.
- `K2703400_DeliveryOrder` holds order contents and delivery details, current state, invoice, and observers.
- `K2703400_Invoice` stores the bill breakdown and formats it for console display.

#### `com.freshmart.builder`

`K2703400_OrderBuilder` declares the order-building operations. `K2703400_DeliveryOrderBuilder` provides chainable setters, checks item and order requirements, verifies the category-based minimum, assigns a sequential order ID, and constructs the `DeliveryOrder`.

#### `com.freshmart.decorator`

`K2703400_BillComponent` defines the common amount/description operations, and `K2703400_BillDecorator` delegates those operations to the wrapped component. `K2703400_ProductTotal` supplies the base subtotal; `K2703400_DiscountDecorator`, `K2703400_DeliveryFeeDecorator`, and `K2703400_TaxDecorator` add invoice calculations.

#### `com.freshmart.observer`

`K2703400_OrderSubject` stores observers and broadcasts order status events. `K2703400_OrderObserver` defines the observer contract, and `K2703400_AuditLogObserver` prints each event; `Customer` is the other observer and stores notifications in its inbox.

#### `com.freshmart.repository`

`K2703400_ProductRepository`, `K2703400_CustomerRepository`, and `K2703400_OrderRepository` provide in-memory storage and lookup for their respective model types. They use `LinkedHashMap` so iteration follows insertion order; the repositories do not write data to disk.

#### `com.freshmart.service`

`K2703400_CustomerService` handles registration, login, customer lookup, and account updates. `K2703400_InventoryService` validates and coordinates product changes. `K2703400_OrderService` coordinates order construction, stock updates, cancellation, status advancement, and product queries. `K2703400_InvoiceService` composes the decorator chain and attaches the resulting invoice.

#### `com.freshmart.state`

`K2703400_OrderState` defines the lifecycle operations. `K2703400_PlacedState` permits cancellation and advancement; `K2703400_OutForDeliveryState` permits delivery advancement but rejects cancellation; `K2703400_DeliveredState` and `K2703400_CancelledState` reject further transitions.

#### `com.freshmart.strategy`

`K2703400_PricingStrategy` defines the four category rules. The vegetable, fruit, dairy, and household implementations supply their rates; `K2703400_PricingStrategyFactory` maps categories to those implementations. `K2703400_PricingRules` holds the shared discount threshold.

#### `com.freshmart.util`

`K2703400_InputValidator` centralizes reusable checks for non-blank values, NIC, email, phone, dates, positive numeric values, and the fixed list of valid delivery time slots.

### Business rules enforced in code

| Rule | Where enforced (class + method) | How |
|---|---|---|
| Only in-stock products may be ordered | `K2703400_Main.placeOrder()`; `K2703400_OrderService.placeOrder()`; `K2703400_DeliveryOrderBuilder.addItem()` | The UI rejects `OUT_OF_STOCK`; the service rechecks availability, and the builder checks the product is orderable. |
| Orders must contain at least one item | `K2703400_DeliveryOrderBuilder.build()` | Building an order with an empty item list throws `IllegalStateException`. |
| Same-day or past delivery is not allowed | `K2703400_Main.placeOrder()`; `K2703400_DeliveryOrderBuilder.build()` | The date must be strictly after `LocalDate.now()`; the builder repeats the check before creation. |
| Time slot must be from the valid list | `K2703400_InputValidator.requireValidTimeSlot()`; `K2703400_DeliveryOrderBuilder.build()` | The slot must exactly match an entry in `VALID_TIME_SLOTS`. |
| Product total must meet the category minimum order value | `K2703400_DeliveryOrderBuilder.build()` | The total is compared with the largest minimum-order value among the order's item categories. |
| Discount only above LKR 10,000 | `K2703400_DiscountDecorator.computeDiscount()` | A total at or below the threshold receives no discount; above it, line discounts use their category rates. |
| Tax applied on the discounted base | `K2703400_TaxDecorator` constructor | When discount-eligible, each line's discount is deducted before applying that line's category tax rate. |
| Cancellation only before Out for Delivery | `K2703400_PlacedState.cancel()`; `K2703400_OutForDeliveryState.cancel()`; delivered/cancelled state `cancel()` methods | The placed state transitions to cancelled; later states reject cancellation with `IllegalStateException`. |
