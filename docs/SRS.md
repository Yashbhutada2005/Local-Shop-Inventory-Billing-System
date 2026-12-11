# Software Requirements Specification

## Purpose and scope
Shopdesk is a single-shop portfolio web application for product inventory, sales receipts, purchasing and stock visibility. Owner and cashier users work in one shared shop. Online payments, customer management, multi-store accounting and compliant tax invoices are outside scope.

## Functional requirements
| ID | Requirement |
| --- | --- |
| FR01 | Authenticate owner and active cashiers; protect forms with CSRF tokens. |
| FR02 | Owner creates, edits, archives and restores products with unique SKU, nonnegative price/stock and reorder threshold. |
| FR03 | Users search products and create multi-item bills with optional discount/tax percentages. |
| FR04 | A bill atomically validates availability and decrements stock, preserving historical item prices. |
| FR05 | Owner records partial/full returns without exceeding sold quantities; stock is restored. |
| FR06 | Users view bill history and print receipts. |
| FR07 | Owner maintains suppliers and receives purchases to increase stock. |
| FR08 | Log stock deltas, balance, reason, actor and time for supported stock mutations. |
| FR09 | Owner filters reports by bill date and exports sales/product CSV. |
| FR10 | Owner adds/disables cashier accounts; disabled sessions are invalidated. |
| FR11 | Owner exports H2 SQL backups; restore helper avoids overwriting the original. |
| FR12 | Dashboard presents counts, current net sales, low stock and recent bills. |

## Non-functional requirements
- Monetary calculations use decimal arithmetic and defined rounding.
- Transactions and row locks protect stock and return consistency under concurrent requests.
- Passwords use BCrypt; owner secret comes from the environment.
- Layout adapts to narrow screens; forms have labels and keyboard focus indicators; animation respects reduced-motion settings.
- Local persistence uses H2; the production profile supports PostgreSQL.
- No measured latency or capacity guarantees are claimed. Pagination and large-data optimization remain future work.

## Acceptance workflow
Create product → receive stock → sell with discount → inspect receipt → return one item → verify stock and net sales → export report. A cashier must not mutate products, record returns, access owner reports or manage employees.
