# Requirements analysis — Section 8.1

## Source and scope

Academic ERP Project Usecases, pages 4–5, Section 8.1: outreach employee login; register organisation with HR contact and address; view, search, modify, delete. CSE513B ESD Project Deliverables, page 1: Google OAuth with RBAC and distinct Admin/Normal emails; correct software and error flows; single database design PDF with conceptual class diagram, OR mapping and create/alter/insert SQL; individual normal/exception/role demo and knowledge of changes.

Sections 4.1–4.2 establish university departments and employees; only access provisioning for outreach is needed here. Sections 8.2–8.3 use organisations for alumni employment and 8.4–8.7 use organisation references for placement. No actual downstream tables, offers, alumni, student or employee CRUD are in this standalone use case. Organisation ID is stable even when details change; future modules should reference it with foreign keys and restrict deletion when referenced (not implemented because those tables are out of scope). No ownership restriction is specified: both authorized outreach staff share the directory. No anonymous/public access.

## Functional acceptance criteria

| ID | Requirement | Acceptance criterion |
|---|---|---|
| FR01 | Login as outreach employee | Actual Google consent/sign-in through Keycloak, verified allowlisted email and matching role; /api/me returns correct role; unknown account denied. |
| FR02 | Register organisation | Admin submits valid unique details; HTTP 201 + Location, row persists and appears in list. |
| FR03 | Organisation details | Required name; optional industry and HTTP(S) website stored and retrieved. |
| FR04 | HR contact | Name, email, phone mandatory; invalid format rejected by API and UI. |
| FR05 | Address | Street, city, country mandatory; state/postal optional, all fields stored and returned. |
| FR06 | View | Both roles can list and retrieve detail by ID; missing ID returns 404. |
| FR07 | Search | Case-insensitive literal substring in name, industry, HR name/email/phone, street/city/state/postal/country; empty term lists all; no match is valid empty list; page size bounded. |
| FR08 | Modify | Admin changes any editable field; stable ID, version increments on change; missing/stale/duplicate rejected. |
| FR09 | Delete | Admin confirms; current version required; successful delete 204, record disappears; missing/stale rejected. |
| FR10 | Google OAuth and RBAC | Admin and Normal User use separate emails; Normal can read but mutation denied by API (403). Invalid/missing/expired token 401. |
| FR11 | Error handling | Expected errors produce field messages or 4xx/503, not generic 500; UI retains input on failed mutation except loss of session. |

## Assumptions (faculty has not specified these)

- PostgreSQL selected as relational database; technology and versions in README. Keycloak is a Google identity broker, not a replacement for Google. Admin full access and Normal User read-only (both are explicitly approved outreach staff).
- One primary HR contact and one primary address per organisation (not multiple contacts/offices); no additional legal identifier specified. Required fields: name, HR name/email/phone, address line, city, country. Optional: industry, website, state, postal code. Names normalized by trimming and collapsing whitespace; case-insensitive unique name. Organisations with identical normalized names in different cities are treated as duplicate because no differentiating legal identifier specified. Phone supports international 7–15 digits with optional separators. Postal code remains text for leading zeros and non-Indian formats; no country-specific postal constraints. Website optional HTTP/HTTPS with no credentials, not fetched. Unicode allowed in names/address. Client max lengths mirror database and Bean Validation.
- Hard delete only because no referencing tables exist in scope; in a shared ERP add foreign key RESTRICT or explicitly approved archival policy. Optimistic locking prevents stale overwrite/delete, not an audit history. No payment, placement or alumni workflows.
- Real Google accounts cannot be seeded with invented credentials; faculty/student provisions two accounts, grants realm roles, and configures backend allowlist. Keycloak roles plus verified emails are enforced independently from UI. Users have no local account/password setup in realm.
- Development HTTP loopback only; not production deployment. No arbitrary account access or secret in SPA. Access token is short-lived; revocation at logout does not instantly invalidate already-issued stateless JWTs. No private contact data in seed rows (fictional).

## Non-functional and constraints

Usability: responsive forms, labeled fields, keyboard access, empty/loading/error states, confirmation and duplicate-click guard. Security: Authorization Code+PKCE, verified token signature/issuer/audience/expiry/client/type, RBAC, stateless Bearer API, restricted CORS, no browser token persistence by app, React escaping, parametrized JPQL, no sensitive logging. Reliability: bounded query/input, DB transaction rollback, unique name index, optimistic lock and standard HTTP statuses. Maintainability: controller/service/repository/entity/DTO/config/advice, small React modules, pinned direct versions, migration history. Performance: server pagination 1–50, exact sort order name/id, unique index. Substring query scans rows; acceptable for college-scale data. For a large shared ERP add PostgreSQL trigram index after measuring. Application does not send email or verify actual phone ownership.
