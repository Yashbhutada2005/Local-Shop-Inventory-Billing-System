# Project report

## Problem and solution
Small shops need a consistent record of what is available, what was sold and what must be reordered. Shopdesk combines catalog management, transactional sales, returns, receiving and reporting in a browser-based Java application.

## Architecture
Spring Security authenticates requests and enforces owner/cashier permissions. MVC controllers validate form input and call services. Services define transaction boundaries; JPA repositories access H2 or PostgreSQL. Thymeleaf renders pages. A small JavaScript billing module adds rows, SKU input and a live estimate; the server remains authoritative.

## Data model
- Product: unique SKU, name, price, stock, reorder threshold and active flag.
- Sale and SaleItem: creation time, historical item price/name, quantities, returned quantities and bill-level percentage rates.
- Supplier and Purchase: supplier/product snapshots, received quantity, unit cost and time.
- StockMovement: product identity snapshot, delta, resulting balance, reason, actor and time.
- Employee: unique username, BCrypt password hash, role and active status.

## Consistency
Sale creation and returns run transactionally. Product rows are locked when stock changes. Returns also lock the bill to prevent duplicate concurrent returns. Failed multi-item sales roll back stock and movement records. Historical bill totals use saved sale prices rather than the current catalog price.

## Interface
The Shopdesk design uses dark navigation, compact data tables, clear action buttons, summary cards and a dedicated billing form. It adapts to narrow screens and avoids frontend framework bundles. Native browser printing provides receipt PDFs.

## Outcome and scope
The repository includes business rules, role-based access, automated integration tests, sample data, documentation and deployment configuration. This is a portfolio implementation: no real-shop adoption, production uptime or performance benchmark is claimed. See README for limits and TEST_PLAN for verification evidence.
