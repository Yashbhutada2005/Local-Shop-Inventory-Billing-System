# Five viva / interview questions

**1. Why did you use Spring Boot?**

It starts a Java web application with less setup code. I used Spring MVC for pages, Spring Data JPA for database access, and Spring transactions for bill and stock changes.

**2. Why use `BigDecimal` for prices?**

Binary floating-point values such as `double` can produce rounding errors for money. `BigDecimal` represents decimal values such as `80.00` precisely.

**3. What happens if a bill contains one product with insufficient stock?**

The service rejects the bill. Because bill creation and all stock changes are in one transaction, earlier stock changes from that bill are rolled back.

**4. Why save product name and price in each bill item?**

A product may be renamed or repriced later. A bill should still show what was sold and at what price at the time of sale.

**5. What would you change before using this system in a real shop?**

I would add employee accounts and roles, tax-compliant invoicing if required, stock-change audit logs, database migrations and backups, and stronger concurrency and security tests. I would move from local H2 to a managed database for multi-device use.
