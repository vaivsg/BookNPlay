# Booking Service API Guide

This guide explains how to exercise the Booking Service (`booking-service`) APIs locally using Postman or plain `curl`. The service listens on port `9003` when run directly, and is exposed through the API Gateway at `http://localhost:8080/api/v1/bookings/**`.

> Replace example IDs or values with real data from your environment. Authentication is enforced at the API Gateway level; when calling booking-service directly, these endpoints are open.

## Prerequisites
- Booking Service running locally (`mvn spring-boot:run`).
- Eureka Server and API Gateway running if you want to hit the gateway URL.
- cURL (or Postman) installed.

## Endpoints

### 1. Create Booking
- **Method:** `POST`
- **URL:** `http://localhost:9003/api/v1/bookings`
- **Body (JSON):**
  ```json
  {
    "turfId": 1,
    "userId": 123,
    "startTime": "2025-01-15T10:00:00",
    "endTime": "2025-01-15T12:00:00"
  }
  ```
- **cURL:**
  ```bash
  curl -X POST "http://localhost:9003/api/v1/bookings" \
    -H "Content-Type: application/json" \
    -d '{"turfId":1,"userId":123,"startTime":"2025-01-15T10:00:00","endTime":"2025-01-15T12:00:00"}'
  ```

### 2. Fetch Past Bookings
- **Method:** `GET`
- **URL:** `http://localhost:9003/api/v1/bookings/past`
- **cURL:**
  ```bash
  curl "http://localhost:9003/api/v1/bookings/past?userId=123"
  ```

### 3. Search Turfs
- **Method:** `GET`
- **URL:** `http://localhost:9003/api/v1/bookings/search?latitude=12.97&longitude=77.59&radiusKm=10&indoorOnly=true`
- **Query Parameters:**
  - `latitude` (required)
  - `longitude` (required)
  - `radiusKm` (optional, defaults to configured value)
  - `indoorOnly` (optional)
- **cURL:**
  ```bash
  curl "http://localhost:9003/api/v1/bookings/search?latitude=12.97&longitude=77.59&radiusKm=10&indoorOnly=true"
  ```

## Sample Postman Setup
1. Create a new collection named **Booking Service**.
2. Add three requests corresponding to the endpoints above.
3. Set the request method/URL and copy the body or query parameters.
4. (Optional) Configure environment variables for `{{BOOKING_SERVICE_BASE_URL}}` to toggle between direct service and gateway URLs.

## Using the API Gateway
When routing through the gateway, replace the base URL with `http://localhost:8080`, for example:
```bash
curl "http://localhost:8080/api/v1/bookings/past?userId=123"
```

Ensure that any gateway-level requirements (e.g., authentication) are met as configured in `api-gateway`.

