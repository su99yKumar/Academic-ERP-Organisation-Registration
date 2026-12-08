# Academic ERP | Section 8.1 — Organisation Registration

Individual CSE513B Enterprise Software Development mini project. This repository implements the outreach department's organisation directory only. It includes Google OAuth through Keycloak, explicit role-based authorization, React JSX, Spring Boot REST, PostgreSQL, migrations, tests and a single database-design PDF.

**Verification status:** source syntax and nine standalone frontend validation tests passed in the generation environment. Maven/npm dependencies, Docker, PostgreSQL and real Google credentials were unavailable there. The full builds, JUnit/Vitest suites and live OAuth demo have not yet run. Follow the local acceptance checklist before submission; see `docs/TEST_REPORT.md`.

## 1. Install prerequisites

| Tool | Selected version / requirement |
|---|---|
| Java JDK | 21 LTS |
| Maven | 3.9.x (3.9.11 recommended) |
| Node.js | 22 LTS, at least 22.12 (npm included) |
| React | 18.3.1 |
| Vite | 6.3.6 |
| Spring Boot | 3.5.8 (managed Spring Security, JPA, Jackson, Flyway versions) |
| PostgreSQL | 17.6 |
| Keycloak | 26.3.5 server; 26.2.0 JS adapter |
| Docker Desktop / Compose | Docker Compose v2; for PostgreSQL and Keycloak only |
| IDEs | IntelliJ IDEA (backend), VS Code (frontend) |
| Browser / Postman | Modern browser, current Postman desktop app |

Install from official sites: https://adoptium.net/ , https://maven.apache.org/download.cgi , https://nodejs.org/ , https://www.docker.com/products/docker-desktop/ , https://www.jetbrains.com/idea/ , https://code.visualstudio.com/ , https://www.postman.com/downloads/ . On Windows, set JAVA_HOME to the JDK and add `%JAVA_HOME%\bin` and Maven's `bin` to PATH. Open a new PowerShell window:

```powershell
java -version
mvn -version
node -v
npm -v
docker compose version
```

Extract the ZIP, then open a terminal in `Project-8.1` (the folder containing `docker-compose.yml`). Keep the exact hostname `localhost`; do not substitute `127.0.0.1` in application URLs. Docker binds its ports to the loopback interface. All login redirects use localhost.

## 2. Create the Google OAuth web client (mandatory)

1. Open https://console.cloud.google.com/ and create/select your own project.
2. Open Google Auth Platform, configure Branding (app name, support email and contact email), and Audience (External, Testing if using personal Gmail). Add **two actual Google email accounts** as test users: your Admin and Normal User. If you use an Internal workspace, its policy must allow both accounts.
3. In Clients, create an OAuth client of type **Web application**. Set the authorized redirect URI exactly to `http://localhost:8180/realms/academic-erp/broker/google/endpoint`. No frontend JavaScript origin is necessary for this server-side broker. Copy the client ID and secret. Do not put the secret into React, Git or screenshots.
4. In the project root, run `Copy-Item .env.example .env` (macOS/Linux: `cp .env.example .env`). Edit `.env`: enter actual Google client ID/secret and choose unique DB and Keycloak bootstrap admin passwords. The supplied values are configuration placeholders, not usable production credentials.

Google client creation guide: https://developers.google.com/identity/protocols/oauth2/web-server . Keycloak's Google provider: https://www.keycloak.org/docs/26.3.5/server_admin/index.html .

## 3. Start database and authorization server

Start Docker Desktop first. In the project root:

```powershell
docker compose up -d
docker compose ps
docker compose logs -f keycloak
```

When Keycloak reports it has started, press Ctrl+C (only exits log viewing). Open http://localhost:8180/admin/ and log into the **master realm management console** with `KC_ADMIN_USER` and `KC_ADMIN_PASSWORD` from root `.env`. These credentials administer the identity provider; they are not the two application users.

Select realm `academic-erp`. Check **Identity providers > Google**: enabled, client ID and secret configured, trust email on, sync mode Force, callback URL matches Google. The imported JSON uses Keycloak's environment placeholder substitution. If your imported provider shows placeholders or incorrect values, enter the real Google credentials in this page and Save. Check Realm roles: `ADMIN`, `NORMAL_USER`. Clients: `erp-web` and `erp-postman`, public, standard flow enabled, S256 PKCE, audience `erp-api`. Do not enable implicit flow or password grants.

Flyway creates and seeds the `erp` database when the backend starts. Do not execute the copies under `database/` against the same DB before Flyway. The copies are supplied for the faculty PDF and standalone review. For manual DB setup without Docker, install PostgreSQL 17 and create a login/database (use pgAdmin or `psql`): `CREATE ROLE erp LOGIN PASSWORD 'your-own-password';` then `CREATE DATABASE erp OWNER erp;`. Set matching DB environment variables. To run Keycloak without Docker, download the selected server distribution, put the realm file in `data/import`, set `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`, `KC_BOOTSTRAP_ADMIN_USERNAME`, `KC_BOOTSTRAP_ADMIN_PASSWORD`, then run `bin\kc.bat start-dev --http-port=8180 --hostname=http://localhost:8180 --import-realm` (Linux/macOS: `bin/kc.sh ...`). Docker is not needed for React or Java.

## 4. Start Spring Boot in IntelliJ or terminal

In a **new PowerShell** terminal at project root, set environment variables (replace the examples with your actual values):

```powershell
$env:DB_PASSWORD='your-own-db-password'
$env:ADMIN_EMAIL='your-admin-google-email@example.com'
$env:NORMAL_EMAIL='your-normal-google-email@example.com'
cd backend
mvn clean test
mvn spring-boot:run
```

Linux/macOS:

```bash
export DB_PASSWORD='your-own-db-password'
export ADMIN_EMAIL='your-admin-google-email@example.com'
export NORMAL_EMAIL='your-normal-google-email@example.com'
cd backend
mvn clean test
mvn spring-boot:run
```

Defaults: database `jdbc:postgresql://localhost:5432/erp`, user `erp`, issuer `http://localhost:8180/realms/academic-erp`, frontend `http://localhost:5173`. Set `DB_URL`, `DB_USER`, `OIDC_ISSUER` or `FRONTEND_ORIGIN` only if necessary; changing public URLs requires updating all OAuth registrations. `backend/.env` is a reference, not automatically loaded by Spring Boot.

**IntelliJ:** File > Open > `backend/pom.xml` > Open as Project. Allow Maven import. Project Structure > Project SDK = JDK 21. Settings > Build Tools > Maven > JDK = 21. Run > Edit Configurations > add Application/Spring Boot configuration for `edu.erp.organisation.OrganisationApplication`, working directory `backend`, enter environment variables `DB_PASSWORD`, `ADMIN_EMAIL`, `NORMAL_EMAIL`. Run using green triangle. You should see Tomcat port 8080 and Flyway migration success. For Maven terminal commands use the installed Maven (wrapper not bundled).

API base: http://localhost:8080/api . A browser request to `/api/organisations` without a token returns 401; this is expected.

## 5. Start frontend in VS Code

Open `frontend` folder in VS Code. Terminal > New Terminal:

```powershell
Copy-Item .env.example .env
npm install
npm run dev
```

Linux/macOS: `cp .env.example .env` then the same npm commands. Vite listens at http://localhost:5173/ . The public Vite environment variables are safe to expose; never put Google client secrets in them. `npm install` resolves dependencies and creates `package-lock.json`; commit that generated lockfile after verifying locally (not pre-generated because registry access was unavailable in the generation environment). Subsequent clean installs can use `npm ci`.

## 6. Provision the two Google users and roles (one-time)

The application requires both a verified email matching the backend allowlist AND the corresponding realm role. Unknown Google accounts never get organisation access. There are no dummy users or passwords.

1. Open the frontend, click Continue with Google, and choose the actual Admin Google account. Complete Google consent / Keycloak first-broker profile review if shown. The first sign-in can show **Access not permitted** until role assignment; this is intentional.
2. In Keycloak admin console (master management account), select `academic-erp` > Users > search Admin email > click user > Role mapping > Assign role > Filter by realm roles > `ADMIN` > Assign. Check Email verified is on (Google trust email); if not, investigate the Google provider configuration and sign in again. Do not bypass email verification manually.
3. In frontend choose Sign out and switch account. Sign in with Admin Google again. The new access token contains `ADMIN` in `realm_access.roles`. Admin can register/edit/delete/view/search.
4. Repeat steps 1–3 with your separate Normal User Google account, but assign `NORMAL_USER` only. Normal User can view/search only.
5. Use separate browser profiles or sign out and choose a different Google account. The app logs out of Keycloak, not the Google account itself. If Google silently selects the previous account, switch Google account in the browser profile. Role changes take effect after a fresh token or login; revocation is not instantaneous for already-issued JWTs (5 minutes plus validation clock skew).

## 7. Demonstrate the functionality

Admin: search `Aster`, view HR/address; register `Campus Demo Ltd` with HR name/email/phone/address/city/country; modify its city; search new city; delete after confirmation. Try blank input, bad email and phone, a duplicate organisation name, and cancel deletion. Open the same record in two browser tabs and edit both: second stale submission is rejected with 409; reload and try again. Normal User: verify read/search work and modification buttons are absent; use Postman to demonstrate a direct write request gets 403. An unassigned email gets 403. Test logout and invalid token as described below.

## 8. Postman with real OAuth

Import `postman/Organisation.postman_collection.json`. Select collection > Authorization > OAuth 2.0. Grant type Authorization Code (With PKCE), S256, authorize using browser, callback `https://oauth.pstmn.io/v1/browser-callback`, client ID `erp-postman`, no secret, scope `openid profile email`, send client ID in body. Authorization URL `http://localhost:8180/realms/academic-erp/protocol/openid-connect/auth?kc_idp_hint=google`, token URL `http://localhost:8180/realms/academic-erp/protocol/openid-connect/token`. Get New Access Token > sign into provisioned Google Admin > Use Token. If browser callback is not supported by your Postman edition, use a supported callback and explicitly register it on `erp-postman`; never allow wildcard callbacks. Do not save/share access tokens. The collection's create request stores `organisationId` and `version`, and update refreshes the version. Run list, create, view, update, duplicate, invalid, and delete in order; refresh credentials for Normal User and run write tests expecting 403. Missing Token request deliberately overrides collection authorization. See `docs/API_DOCUMENTATION.md`.

## 9. Tests and builds

From `backend`:

```powershell
mvn clean test
mvn clean package
java -jar target/organisation-1.0.0.jar
```

From `frontend`:

```powershell
npm install
npm test
node --test tests/validation.smoke.mjs
npm run build
```

Backend tests use Mockito, MockMvc and H2 in-memory for service/JPA integration; real PostgreSQL migration/constraint validation and Google end-to-end login must be demonstrated locally. The frontend builds to `dist/` (not committed). Run `npm run dev` on port 5173 for the demo; do not use Vite preview's default 4173 without updating OAuth/CORS. `docs/TEST_CASES.md` lists expected outcomes; record actual local results in `docs/TEST_REPORT.md`. The dependency-free smoke test requires Node only.

## 10. Troubleshooting

| Symptom | Action |
|---|---|
| redirect_uri_mismatch | Google callback must match exactly; use localhost:8180, realm academic-erp, broker/google/endpoint. |
| Google access_denied / app not verified | Add both actual Google emails to test users; check consent screen and organisation policies. |
| Keycloak import fails / stale realm | Check logs and client secret; import runs only if realm does not exist. Edit existing realm through console. Do not delete volumes to fix ordinary configuration. |
| 403 after Google login | Check exact allowed email, realm role and verified email; log out/in after role assignment. |
| 401 with token | Check issuer, audience, `azp`, expiration, clock and that access token (not ID token) was used. |
| Keycloak cannot start / port conflicts | Run `docker compose ps` and logs; free ports 8180/5432/8080/5173. |
| Database authentication failure | Root Compose DB password and backend DB_PASSWORD must match. Existing PostgreSQL volume retains its initial password. |
| Maven / npm download errors | Check internet/proxy and JDK/Node versions; re-run install. |
| CORS error | Use frontend http://localhost:5173, exact backend origin setting and Keycloak client web origin. |
| 409 on edit/delete | Record changed; refresh and reopen. On create, choose a distinct name. |
| Provider / backend down | Restart affected service; reload frontend, do not repeat a timed-out mutation until list refreshed. |

Stop containers with `docker compose stop` or `docker compose down` (named volumes retained). Do not use `down -v` unless intentionally destroying all local data. This local HTTP/development-mode deployment is for college demo only. For deployment: TLS, production Keycloak configuration and persistent supported DB, external secret storage, backups, HTTPS-only URLs, tighter operational controls and dependency/security review are needed.

## 11. Submission files

- `docs/DATABASE_DESIGN.pdf` — single PDF with conceptual diagram, logical OR mapping and create/alter/insert SQL, required for 20% deliverable.
- `docs/REQUIREMENTS.md` and `docs/TRACEABILITY_MATRIX.md` — source requirements, assumptions and mappings.
- `docs/ARCHITECTURE.md`, `docs/API_DOCUMENTATION.md`, `docs/TEST_CASES.md`, `docs/TEST_REPORT.md`, `docs/VIVA_GUIDE.md`.
- `database/` — faculty-style named SQL copies; `backend/.../db/migration` — executable migration source of truth.
- `auth/` — realm import. `postman/` — collection.

Do not submit real credentials, `.env`, tokens, build outputs or database volumes. Review the code and demonstrate both roles yourself before the viva.
