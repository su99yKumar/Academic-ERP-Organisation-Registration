# Requirement traceability matrix

| ID | Frontend | Backend / data | Tests / demonstration (TEST_CASES.md) |
|---|---|---|---|
| FR01 | AuthProvider, keycloak.js, Protected | SecurityConfig, SessionController, Keycloak Google broker | T01–T04, T22; Protected.test, ControllerTest |
| FR02 | Directory, OrganisationForm, api.create | OrganisationController.create, service.create, JPA, unique index | T05, T10–T15, T18; ServiceTest, ControllerTest, IntegrationTest, Form.test |
| FR03 | Form organisation section, Details | OrganisationRequest/Response, Organisation entity, V1/V2 | T05,T10,T13,T15; validation tests |
| FR04 | Form HR section, Details | @Email, @Pattern, phone digit constraint, HR columns | T05,T10,T11,T13; ControllerTest, validation tests |
| FR05 | Form address section, Details | @NotBlank, @Size, address columns | T05,T10,T13; validation tests |
| FR06 | Directory, Details, api.list/get | list/get, DTO, pageable repository | T06,T09,T16; IntegrationTest, Directory.test |
| FR07 | Search toolbar, clear, pagination | search JPQL locate, validation, PageResponse | T07,T08,T16,T17; IntegrationTest, ControllerTest |
| FR08 | Edit form, version | update, @Version, transaction, unique index | T09,T12,T18; ServiceTest, IntegrationTest |
| FR09 | Delete confirmation, api.remove | delete with version, transaction, @Version | T09,T18,T19; ControllerTest, IntegrationTest |
| FR10 | AuthProvider, role-gated UI | JwtDecoder validators, realm role+email, HTTP/method RBAC | T01–T04,T20–T24; JwtClaimsTest, ControllerTest, Protected/Directory tests |
| FR11 | Validation, alert, retry, timeout, lock | Bean validation, JsonConfig, RequestSizeFilter, advice, DB constraints | T10–T25; all test suites |
| D02 | N/A | DATABASE_DESIGN.pdf, database scripts and migration | T26 manual PDF/DB inspection |
| D03 | Entire demo workflow | Entire application | T01–T26, VIVA_GUIDE.md |

T numbers identify test specifications, not claims of execution. See TEST_REPORT.md for actual status.
