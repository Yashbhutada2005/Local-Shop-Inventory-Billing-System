# Test plan and validation

## Automated checks

Run `mvnw.cmd verify`. The local verification completed with **13 passed, 0 failed** and **1 PostgreSQL test skipped** (no local PostgreSQL test service configured).

Coverage includes stock availability, successful billing, rollback on failed multi-item bills, partial returns, excessive returns, discount/tax rounding, purchase receiving, movement logs, concurrent sale requests, concurrent return requests, authentication, CSRF, cashier restrictions and disabled-account sessions.

The environment-gated PostgreSQL test creates and drops tables. Use an expendable database only. The GitHub Actions workflow supplies a PostgreSQL service and builds Docker; check Actions for the hosted result. Docker and PostgreSQL were not executed locally.

## Browser checks

- Owner sign-in and dashboard render after the UI redesign.
- SKU keyboard entry adds a matching product.
- Add a second bill row and change quantities/discount.
- Two rice units at 120 and one tea at 145, 5% discount: live and saved totals both 365.75.
- Saved bill appears in dashboard recent bills; reports reflect the new total.
- Actual dashboard, billing, receipt and report screenshots are in `docs/images/`.

## Remaining operational checks

- Test on physical small-screen devices and with an actual keyboard barcode scanner.
- Test browser print/PDF on the intended receipt printer.
- Exercise the H2 restore helper against a downloaded backup and compare records.
- Verify PostgreSQL deployment, restart persistence and provider backup restoration.
- Assess realistic data volumes before claiming performance or production readiness.
