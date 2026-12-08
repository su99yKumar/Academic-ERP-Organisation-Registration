# Viva and demonstration guide

## 5–8 minute demonstration

1. Start PostgreSQL, Keycloak, Spring Boot and Vite; show faculty the login page and real Google sign-in with Admin.
2. Explain why Google is brokered through Keycloak: required Google identity plus first-party signed JWT for the ERP API. Show `/api/me` response and role, not the token.
3. List seed organisations, search case-insensitively by HR/city, open full details. Register a unique record, modify its address, verify search and persistence, then delete it with confirmation.
4. Show exception flows: empty form, invalid email, duplicate, stale edit from two tabs, non-existent ID. Demonstrate direct Postman missing token (401) and invalid request (400).
5. Sign out and sign in with separate Google Normal User. Demonstrate view/search, no edit/delete/create. Use Postman with Normal token to demonstrate 403 on POST/PUT/DELETE. This proves backend, not just UI, enforces authorization.
6. Open DATABASE_DESIGN.pdf; explain one organisation aggregate, stable key, unique index, JPA fields, version, Flyway scripts. Explain downstream alumni and placement references are out of scope.
7. Show test results from your actual local execution, and be ready to modify a field in the source.

## Likely questions and answers

**What is your use case?** Section 8.1 lets authorized outreach employees register, view, search, edit and delete organisations with HR contacts and addresses.

**Why two roles?** Faculty mandates Admin and Normal User with different Google emails. Because permissions are unspecified, Admin has CRUD and Normal has read/search. Both must be outreach approved.

**What is the architecture?** React SPA calls JSON REST endpoints. Spring controller validates DTO, service applies business rules and transactions, repository uses JPA/Hibernate, PostgreSQL stores rows. Security filters run before controllers.

**OAuth versus OIDC?** OAuth delegates access; OpenID Connect adds authenticated identity via identity claims and ID token. Google identifies the user; Keycloak brokers it and issues ERP access tokens. API uses access token, not ID token.

**Why PKCE?** Public browser client cannot protect a secret. It creates a random verifier and S256 challenge; code redemption requires the verifier. State and nonce defend login integrity. Keycloak JS handles protocol, not custom crypto.

**JWT validation?** Nimbus verifies signature using Keycloak public JWKS; validators check issuer, timestamp, required expiry, audience, azp and Bearer type. Backend maps verified email plus matching realm role to authorities; an unapproved account gets no role.

**401 versus 403?** 401 means no valid authentication; 403 means authenticated but insufficient permissions. Normal can GET but cannot POST/PUT/DELETE.

**Why no CSRF token on API?** API only accepts explicit bearer headers and no session cookies; browser doesn't automatically attach access token cross-site. Keycloak has its own login protections. CORS is not authentication.

**Where are tokens kept?** Keycloak JS adapter memory; refreshed near expiration. App stores no passwords, secrets or tokens in localStorage. Logout ends provider session, but already issued JWTs can work until expiry.

**Why use DTO?** Avoid exposing internal JPA entity and control request fields/validation. Response adds generated ID/version/timestamps; request has only editable fields and update version.

**What prevents duplicates?** Service checks normalized names and returns 409. PostgreSQL unique index on lower(trim(name)) handles race conditions. Transaction rollback preserves integrity.

**What prevents lost updates?** JPA @Version plus current version in update/delete. Stale changes yield 409. Two valid requests cannot silently overwrite each other when version changes.

**How is search implemented?** JPQL locate on lowercased fields with bound query, not SQL string concatenation. `%` is literal. Server pagination limits returned rows.

**Why one table?** Only one primary HR contact and address per organisation assumed. No separate lifecycle specified, so they belong to the aggregate. For multiple contacts, add a Contact entity and foreign key.

**How does data persist?** Flyway creates/constraints/seeds once; Hibernate validate checks schema rather than recreating it. Named volume survives ordinary Docker stops.

**Why not implement alumni/placement?** Assignment only Section 8.1. Stable ID allows later FK references; future shared DB must enforce restrict/delete policy for referenced rows.

**Where is error handling?** Bean Validation, JsonConfig, domain ApiException, @RestControllerAdvice, SecurityConfig's filter handlers. UI form and directory display messages without raw stack traces.

**How were tests designed?** Mockito unit tests for rules, MockMvc for security/status/body, H2 for JPA flow, Vitest for React form/auth/directory, real PostgreSQL and Google acceptance tests manual. Only standalone Node tests and syntax checks were executed in generation environment; show your local verification.

## Faculty change requests — files to modify

| Requested feature | Change points |
|---|---|
| New required field (e.g., registration number) | Flyway V4 migration, Organisation entity, request/response DTO, validation and UI fields, tests, PDF/RTM/API docs |
| Search by extra field | Repository search query, Directory placeholder, test case |
| Normal User may register | Explicit faculty approval; adjust SecurityConfig HTTP rules AND service @PreAuthorize, UI role gates, role tests/docs |
| Multiple HR contacts | New Contact entity/repository, FK migration, aggregate DTO and service, dynamic form and detail view, concurrency and validation tests |
| Prevent delete when placement exists | Add placement FK RESTRICT in integration DB, catch conflict with appropriate message; do not implement placement module just for demo |
| Change identity provider or accounts | Keycloak realm/provider, backend env allowlist and provider role assignment, rerun auth tests |
