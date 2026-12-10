# CONTRADICTION REGISTER

## 1. Postman BOLA HTTP 500 vs HTTP 403
- Source A (TASK_COMPLETION_MATRIX historical reference): BOLA 5/5 returns HTTP 403.
- Source B (POSTMAN_SECURITY_TEST_REVIEW.md + RBAC_FULL_MATRIX.csv): BOLA USER2 accessing USER1 document returns HTTP 500 (server error), not 403.
- Same run? Not confirmed (different test scopes/seeding).
- Resolution: NOT RESOLVED. Treat as two separate executions until run metadata (Run ID, timestamp, commit, accounts, endpoints, request/response) is available. HTTP 500 must be investigated for information disclosure.

## 2. Maven test counts (945 vs 1777)
- Historical reference: 945 tests.
- Current run: 1777 tests, 0 failures, BUILD SUCCESS (commit 7fb4730).
- Resolution: Not a contradiction if different commits; historical number not applicable to current commit. Mark historical as unverified reference.

## 3. ZAP historical vs live scan
- Historical run 41270852617: 107 URLs, 24 HTTP 500, 32 HTTP 403, 4 Low + 2 Info alerts.
- Live scan (09/11): examples classified as scanner-invalid requests; per-URL historical classification limited.
- Resolution: Keep runs separate; do not use live scan to classify historical run responses.

## 4. Trivy local vs CI image
- Local scan: eoffice-be:local commit 7fb4730, 40 vulns (2 CRITICAL, 16 HIGH, 22 MEDIUM).
- CI/production image scan/provenance not verified.
- Resolution: Local image is not proof of deployed image; keep separate until digest/provenance verified.

## 5. Dependency-Check historical 17 CVE CVSS>=9 vs current 0 CVSS>=9
- Historical reference (prompt/report): 17 CVE CVSS>=9.
- Current run: 53 findings, 0 CVSS>=9, max 8.1.
- Resolution: Do not merge; different runs/versions/suppression. Current run verified for commit 7fb4730.

## 6. Report file existence
- REPORT_CHANGELOG.md claims creation of `BAO_CAO_TONG_HOP_MINH_CHUNG_DEVSECOPS_UPDATED.md`, `TASK_COMPLETION_MATRIX.md`, `FINAL_EXECUTION_REPORT.md`.
- All three exist. Consolidated report found at `eoffice-be/BAO_CAO_TONG_HOP_MINH_CHUNG_DEVSECOPS_UPDATED.md`.
- Resolution: File existence VERIFIED. Content partially stale (Trivy/SBOM status) — updated in this session.
