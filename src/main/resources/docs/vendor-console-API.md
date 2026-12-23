# GMS Vendor Console — API Reference

Frontend wiring guide for the **Vendor Console** (`platformRole`: `VENDOR` or `VENDOR_ADMIN`).

---

## 1. Base configuration

| Item | Value |
|------|--------|
| Base URL (local) | `http://localhost:8080` |
| API prefix | `/api/v1` |
| Content-Type | `application/json` |
| Auth scheme | Bearer JWT (`Authorization: Bearer <accessToken>`) |

### Collection / env variables (suggested)

| Variable | Example |
|----------|---------|
| `baseUrl` | `http://localhost:8080` |
| `accessToken` | from login response |
| `requestId` | contact request UUID |
| `gymId` | gym UUID |
| `userId` | vendor user UUID |
| `inviteToken` | from invite email link (`?token=...`) |

### Seed vendor (local / after Flyway V23)

| Field | Value |
|-------|--------|
| Email | `vendor.admin@gms.local` |
| Password | `Vendor@12345` |
| Role | `VENDOR_ADMIN` |

---

## 2. Auth rules for vendor console

| Endpoint pattern | Auth |
|------------------|------|
| `/api/v1/auth/login` | Public |
| `/api/v1/auth/accept-invite` | Public |
| `/api/v1/auth/refresh` | Public (body has refresh token) |
| `/api/v1/auth/me` | Bearer |
| `/api/v1/public/**` | Public |
| `/api/v1/vendor/**` | Bearer — caller must be `VENDOR` or `VENDOR_ADMIN` |

**Frontend redirect after login / `/me`:**

- `platformRole` ∈ `VENDOR` | `VENDOR_ADMIN` → Vendor Console UI  
- otherwise → Gym SaaS UI (not covered in this doc)

Non-vendor tokens calling `/api/v1/vendor/**` receive a business error (e.g. `"Vendor access required"`).

---

## 3. Enums used by vendor APIs

### Contact request status

| Value | Meaning |
|-------|---------|
| `NEW` | Submitted from public contact form |
| `IN_REVIEW` | Vendor is reviewing |
| `CONVERTED` | Gym + owner created; linked via `convertedGymId` |
| `REJECTED` | Closed with `rejectionReason` |

### Gym status

| Value | Meaning |
|-------|---------|
| `PENDING_OWNER_ACTIVATION` | Gym created; owner not activated yet |
| `ACTIVE` | Owner accepted invite |
| `SUSPENDED` | Suspended by vendor / ops |

### User status

| Value | Meaning |
|-------|---------|
| `INVITED` | Invite sent; password not set |
| `ACTIVE` | Can log in |
| `DISABLED` | Login blocked |

### Platform role

| Value | Meaning |
|-------|---------|
| `VENDOR` | Vendor console user |
| `VENDOR_ADMIN` | Can create other `VENDOR_ADMIN` users |

---

## 4. Shared headers

### Public requests

```http
Content-Type: application/json
```

### Authenticated vendor requests

```http
Authorization: Bearer {{accessToken}}
Content-Type: application/json
```

---

## 5. Auth APIs (needed by vendor console)

### 5.1 Login

| | |
|--|--|
| **Method / Path** | `POST /api/v1/auth/login` |
| **Auth** | Public |
| **Query / Path params** | None |

**Request body**

```json
{
  "email": "vendor.admin@gms.local",
  "password": "Vendor@12345"
}
```

**Response `200`**

```json
{
  "userID": "11111111-1111-1111-1111-111111111111",
  "email": "vendor.admin@gms.local",
  "firstName": "Vendor",
  "lastName": "Admin",
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "raw-refresh-token-string",
  "tokenType": "Bearer",
  "platformRole": "VENDOR_ADMIN",
  "gymId": null,
  "gymRole": null,
  "status": "ACTIVE"
}
```

**Notes**

- Store `accessToken` (and optionally `refreshToken`).
- If `status` is `INVITED`, login fails — user must accept invite first.

---

### 5.2 Current user (`/me`)

| | |
|--|--|
| **Method / Path** | `GET /api/v1/auth/me` |
| **Auth** | Bearer |
| **Query / Path params** | None |
| **Request body** | None |

**Response `200`**

```json
{
  "userId": "11111111-1111-1111-1111-111111111111",
  "email": "vendor.admin@gms.local",
  "firstName": "Vendor",
  "lastName": "Admin",
  "platformRole": "VENDOR_ADMIN",
  "gymId": "",
  "gymRole": "",
  "status": "ACTIVE"
}
```

> Empty strings are used when `gymId` / `gymRole` / `platformRole` are absent (Map serialization).

---

### 5.3 Accept invite (owner or vendor user activation)

| | |
|--|--|
| **Method / Path** | `POST /api/v1/auth/accept-invite` |
| **Auth** | Public |
| **Query / Path params** | None |

**Request body**

```json
{
  "token": "{{inviteToken}}",
  "newPassword": "Owner@12345",
  "confirmPassword": "Owner@12345"
}
```

**Response `200`** — same shape as login (`AuthResponse`), auto-login.

**Notes**

- Token comes from invite email: `{frontend}/set-password?token=...`
- Password min length: 8
- On OWNER accept: gym moves from `PENDING_OWNER_ACTIVATION` → `ACTIVE`

---

## 6. Public contact request (feeds vendor “New Requests”)

### 6.1 Create contact request

| | |
|--|--|
| **Method / Path** | `POST /api/v1/public/contact-requests` |
| **Auth** | Public |
| **Query / Path params** | None |

**Request body**

```json
{
  "ownerFirstName": "Sushil",
  "ownerLastName": "Patil",
  "ownerEmail": "sushil@maxfit.com",
  "ownerPhone": "9876543210",
  "ownerCity": "Pune",
  "ownerState": "MH",
  "ownerCountry": "IN",
  "gymName": "MaxFit",
  "gymAddress": "FC Road",
  "gymCity": "Pune",
  "gymState": "MH",
  "gymPhone": "0201234567",
  "gymEmail": "hello@maxfit.com"
}
```

**Required fields:** `ownerFirstName`, `ownerLastName`, `ownerEmail`, `gymName`

**Response `201`**

```json
{
  "requestId": "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa",
  "ownerFirstName": "Sushil",
  "ownerLastName": "Patil",
  "ownerEmail": "sushil@maxfit.com",
  "ownerPhone": "9876543210",
  "ownerCity": "Pune",
  "ownerState": "MH",
  "ownerCountry": "IN",
  "gymName": "MaxFit",
  "gymAddress": "FC Road",
  "gymCity": "Pune",
  "gymState": "MH",
  "gymPhone": "0201234567",
  "gymEmail": "hello@maxfit.com",
  "status": "NEW",
  "notes": null,
  "rejectionReason": null,
  "handledByUserId": null,
  "convertedGymId": null,
  "createdAt": "2026-12-21T10:00:00Z",
  "updatedAt": "2026-12-21T10:00:00Z"
}
```

---

## 7. Vendor dashboard

### 7.1 Get dashboard

| | |
|--|--|
| **Method / Path** | `GET /api/v1/vendor/dashboard` |
| **Auth** | Bearer (VENDOR / VENDOR_ADMIN) |
| **Query / Path params** | None |
| **Request body** | None |

**Response `200`**

```json
{
  "newRequests": 1,
  "totalGyms": 3,
  "activeGyms": 1,
  "pendingActivationGyms": 1,
  "suspendedGyms": 1,
  "latestRequests": [
    {
      "requestId": "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa",
      "ownerFirstName": "Sushil",
      "ownerLastName": "Patil",
      "ownerEmail": "sushil@maxfit.com",
      "ownerPhone": "9876543210",
      "ownerCity": "Pune",
      "ownerState": "MH",
      "ownerCountry": "IN",
      "gymName": "MaxFit",
      "gymAddress": "FC Road",
      "gymCity": "Pune",
      "gymState": "MH",
      "gymPhone": "0201234567",
      "gymEmail": "hello@maxfit.com",
      "status": "NEW",
      "notes": null,
      "rejectionReason": null,
      "handledByUserId": null,
      "convertedGymId": null,
      "createdAt": "2026-12-21T10:00:00Z",
      "updatedAt": "2026-12-21T10:00:00Z"
    }
  ],
  "pendingInvites": [
    {
      "email": "meera@forge.fit",
      "firstName": "Meera",
      "lastName": "Iyer",
      "expiresAt": "2026-12-24T10:00:00Z",
      "createdAt": "2026-12-21T10:00:00Z"
    }
  ]
}
```

**UI mapping**

| Card / list | Field |
|-------------|--------|
| New requests | `newRequests` |
| Total gyms | `totalGyms` |
| Active | `activeGyms` |
| Pending activation | `pendingActivationGyms` |
| Suspended | `suspendedGyms` |
| Latest requests panel | `latestRequests` |
| Pending invites panel | `pendingInvites` |

---

## 8. Contact requests (vendor)

### 8.1 List contact requests

| | |
|--|--|
| **Method / Path** | `GET /api/v1/vendor/contact-requests` |
| **Auth** | Bearer (VENDOR / VENDOR_ADMIN) |

**Query params**

| Param | Type | Required | Description |
|-------|------|----------|-------------|
| `status` | string enum | No | `NEW` \| `IN_REVIEW` \| `CONVERTED` \| `REJECTED` |
| `search` | string | No | Matches owner name/email, gym name, city |

**Example**

```http
GET /api/v1/vendor/contact-requests?status=NEW&search=MaxFit
Authorization: Bearer {{accessToken}}
```

**Response `200`** — array of `ContactRequestResponse` (see §6.1).

---

### 8.2 Get contact request by id

| | |
|--|--|
| **Method / Path** | `GET /api/v1/vendor/contact-requests/{requestId}` |
| **Auth** | Bearer |
| **Path params** | `requestId` (UUID) |
| **Request body** | None |

**Response `200`** — single `ContactRequestResponse`.

---

### 8.3 Update contact request status

| | |
|--|--|
| **Method / Path** | `PATCH /api/v1/vendor/contact-requests/{requestId}/status` |
| **Auth** | Bearer |
| **Path params** | `requestId` (UUID) |

**Allowed `status` values on this endpoint:** `IN_REVIEW` | `REJECTED`  
(`CONVERTED` is set automatically when creating a gym with `contactRequestId`.)

**Request — mark in review**

```json
{
  "status": "IN_REVIEW",
  "notes": "Called owner, verifying documents"
}
```

**Request — reject**

```json
{
  "status": "REJECTED",
  "notes": "Incomplete information",
  "rejectionReason": "Could not verify gym address"
}
```

| Field | Required | Notes |
|-------|----------|-------|
| `status` | Yes | `IN_REVIEW` or `REJECTED` only |
| `notes` | No | Internal notes |
| `rejectionReason` | Yes if `REJECTED` | Required by backend |

**Response `200`** — updated `ContactRequestResponse`.

**UI rules**

| Current status | Allowed actions |
|----------------|-----------------|
| `NEW` | Mark in review, Reject, Create gym |
| `IN_REVIEW` | Reject, Create gym, update notes |
| `CONVERTED` | View only (no status patch / no re-convert) |
| `REJECTED` | View only (manual “Add gym” without linking is OK) |

---

## 9. Gyms (vendor)

### 9.1 Create gym + owner (wizard submit)

| | |
|--|--|
| **Method / Path** | `POST /api/v1/vendor/gyms` |
| **Auth** | Bearer |
| **Query / Path params** | None |

Creates gym + OWNER user + `gym_users` row + invite in **one transaction**.

**Request body**

```json
{
  "contactRequestId": "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa",
  "gym": {
    "gymName": "MaxFit",
    "email": "hello@maxfit.com",
    "phoneNumber": "0201234567",
    "address": "FC Road",
    "city": "Pune",
    "state": "MH",
    "country": "IN",
    "pincode": "411001"
  },
  "owner": {
    "firstName": "Sushil",
    "lastName": "Patil",
    "email": "sushil@maxfit.com",
    "phoneNumber": "9876543210",
    "city": "Pune",
    "state": "MH"
  }
}
```

| Field | Required | Notes |
|-------|----------|-------|
| `contactRequestId` | No | Pass when converting a request → marks request `CONVERTED` |
| `gym.gymName` | Yes | |
| `gym.email` | Yes | |
| `owner.firstName` | Yes | |
| `owner.lastName` | Yes | |
| `owner.email` | Yes | Must not already exist |

**Convert vs Add gym**

| UI action | `contactRequestId` |
|-----------|--------------------|
| Create gym from request detail | Send request UUID (prefill form) |
| Add gym manually | Omit field / `null` |

**Response `201`**

```json
{
  "gymId": "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb",
  "gymName": "MaxFit",
  "status": "PENDING_OWNER_ACTIVATION",
  "email": "hello@maxfit.com",
  "phoneNumber": "0201234567",
  "address": "FC Road",
  "city": "Pune",
  "state": "MH",
  "country": "IN",
  "pincode": "411001",
  "ownerUserId": "cccccccc-cccc-cccc-cccc-cccccccccccc",
  "ownerEmail": "sushil@maxfit.com",
  "ownerFirstName": "Sushil",
  "ownerLastName": "Patil",
  "ownerStatus": "INVITED",
  "inviteEmailSent": true,
  "createdAt": "2026-12-21T10:15:00Z"
}
```

**Notes**

- Owner has **no password** until accept-invite.
- If `inviteEmailSent` is `false`, show “Email failed — use Resend invite”.
- Duplicate owner email or gym name+city → error.

---

### 9.2 List gyms

| | |
|--|--|
| **Method / Path** | `GET /api/v1/vendor/gyms` |
| **Auth** | Bearer |
| **Query / Path params** | None |
| **Request body** | None |

**Response `200`** — array of `VendorGymResponse` (see §9.1).

---

### 9.3 Get gym detail

| | |
|--|--|
| **Method / Path** | `GET /api/v1/vendor/gyms/{gymId}` |
| **Auth** | Bearer |
| **Path params** | `gymId` (UUID) |

**Response `200`** — single `VendorGymResponse`.

**UI tabs (phase 1)**

- **Overview** — gym fields + status  
- **Owner** — owner name/email/status + resend invite when `ownerStatus === "INVITED"`

---

### 9.4 Resend owner invite

| | |
|--|--|
| **Method / Path** | `POST /api/v1/vendor/gyms/{gymId}/owner/resend-invite` |
| **Auth** | Bearer |
| **Path params** | `gymId` (UUID) |
| **Request body** | None |

**Response `200`** — `VendorGymResponse` (includes `inviteEmailSent`).

**UI rules**

- Show **only** when `ownerStatus === "INVITED"`.
- Hide when owner is `ACTIVE`.
- Rotates invite token; previous token becomes invalid.

---

## 10. Vendor users (platform-level)

### 10.1 List vendor users

| | |
|--|--|
| **Method / Path** | `GET /api/v1/vendor/users` |
| **Auth** | Bearer |

**Query params**

| Param | Type | Required | Description |
|-------|------|----------|-------------|
| `role` | string enum | No | `VENDOR` \| `VENDOR_ADMIN` |

**Example**

```http
GET /api/v1/vendor/users?role=VENDOR
Authorization: Bearer {{accessToken}}
```

**Response `200`**

```json
[
  {
    "userId": "dddddddd-dddd-dddd-dddd-dddddddddddd",
    "firstName": "Support",
    "lastName": "One",
    "email": "support1@gms.local",
    "phoneNumber": "9999999999",
    "platformRole": "VENDOR",
    "status": "INVITED",
    "active": true,
    "inviteEmailSent": true,
    "createdAt": "2026-12-21T11:00:00Z"
  }
]
```

> Gym OWNER users are **not** listed here — they appear under Gyms.

---

### 10.2 Create vendor user (invite)

| | |
|--|--|
| **Method / Path** | `POST /api/v1/vendor/users` |
| **Auth** | Bearer |
| **Query / Path params** | None |

**Request body**

```json
{
  "firstName": "Support",
  "lastName": "One",
  "email": "support1@gms.local",
  "phoneNumber": "9999999999",
  "platformRole": "VENDOR"
}
```

| Field | Required | Notes |
|-------|----------|-------|
| `firstName` | Yes | |
| `lastName` | Yes | |
| `email` | Yes | Unique |
| `phoneNumber` | No | |
| `platformRole` | Yes | `VENDOR` or `VENDOR_ADMIN` |

**Permission**

- Any vendor can create `VENDOR`.
- Only `VENDOR_ADMIN` can create `VENDOR_ADMIN`.

**Response `201`** — `VendorUserResponse`.

User is created as `INVITED` with no password; invite email is sent.

---

### 10.3 Update vendor user status

| | |
|--|--|
| **Method / Path** | `PATCH /api/v1/vendor/users/{userId}/status` |
| **Auth** | Bearer |
| **Path params** | `userId` (UUID) |

**Request body**

```json
{
  "status": "DISABLED"
}
```

Allowed: `ACTIVE` | `DISABLED`  
Cannot set `ACTIVE` if user never accepted invite (no password).  
Cannot change your own status.

**Response `200`** — `VendorUserResponse`.

---

### 10.4 Resend vendor user invite

| | |
|--|--|
| **Method / Path** | `POST /api/v1/vendor/users/{userId}/resend-invite` |
| **Auth** | Bearer |
| **Path params** | `userId` (UUID) |
| **Request body** | None |

**Response `200`** — `VendorUserResponse`.

Only when `status === "INVITED"`.

---

### 10.5 Force password reset (vendor user)

| | |
|--|--|
| **Method / Path** | `POST /api/v1/vendor/users/{userId}/force-password-reset` |
| **Auth** | Bearer |
| **Path params** | `userId` (UUID) |
| **Request body** | None |

**Behavior**

- Revokes sessions  
- Sets user back to `INVITED`, clears password  
- Sends a new invite email  

**Response `200`** — `VendorUserResponse`.

---

## 11. Error response shape

Typical business errors are returned via the global handler as:

```json
{
  "message": "Vendor access required"
}
```

(HTTP status may be `409` for many `IllegalArgumentException` cases in the current backend.)

**Common messages**

| Message | When |
|---------|------|
| `Vendor access required` | Non-vendor calls vendor API |
| `Email already registered` / `Owner email already registered` | Duplicate email |
| `A gym with this name already exists in that city` | Duplicate gym |
| `Contact request not found` | Bad `requestId` |
| `Contact request already converted` | Re-convert attempt |
| `Rejected contact request cannot be converted` | Convert after reject |
| `Rejection reason is required` | Reject without reason |
| `Owner has already activated their account` | Resend when not INVITED |
| `Only VENDOR_ADMIN can create another VENDOR_ADMIN` | Role guard |

---

## 12. Endpoint cheat sheet

| Method | Path | Auth |
|--------|------|------|
| POST | `/api/v1/auth/login` | Public |
| GET | `/api/v1/auth/me` | Bearer |
| POST | `/api/v1/auth/accept-invite` | Public |
| POST | `/api/v1/public/contact-requests` | Public |
| GET | `/api/v1/vendor/dashboard` | Vendor |
| GET | `/api/v1/vendor/contact-requests` | Vendor |
| GET | `/api/v1/vendor/contact-requests/{requestId}` | Vendor |
| PATCH | `/api/v1/vendor/contact-requests/{requestId}/status` | Vendor |
| POST | `/api/v1/vendor/gyms` | Vendor |
| GET | `/api/v1/vendor/gyms` | Vendor |
| GET | `/api/v1/vendor/gyms/{gymId}` | Vendor |
| POST | `/api/v1/vendor/gyms/{gymId}/owner/resend-invite` | Vendor |
| GET | `/api/v1/vendor/users` | Vendor |
| POST | `/api/v1/vendor/users` | Vendor |
| PATCH | `/api/v1/vendor/users/{userId}/status` | Vendor |
| POST | `/api/v1/vendor/users/{userId}/resend-invite` | Vendor |
| POST | `/api/v1/vendor/users/{userId}/force-password-reset` | Vendor |

---

## 13. Complete vendor console flow

```text
[Marketing site]
   │
   │  Owner fills Contact form
   ▼
POST /api/v1/public/contact-requests
   → status = NEW
   │
   ▼
[Vendor Console]
   │
   │  1) Login
   ▼
POST /api/v1/auth/login
   → platformRole = VENDOR | VENDOR_ADMIN
   → FE routes to Vendor Console
   │
   │  2) Dashboard triage
   ▼
GET /api/v1/vendor/dashboard
   → newRequests, pending invites, latest requests
   │
   │  3) Review queue
   ▼
GET /api/v1/vendor/contact-requests?status=NEW
GET /api/v1/vendor/contact-requests/{requestId}
   │
   ├─ optional: PATCH .../status  { status: "IN_REVIEW" }
   ├─ optional: PATCH .../status  { status: "REJECTED", rejectionReason: "..." }
   │
   │  4) Convert lead → gym + owner
   ▼
POST /api/v1/vendor/gyms
   body includes contactRequestId + gym + owner
   → gym.status = PENDING_OWNER_ACTIVATION
   → owner.status = INVITED
   → contact request.status = CONVERTED
   → invite email sent (inviteEmailSent flag)
   │
   │  If email failed:
   ▼
POST /api/v1/vendor/gyms/{gymId}/owner/resend-invite
   │
   ▼
[Owner email]
   link → /set-password?token=...
   │
   ▼
POST /api/v1/auth/accept-invite
   → owner ACTIVE, gym ACTIVE
   → owner logs into Gym SaaS UI (not vendor UI)
   │
   ▼
[Optional] Manual gym without a lead
POST /api/v1/vendor/gyms   (omit contactRequestId)
   │
   ▼
[Optional] Invite another vendor teammate
POST /api/v1/vendor/users
   → INVITED vendor accepts via accept-invite
```

### Screen → API map

| Vendor UI screen | Primary APIs |
|------------------|--------------|
| Login | `POST /auth/login` |
| Dashboard | `GET /vendor/dashboard` |
| New Requests list | `GET /vendor/contact-requests` |
| Request detail | `GET /vendor/contact-requests/{id}` + `PATCH .../status` |
| Create gym wizard | `POST /vendor/gyms` |
| Gyms list | `GET /vendor/gyms` |
| Gym detail / Owner tab | `GET /vendor/gyms/{id}` + `POST .../owner/resend-invite` |
| Users | `GET/POST /vendor/users` + status / resend / force-reset |
| Set password (owner/vendor invitee) | `POST /auth/accept-invite` |

---

## 14. Out of scope (phase 1)

- Subscriptions / billing APIs  
- Changing owner email endpoint (UI may show; confirm backend support before wiring)  
- Multi-gym ownership  
- Gym-scoped register (`POST /api/v1/auth/register`) — used by OWNER/MANAGER/TRAINER inside gym SaaS, not vendor console  

---

*Generated for GMS Vendor Console frontend integration. Base path: `/api/v1`.*
