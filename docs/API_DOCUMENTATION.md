# REST API

Base URL `http://localhost:8080/api`. All endpoints require `Authorization: Bearer <Keycloak access token>`. JSON content type for POST/PUT. Never send ID tokens, Google access tokens or secrets to this API. Roles are assigned from verified email and matching realm role. Both roles share all organisation records; no per-record ownership.

| Method / path | Parameters | Role | Success |
|---|---|---|---|
| GET /me | None | Both | 200 `{email,name,role}` |
| GET /organisations | q default empty, max 100; page 0-based 0–100000; size 1–50 default 10 | Both | 200 page DTO |
| GET /organisations/{id} | Positive integer ID | Both | 200 record DTO |
| POST /organisations | Body below, version omitted | Admin | 201 + Location |
| PUT /organisations/{id} | Full body below + current version | Admin | 200 updated record |
| DELETE /organisations/{id}?version=0 | Positive ID + nonnegative current version | Admin | 204 no body |

Create body (fictional):
```json
{"name":"Campus Demo Ltd","industry":"Software","website":"https://example.org","hrName":"Demo HR","hrEmail":"hr@example.org","hrPhone":"+91 90000 12345","addressLine":"10 Demo Road","city":"Bengaluru","state":"Karnataka","postalCode":"560001","country":"India"}
```

Response (illustrative; ID/timestamps generated):
```json
{"id":4,"name":"Campus Demo Ltd","industry":"Software","website":"https://example.org","hrName":"Demo HR","hrEmail":"hr@example.org","hrPhone":"+91 90000 12345","addressLine":"10 Demo Road","city":"Bengaluru","state":"Karnataka","postalCode":"560001","country":"India","version":0,"createdAt":"2026-01-01T10:00:00Z","updatedAt":"2026-01-01T10:00:00Z"}
```

List shape when no matches: `{"items":[],"page":0,"size":10,"totalElements":0,"totalPages":0}`. Sorting by name then ID. Search matches literal substring, not regex/wildcards. PUT replaces all editable fields; optional fields omitted or blank become null. Include `version: 0` (or returned value). A no-op update may keep version unchanged. Never guess ID/version.

| Status | Meaning |
|---|---|
| 400 | Empty/malformed body, invalid data, unknown field, invalid path/query parameter or missing version |
| 401 | Missing, malformed, expired, invalid signature/issuer/audience/client/type token |
| 403 | Authenticated but wrong role/email/unverified identity; CORS rejection can have plain text |
| 404 | Missing organisation |
| 405 | Unsupported HTTP method on known endpoint (authorized caller) |
| 409 | Duplicate name, stale version or integrity conflict |
| 413 | Declared body over 16 KB; parser also constrains JSON document/strings/nesting |
| 415 | Unsupported request content type |
| 503 | Recognized database connectivity / transaction resource failure |
| 500 | Unexpected fault only; generic error, server logs exception class without sensitive input |

Validation error sample: `{"status":400,"message":"Please correct the highlighted fields.","fieldErrors":{"hrEmail":"must be a well-formed email address"}}`. All application error handlers use status/message/fieldErrors; proxy/container/CORS errors may differ. The client handles non-JSON errors defensively.

Limits: name 150, industry 100, website 255, HR name 120, HR email 254, phone 25 (7–15 digits), street 250, city/state/country 100, postal 20. Names are trimmed and spaces collapsed. All SQL writes happen in transactions.
