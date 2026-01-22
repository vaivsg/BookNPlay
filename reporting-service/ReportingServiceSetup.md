# Reporting Service Setup & Prerequisites

Use this guide to prepare the Reporting Service for local development and testing. The service generates daily CSV reports by reading booking and payment snapshot tables and is implemented with Spring Batch + Scheduling.

## 1. Core Dependencies
- **Java 17** (matches project’s Spring Boot 3 baseline)
- **Maven** (`mvn -v` should work)
- **MySQL** running locally; defaults expect:
  - Database: `booknplay_reporting`
  - User: `root`
  - Password: `password`
  - Connection string: `jdbc:mysql://localhost:3306/booknplay_reporting?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`
- **Kafka** (if you want to consume events for snapshots) is optional for reporting itself but required if upstream services populate snapshot tables via events.

> Adjust credentials/URL via environment variables before starting the service:
> - `REPORTING_DB_URL`
> - `REPORTING_DB_USERNAME`
> - `REPORTING_DB_PASSWORD`

## 2. Database Preparation
1. Create the database if it doesn’t exist:
   ```sql
   CREATE DATABASE booknplay_reporting CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
2. The service uses `spring.jpa.hibernate.ddl-auto=update`; tables for `booking_snapshots` and `payment_snapshots` are created automatically on first run.
3. Seed tables with snapshot data if you want immediate report output. Example inserts:
   ```sql
   INSERT INTO booking_snapshots (booking_id, turf_id, user_id, status, occurred_at)
   VALUES (1, 10, 100, 'CONFIRMED', NOW());

   INSERT INTO payment_snapshots (payment_id, booking_id, amount, currency, status, occurred_at)
   VALUES (1, 1, 1500.00, 'INR', 'SUCCESS', NOW());
   ```

## 3. Configuration Highlights (`src/main/resources/application.properties`)
- `booknplay.reporting.cron`: default `0 0 2 * * *` (2 AM daily). Override for local testing, e.g. `*/1 * * * * *` to run every minute.
- `booknplay.reporting.output-dir`: default `reports`. CSV files (e.g., `financial-report-2025-02-18.csv`) are written here.
- Standard Spring Boot properties for DB, JPA, Kafka, and actuator are available. Change them via environment variables or editing the properties file.

## 4. Running the Service
```bash
mvn spring-boot:run -pl reporting-service
```

- Ensure Eureka (`8761`) and Config defaults aren’t mandatory; the service can run standalone if dependencies are accessible.
- Watch the console for `ReportingJobScheduler` logs; on each schedule trigger you should see info logs about job execution.

## 5. Triggering Reports Manually
Because the scheduler uses Spring Batch, you can force an execution without waiting for cron:
```bash
mvn spring-boot:run -pl reporting-service -Dspring-boot.run.arguments="--booknplay.reporting.cron=0/30 * * * * *"
```
This runs every 30 seconds while the service is up. Alternatively, attach an actuator endpoint or JMX to trigger programmatically (not built-in currently).

## 6. Verifying Output
- Check the output directory (`reports` by default) for a CSV file corresponding to the previous day.
- Sample content:
  ```
  date,2025-02-17
  total_bookings,12
  confirmed_bookings,10
  cancelled_bookings,2
  successful_payments,9
  total_revenue,14250.00
  average_bookings_per_turf,4.5
  ```

## 7. Common Issues & Troubleshooting
- **Circular dependency error**: Ensure you’re on the latest code where scheduling and batch configs are separated (`ReportingJobConfig` vs `ReportingJobScheduler`).
- **No reports generated**: verify snapshot tables contain data for the previous day. Adjust system clock or cron to target the correct window.
- **File permissions**: make sure the user running the service can create directories/files in `booknplay.reporting.output-dir`.
- **Database connection failures**: confirm MySQL is up and credentials match property values.

## 8. Optional Enhancements
- Add `spring.batch.job.enabled=false` if you plan to trigger jobs only through the scheduler (current default is auto-run).
- Integrate with upstream services that materialize `booking_snapshots` and `payment_snapshots` from Kafka or direct writes.
- Use a visualization/reporting tool to consume the generated CSV files.

With the prerequisites above, the Reporting Service should start cleanly and produce daily CSV summaries automatically.

