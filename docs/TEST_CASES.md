# Test specifications and local acceptance checklist

Mark each result only after executing. Automated mappings are in TRACEABILITY_MATRIX.md; real Google/PostgreSQL tests are manual. Use a disposable test organisation; leave seed rows intact for demo.

| ID | Scenario / steps | Expected result |
|---|---|---|
| T01 | Admin Google login with assigned role/email | /me 200 ADMIN; all actions enabled |
| T02 | Normal Google login with distinct assigned role/email | /me 200 NORMAL_USER; view/search only |
| T03 | Anonymous, missing or malformed Bearer token | UI login; API 401 |
| T04 | Google account outside allowlist, unverified email, role/email mismatch | 403; no directory data |
| T05 | Admin registers valid unique record with all fields | 201, Location, stable ID/version 0; visible after reload |
| T06 | List and view existing record; normal role too | 200, full details, stable order |
| T07 | Search case variants, HR, city, country, Unicode | Correct literal matching |
| T08 | Search `%`, `_`, apostrophe, no-match, clear | Literal text; no SQL injection; empty list not error; clear restores |
| T09 | Edit valid record, view changes, delete confirmed | 200; version increments on actual change; delete 204; subsequent GET 404 |
| T10 | Empty UI form; direct POST `{}`, empty body, null, whitespace-only | Field errors, 400; no write |
| T11 | Bad HR email/phone, invalid website including javascript scheme | 400 with appropriate fields; UI rejects |
| T12 | Case-insensitive duplicate with extra whitespace; duplicate on edit | 409; no second row |
| T13 | Name lengths 150/151; postal leading zero; Unicode fields; optional blank | 150 accepted, 151 rejected; postal text and Unicode preserved; optional null |
| T14 | Malformed JSON, unknown field, numeric value in name, string version, unsupported media/method | 400, 400, 400, 400, 415, 405 respectively |
| T15 | Oversize body/field, huge query, invalid JSON nesting | 413 for >16KB declared body; 400 for parser/field/query constraints |
| T16 | Nonexistent ID, negative ID, letters, missing version, negative version | 404 or 400 as applicable |
| T17 | Pagination: 0/1 page, size 1/50/51, last page deletion | Valid bounded pages; 51 → 400; page adjusts after deletion |
| T18 | Two tabs open same version; save first, second edit/delete stale; concurrent create same name | One write succeeds, stale 409; unique index rejects duplicate race |
| T19 | Cancel delete; double-click submit; slow response | No cancel mutation; no repeated submission; busy button; refresh before retry after timeout |
| T20 | Normal User attempts POST/PUT/DELETE directly with valid token | Each 403; unchanged database |
| T21 | Wrong issuer/audience/client/type, expired token, tampered signature | 401; do not use Google token or ID token as API token |
| T22 | Logout; then UI protected path; expiry/refresh failure during form; provider unavailable | Protected data not displayed; login/retry message; already issued JWT valid until expiry |
| T23 | Allowed CORS origin; other origin; cross-site request without Bearer | Allowed preflight, disallowed origin rejected, no unauthorized mutation |
| T24 | Change user's role/allowlist; fresh login | Access based on new token and backend config; unauthorized denied |
| T25 | Stop PostgreSQL or backend; retry after restart; responsive narrow screen and keyboard | 503 for recognized DB resource failure; network/timeout alert; no UI crash; readable scroll/table/forms |
| T26 | Open PDF, compare DDL and JPA mapping; inspect schema and rows | One PDF, correct fields/constraints; migrations applied once, data survives restart |

## SQL manual verification (PostgreSQL, no credentials in terminal output)

From root after application has started: `docker compose exec postgres psql -U erp -d erp`.

```sql
\d organisation
SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank;
SELECT id, name, version FROM organisation ORDER BY id;
-- Verify case-insensitive unique index without retaining mutation:
BEGIN;
INSERT INTO organisation(name,hr_name,hr_email,hr_phone,address_line,city,country)
VALUES('aster demo technologies','Demo','hr@example.org','9000000000','Road','Pune','India');
-- Expected duplicate key error if seed unchanged.
ROLLBACK;
\q
```

For concurrent create send two Postman requests with same new name using separate tabs; check only one row. For wrong signature, change a character in the middle of the access token's signature segment and call GET; never share tokens. For expiry, wait past the 5-minute lifespan + clock skew and send the old access token manually (Postman automatic refresh disabled for that check). Test only against your local application.
