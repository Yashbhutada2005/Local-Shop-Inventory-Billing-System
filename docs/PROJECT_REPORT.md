# Project report

## Abstract

The Local Shop Inventory & Billing System is a browser-based Java application for small shop inventory and sales. It records products, creates bills, adjusts stock, handles returns, and highlights low stock. The goal is to demonstrate object-oriented programming, relational data modeling, validation, transactions, testing, and a usable web interface.

## Problem statement

Manual stock and bill records can make it hard to see current inventory and sales after returns. This prototype keeps those records together on one local computer.

## Architecture

```mermaid
flowchart LR
    B[Browser] --> C[Spring MVC controllers]
    C --> S[Business services]
    S --> R[Spring Data repositories]
    R --> D[(H2 database file)]
    C --> T[Thymeleaf HTML pages]
    T --> B
```

**Controllers** receive form submissions and choose pages. **Services** enforce rules such as preventing overselling. **Repositories** read and save database records. **Models** represent products and bills. **Thymeleaf** fills HTML pages with database values.

## Modules

| Module | Main responsibility |
| --- | --- |
| Catalog | Product creation, editing, searching, archiving, and low-stock checks |
| Billing | Bill creation, stock reduction, history, and receipt display |
| Returns | Limit return quantity, restore stock, and calculate net sales |
| Dashboard | Show counts, net revenue, and low-stock products |
| Login | Require an admin password supplied at startup |

## Important design decisions

- `BigDecimal` stores money accurately to two decimal places.
- Bill items keep product and price snapshots, so historical bills do not change when catalog entries change.
- A transaction groups bill creation and stock updates. If one item fails, the entire sale is rolled back.
- Product rows are locked during a sale to reduce the risk of simultaneous overselling.
- Products are archived instead of deleted, preserving references needed for returns.

## Testing

Run `./mvnw test` (or `./mvnw.cmd test` on Windows). Automated tests cover valid sales, insufficient stock, transaction rollback, returns, and duplicate SKUs. A manual browser workflow should also cover adding a product, creating a bill, checking stock, returning an item, and printing a receipt.

## Limitations and future work

This local MVP has one admin login but no employee roles, tax calculations, payments, stock adjustment history, or production database migrations. Before public deployment, add managed PostgreSQL, backups, migrations, and tests for concurrent use. See [SRS.md](SRS.md) for the detailed scope.
