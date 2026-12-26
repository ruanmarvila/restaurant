# Restaurant

![Java](https://img.shields.io/badge/Java-25-orange) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-brightgreen) ![CI](https://github.com/ruanmarvila/restaurant/actions/workflows/ci.yaml/badge.svg) ![Licença](https://img.shields.io/badge/license-MIT-lightgrey)

**English** | [Português](README_BR.md)

Backend API for restaurant operations: tables, menu, orders, kitchen flow, bills and payments. Built as a **modular monolith** with Spring Boot and Spring Modulith, with a PostgreSQL schema managed by Flyway.

---

# Contents

- [Technologies](#technologies)
- [Architecture](#architecture)
  - [Design Decisions](#design-decisions)
- [Domain Model](#domain-model)
  - [Business rules](#business-rules)
- [API conventions](#api-conventions)

---

## Technologies

| Technology | Purpose |
| :--------- | :------ |
| Java 25 | Programming language |
| Spring Boot 4.2 | Application framework |
| Spring Web | REST controllers |
| Spring Data JPA (Hibernate) | ORM and repositories |
| Spring Modulith | Module structure verified by a test |
| Spring Cloud OpenFeign | Client for the external payment gateway |
| Bean Validation | DTO validation |
| Flyway | Database migrations |
| PostgreSQL | Database |
| Spring Boot Actuator | Health endpoint |
| JUnit 5 and Mockito | Unit testing |
| Testcontainers | Integration tests against a real PostgreSQL |
| Docker and Docker Compose | Containerization |
| GitHub Actions | CI |
| Maven | Build and dependency management |

---

## Architecture

The application is a single deployable unit split into modules by business domain. Each module exposes a small API at its package root and keeps everything else in an `internal` package.

```mermaid
flowchart LR
    payments --> orders
    orders --> tables
    orders --> products
    payments --> core
    orders --> core
    tables --> core
    products --> core
```

```
.
├── src/
│   ├── main/
│   │   ├── java/dev/ruancmm/restaurant/
│   │   │   ├── core/        shared exceptions and the global error handler
│   │   │   ├── tables/      TableApi, TableSummary + internal/
│   │   │   ├── products/    ProductApi, ProductSummary + internal/
│   │   │   ├── orders/      OrderApi, BillSummary + internal/
│   │   │   └── payments/    internal/ only (no other module depends on it)
```

| Module | Public API | Responsibility |
|---|---|---|
| `tables` | `TableApi`, `TableSummary` | table registry and occupancy |
| `products` | `ProductApi`, `ProductSummary` | categories, products and availability |
| `orders` | `OrderApi`, `BillSummary` | orders, items, kitchen flow, bill closing |
| `payments` | none | payment attempts and the gateway integration |

Rules that keep the boundaries honest:

1. Entities never cross a module boundary. Other modules are referenced by id (`tableId`, `productId`, `orderId`).
2. Data owned by another module is read through its API, in batches (`findAllByIds`), to avoid N+1 queries.
3. Classes in `internal` are package-private, so the compiler also blocks access from outside.
4. `ModularityTest` calls `ApplicationModules.verify()` and fails on dependency cycles or access to internal types.
5. Database foreign keys remain in the schema even where JPA no longer maps the relationship.

### Design decisions

- Entities validate their own state. There are no public setters: changes go through methods named after the intent (`occupy`, `release`, `deactivate`, `changeStatus`).
- Order items store the unit price and the product name at the moment of the order, so later catalog changes do not alter past orders.
- Statuses are stored as `VARCHAR` with a `CHECK` constraint and mapped with `@Enumerated(EnumType.STRING)`.
- Money is `NUMERIC(10,2)` in the database and `BigDecimal` in Java. Timestamps are `TIMESTAMPTZ`.
- Hibernate runs with schema validation, and Flyway owns the schema.
- Calls to the payment gateway go through a translation class, so the rest of the code never handles gateway-specific text or JSON.

---

## Domain model

```mermaid
erDiagram
    PRODUCT_CATEGORIES ||--o{ PRODUCTS : contains
    RESTAURANT_TABLES ||--o{ ORDERS : seats
    ORDERS ||--o{ ORDER_ITEMS : has
    PRODUCTS ||--o{ ORDER_ITEMS : "ordered as"
    ORDERS ||--o{ PAYMENTS : "paid by"
    ORDERS ||--o| BILL_CLOSINGS : "closed with"
```

Order item lifecycle:

```mermaid
stateDiagram-v2
    [*] --> PENDING
    PENDING --> IN_PREPARATION
    PENDING --> CANCELED
    IN_PREPARATION --> READY
    IN_PREPARATION --> CANCELED
    READY --> DELIVERED
    DELIVERED --> [*]
    CANCELED --> [*]
```

An order starts as `OPEN` and becomes `CLOSED` when its bill is closed.

### Business rules

1. An order can only be opened on a `FREE` table, which becomes `OCCUPIED`.
2. Items can only be added while the order is `OPEN` and only for available products.
3. Item status changes follow the transitions above and are validated by the entity. Canceled items are ignored in the bill.
4. The bill can only be closed when no item is still `PENDING`, `IN_PREPARATION` or `READY`.
5. A payment requires a closed bill. An approved payment frees the table.

---

## API conventions

| Status | Meaning |
|---|---|
| `201` | resource created |
| `400` | invalid parameter type or value (for example, an unknown enum value) |
| `404` | resource not found |
| `409` | conflict with the current state, a business rule or a unique constraint |
| `422` | invalid request body |

Every error uses the same body:

```json
{
  "timestamp": "2026-12-25T12:00:00Z",
  "status": 409,
  "error": "CONFLICT",
  "messages": ["Table 10 cannot change from OCCUPIED to INACTIVE"]
}
```

---