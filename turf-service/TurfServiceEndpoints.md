# Turf Service Postman / cURL Guide

All URLs assume the services are running locally and traffic goes through the API Gateway at `http://localhost:8080`. Replace `<token>` placeholders with real JWTs issued by `auth-service`. Role requirements are enforced by the gateway:

- `USER`: basic read-only access
- `OWNER`: can create/update turfs and slots
- `ADMIN`: can approve/reject turfs and use admin dashboards

> Tip: log in via `POST /api/v1/auth/login` to get tokens for `USER`, `OWNER`, or `ADMIN`.

---

## 1. Create Turf (OWNER or ADMIN)

```
curl --location 'http://localhost:8080/api/v1/turfs' \
  --header 'Content-Type: application/json' \
  --header 'Authorization: Bearer <owner_or_admin_token>' \
  --data '{
    "ownerId": 1,
    "name": "Sunrise Sports Arena",
    "address": "221B Baker Street, London",
    "latitude": 51.5237,
    "longitude": -0.1585,
    "indoor": true,
    "sportTypes": ["FOOTBALL", "CRICKET"],
    "basePrice": 1200.00
  }'
```

Creates a new turf and triggers an onboarding event.

---

## 2. Update Turf (OWNER or ADMIN)

```
curl --location --request PUT 'http://localhost:8080/api/v1/turfs/5' \
  --header 'Content-Type: application/json' \
  --header 'Authorization: Bearer <owner_or_admin_token>' \
  --data '{
    "ownerId": 1,
    "name": "Sunrise Sports Arena - Premium",
    "address": "221B Baker Street, London",
    "latitude": 51.5237,
    "longitude": -0.1585,
    "indoor": true,
    "sportTypes": ["FOOTBALL", "HOCKEY"],
    "basePrice": 1500.00
  }'
```

Updates an existing turf. Owners can only update their own turfs.

---

## 3. List All Turfs (Any authenticated user)

```
curl --location 'http://localhost:8080/api/v1/turfs' \
  --header 'Authorization: Bearer <any_authenticated_token>'
```

Returns every turf regardless of status.

---

## 4. List Turfs by Owner (Any authenticated user)

```
curl --location 'http://localhost:8080/api/v1/turfs/owner/1' \
  --header 'Authorization: Bearer <any_authenticated_token>'
```

Shows all turfs owned by the specified owner.

---

## 5. List Approved Turfs (Optional indoor filter, any authenticated user)

```
curl --location 'http://localhost:8080/api/v1/turfs/approved?indoor=true' \
  --header 'Authorization: Bearer <any_authenticated_token>'
```

Returns only turfs that have been approved. Use `?indoor=true|false` to filter.

---

## 6. Add Slot to Turf (OWNER or ADMIN)

```
curl --location 'http://localhost:8080/api/v1/turfs/5/slots' \
  --header 'Content-Type: application/json' \
  --header 'Authorization: Bearer <owner_or_admin_token>' \
  --data '{
    "startTime": "2025-11-10T08:00:00",
    "endTime": "2025-11-10T09:30:00",
    "price": 750.00
  }'
```

Adds a playable slot. Times must be ISO-8601 without timezone suffix.

---

## 7. List Slots for a Turf (Any authenticated user)

```
curl --location 'http://localhost:8080/api/v1/turfs/5/slots' \
  --header 'Authorization: Bearer <any_authenticated_token>'
```

Lists every slot configured for the turf.

---

## 8. List Pending Turfs (ADMIN only)

```
curl --location 'http://localhost:8080/api/v1/turfs/admin/pending' \
  --header 'Authorization: Bearer <admin_token>'
```

Admin dashboard view of turfs waiting for approval/rejection.

---

## 9. Change Turf Status (ADMIN only)

```
curl --location --request PATCH 'http://localhost:8080/api/v1/turfs/admin/5/status' \
  --header 'Content-Type: application/json' \
  --header 'Authorization: Bearer <admin_token>' \
  --data '{
    "status": "APPROVED",
    "remarks": "Meets safety standards."
  }'
```

Approves or rejects a turf. Valid `status` values: `PENDING`, `APPROVED`, `REJECTED`.

---

### Notes

- All routes require authentication; gateway enforces role-based access.
- Use `auth-service` login to obtain JWTs for different roles.
- Adjust IDs (`ownerId`, `turfId`) and payloads to match your data.

