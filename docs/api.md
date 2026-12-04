# API authentication

## Register

`POST /api/auth/register` is public.

```json
{"name":"Mira","email":"mira@example.test","password":"demo-passphrase"}
```

The email is trimmed and lowercased before lookup and storage. The response contains the account `id`, `name`, and normalized `email`.

## Login

`POST /api/auth/login` is public.

```json
{"email":"MIRA@example.test","password":"demo-passphrase"}
```

Successful login returns a signed JWT:

```json
{"token":"<jwt>"}
```

Invalid email/password combinations return `401` with the same response:

```json
{"message":"Invalid credentials"}
```

The JWT subject is the decimal account ID (`sub`). Tokens use issuer `devcollab-api`, are signed with the configured `security.jwt.secret`, and expire after one hour.

## Current account

Send the exact token from login as a bearer token:

```http
Authorization: Bearer <jwt>
```

`GET /api/me` requires authentication and returns the verified account:

```json
{"id":11,"name":"Mira","email":"mira@example.test"}
```

The application principal convention is that `Authentication.getName()` resolves to the verified decimal user ID. Missing, expired, incorrectly signed, or incorrectly issued bearer tokens return `401` on protected routes.
