# Auth Service API Reference (Postman / cURL)

All routes are served through the API Gateway at `http://localhost:8080`. Replace `<token>` placeholders with valid JWTs issued by this service. Role requirements are enforced both by the auth service and the gateway.

Roles:
- `USER`: regular end user
- `OWNER`: turf owner (inherits USER permissions)
- `ADMIN`: platform administrator

---

## 1. Register User (public)

```
curl --location 'http://localhost:8080/api/v1/auth/register' \
  --header 'Content-Type: application/json' \
  --data '{
    "email": "newuser@booknplay.com",
    "password": "ChangeMe123!",
    "name": "New User",
    "role": "USER"
  }'
```

Creates a new account. Role must be one of `USER`, `OWNER`, `ADMIN`. Password must satisfy validation rules.

---

## 2. Login (public)

```
curl --location 'http://localhost:8080/api/v1/auth/login' \
  --header 'Content-Type: application/json' \
  --data '{
    "email": "admin@booknplay.com",
    "password": "ChangeMe123!"
  }'
```

Returns a JWT token plus its expiry (in seconds). Use the token in `Authorization: Bearer ...` for subsequent calls.

---

## 3. Get Current User (any authenticated user)

```
curl --location 'http://localhost:8080/api/v1/users/get-current-user' \
  --header 'Authorization: Bearer <any_authenticated_token>'
```

Retrieves the profile of the caller based on the JWT subject/email.

---

## 4. Update Current User Name (any authenticated user)

```
curl --location --request PUT 'http://localhost:8080/api/v1/users/update-name' \
  --header 'Content-Type: application/json' \
  --header 'Authorization: Bearer <any_authenticated_token>' \
  --data '{
    "name": "Updated Display Name"
  }'
```

Changes the display name for the logged-in user.

---

## 5. List All Users (ADMIN only)

```
curl --location 'http://localhost:8080/api/v1/users/all' \
  --header 'Authorization: Bearer <admin_token>'
```

Returns every registered user with their roles and metadata. Restricted to admins.

---

## 6. Change User Role (ADMIN only)

```
curl --location --request PATCH 'http://localhost:8080/api/v1/users/3/role' \
  --header 'Content-Type: application/json' \
  --header 'Authorization: Bearer <admin_token>' \
  --data '{
    "role": "OWNER"
  }'
```

Updates the role of the specified user. Valid roles: `USER`, `OWNER`, `ADMIN`.

---

### Notes

- Tokens expire according to `booknplay.security.jwt.expiry-minutes` (default 120 minutes). Refresh by calling the login endpoint.
- The service seeds a default admin (`admin@booknplay.com` / `ChangeMe123!`) on startup if none exists.
- Validation errors return `400 Bad Request` with detail messages; unauthorized/forbidden responses are `401` / `403`.

