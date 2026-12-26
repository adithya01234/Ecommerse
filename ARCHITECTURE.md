# AuraCart — E-Commerce Architecture (Interview-Friendly)

**AuraCart** is a clean, minimalist lifestyle & tech e-commerce web application built specifically as a **resume showcase project**. It avoids unnecessary complexity so you can understand every single line of code and confidently explain it in technical interviews.

---

## 1. Tech Stack (Why We Chose Each Tool)

| Layer | Technology | Why It Is Interview-Friendly |
| --- | --- | --- |
| **Backend** | Java 17 + Spring Boot 3 | Industry-standard Java framework; easy dependency injection & REST APIs |
| **Web Layer** | Spring Web (`@RestController`) | Clean JSON APIs using standard HTTP methods (`GET`, `POST`, `PUT`, `DELETE`) |
| **Database Layer** | Spring Data JPA + **MySQL 8.0** | Industry-standard relational SQL database; great for resume & SQL interview questions (`JOIN`, `FOREIGN KEY`, transactions) |
| **Frontend** | HTML5 + CSS3 + Vanilla JavaScript | No heavy frameworks needed; uses simple `fetch()` calls to talk to Spring Boot |
| **Static Hosting** | Spring Boot `static/` folder | Backend & frontend run together on `http://localhost:8080` (no CORS issues) |
| **Visual Assets** | AI-generated via Nano Banana | Cohesive, studio-lit hero banner and 8 product images |

---

## 2. High-Level Architecture (3-Tier Layered Pattern)

Every request follows the classic **Controller → Service → Repository → Database** flow.

```mermaid
flowchart LR
    Browser["Browser (HTML / CSS / JS)"] -->|"HTTP JSON (fetch)"| Controller["Controller Layer\n(ProductController, OrderController)"]
    Controller --> Service["Service Layer\n(Business Logic & Validation)"]
    Service --> Repo["Repository Layer\n(Spring Data JPA)"]
    Repo --> DB[("MySQL 8.0 Database\n(auracart_db:\nproducts, orders, order_items)")]
    Browser -->|"Static Files"| Static["static/\n(index.html, css, js, images)"]
```

### What Each Layer Does (Easy Interview Explanation)
1. **Frontend (HTML/CSS/JS)**: Shows products, stores the shopping cart in browser `localStorage`, and sends HTTP requests with `fetch()`.
2. **Controller Layer**: Receives HTTP requests (like `GET /api/products`), passes work to the Service, and returns JSON responses. No business logic lives here.
3. **Service Layer**: Holds the rules — e.g., checking product stock, calculating the order total on the **server side** (never trust prices from the browser!), and saving orders safely inside `@Transactional`.
4. **Repository Layer**: Java interfaces extending `JpaRepository` that give us `findAll()`, `findById()`, `save()`, and `deleteById()` without writing boilerplate SQL.
5. **Database (MySQL 8.0 — `auracart_db`)**: Persists products, orders, and order items permanently on disk. We include clean `schema.sql` and `data.sql` scripts so you can inspect and run them directly in **MySQL Workbench**.

---

## 3. Folder Structure

```text
e:\ecommerce\
├── ARCHITECTURE.md                  # This architecture guide
├── pom.xml                          # Maven dependencies (Spring Web, JPA, MySQL Connector, Validation)
├── sql\                             # Ready-to-run MySQL Workbench scripts
│   ├── schema.sql                   # Creates auracart_db & tables (PK, FK, constraints)
│   └── data.sql                     # Inserts 8 sample products
└── src\main\
    ├── java\com\auracart\
    │   ├── AuraCartApplication.java # Main entry point (@SpringBootApplication)
    │   ├── config\
    │   │   └── DataInitializer.java # Seeds 8 sample products on app startup
    │   ├── model\                   # Database entities (@Entity)
    │   │   ├── Product.java
    │   │   ├── Order.java
    │   │   └── OrderItem.java
    │   ├── repository\              # Database access (JpaRepository)
    │   │   ├── ProductRepository.java
    │   │   └── OrderRepository.java
    │   ├── service\                 # Business logic (@Service)
    │   │   ├── ProductService.java
    │   │   └── OrderService.java
    │   ├── controller\              # REST endpoints (@RestController)
    │   │   ├── ProductController.java
    │   │   └── OrderController.java
    │   └── dto\                     # Simple request/response objects
    │       ├── OrderRequest.java
    │       └── OrderItemRequest.java
    └── resources\
        ├── application.properties   # Server port, MySQL datasource URL, JPA settings
        └── static\                  # Frontend served at http://localhost:8080
            ├── index.html           # Storefront (hero, filters, product grid, cart drawer)
            ├── admin.html           # Simple product management page (CRUD)
            ├── orders.html          # Order lookup & confirmation history
            ├── css\
            │   └── style.css        # Clean, responsive design system
            ├── js\
            │   ├── app.js           # Storefront logic (fetch products, filter, cart, checkout)
            │   ├── admin.js         # Admin CRUD logic
            │   └── orders.js        # Order history logic
            └── images\              # Nano Banana AI-generated product & hero images
                ├── hero-banner.png
                ├── headphones.png
                ├── earbuds.png
                ├── speaker.png
                ├── smartwatch.png
                ├── keyboard.png
                ├── desk-lamp.png
                ├── mouse.png
                └── backpack.png
```

---

## 4. Database Design (3 Simple Tables)

```mermaid
erDiagram
    PRODUCT ||--o{ ORDER_ITEM : "referenced in"
    ORDERS ||--|{ ORDER_ITEM : "contains"

    PRODUCT {
        Long id PK
        String name
        String category
        String description
        BigDecimal price
        Integer stock
        String imageUrl
        Boolean featured
    }

    ORDERS {
        Long id PK
        String customerName
        String customerEmail
        String shippingAddress
        BigDecimal totalAmount
        String status
        LocalDateTime createdAt
    }

    ORDER_ITEM {
        Long id PK
        Long orderId FK
        Long productId FK
        String productName
        Integer quantity
        BigDecimal unitPrice
    }
```

### Smart Design Detail for Interviews
- Notice `ORDER_ITEM` saves `productName` and `unitPrice` at purchase time (a snapshot). If an admin later changes a product's price, past order receipts stay accurate!
- We use `BigDecimal` (never `double` or `float`) for money to avoid floating-point rounding errors.

---

## 5. REST API Endpoints

### Products API (`/api/products`)
| Method | Endpoint | Purpose |
| --- | --- | --- |
| `GET` | `/api/products` | List all products (supports optional `?category=Audio&search=head`) |
| `GET` | `/api/products/{id}` | Get one product's details |
| `POST` | `/api/products` | Create a new product (Admin) |
| `PUT` | `/api/products/{id}` | Update an existing product (Admin) |
| `DELETE` | `/api/products/{id}` | Delete a product (Admin) |

### Orders API (`/api/orders`)
| Method | Endpoint | Purpose |
| --- | --- | --- |
| `POST` | `/api/orders` | Place an order (validates stock, computes total server-side, reduces stock) |
| `GET` | `/api/orders?email=...` | View orders for a customer email |
| `GET` | `/api/orders/{id}` | Get a single order summary |

---

## 6. Checkout Request Flow (Key Interview Walkthrough)

```mermaid
sequenceDiagram
    actor User
    participant JS as app.js (Browser)
    participant API as OrderController
    participant Svc as OrderService (@Transactional)
    participant DB as MySQL 8.0 (auracart_db)

    User->>JS: Clicks "Place Order"
    JS->>API: POST /api/orders { customer, items: [{ productId, quantity }] }
    API->>Svc: createOrder(request)
    loop For each item
        Svc->>DB: Fetch Product by ID
        Svc->>Svc: Check stock >= quantity
        Svc->>Svc: Calculate subtotal using DB price (not client price!)
        Svc->>DB: Reduce product stock
    end
    Svc->>DB: Save Order + OrderItems
    Svc-->>API: Saved Order JSON
    API-->>JS: 201 Created + Order confirmation
    JS->>User: Clear localStorage cart & show receipt
```

---

## 7. Image Catalog (Generated via AI Nano Banana)

| File Name | Used For | Category |
| --- | --- | --- |
| `hero-banner.png` | Homepage hero banner | Showcase |
| `headphones.png` | Aura ANC Studio Headphones | Audio |
| `earbuds.png` | Aura Air Buds Pro | Audio |
| `speaker.png` | Aura Pulse Mini Speaker | Audio |
| `smartwatch.png` | Aura Chronos Watch | Wearables |
| `keyboard.png` | Aura Tactile 75 Keyboard | Workspace |
| `desk-lamp.png` | Aura Halo Desk Lamp | Workspace |
| `mouse.png` | Aura Glide Wireless Mouse | Workspace |
| `backpack.png` | Aura Transit Laptop Pack | Accessories |

---

## 8. Likely Interview Questions You Can Easily Answer

1. **Why layered architecture (Controller / Service / Repository)?**
   Separates concerns so changes to HTTP routes, business rules, or database queries don't break each other, and makes code testable.
2. **Why calculate the order total in `OrderService` instead of sending the total from JavaScript?**
   Security! Users can edit JavaScript in DevTools, so the backend always reads the authoritative price from the database.
3. **What does `@Transactional` do on `createOrder`?**
   If item #2 is out of stock after item #1's stock was reduced, Spring rolls back the entire transaction so the database stays consistent (atomicity).
4. **Why use `FOREIGN KEY` constraints in MySQL?**
   They enforce referential integrity — for example, `order_items.order_id` must point to a real row in `orders`, preventing orphaned records.
5. **Why `DECIMAL(10,2)` in SQL and `BigDecimal` in Java for prices?**
   Binary floating-point (`double`/`FLOAT`) cannot represent values like `0.10` exactly; `DECIMAL` + `BigDecimal` guarantee exact decimal arithmetic for money.
6. **How do you view orders with their items in SQL?**
   Using an `INNER JOIN`: `SELECT o.id, o.customer_name, oi.product_name, oi.quantity, oi.unit_price FROM orders o INNER JOIN order_items oi ON o.id = oi.order_id;`
