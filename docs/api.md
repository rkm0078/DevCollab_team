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

## Projects

Send the login token as `Authorization: Bearer <jwt>` for both endpoints.

`POST /api/projects` accepts a nonblank name of up to 150 characters.

```json
{"name":"Portfolio Sprint"}
```

The server returns `201 Created` with the generated ID and the caller's role.

```json
{"id":7,"name":"Portfolio Sprint","role":"OWNER"}
```

Use the returned `id` as `projectId` for the React detail route.
`GET /api/projects` returns the caller's memberships with project summaries.

```json
[{"id":7,"name":"Portfolio Sprint","role":"OWNER"}]
```

An account without memberships receives `[]`. An invalid name returns `400`.
Unauthenticated requests return `401`.

To create an OWNER fixture, register and log in as Mira, then send the example
POST with Mira's token. Save the returned project ID and Mira's registration ID.
Use those values in the following query to check the persisted fixture.

```sql
SELECT p.id, p.name, m.user_id, m.role
FROM projects p
JOIN project_members m ON m.project_id = p.id
WHERE p.id = 7 AND m.user_id = 11;
```

Use a second account's token to confirm its list stays empty until it has a
membership. The PostgreSQL-backed `ProjectIntegrationTest` checks two isolated
owners, an unrelated account, persisted OWNER rows, and transaction rollback.
