# Security Fix Report — eoffice-be

- **Date:** 2026-12-11
- **Scope:** Trivy (filesystem + image), secret scanning, Docker, OWASP ZAP findings from Pipeline 3 run `48585966881` and Pipeline 4 run `48586928625` (artifacts downloaded and re-analysed locally; no values of any credential are reproduced in this report).
- **Baseline commit:** `391cf95` on `dev` (Spring Boot 3.4.13 line).
- **Result:** all confirmed, safely-fixable issues are fixed and verified; the remaining Spring Framework CVEs that have no patched 6.2.x release are documented as blocked on a Boot 4 / Framework 7 migration (existing ticket `BOOT4-UPGRADE`, review by 2027-01-09).

---

## 1. Initial findings and severity

### 1.1 Vulnerable dependencies (Trivy filesystem, before)

Same scan configuration as Pipeline 3 (`--scanners vuln,misconfig,secret,license --ignore-unfixed --ignorefile .trivyignore`): **35 vulnerabilities**.

| Package (before) | Findings | Severity | Fixed in (per Trivy) |
|---|---|---|---|
| `jackson-databind@2.18.5` | 13 | 5 HIGH, 8 MEDIUM | 2.18.8 – 2.21.7 (line dependent) |
| `jackson-core@2.18.5` | 4 | 3 HIGH, 1 MEDIUM | 2.18.8 – 2.18.11 |
| `spring-data-commons@3.4.13` | 4 | 2 HIGH, 2 MEDIUM | 3.5.12 / 4.0.6 |
| `logback-core@1.5.22` | 3 | 3 LOW | 1.5.25 – 1.5.34 |
| `postgresql@42.7.8` | 2 | 2 HIGH | 42.7.11 / 42.7.12 |
| `spring-boot-starter-actuator@3.4.13` | 2 | 2 HIGH (CVSS 8.1) | 3.5.12 / 4.0.4 |
| `micrometer-core@1.14.14` | 1 | 1 HIGH (CVE-2026-40984) | 1.15.12 / 1.16.6 |
| `commons-lang3@3.17.0` | 1 | 1 MEDIUM (CVE-2025-48924) | 3.18.0 |
| `log4j-api@2.24.3` | 1 | 1 MEDIUM (CVE-2026-49844) | 2.25.5 / 2.26.1 |
| `spring-boot@3.4.13` | 1 | 1 HIGH (CVE-2026-40973) | 3.5.14 / 4.0.6 |
| `spring-boot-autoconfigure@3.4.13` | 1 | 1 MEDIUM (CVE-2026-41001) | 3.5.15 / 4.0.7 |
| `spring-boot-starter-mail@3.4.13` | 1 | 1 MEDIUM (CVE-2026-40992) | 3.5.15 / 4.0.7 |
| `spring-web@6.2.19` | 1 | 1 MEDIUM (CVE-2026-59281, CVSS 6.1) | **7.0.9 only** |

### 1.2 JWT-like secret findings (Trivy secret scanner)

2 MEDIUM `jwt-token` findings: `src/main/java/.../dto/response/LoginResponse.java` and `evidence/api-docs.json` (the generated OpenAPI snapshot of the same example).

### 1.3 Docker (inspection + Trivy image/misconfig)

- Runtime stage ran as **root** (no `USER` directive) — Trivy/DS-0002 class issue.
- **No `HEALTHCHECK`** defined.
- `/app` owned by root while the app writes `./uploads/...` (storage + PKI keystores) by default.
- Base-image OS packages carried unpatched Ubuntu CVEs (intermediate scan of the first rebuilt image showed e.g. glibc HIGH and multiple OpenSSL/util-linux MEDIUM, all with fixes available in the Ubuntu archive); the shipped `pebble` supervisor binary bundled a vulnerable Go stdlib.

### 1.4 OWASP ZAP (before, Pipeline 4 run `48586928625`)

| Alert | Instances/evidence |
|---|---|
| Private IP Disclosure | 1 — RFC1918 sample address in `/v3/api-docs` |
| Strict-Transport-Security Header Not Set | 1 — context root `/api/v1` |
| Timestamp Disclosure – Unix | 5 — all via the `reporting-endpoints` response header |
| (Informational, out of scope) Authentication Request Identified / Cache-Control re-examine / Session Management Identified | left as-is |

Live probes performed during the audit (2026-12-11, read-only HEAD requests):

- `GET /api/v1` → `302` with **no** application security headers (container context-root redirect).
- `GET /api/v1/` and API endpoints → `strict-transport-security: max-age=31536000 ; includeSubDomains` present (Spring Security HSTS writer, secure requests only).
- Every deployed response carries `nel:` / `report-to:` / `reporting-endpoints: heroku-nel="https://nel.heroku.com/reports?...&ts=<epoch>"` with `Server: cloudflare`, `via: 2.0 heroku-router` — i.e. added by the PaaS edge, and the epoch ZAP flagged is that header's `ts` parameter.

---

## 2. Root cause of each confirmed issue

### 2.1 Dependencies

- Spring Boot **3.4.13 is the last 3.4.x release** on Maven Central (verified against `maven-metadata.xml`: 3.4.x ends at 3.4.13), Framework **6.2.19 is the last 6.2.x**, Security **6.5.11 is the last 6.5.x**. The CVEs above are fixed only in the 3.5.x/4.0.x (Boot), 7.0.x (Framework), 1.15.x/1.16.x (Micrometer) lines — there is no patched artifact to move to within the 3.4/6.2 lines.
- The old POM also **pinned `spring-framework.version`, `spring-security.version` and `tomcat.version`**, silently overriding the Boot BOM (Boot 3.4.13's BOM actually manages Framework 6.2.15 / Security 6.4.13). Jackson, Micrometer, PostgreSQL, Logback, Log4j and commons-lang3 sat at the old BOM defaults (Jackson 2.18.5, Micrometer 1.14.14, PostgreSQL 42.7.8, …), behind already-published fixes in their own patch lines.
- **`spring-web@6.2.19` warning (CVE-2026-59281):** NVD describes XSS when an app renders field errors as HTML from an `Errors` instance with HTML escaping enabled. This codebase *does* call `getFieldErrors()` (in `GlobalExceptionHandler`), but only to build a **JSON** error body (`@RestControllerAdvice` → `BaseResponse`, `application/json` + `X-Content-Type-Options: nosniff`); there is no template engine, no `HtmlUtils`/`setHtmlEscape` anywhere in `src/main` (verified by grep). Not exploitable here; and no patched 6.2.x exists (fix is Framework 7.0.9). → suppressed with rationale, tracked under `BOOT4-UPGRADE` (same policy as the pre-existing Framework suppressions).

### 2.2 JWT-like findings

Both flagged strings are **sample documentation values, not real credentials**: JWT-shaped `@Schema` examples for the `accessToken` field whose signature segment is literally truncated (`…`), i.e. they cannot authenticate anywhere. One lives in `LoginResponse` (the other occurrence, in `CompleteProfileResponse`, was below Trivy's threshold but was the same pattern and was fixed too); the second Trivy hit is the same example propagated into the committed `evidence/api-docs.json` snapshot. A repo-wide grep for `eyJ…` (excluding `.git`/`target`/`.codegraph`) found no other occurrences.

**Credential classification: sample data — no real credential involved, therefore no revocation/rotation is required.** The values were still removed because JWT-shaped strings trip secret scanners and must not ship in public API documentation.

### 2.3 Docker

The runtime image inherited root-by-default, had no health probe, and made `/app` root-owned although the application writes under `./uploads` at runtime. Base OS packages were frozen at image-build time of the cached `eclipse-temurin:21-jre` layer.

### 2.4 ZAP

- **Private IP:** the explicit relative `servers` entry in `OpenApiConfig` (a previous fix) was *not* the remaining vector — the address came from the `@Schema(example=…)` on `UserAuditLogResponse.clientIp`, mirrored into `evidence/api-docs.json`.
- **HSTS:** Spring Security's HSTS writer only writes the header for secure (forwarded) requests and only inside its filter chain; the container-generated context-root redirect response (`302` on `/api/v1`) carried no STS header, which is exactly the one instance ZAP flagged.
- **Timestamp Disclosure:** false positive at the application layer — the epoch is the `ts` query parameter of the Heroku NEL `Reporting-Endpoints` header injected by Cloudflare/Heroku edge infrastructure. The app sets no such header (verified by grep and by local container responses, which contain no `Reporting-Endpoints` header); application JSON dates are already ISO-8601 (`write-dates-as-timestamps: false`).

---

## 3. Modified files and exact changes

| File | Change |
|---|---|
| `pom.xml` | Parent `spring-boot-starter-parent` **3.4.13 → 3.5.16** (latest 3.5.x); `spring-ai.version` **1.0.9 → 1.1.8**; `springdoc.version` **2.10.0 → 2.10.1**; `pdfbox` **3.0.2 → 3.0.8**. Removed the manual `spring-framework.version` / `spring-security.version` pins (Boot 3.5.16 BOM manages the identical 6.2.19 / 6.5.11 — verified in `spring-boot-dependencies-3.5.16.pom`). Added targeted BOM property overrides (smallest version ≥ Trivy's fixed version in the same line): `jackson-bom.version=2.21.7`, `postgresql.version=42.7.12`, `log4j2.version=2.25.5`, `commons-lang3.version=3.18.0`. **Retained** `tomcat.version=10.1.59` pin: the 3.5.16 BOM lags at 10.1.55, which Trivy reports with 5 CRITICAL CVEs fixed in 10.1.59 (found by the intermediate rescan — see §5). |
| `src/main/java/.../dto/response/LoginResponse.java` | `@Schema` example for `accessToken`: JWT-shaped sample → `<access-token>`. |
| `src/main/java/.../dto/response/CompleteProfileResponse.java` | Same replacement for its `accessToken` example. |
| `src/main/java/.../audit/dto/response/UserAuditLogResponse.java` | Removed the RFC1918 `example` value from the `clientIp` schema (description kept). |
| `evidence/api-docs.json` | Same three values sanitised in place (2 JWT examples → `<access-token>`, IP example removed), preserving the original minified JSON formatting (surgical replacement, still valid JSON). |
| `src/main/java/.../security/StrictTransportSecurityFilter.java` *(new)* | `@Component` `OncePerRequestFilter` (order `HIGHEST_PRECEDENCE+3`, also runs on ERROR dispatch) that sets `Strict-Transport-Security: max-age=31536000; includeSubDomains` exactly when the request is secure or `X-Forwarded-Proto: https` — same value as the existing Spring Security config, written with `setHeader` so it never duplicates. Covers container-generated responses (context-root redirect) that bypass the security HeaderWriter. |
| `src/test/java/.../security/StrictTransportSecurityFilterTest.java` *(new)* | 4 tests: direct TLS, proxied TLS (`X-Forwarded-Proto`), plain HTTP (no header), ERROR dispatch enabled. |
| `src/main/resources/application-prod.yml` | Explicit `server.forward-headers-strategy: framework` in the prod profile (TLS terminated at the platform router), matching base/staging. |
| `Dockerfile` | Runtime runs as **non-root** (`appuser`/`appgroup`, uid/gid 999, `USER appuser`); `/app` + jar `--chown`ed to that user, `/app/uploads` created; `apt-get upgrade -y` before installing `curl` (healthcheck-only); unused base-image `pebble` binary removed; **`HEALTHCHECK`** (`30s/5s`, start-period 60s, 3 retries) probing `/actuator/health` and `/api/v1/actuator/health` on `${PORT:-8080}`. |
| `.dockerignore` *(new)* | Excludes `.git`, `.codegraph`, `target`, `logs`, `uploads`, `evidence`, `*.md`, `*.log`, `.env*` from the build context. |
| `.trivyignore` | Context header updated to Boot 3.5.16 line; added `CVE-2026-59281` with the not-reachable rationale of §2.1 (expires 2027-01-09, `BOOT4-UPGRADE`). |
| `owasp-suppression.xml` | Header context updated; added the matching `<suppress>` entry for `CVE-2026-59281`. (Validated as well-formed XML; note OWASP already reported an unused-suppression warning for `CVE-2026-40974` before this change.) |
| `.gitignore` | Added `.codegraph/` (local CodeGraph index generated during this audit must never be committed). |
| `SECURITY_FIX_REPORT.md` *(new)* | This report. |

Spring Boot 4 was **deliberately not** adopted: Framework 7 requires Servlet 6.1/Tomcat 11/Security 7 and the surrounding ecosystem moves (Spring AI 2.x, springdoc 3.x, Jackson 3) — a major migration that must be compatibility-tested as its own change, which the task explicitly excludes from a blind upgrade. The Boot 3.4 → 3.5 **minor** upgrade above was validated by the full test suite (§4).

---

## 4. Build and test results

All runs: `.\mvnw.cmd …` on Windows (JDK 21), working directory `eoffice-be/`.

| Stage | Command | Result |
|---|---|---|
| Baseline (Boot 3.4.13, before any change) | `mvn -B test -Djacoco.skip=true` | **BUILD SUCCESS — 1844 tests, 0 failures** (2m17s) |
| After `pom.xml` Boot 3.5.16 upgrade only | `mvn -B test -Djacoco.skip=true` | **BUILD SUCCESS — 1844 tests, 0 failures** |
| After all code/config changes | `mvn -B test -Djacoco.skip=true` | **BUILD SUCCESS — 1848 tests, 0 failures** (1844 + 4 new HSTS filter tests) |
| Final state (incl. Tomcat pin + PDFBox 3.0.8) | `mvn -B test -Djacoco.skip=true` | **BUILD SUCCESS — 1848 tests, 0 failures** |
| Final state, CI-equivalent | `mvn -B clean verify` (Pipeline 1 command, incl. JaCoCo report) | **BUILD SUCCESS** — Surefire totals parsed from reports: **1848 run, 0 failures, 0 errors, 0 skipped**; no Failsafe IT classes exist in this repo. |

No regressions were introduced; no existing test had to be modified (the HSTS filter is a standalone component, so `SecurityConfig`'s constructor — mocked in `SecurityConfigTest` — is untouched).

Final resolved versions (verified with `mvn dependency:tree`):

```
spring-boot-starter-web:3.5.16   tomcat-embed-core:10.1.59   spring-web:6.2.19
micrometer-core:1.15.12          postgresql:42.7.12          jackson-databind:2.21.7
pdfbox:3.0.8
```

---

## 5. Before/after security scan results

### 5.1 Trivy filesystem (Pipeline 3 flags, incl. `.trivyignore`)

| | Before (run `48585966881` artifact) | After (local docker `aquasec/trivy`, `/src/.trivyignore`) |
|---|---|---|
| Vulnerabilities | **35** (table in §1.1) | **0** |
| Secret findings | **2** | **0** |
| Misconfig FAIL (incl. Dockerfile) | — (see note) | **0** |

Notes: (a) “0” is after the same `--ignore-unfixed` + `.trivyignore` filtering Pipeline 3 applies — the suppressed, assessed-not-reachable Framework CVEs of §6 remain in the 6.2.19 code by necessity. (b) An intermediate after-scan (after removing the Tomcat pin) exposed 7 Tomcat 10.1.55 findings (5 CRITICAL); restoring the 10.1.59 pin returned the scan to 0 — this regression was caught by rescanning and fixed before delivery. (c) Local scan mounted the host `~/.m2` cache because Maven Central rate-limited this IP (HTTP 429, `Retry-After: 1800`) after the day's heavy downloads; CI caches Maven independently.

### 5.2 Trivy image (built from the fixed `Dockerfile`)

| | Intermediate image (first rebuild) | Final image |
|---|---|---|
| OS package vulns | dozens (glibc/OpenSSL/util-linux, HIGH+MEDIUM) | **0** (after `apt-get upgrade`) |
| Jar vulns | Tomcat 10.1.55 CRITICALs + suppressed Framework CVEs visible without ignorefile | **0** (with `--ignorefile .trivyignore`, same as fs scan) |
| `pebble` Go stdlib findings | 7 | **0** (binary removed) |
| Secrets / misconfig FAIL | 0 / 0 | **0 / 0** |

### 5.3 OWASP Dependency-Check (`-DfailBuildOnCVSS=9`, as in Pipeline 3)

- Before (Pipeline 3 run `48585966881`): **BUILD FAILURE** — `swagger-ui/DOMPurify CVE-2026-144292 (10.0)` (already suppressed in a previous fix; see §6 note).
- After (local, `-DautoUpdate=false -DknownExploitedEnabled=false` against the cached NVD DB — the local environment cannot fetch the CISA KEV feed (HTTP 403) and has no valid NVD API key; CI provides both): **BUILD SUCCESS** on both runs (before and after the PDFBox bump). No remaining finding ≥ CVSS 9. The PDFBox 3.0.2 warning present after the first after-run is gone at 3.0.8.
- Remaining sub-threshold warnings are the Framework 6.2.19 / Spring AI / Spring Security / Spring Data CPE matches that have no patched release in their lines (§6) plus the already-suppressed DOMPurify <9 CVEs bundled in swagger-ui.

### 5.4 ZAP items — verification evidence

- **Private IP:** live local container `GET /v3/api-docs` contains **0** occurrences of the sample address and **0** `eyJ…` strings (checked on the running container, not just source). Deployed-environment confirmation still requires the next Pipeline 4 run after deployment.
- **HSTS:** local container responses for `/` and `/v3/api-docs` with `X-Forwarded-Proto: https` carry a single `Strict-Transport-Security: max-age=31536000; includeSubDomains` header (unit tests cover secure/proxied/plain-HTTP/error-dispatch). The pre-existing Spring Security HSTS configuration is unchanged and now backed by explicit `forward-headers-strategy: framework` in prod.
- **Reporting-Endpoints timestamp:** not reproducible locally (header absent) and proven edge-injected live (§1.4/§2.4) — no application change is applicable; see §6.

### 5.5 Docker runtime verification

- `docker build` succeeds (final image rebuilt from the final `pom.xml`/`Dockerfile`).
- `docker run --entrypoint id` → `uid=999(appuser) gid=999(appgroup)`; `ls -ld /app /app/uploads /app/app.jar` → all owned by `appuser:appgroup`.
- Container (test profile, throwaway local env values only): `GET /actuator/health` → `{"status":"UP"}`; Docker's own `HEALTHCHECK` reaches `healthy`; write test `touch /app/uploads/.write-test` as `appuser` succeeds.
- One local-only caveat encountered and explained: with show-details enabled the health endpoint reports `mail: DOWN` (no SMTP server/password in the local test environment; `db`, `diskSpace`, `ping`, `ssl` all `UP`). This is pre-existing environment behaviour, not introduced by these changes; the deployed environment's health check passed in Pipeline 2 run `48584075193`.

---

## 6. Unresolved issues and blockers

1. **Spring Framework 6.2.19 CVEs (incl. `spring-web` CVE-2026-59281) — blocked on Boot 4.** No patched 6.2.x exists on Maven Central (6.2.19 is the last 6.2.x; verified via metadata). The fix line is Framework 7.0.9 / Spring Boot 4.x, which also forces Security 7, Servlet 6.1/Tomcat 11, Spring AI 2.x and springdoc 3.x compatibility work. Per instructions this must not be done blindly. All such CVEs in this codebase are covered by the existing assessed-not-reachable suppressions in `.trivyignore` + `owasp-suppression.xml` (now incl. CVE-2026-59281, analysis in §2.1), ticket `BOOT4-UPGRADE`, review by **2027-01-09**. The same applies to the sub-threshold OWASP warnings against `spring-core/spring-data-jpa/spring-security-core/spring-ai-commons 1.1.8` (fix lines are the next major lines).
2. **ZAP Timestamp Disclosure (`reporting-endpoints`) — not applicable in this repository.** The header and its epoch `ts` parameter are injected by the Cloudflare/Heroku edge (§5.4). Suppressing the alert requires a ZAP context/passive-rule exclusion for that header or edge configuration — both outside this repo. No application code emits the header.
3. **HSTS on the deployed context-root redirect — verify after next deployment.** The fix is verified locally/in-container. If the `302` for `/api/v1` is generated by the edge before the request reaches the container, only edge configuration can add the header there; the next Pipeline 4 run after deployment is the confirming check.
4. **Test-profile JWT secret (pre-existing, not flagged).** `application-test.yml` contains a fixed, deterministic JWT secret used only by the `test` profile (H2/integration tests). It is not a deployed credential and Trivy does not flag it, but it should be moved to an environment variable in a future hygiene change; tests currently depend on the deterministic value.
5. **Scanner environment caveats (local verification only).** Maven Central returned HTTP 429 (30-min block) during rescans — mitigated by mounting the host Maven cache; OWASP Dependency-Check was run against the cached NVD DB with KEV updates disabled because this workstation cannot reach the CISA feed (HTTP 403) and has no NVD API key. CI (Pipeline 3) has both and must be the confirming run.
6. **Out-of-scope ZAP informational alerts** (Authentication Request Identified, Cache-Control re-examine, Session Management Response Identified) were not in the task list and are unchanged; Pipeline 4 already gates only on HIGH/CRITICAL.

---

## 7. Definition of Done checklist

- [x] Confirmed, safely-fixable dependency vulnerabilities fixed with compatible versions via the Spring Boot BOM (no Boot 4 blind upgrade); incompatible-major items explicitly blocked (§6.1).
- [x] JWT-like findings investigated, classified as inactive samples (no rotation needed), replaced with safe placeholders in source **and** generated API docs; rescan shows 0 secret findings.
- [x] Container runs as non-root, has a working `HEALTHCHECK`, correct ownership/writable uploads — verified by building and running the image.
- [x] Internal IP removed from OpenAPI documentation (source + snapshot); HSTS configured for proxied HTTPS deployments and unit/container-verified; `Reporting-Endpoints` timestamp proven to be PaaS-edge-generated and documented as not applicable in-repo.
- [x] Application builds (`mvn clean verify` — BUILD SUCCESS), 1848 tests pass (baseline 1844 + 4 new), no regressions.
- [x] Re-scans performed with before/after counts: Trivy fs 35→0 vulns / 2→0 secrets, Trivy image 0 remaining (with the documented ignorefile policy), OWASP Dependency-Check BUILD SUCCESS at CVSS ≥ 9.
- [x] Everything not fixed is explicitly documented above with root cause and owner/next step.

---

## 8. Addendum (2026-12-11, post-push CI verification)

Pushing `d747c8f` surfaced one CI-only reliability issue (on top of §6.5): Pipeline 3 attempts 1–2 failed at the Trivy step with Maven Central **HTTP 429 (`Retry-After: 1800`)** while Trivy resolved the new Boot 3.5.16 BOM imports (`spring-integration-bom:6.5.10`) on a cold `~/.m2` cache (the `setup-java` cache key is the POM hash, which the upgrade invalidated). Pipeline 2 for the same commit succeeded and deployed normally.

Fix (commit `2cb6c0f`): Pipeline 3 gained step **“3b. Preload Maven cache for Trivy”**, which runs `mvn -B -q dependency:resolve` (up to 3 attempts, 45s backoff, non-fatal on persistent failure) before the Trivy scan so Trivy resolves the effective POM from the local cache instead of Maven Central; the populated cache is then saved by `setup-java` for subsequent scheduled runs.

CI verification after the fix:

- Pipeline 3 run `48712810323` on `2cb6c0f`: **success** — steps 3b, 4 (Trivy), 7 (OWASP) and 8 (gate) all pass.
- Pipeline 2 runs `48712391686` (`d747c8f`) and `48712784587` (`2cb6c0f`): **success** (build, Docker image, Heroku release, health check).
- Pipeline 4 (ZAP) run `48712708145` on the deployed `d747c8f` was still in progress at the time of writing; it is the confirming live-environment check for §5.4.
- `codegraph index` was re-run for this repo after each push (450 files), per workspace policy.
