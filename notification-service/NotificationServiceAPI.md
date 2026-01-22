# Notification Service API Guide

This guide explains how to exercise the Notification Service using Postman or `curl`, and how to observe the Kafka-based notification flows. The service runs on port `9005` by default and is reachable through the API Gateway at `http://localhost:8080/api/v1/notifications/**`.

> Replace example addresses, IDs, and headers with values that exist in your environment. When routing through the gateway, include whatever auth headers the gateway requires.

## Prerequisites
- Notification Service running locally (`mvn spring-boot:run`).
- Eureka Server and API Gateway running if you want to test via the gateway.
- Kafka broker available at `localhost:9092` (default) for event-driven scenarios.
- SMTP settings configured (or a mock SMTP server) if you want to verify actual email delivery.
- Postman or cURL installed.

## REST Endpoint

| Method | Path | Description |
|--------|------|-------------|
| POST   | `/api/v1/notifications` | Send an email notification (returns `202 Accepted`). |

### 1. Send Notification

- **Direct URL:** `http://localhost:9005/api/v1/notifications`
- **Gateway URL:** `http://localhost:8080/api/v1/notifications`
- **Request Body:**
  ```json
  {
    "to": "user@example.com",
    "subject": "Booking Confirmed",
    "body": "Your booking #101 is confirmed for 19:00.",
    "metadata": {
      "bookingId": 101,
      "turfName": "Downtown Arena"
    }
  }
  ```
- **cURL (direct):**
  ```bash
  curl -X POST "http://localhost:9005/api/v1/notifications" ^
       -H "Content-Type: application/json" ^
       -d "{\"to\":\"user@example.com\",\"subject\":\"Booking Confirmed\",\"body\":\"Your booking #101 is confirmed for 19:00.\",\"metadata\":{\"bookingId\":101,\"turfName\":\"Downtown Arena\"}}"
  ```
- **Expected Response:** HTTP `202 Accepted` with an empty body. The service logs a “Sent email …” message if SMTP succeeds; otherwise it logs a warning but still returns 202.

## Kafka Listeners

Notification Service reacts to three Kafka topics via `NotificationListeners`:

| Topic | Listener Method | Action |
|-------|-----------------|--------|
| `booking-events` | `onBookingEvent` | Logs `"Booking <id> for turf <id> is <status>"`. |
| `payment-events` | `onPaymentEvent` | Logs `"Payment <id> for booking <id> status <status>"`. |
| `onboarding-status` | `onOnboardingEvent` | Logs `"Turf <id> is now <status>"`. |

### How to Observe
1. Start a consumer for the topic you want to inspect, e.g.
   ```bash
   kafka-console-consumer --bootstrap-server localhost:9092 --topic booking-events --from-beginning
   ```
2. Publish a sample message matching the expected payload structure.
3. Watch Notification Service logs; each listener calls `dispatchLog`, which outputs a structured log line per event.

## Postman Tips
1. Create a collection named **Notification Service**.
2. Add a `POST` request to `/api/v1/notifications`. Store `{{NOTIFICATION_BASE_URL}}` to toggle between direct service and gateway URLs.
3. If you plan to test via the gateway, add the necessary JWT or other auth headers to the Postman environment.
4. Duplicate the request with different payloads to simulate success and SMTP failure scenarios.

## Troubleshooting
- **Emails not delivered:** Verify `spring.mail.*` properties. For local testing, consider using tools like MailHog or Mailtrap.
- **Gateway rejects the request:** Ensure you include the same auth headers that other gateway-protected services require (`Authorization: Bearer <token>` etc.).
- **Kafka listeners silent:** Confirm the `booknplay.kafka.topics.*` properties match the actual topic names and that the topics exist in the broker.

Happy testing!

