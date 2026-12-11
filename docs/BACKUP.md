# Backup and restore

## Local H2

As owner, expand **Export & backup** and download **Database backup**. Store the SQL file privately: it contains shop records and cashier password hashes. Do not commit backups. For a filesystem backup, stop the application before copying `shopdb.mv.db`.

Restore a SQL export into a separate database:

```powershell
.\scripts\restore-h2.ps1 -BackupFile C:\Backups\shop-backup.sql
$env:SPRING_DATASOURCE_URL = 'jdbc:h2:file:./restored-shopdb'
.\scripts\run.ps1
```

The helper refuses to overwrite an existing `restored-shopdb.mv.db`. It leaves the original database unchanged. Check product counts, sample receipts and cashier access before using the restored database. Stop the server and remove the temporary `SPRING_DATASOURCE_URL` environment override to return to the original database. Keep an untouched backup copy.

## PostgreSQL

The H2 SQL export route is unavailable for PostgreSQL. Use your database provider’s backup/restore facilities or PostgreSQL `pg_dump` and `pg_restore`. Keep credentials in the provider’s secret settings or a properly protected PostgreSQL password file. Restore into a separate test database first and verify it before changing the app’s database connection. Automated backup scheduling and a PostgreSQL restore drill are not included.
