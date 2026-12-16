# Auth Module — API Documentation

Share this file with frontend developers integrating the Auth module.

---

## Base URL

```
{baseUrl} = http://localhost:8080
```

All auth endpoints are under:

```
{baseUrl}/api/v1/auth
```

Replace `{baseUrl}` with the deployed environment host when not running locally.

| Environment | Example base URL |
|-------------|------------------|
| Local       | `http://localhost:8080` |
| Staging     | `https://staging.example.com` |
| Production  | `https://api.example.com` |

---

## Common conventions

| Item | Detail |
|------|--------|
| Content-Type | `application/json` for all request bodies |
| Accept | `application/json` |
| Auth scheme | `Authorization: Bearer {accessToken}` |
| Access token TTL | **15 minutes** (`900000` ms) |
| Refresh token TTL | **7 days** (`604800000` ms) |
| Session model | Stateless JWT (no cookies / server sessions) |
| Email handling | Emails are normalized to **lowercase** on the server |

### Public vs protected

| Auth required? | Endpoints |
|----------------|-----------|
| **No** (public) | `POST /register`, `POST /login`, `POST /refresh`, `POST /validate`, `POST /forgot-password`, `POST /verify-reset-otp`, `POST /reset-password` |
| **Yes** (Bearer access token) | `GET /me`, `POST /logout`, `POST /change-password` |

### Standard success / error shapes

**Business error** (e.g. invalid credentials, OTP failed):

- HTTP status: `409 Conflict`
- Body:

```json
{
  "message": "Human-readable error message"
}
```

**Validation error** (missing/invalid fields — Jakarta Bean Validation):

- HTTP status: typically `400 Bad Request`
- Ensure required fields and formats match the request schemas below before calling the API.

**Unauthorized** (missing/invalid access token on protected routes):

- HTTP status: `401 Unauthorized`

---

## Shared response: `AuthResponse`

Returned by **register**, **login**, **refresh**, and **reset-password**.

```json
{
  "userID": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
  "email": "jane@example.com",
  "firstName": "Jane",
  "lastName": "Doe",
  "accessToken": "<jwt>",
  "refreshToken": "<opaque-refresh-token>",
  "tokenType": "Bearer"
}
```

| Field | Type | Notes |
|-------|------|-------|
| `userID` | UUID string | Note the capital `ID` in the JSON key |
| `email` | string | |
| `firstName` | string | |
| `lastName` | string | |
| `accessToken` | string | Use in `Authorization: Bearer ...` |
| `refreshToken` | string | Store securely; required for refresh & logout |
| `tokenType` | string | Always `"Bearer"` |

**Frontend storage guidance**

- Prefer secure storage for `refreshToken` (e.g. httpOnly cookie via BFF, or secure device storage on mobile).
- Keep `accessToken` in memory when possible; refresh when API calls return `401`.
- On **refresh**, the old refresh token is **rotated** (revoked). Always replace both tokens with the new pair from the response.

---

## Endpoints

### 1. Register

Create a new user account and receive tokens (auto-login).

| | |
|--|--|
| **Method** | `POST` |
| **URL** | `{baseUrl}/api/v1/auth/register` |
| **Auth** | None |
| **Path / query params** | None |

**Headers**

```
Content-Type: application/json
```

**Request body**

```json
{
  "firstName": "Jane",
  "lastName": "Doe",
  "email": "jane@example.com",
  "phoneNumber": "9876543210",
  "password": "secret123"
}
```

| Field | Type | Required | Validation |
|-------|------|----------|------------|
| `firstName` | string | Yes | Not blank, max 100 |
| `lastName` | string | Yes | Not blank, max 100 |
| `email` | string | Yes | Valid email, max 150 |
| `phoneNumber` | string | No | Max 10 |
| `password` | string | Yes | Min 8, max 100 |

**Success response** — `201 Created`

```json
{
  "userID": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
  "email": "jane@example.com",
  "firstName": "Jane",
  "lastName": "Doe",
  "accessToken": "<jwt>",
  "refreshToken": "<opaque-refresh-token>",
  "tokenType": "Bearer"
}
```

**Possible errors**

| Status | Message example |
|--------|-----------------|
| `409` | `Email already registered` |

---

### 2. Login

| | |
|--|--|
| **Method** | `POST` |
| **URL** | `{baseUrl}/api/v1/auth/login` |
| **Auth** | None |
| **Path / query params** | None |

**Headers**

```
Content-Type: application/json
```

**Request body**

```json
{
  "email": "jane@example.com",
  "password": "secret123"
}
```

| Field | Type | Required | Validation |
|-------|------|----------|------------|
| `email` | string | Yes | Valid email |
| `password` | string | Yes | Not blank |

**Success response** — `200 OK` → `AuthResponse` (see shared shape above)

**Possible errors**

| Status | Message example |
|--------|-----------------|
| `409` | `Invalid email or password` |
| `409` | `Account is inactive` |

---

### 3. Refresh tokens

Issue a new access + refresh token pair. The previous refresh token is **revoked** (rotation).

| | |
|--|--|
| **Method** | `POST` |
| **URL** | `{baseUrl}/api/v1/auth/refresh` |
| **Auth** | None |
| **Path / query params** | None |

**Headers**

```
Content-Type: application/json
```

**Request body**

```json
{
  "refreshToken": "<opaque-refresh-token>"
}
```

| Field | Type | Required |
|-------|------|----------|
| `refreshToken` | string | Yes |

**Success response** — `200 OK` → `AuthResponse`

**Possible errors**

| Status | Message example |
|--------|-----------------|
| `409` | `Invalid refresh token` |
| `409` | `Refresh token expired` |
| `409` | `Account is inactive` |

**Frontend note:** After a successful refresh, discard the old refresh token and persist the new `accessToken` + `refreshToken`.

---

### 4. Validate access token

Check whether an access token is still valid (useful for app bootstrap / route guards).

| | |
|--|--|
| **Method** | `POST` |
| **URL** | `{baseUrl}/api/v1/auth/validate` |
| **Auth** | None |
| **Path / query params** | None |

**Headers**

```
Content-Type: application/json
```

**Request body**

```json
{
  "accessToken": "<jwt>"
}
```

| Field | Type | Required |
|-------|------|----------|
| `accessToken` | string | Yes |

**Success response** — `200 OK`

Valid token:

```json
{
  "valid": true,
  "expired": false,
  "userId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
  "email": "jane@example.com",
  "expiresAt": "2026-03-16T10:15:00Z"
}
```

Expired / invalid token:

```json
{
  "valid": false,
  "expired": true,
  "userId": null,
  "email": null,
  "expiresAt": null
}
```

| Field | Type | Notes |
|-------|------|-------|
| `valid` | boolean | Token signature OK and not expired |
| `expired` | boolean | True when expired or unusable |
| `userId` | UUID \| null | Present when valid |
| `email` | string \| null | Present when valid |
| `expiresAt` | ISO-8601 instant \| null | May be present for expired-but-parseable tokens |

---

### 5. Get current user (`/me`)

| | |
|--|--|
| **Method** | `GET` |
| **URL** | `{baseUrl}/api/v1/auth/me` |
| **Auth** | **Required** — Bearer access token |
| **Path / query params** | None |
| **Request body** | None |

**Headers**

```
Authorization: Bearer {accessToken}
```

**Success response** — `200 OK`

```json
{
  "userId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
  "email": "jane@example.com",
  "firstName": "Jane",
  "lastName": "Doe"
}
```

**Possible errors**

| Status | When |
|--------|------|
| `401` | Missing/invalid/expired access token |

---

### 6. Logout

Revokes the given refresh token. Requires a valid access token as well (endpoint is protected).

| | |
|--|--|
| **Method** | `POST` |
| **URL** | `{baseUrl}/api/v1/auth/logout` |
| **Auth** | **Required** — Bearer access token |
| **Path / query params** | None |

**Headers**

```
Authorization: Bearer {accessToken}
Content-Type: application/json
```

**Request body**

```json
{
  "refreshToken": "<opaque-refresh-token>"
}
```

| Field | Type | Required |
|-------|------|----------|
| `refreshToken` | string | Yes |

**Success response** — `200 OK`

```json
{
  "message": "Logged out successfully"
}
```

**Frontend note:** Clear local `accessToken` and `refreshToken` after logout regardless of response. If the access token is already expired, call logout may fail with `401` — still clear client-side session, or refresh first then logout.

---

### 7. Change password (authenticated)

| | |
|--|--|
| **Method** | `POST` |
| **URL** | `{baseUrl}/api/v1/auth/change-password` |
| **Auth** | **Required** — Bearer access token |
| **Path / query params** | None |

**Headers**

```
Authorization: Bearer {accessToken}
Content-Type: application/json
```

**Request body**

```json
{
  "currentPassword": "oldSecret1",
  "newPassword": "newSecret1",
  "confirmPassword": "newSecret1"
}
```

| Field | Type | Required | Validation |
|-------|------|----------|------------|
| `currentPassword` | string | Yes | Not blank |
| `newPassword` | string | Yes | Min 8, max 100 |
| `confirmPassword` | string | Yes | Must match `newPassword` |

**Success response** — `200 OK`

```json
{
  "message": "Password updated successfully"
}
```

**Side effect:** All active refresh tokens for the user are **revoked**. Frontend should force re-login or immediately obtain a new session (user must log in again with the new password).

**Possible errors**

| Status | Message example |
|--------|-----------------|
| `401` | `Unauthorized` (no authenticated user) |
| `409` | `New password and confirm password do not match` |
| `409` | `Old password is incorrect` |
| `409` | `New password must be different from old password` |

---

### 8. Forgot password — request OTP

Starts the password-reset flow. Sends a 6-digit OTP to the user's email **if** an active account exists.

| | |
|--|--|
| **Method** | `POST` |
| **URL** | `{baseUrl}/api/v1/auth/forgot-password` |
| **Auth** | None |
| **Path / query params** | None |

**Headers**

```
Content-Type: application/json
```

**Request body**

```json
{
  "email": "jane@example.com"
}
```

| Field | Type | Required | Validation |
|-------|------|----------|------------|
| `email` | string | Yes | Valid email |

**Success response** — `200 OK` (always this shape when the request is valid)

```json
{
  "message": "If an account exists for that email, a reset code has been sent."
}
```

**Important:** The API **does not reveal** whether the email is registered. Always show a generic success UI after this call.

---

### 9. Verify reset OTP

Verifies the email OTP and returns a short-lived `resetToken` used in the next step.

| | |
|--|--|
| **Method** | `POST` |
| **URL** | `{baseUrl}/api/v1/auth/verify-reset-otp` |
| **Auth** | None |
| **Path / query params** | None |

**Headers**

```
Content-Type: application/json
```

**Request body**

```json
{
  "email": "jane@example.com",
  "code": "123456"
}
```

| Field | Type | Required | Validation |
|-------|------|----------|------------|
| `email` | string | Yes | Valid email |
| `code` | string | Yes | Exactly **6 digits** (`^[0-9]{6}$`) |

**Success response** — `200 OK`

```json
{
  "resetToken": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
  "message": "OTP verified successfully"
}
```

| Field | Type | Notes |
|-------|------|-------|
| `resetToken` | string (UUID) | Required for `reset-password`; expires in **10 minutes** |
| `message` | string | |

**Possible errors**

| Status | Message example |
|--------|-----------------|
| `409` | `Invalid or expired code` |
| `409` | `Too many invalid attempts. Request a new code.` |

---

### 10. Reset password

Sets a new password using the `resetToken` from OTP verification. On success, returns a fresh `AuthResponse` (**auto-login**).

| | |
|--|--|
| **Method** | `POST` |
| **URL** | `{baseUrl}/api/v1/auth/reset-password` |
| **Auth** | None |
| **Path / query params** | None |

**Headers**

```
Content-Type: application/json
```

**Request body**

```json
{
  "email": "jane@example.com",
  "resetToken": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
  "newPassword": "newSecret1",
  "confirmPassword": "newSecret1"
}
```

| Field | Type | Required | Validation |
|-------|------|----------|------------|
| `email` | string | Yes | Valid email (must match the account that requested reset) |
| `resetToken` | string | Yes | From `verify-reset-otp` |
| `newPassword` | string | Yes | Min 8, max 100 |
| `confirmPassword` | string | Yes | Must match `newPassword` |

**Success response** — `200 OK` → `AuthResponse`

**Side effects**

- Password is updated.
- Reset token is marked used; other outstanding reset tokens for the user are invalidated.
- All existing refresh sessions are revoked.
- New access + refresh tokens are issued (treat like a login).

**Possible errors**

| Status | Message example |
|--------|-----------------|
| `409` | `New password and confirm password do not match` |
| `409` | `Invalid or expired reset token` |
| `409` | `New password must be different from old password` |

---

## Forgot password flow — frontend instructions

Use a **3-step wizard**. Do not skip steps or reuse tokens across steps incorrectly.

```
[1] Enter email
        │
        ▼
 POST /forgot-password
        │
        ▼
[2] Enter 6-digit OTP from email
        │
        ▼
 POST /verify-reset-otp  →  resetToken
        │
        ▼
[3] Enter new password + confirm
        │
        ▼
 POST /reset-password  →  AuthResponse (auto-login)
        │
        ▼
 Persist tokens & navigate to authenticated home
```

### Step rules

1. **Forgot password (`/forgot-password`)**
   - Always show the same success message, even if the email is unknown (anti-enumeration).
   - Inform the user to check inbox/spam for a **6-digit code**.
   - OTP validity: **10 minutes**.
   - Requesting again invalidates previous unused OTPs for that user.

2. **Verify OTP (`/verify-reset-otp`)**
   - Collect the same `email` used in step 1 plus the 6-digit `code`.
   - On success, store `resetToken` in **component/app memory only** (do not put it in the URL query string or localStorage long-term).
   - `resetToken` validity: **10 minutes** from verification time.
   - Wrong codes count toward a limit of **5 attempts**. After that, show an error and send the user back to step 1 to request a new code.
   - Do not proceed to the password form until OTP verification succeeds.

3. **Reset password (`/reset-password`)**
   - Send `email` + `resetToken` + `newPassword` + `confirmPassword`.
   - Client-side: confirm passwords match and enforce min length 8 before calling the API.
   - On success, treat the response like a login: save `accessToken` / `refreshToken` and route the user into the app.
   - Clear any in-memory `resetToken` after success or on failure that indicates expiry.
   - If `resetToken` expired, restart from step 1 (request a new OTP).

### UX recommendations

| Topic | Guidance |
|-------|----------|
| Resend OTP | Call `/forgot-password` again with the same email; restart the OTP timer (10 min). |
| Timer UI | Show a countdown for OTP (10 min) and optionally for reset-token (10 min after verify). |
| Attempt limit | After “Too many invalid attempts…”, disable verify and prompt “Request a new code”. |
| Security copy | Never display whether an email is registered. |
| Auto-login | After reset, user is already authenticated — no need to send them to the login screen unless product prefers that. |
| Session wipe | After password change or reset, previous sessions are invalid; other devices must log in again. |

---

## Recommended token usage on protected APIs

```
Authorization: Bearer {accessToken}
```

Typical client flow for authenticated calls:

1. Call API with access token.
2. On `401`, call `POST /api/v1/auth/refresh` with stored refresh token.
3. Retry original request with the new access token.
4. If refresh fails, clear session and redirect to login.

---

## Quick endpoint index

| Method | Path | Auth | Summary |
|--------|------|------|---------|
| `POST` | `/api/v1/auth/register` | Public | Register + tokens |
| `POST` | `/api/v1/auth/login` | Public | Login + tokens |
| `POST` | `/api/v1/auth/refresh` | Public | Rotate tokens |
| `POST` | `/api/v1/auth/validate` | Public | Validate access token |
| `GET`  | `/api/v1/auth/me` | Bearer | Current user profile |
| `POST` | `/api/v1/auth/logout` | Bearer | Revoke refresh token |
| `POST` | `/api/v1/auth/change-password` | Bearer | Change password |
| `POST` | `/api/v1/auth/forgot-password` | Public | Send reset OTP email |
| `POST` | `/api/v1/auth/verify-reset-otp` | Public | Verify OTP → resetToken |
| `POST` | `/api/v1/auth/reset-password` | Public | Set new password + auto-login |

---

## Timing / limits cheat sheet

| Item | Value |
|------|-------|
| Access token lifetime | 15 minutes |
| Refresh token lifetime | 7 days |
| Password reset OTP lifetime | 10 minutes |
| Reset token lifetime (after OTP verify) | 10 minutes |
| Max OTP verify attempts per token | 5 |
| Password min length | 8 characters |

---

*Generated for Gym Management System — Auth module.*
