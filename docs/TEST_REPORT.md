# Verification report

## Executed in generation environment

| Check | Result | Evidence |
|---|---|---|
| Node 22.16.0 standalone validation tests | PASS 9/9 | `node --test frontend/tests/validation.smoke.mjs` — 9 passed, 0 failed |
| JavaScript / JSX syntax parse | PASS | 16 files, 0 parse diagnostics (installed TypeScript parser used only as a syntax-check tool; no TS source or dependency in project) |
| Java syntax parse (JDK 21 JavacTask) | PASS | 18 Java source/test files, 0 syntax errors; parsing only, not type checking or compilation |
| JSON/YAML/XML structure | PASS | Python JSON/YAML and XML parsers; realm, package, compose, application YAML, Postman and POM |
| SQL duplicate-copy consistency | PASS | Each faculty SQL copy matches corresponding Flyway migration byte for byte |
| PDF render | PASS | Database-design PDF rendered and reviewed for content/layout |

## Not executed — blockers

- Maven was not installed, no cached Spring dependencies, and DNS/network access to Maven Central was unavailable. `mvn clean test/package` could not be run; Java types/imports/dependency resolution are not verified by the syntax check. 36 backend test methods are provided, including mock security and H2 integration. They are test definitions, not verified passing tests.
- npm registry was unreachable and no application node_modules existed. `npm install`, `npm test`, React/Vite production build and browser tests could not run. Only the 9 dependency-free tests ran. A package-lock and Maven wrapper binaries/scripts were not generated; direct dependency versions and system Maven instructions are supplied. Generate and keep the npm lock locally.
- Docker/PostgreSQL/Keycloak were unavailable. Flyway migrations were not executed on PostgreSQL, and the Keycloak realm was not imported in a running provider. Google OAuth credentials and two real user accounts must be supplied by the student; no live OAuth or Postman calls were possible. H2 integration is also unexecuted. Real token signature/issuer/audience/role validation and concurrent PostgreSQL constraints must be verified locally.
- UI layout was reviewed from source, not from a running browser. Production hardening and security audit are not claimed. Version selections are pinned, not claimed to be the latest or free of vulnerabilities.

## Local verification record (fill after running)

| Check | Command / procedure | Actual result |
|---|---|---|
| Resolve frontend dependencies | npm install | Not run |
| Frontend tests | npm test | Not run |
| Frontend build | npm run build | Not run |
| Backend tests | mvn clean test | Not run |
| Backend build | mvn clean package | Not run |
| PostgreSQL + Flyway | docker compose up; start backend; inspect SQL | Not run |
| Real Google Admin login | README steps 2–6 | Not run |
| Real Google Normal login | README steps 2–6 | Not run |
| Full functionality and exceptions | T01–T26 in TEST_CASES.md | Not run |

Do not claim submission readiness until all locally required checks pass. Save local output/screenshots without credentials if faculty requires evidence.
