# Software Requirements Specification (SRS)

**Project:** Local Shop Inventory & Billing System  \
**Version:** 1.0 MVP  \
**Date:** 10 December 2026  \
**Status:** Implemented local prototype

## 1. Purpose and scope

The system helps one local shop operator record products, current stock, sales, and returns in a browser. It replaces a simple paper or spreadsheet workflow for a small catalog. It is intended as a college/portfolio prototype and local demo. It is not a tax, accounting, payment, or multi-shop platform.

## 2. Users and assumptions

- **Shop operator:** maintains products, creates bills, records returns, and checks stock.
- The operator runs the app locally on a trusted computer and signs in as the single admin user.
- Stock quantities are whole units. Prices are in Indian rupees with two decimal places.
- Each product has a unique SKU. A bill can contain up to five entered product rows; repeated products are combined into one line.
- No customer personal data is collected.

## 3. Functional requirements

| ID | Requirement | Acceptance condition |
| --- | --- | --- |
| FR-01 | Add a product with SKU, name, price, stock, and reorder level. | Product appears in the catalog and remains after restart. |
| FR-02 | Edit a product. | Updated values appear in the catalog. |
| FR-03 | Reject duplicate SKUs, negative stock, invalid prices, and missing required values. | The product is not saved and the operator sees an error. |
| FR-04 | Search products by name or SKU. | Matching active and archived products are shown. |
| FR-05 | Archive or restore a product. | Archived products cannot be added to new bills; old bill history stays intact. |
| FR-06 | Create a bill with one or more products and positive quantities. | Bill records item names, SKUs, prices, quantities, date, and total. |
| FR-07 | Prevent overselling. | If any requested quantity exceeds available stock, no bill or stock change is saved. |
| FR-08 | Reduce stock when a bill is created. | Each sold product's stock falls by its sold quantity. |
| FR-09 | Show bill history and details. | Bills remain available after restart. |
| FR-10 | Record partial or full returns. | Returned quantity cannot exceed the remaining sold quantity; stock rises accordingly. |
| FR-11 | Show net sales after returns. | Dashboard and bill details reflect sold amount minus returned items. |
| FR-12 | Show low-stock products. | An active product appears when stock is at or below its reorder level. |
| FR-13 | Print a receipt. | Browser print dialog can print or save the bill as PDF. |
| FR-14 | Require admin sign-in for shop pages. | Unauthenticated visitors are redirected to the login page; sign-out ends the session. |

## 4. Nonfunctional requirements

| ID | Requirement |
| --- | --- |
| NFR-01 | Use a responsive layout that works on desktop and mobile-sized screens. |
| NFR-02 | Store money with decimal values rather than floating-point numbers. |
| NFR-03 | Save bill creation and stock reduction in one database transaction. |
| NFR-04 | Keep local data across app restarts in a file-backed database. |
| NFR-05 | Do not commit database files, passwords, or other secrets to Git. |
| NFR-06 | Keep the code split into controllers, business services, models, and repositories. |
| NFR-07 | Read the admin password from an environment variable and protect form submissions against cross-site request forgery. |

## 5. Main workflows

### Add product

1. Operator opens Products and selects Add product.
2. System validates the inputs and SKU uniqueness.
3. System saves the product and shows it in the catalog.

### Create bill

1. Operator selects active products and quantities.
2. System validates each row and checks stock while locking product records.
3. System saves the bill and decreases stock in the same transaction.
4. System displays the receipt. Any validation failure leaves all stock unchanged.

### Return item

1. Operator opens a bill and enters a return quantity for one item.
2. System checks how many units remain returnable.
3. System records the return and restores product stock in one transaction.

## 6. Data model

```mermaid
erDiagram
    PRODUCT {
        long id PK
        string sku UK
        string name
        decimal price
        int stock
        int reorderLevel
        boolean active
    }
    SALE {
        long id PK
        datetime createdAt
        decimal total
    }
    SALE_ITEM {
        long id PK
        long saleId FK
        long productId
        string productName
        string sku
        decimal unitPrice
        int quantity
        int returnedQuantity
    }
    SALE ||--|{ SALE_ITEM : contains
```

`SALE_ITEM` stores a copy of the product name, SKU, and unit price so an old receipt remains accurate after a product is edited or archived. `productId` is used to restore stock on return.

## 7. Out of scope for this MVP

- Multiple user accounts, employee roles, and public internet deployment
- GST/tax calculation and legally compliant invoices
- Payment processing, refunds to bank accounts, and customer records
- Barcode scanning, purchase orders, supplier management, and stock-change audit logs
- Multi-shop support and synchronization across devices

These need separate requirements and tests before real shop use.
