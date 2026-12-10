# Local Shop Inventory & Billing System

A Java and Spring Boot web application for a small shop to track products, stock, bills, and returns. This is a portfolio/college MVP for a single local operator.

## What works

- Sign in as one admin and sign out; the password is supplied at startup.
- Add, edit, search, archive, and restore products.
- Store product SKU, name, selling price, stock, and low-stock threshold.
- Create a bill with up to five product rows; stock decreases only if every item is available.
- View bill history and record partial or full returns; returned units go back into stock.
- View active-product count, bill count, net sales after returns, and low-stock alerts.
- Print a receipt or save it as PDF using the browser's print dialog.
- Save data in a local H2 database file, so it remains after restarting the app.

## Requirements

- Java 17 or newer (`java -version`)
- Internet access on the first run so the Maven wrapper can download dependencies
- An admin password that you choose locally; do not share it or commit it to Git

## Run on Windows

Open PowerShell in this project folder:

```powershell
$env:SHOP_ADMIN_PASSWORD = Read-Host -MaskInput 'Choose a local admin password (8+ characters)'
.\mvnw.cmd spring-boot:run
```

Open <http://localhost:8080/> and sign in with username `admin` and the password you chose. Press `Ctrl+C` in PowerShell to stop the app. The password is read from the environment at startup and is not written to the project files.

To run the tests:

```powershell
.\mvnw.cmd test
```

The app creates `shopdb.mv.db` in this folder. That file is ignored by Git. **Back it up before deleting or moving the project** if you want to keep your products and bills. Tests use a separate in-memory database.

## Try the main workflow

1. Open **Products → Add product** and enter a SKU such as `RICE-1`, name, price, stock, and low-stock level.
2. Open **New bill**, choose the product, enter a quantity, and create the bill.
3. Check that stock decreased on **Products**.
4. Open the bill and record a return. Check that stock increased and the net amount decreased.
5. Use **Print / Save as PDF** on the receipt if you need a copy.

## Project structure

```text
src/main/java/com/example/shop/
  controller/   Web pages and form handling
  model/        Product, Sale, and SaleItem database objects
  repository/   Database access
  service/      Product and billing rules
src/main/resources/
  templates/    HTML pages
  static/css/   Styles
  application.properties
src/test/java/com/example/shop/  Business-rule tests
docs/           Requirements, report, and viva preparation
```

## Tech stack

Java 17, Spring Boot 4.2, Spring MVC, Spring Security, Thymeleaf, Spring Data JPA, H2, HTML, and CSS. The application runs locally without Node.js or a separate database installation. Spring Boot provides the web and database setup; Thymeleaf renders HTML pages; JPA stores Java objects in database tables. An optional production profile supports PostgreSQL.

## Important limits

This MVP has a single admin login, but no user management or roles for employees. It listens only on `127.0.0.1`, so run it on your own computer. It does not calculate GST or other taxes, manage payments, or produce a tax-compliant invoice. A browser printout is a receipt, not a GST invoice. Stock edits have no audit trail. H2 and automatic schema updates are convenient for learning, but a production deployment would need a managed database, migrations, backups, and additional security review.

For an optional portfolio demo, see [deployment guide](docs/DEPLOYMENT.md). Also see [SRS](docs/SRS.md), [project report](docs/PROJECT_REPORT.md), [test plan](docs/TEST_PLAN.md), and [viva questions](docs/VIVA.md).
