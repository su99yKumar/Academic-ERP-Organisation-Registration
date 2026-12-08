# Architecture and security

## Component architecture

```mermaid
flowchart LR
  U[Outreach employee] --> R[React JSX SPA]
  R --> K[Keycloak OIDC broker]
  K --> G[Google OAuth and OIDC]
  R -->|Bearer access token| S[Spring Security filter]
  S --> C[REST controller + DTO validation]
  C --> B[Transactional service]
  B --> J[Spring Data JPA repository]
  J --> D[(PostgreSQL organisation)]
  S -->|JWKS signature keys| K
  C --> E[Controller advice]
```

React uses AuthProvider + Protected to gate rendering, Directory to manage query, page, action and panel state, OrganisationForm to validate and submit, OrganisationDetails to display fields, api.js for request/timeout and keycloak.js for token lifecycle. React Router has one protected path; unknown paths return to root. Form state is local, not global. Authentication tokens live in adapter memory, not localStorage. No secret in JS.

Backend layered design: controllers validate DTOs, map statuses and return DTOs; service enforces roles, duplicate/name/version rules and transactions; repository issues parameterized queries; entity represents persistent fields; Flyway manages schema; SecurityConfig validates issuer, signature (Nimbus RS256 default), expiration/time, audience, authorized client and token type, then matches verified email and realm role. Reject missing expiry. CORS allows exact SPA origin, bearer header, JSON; no credentials/cookies. CSRF disabled only for stateless API bearer architecture (not Keycloak login; Keycloak manages its own state). PKCE and nonce/state handled by standard adapter. JsonConfig rejects unexpected types/large strings/documents. RequestSizeFilter rejects oversized declared bodies. Advice sanitizes errors. Postman is separate PKCE public client, exact callback.

## Authentication sequence

```mermaid
sequenceDiagram
  actor User
  participant SPA as React / keycloak-js
  participant KC as Keycloak
  participant G as Google
  participant API as Spring Boot
  User->>SPA: Continue with Google
  SPA->>KC: authorize (state, nonce, S256 challenge)
  KC->>G: Google authorization request
  G->>User: Sign in / consent
  G->>KC: Authorization code at broker callback
  KC->>G: Exchange code using confidential Google client
  G-->>KC: Google identity claims
  KC-->>SPA: Keycloak code at localhost callback
  SPA->>KC: code + PKCE verifier
  KC-->>SPA: access / ID / refresh tokens
  SPA->>API: GET /api/me with Bearer JWT
  API->>KC: Fetch/cache JWKS as needed
  API->>API: Verify signature/iss/exp/aud/azp/typ; check verified email and role
  API-->>SPA: Role and profile OR 401/403
  SPA->>KC: Refresh access token as needed
```

Google and Keycloak tokens have different audiences. The API accepts only Keycloak `erp-api` access JWT issued to `erp-web` or `erp-postman`, never the Google token directly. Keycloak's Google client secret remains on the server; SPA clients are public and use PKCE. Email allowlist is externalized and two accounts must differ. Role assignments happen at provider admin console, not from client-supplied fields. No account/role-management UI is included because it is outside scope. The login flow may provision a Keycloak user without a role, but API denies until explicitly assigned. A role alone is insufficient.

## Organisation workflow

```mermaid
flowchart TD
  A[Login] --> B{Authorized?}
  B -- No --> X[Access denied]
  B -- Yes --> C[List / Search / View]
  C --> D{Admin?}
  D -- No --> C
  D -- Yes --> E[Create or edit form]
  E --> F{UI and API validation}
  F -- Fail --> E
  F -- Pass --> G[Transaction and unique/version checks]
  G -- Conflict --> H[Show 409 and reload]
  G -- OK --> C
  D -- Yes --> I[Delete confirmation]
  I -- Confirm --> G
  I -- Cancel --> C
```

## DB and concurrency

Organisation is a single aggregate; one HR contact and address are embedded fields. Identity primary key remains stable; `@Version` is JPA's optimistic lock. Service checks supplied version before mutation, database update/delete uses version condition. Unique lower(trim(name)) index is authoritative under concurrent creates/updates; service prechecks for clearer error. Transactions roll back exceptions; `saveAndFlush` makes DB conflicts visible before response. Flyway is non-destructive. Standalone module has no related rows; future foreign keys should restrict hard delete or use a policy approved by faculty. No invented placement records. See database design PDF.

## Boundaries and deployment

Local development uses HTTP on loopback, Keycloak start-dev with persistent local dev store, PostgreSQL persistent volume. Production needs HTTPS, proper Keycloak production database, secrets manager, dependency review, rate limiting and deployment configuration. JWTs remain valid until expiry (5 minutes + clock skew) even after provider logout; no immediate revocation claim. UI refreshes 30 seconds before expiry, clears state on 401/refresh failure, does not auto-retry writes after a timeout. Search is paginated; literal substring scan is acceptable for small directory. UI navigation after login returns to root (only protected route). No implementation of unrelated use cases.
