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

1. Open the app without signing in. Expect a redirect to the login page. Sign in with the admin credentials set at startup.
2. Add `RICE-1`, price `80.00`, stock `10`, reorder level `2`. Expect it on Products with stock 10.
3. Create a bill for 3 units. Expect a `₹240.00` bill and stock 7.
4. Return 1 unit from that bill. Expect stock 8 and net amount `₹160.00`.
5. Try to sell 9 more units. Expect an insufficient-stock message and stock still 8.
6. Archive the product. Expect it absent from the New bill choices while old bill history remains visible.
7. Use Print / Save as PDF on the bill. Expect a clean receipt without navigation or return controls.
8. Sign out. Expect a redirect to login when you try to open Products again.
9. Restart the app. Expect the product and bill to remain available after signing in.

The current app is a local prototype. Manual checks for tax compliance and public deployment are not applicable because those features are outside the MVP scope.
