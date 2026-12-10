# Test plan

## Automated checks

Run `./mvnw.cmd test` on Windows. Tests use an in-memory H2 database and do not change the local shop database file.

| Test | Expected result |
| --- | --- |
| Create a sale | Bill total is correct and product stock decreases. |
| Sell more than available stock | Sale is rejected; stock and bill count stay unchanged. |
| Second item fails stock check | Earlier stock changes in the same bill are rolled back. |
| Return part of a bill | Stock rises and net bill amount falls; excessive second return is rejected. |
| Add duplicate SKU | Second product is rejected. |

## Manual acceptance checks

Use test products, not real customer information.

1. Add `RICE-1`, price `80.00`, stock `10`, reorder level `2`. Expect it on Products with stock 10.
2. Create a bill for 3 units. Expect a `₹240.00` bill and stock 7.
3. Return 1 unit from that bill. Expect stock 8 and net amount `₹160.00`.
4. Try to sell 9 more units. Expect an insufficient-stock message and stock still 8.
5. Archive the product. Expect it absent from the New bill choices while old bill history remains visible.
6. Use Print / Save as PDF on the bill. Expect a clean receipt without navigation or return controls.
7. Restart the app. Expect the product and bill to remain available.

The current app is a local prototype. Manual checks for login, tax compliance, and public deployment are not applicable because those features are outside the MVP scope.
