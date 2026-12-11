# Shopdesk — Local Shop Inventory & Billing System

A full-stack Java web application that brings a small shop’s products, billing, purchasing and stock records into one workspace. Shopdesk replaces disconnected stock lists and handwritten calculations with transaction-safe sales, automatic stock updates, printable receipts and clear owner reports.

Built as a portfolio and college project by **Yash Bhutada**. The interface uses a restrained, responsive green-and-neutral layout, accessible form labels, keyboard navigation and lightweight CSS transitions, with reduced-motion support. No frontend framework or Node.js installation is required.

## Preview

Actual screenshots from the running application with synthetic demo data:

![Dashboard with stock alerts and recent bills](docs/images/dashboard.jpg)

| Billing with live totals | Printable receipt |
| --- | --- |
| ![Billing](docs/images/billing.jpg) | ![Receipt](docs/images/receipt.jpg) |

![Sales report](docs/images/reports.jpg)

## Features

- **Inventory:** create, edit, search, archive and restore products; unique SKU, price, available stock and reorder threshold.
- **Billing:** add/remove item rows, search products or scan an exact SKU using a keyboard-style barcode scanner; live total preview, percentage discount and tax.
- **Safe stock updates:** a sale succeeds only when all requested items are available. Transactions and database row locks protect concurrent sales and returns.
- **Returns:** partial or full item returns restore stock and recalculate the remaining bill value.
- **Receipts:** bill history, detail pages and browser printing / Save as PDF.
- **Purchasing:** supplier records and purchase receipts that increase stock.
- **Stock history:** movement quantity, resulting balance, reason, actor and timestamp for changes recorded by this version.
- **Reports:** date-filtered gross billed, refunded value, net sales and daily totals.
- **Accounts:** owner login and owner-managed cashier accounts; disabled cashier sessions lose access.
- **Exports:** owner-only product/sales CSV and local H2 SQL backup; a restore helper writes to a separate database.
- **Demo mode:** seeded grocery products and sample transactions in a temporary in-memory database.

## Roles

| Action | Owner | Cashier |
| --- | --- | --- |
| View dashboard, inventory and bills | Yes | Yes |
| Create bills and print receipts | Yes | Yes |
| Edit/archive products, record returns | Yes | No |
| Purchases, reports, exports and stock history | Yes | No |
| Create/disable cashier accounts | Yes | No |

## Run locally

Requires **Java 17+** and internet for the initial Maven dependency download. Windows PowerShell:

```powershell
git clone https://github.com/Yashbhutada2005/Local-Shop-Inventory-Billing-System.git
cd Local-Shop-Inventory-Billing-System
.\scripts\run.ps1
```

The script privately prompts for an owner password (8+ characters). Open http://localhost:8080 and sign in as `admin` using that password. Stop with Ctrl+C. If your machine blocks local PowerShell scripts, use PowerShell 7:

```powershell
$env:SHOP_ADMIN_PASSWORD = Read-Host -MaskInput 'Owner password (8+ characters)'
.\mvnw.cmd spring-boot:run
```

`SHOP_ADMIN_USERNAME` optionally changes the owner username. Passwords are supplied through environment variables; never commit them. The normal profile creates `shopdb.mv.db`, ignored by Git, and keeps data across restarts. The local server binds to 127.0.0.1.

### Try the seeded demo

```powershell
.\scripts\run.ps1 -Demo
```

Demo data resets when the app stops. Use it for screenshots or viva demonstrations; it does not modify the normal file database. Do not use demo mode for records you need to keep.

## Example workflow

1. Add a supplier and receive a delivery under **Purchases**.
2. Check quantities on **Products** and the movement trail on **Stock movements**.
3. Open **Create bill**, select two units at ₹120 and one at ₹145.
4. Set discount to 5% and tax to 0%. Subtotal ₹385 − discount ₹19.25 = **₹365.75**.
5. Save the bill. Stock decreases atomically and the receipt appears.
6. Return one ₹120 unit as owner. Remaining subtotal ₹265, discount ₹13.25, remaining value **₹251.75**; refund difference **₹114**.
7. Review the bill, stock history and date-filtered report; export CSV if needed.

The scanner is a keyboard-style device entering the product SKU followed by Enter. Camera scanning and arbitrary barcode-to-product lookup are not implemented.

## Billing and reporting rules

Java `BigDecimal` is used for money. Discount is rounded to two decimal places using HALF_UP; tax is applied to the discounted subtotal and rounded the same way. Client-side totals are estimates; the server validates prices, quantities and stock when saving. Returns recalculate the value of remaining quantities using the bill’s original rates; refund value is original total minus remaining total.

Reports group bills by their original creation date and reflect their **current** return state. They are not a ledger of refunds by refund date. Purchase costs are recorded, but inventory valuation and profit accounting are not implemented. Server-local dates determine report boundaries.

## Technology and structure

| Layer | Technology / purpose |
| --- | --- |
| Backend | Java 17, Spring Boot 4.2, Spring MVC |
| Database | Spring Data JPA / Hibernate; local H2, optional PostgreSQL |
| Authentication | Spring Security, BCrypt, session login, CSRF protection |
| Interface | Thymeleaf HTML, CSS and vanilla JavaScript |
| Build / testing | Maven wrapper, JUnit, Spring Boot integration tests |
| Deployment | Dockerfile, production profile, GitHub Actions verification workflow |

```mermaid
flowchart LR
    Browser[Browser: HTML / CSS / JS] --> Security[Spring Security]
    Security --> Controllers[MVC controllers]
    Controllers --> Services[Billing / inventory / purchasing services]
    Services --> Repositories[JPA repositories]
    Repositories --> Database[(H2 or PostgreSQL)]
    Controllers --> Templates[Thymeleaf pages]
    Templates --> Browser
```

```text
src/main/java/com/example/shop/
  config/       Security, disabled-account filter, demo data
  controller/   Pages, forms, reports and exports
  model/        Product, Sale, SaleItem, Supplier, Purchase, Employee, StockMovement
  repository/   Database queries and locking
  service/      Transactional business rules
src/main/resources/
  templates/    Pages and shared navigation
  static/       CSS and JavaScript
  application*.properties
src/test/       Billing, concurrency, security and database tests
scripts/        Local run and H2 restore helpers
docs/           SRS, report, tests, viva, backup, deployment and screenshots
```

Principal routes: `/`, `/products`, `/sales`, `/sales/new`, `/sales/{id}`, `/admin/reports`, `/admin/purchases`, `/admin/stock-history`, `/admin/employees`. Owner exports live under `/admin/export/`.

## Verification

```powershell
.\mvnw.cmd verify
```

Tests cover billing, returns, discount/tax, stock rollback, purchases, concurrent requests, login, CSRF, role boundaries and disabled accounts. Tests use isolated in-memory data. A separate PostgreSQL smoke test runs only when `TEST_POSTGRES_URL`, `TEST_POSTGRES_USER` and `TEST_POSTGRES_PASSWORD` are supplied; it uses **create-drop**, so point it only at an expendable test database.

The included GitHub Actions workflow provisions PostgreSQL, runs verification and builds the Docker image. Workflow configuration is not proof of a successful hosted run: check the repository’s Actions results.

## Documentation

- [Software Requirements Specification](docs/SRS.md)
- [Project report and architecture](docs/PROJECT_REPORT.md)
- [Test plan and validation scope](docs/TEST_PLAN.md)
- [Five viva questions with answers](docs/VIVA.md)
- [Backup and restore](docs/BACKUP.md)
- [Deployment guide](docs/DEPLOYMENT.md)

## Current limits and next improvements

This is a portfolio application, not a certified tax/accounting system. User-entered tax percentages do not make receipts GST-compliant. Online payments, customer accounts, multi-store support, password recovery and login rate limiting are not included. Stock history begins with this feature version; it does not reconstruct older changes. Large datasets need pagination and database-side report aggregation. Production use needs reviewed schema migrations, managed backups and monitoring. Hosting configuration is provided; a public deployment is not included in this repository.

## Resume description

**Local Shop Inventory & Billing System | Java, Spring Boot, Spring Security, JPA, Thymeleaf**

Built a full-stack shop management application with role-based access, transactional billing, stock movement tracking, supplier purchasing, returns and sales reports. Implemented database locking for concurrent stock updates, automated integration tests and a responsive interface with live bill previews and printable receipts.
