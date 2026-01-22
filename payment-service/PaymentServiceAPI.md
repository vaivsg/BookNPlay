# Payment Service API Guide

This guide outlines how to exercise the Payment Service APIs locally using Postman or `curl`. The service listens on port `9004` when run directly (e.g., `mvn spring-boot:run`), and is exposed through the API Gateway at `http://localhost:8080/api/v1/payments/**`.

> Replace placeholder IDs, amounts, and tokens with values that exist in your environment.

## Prerequisites
- Payment Service running locally.
- Eureka Server and API Gateway running if you want to hit the gateway URL.
- Kafka up (`localhost:9092` by default) when testing asynchronous behaviour.
- cURL or Postman installed.

## Endpoints

### 1. Create Payment
- **Method:** `POST`
- **URL (direct service):** `http://localhost:9004/api/v1/payments`
- **URL (via gateway):** `http://localhost:8080/api/v1/payments`
- **Body (JSON):**
  ```json
  {
    "bookingId": 101,
    "userId": 123,
    "amount": 850.00,
    "currency": "INR",
    "method": "CARD",
    "applyDynamicPricing": true,
    "bookingStartTime": "2025-02-18T17:30:00"
  }
  ```
- **cURL:**
  ```bash
  curl -X POST "http://localhost:9004/api/v1/payments"
    -H "Content-Type: application/json"
    -d "{\"bookingId\":101,\"userId\":123,\"amount\":850.00,\"currency\":\"INR\",\"method\":\"CARD\",\"applyDynamicPricing\":true,\"bookingStartTime\":\"2025-02-18T17:30:00\"}"
  ```
- **Notes:**
  - `method` can be `CARD`, `UPI`, or `WALLET`.
  - Set `applyDynamicPricing` to `false` to bypass surge/holiday adjustments.
  - The API responds with status `202 Accepted` and returns the interim payment payload with `status: PROCESSING`.

### 2. Get Payment Status
- **Method:** `GET`
- **URL (direct service):** `http://localhost:9004/api/v1/payments/{paymentId}`
- **URL (via gateway):** `http://localhost:8080/api/v1/payments/{paymentId}`
- **cURL:**
  ```bash
  curl "http://localhost:9004/api/v1/payments/1"
  ```
- **Notes:**
  - Replace `1` with the ID returned by the create-payment call.
  - Expect status to move from `PROCESSING` → `SUCCESS` or `FAILED` after the async executor finishes.

## Postman Tips
1. Create a collection named **Payment Service**.
2. Add the `POST` and `GET` requests above; store the base URL (`{{PAYMENT_BASE_URL}}`) to switch between direct service and gateway.
3. Use variables (`{{paymentId}}`) to chain the response from the create call into the status lookup.

## Kafka Verification (Optional)
If you want to confirm events are published:
- Watch the `payment-events` topic:
  ```bash
  kafka-console-consumer --bootstrap-server localhost:9092 --topic payment-events --from-beginning
  ```
- Each processed payment emits a JSON payload with the final status, amount, and timestamps.

## Booking Event Auto-Trigger (Optional)
If `booknplay.payment.auto-trigger=true` is set, bookings arriving on the `booking-events` topic automatically create payments using the event payload. To observe:
1. Publish a sample booking event to Kafka.
2. Confirm the Payment Service logs show auto-trigger execution.
3. Fetch the created payment via the `GET` endpoint.

Happy testing!

