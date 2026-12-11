# Optional free demo deployment

The app runs locally without hosting. This guide prepares an **optional portfolio demo**, not a production shop system. The repository includes a Dockerfile and a `prod` profile for a PostgreSQL database. No real shop data or customer information should be uploaded to a free demo.

## Why a separate database?

Free web services on Render have an ephemeral filesystem, so an H2 file inside the app would be lost on restart or redeploy. Use a PostgreSQL service for data you want to keep. Render's own free PostgreSQL expires after 30 days; a separate Neon free PostgreSQL project is an alternative. Confirm current limits before signing up: [Render free service limits](https://render.com/docs/free), [Neon free plan](https://neon.com/pricing).

## Prepare the database

1. Create a PostgreSQL database (for example, a Neon free project).
2. Save its host, database name, username, and password in your password manager. **Never put them in GitHub, screenshots, chat, or the README.**
3. Build a JDBC URL from those details: `jdbc:postgresql://HOST:5432/DATABASE?sslmode=require`. Replace `HOST` and `DATABASE` in your hosting service's private environment settings, not in a committed file.

## Deploy the web app

1. In Render, create a **Web Service** from the GitHub repository and choose the Docker runtime. The included `Dockerfile` builds the JAR and starts it.
2. In the service's **Environment** settings, add these values privately:

   | Name | Value |
   | --- | --- |
   | `DATABASE_JDBC_URL` | JDBC URL for your PostgreSQL database |
   | `DATABASE_USER` | Database username |
   | `DATABASE_PASSWORD` | Database password |
   | `SHOP_ADMIN_USERNAME` | Your chosen admin username; defaults to `admin` if omitted |
   | `SHOP_ADMIN_PASSWORD` | A long, unique admin password (at least 8 characters) |

3. Deploy and open the service URL. You should see the sign-in page. Sign in and add only sample products.
4. After deployment, test product creation, billing, returns, and sign-out. Confirm the data remains after a service restart.

Render provides a free Docker web service, but it sleeps after 15 idle minutes and may take about a minute to wake up. Its free tier is intended for demos, not production. [Render Docker hosting](https://render.com/hosting/docker), [Render free service limits](https://render.com/docs/free)

## Security and reliability limits

- The app has an owner and managed cashier roles, but no password reset or login rate limiting.
- Database schema updates use Hibernate's `ddl-auto=update`, not reviewed migrations.
- Stock movements are logged. H2 supports manual SQL export; production PostgreSQL needs provider-managed backups.
- Bills are receipts, not tax-compliant invoices.

For real shop use, add migrations, managed backups, rate limiting, monitoring, and a tax review. Avoid using real data until those are ready.
