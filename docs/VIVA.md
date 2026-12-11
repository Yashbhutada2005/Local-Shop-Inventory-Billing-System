# Five viva / interview questions

1. **Why Spring Boot?** It configures the web server and integrates MVC, Security and JPA, letting this project focus on inventory rules. Thymeleaf keeps the frontend in the same Java app.
2. **How do you prevent overselling?** A transaction locks relevant product rows, checks available quantities and updates stock. If any item fails validation, the full transaction rolls back.
3. **Why use BigDecimal?** Binary floating-point can introduce money rounding errors. BigDecimal represents decimal values, and the application explicitly rounds discount and tax to two places using HALF_UP.
4. **How are roles enforced?** Spring Security checks server-side routes and methods. Owners can manage stock, returns and accounts; cashiers can bill and view records. Hidden buttons improve usability but are not the access-control mechanism.
5. **What would you improve for production?** Add reviewed database migrations, scheduled backups with restore drills, login rate limiting, pagination, monitoring and appropriate tax/accounting requirements. Verify deployed PostgreSQL behavior and persistence under real operational conditions.
