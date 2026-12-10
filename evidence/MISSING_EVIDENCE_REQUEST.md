# MISSING EVIDENCE REQUEST

1. Postman/Newman raw execution report (HTML/JSON) with Run ID, timestamp (ICT), base URL, commit SHA, accounts/roles, endpoints, request/response (redacted).
2. ZAP raw reports (HTML/JSON/XML) for run 41270852617 and any post-remediation runs, including per-URL status and alert instances.
3. Application log slices by timestamp/correlation ID for ZAP HTTP 500/403.
4. DB snapshots before/after for invalid upload cases (wrong type, oversized, corrupt, empty, storage failure) and orphan object listing in Telegram storage.
5. Surefire/Failsafe XML and JaCoCo coverage export for Maven run; independent rerun if possible.
6. Heroku full commit SHA / build run mapping for release v109 (and prior) and image digest.
7. SonarQube analysis ID/task ID and export of measures/quality gate conditions.
8. TruffleHog execution report/artifact (scope, ref, finding count, verified status).
9. Trivy image digest/provenance and scan of deployed image.
10. SBOM provenance (commit/build/image digest) and checksum.
11. CVE-2026-47890 advisory (official) and dependency tree for affected spring-webmvc version.
12. PKI certificate metadata (key size, validity, chain), PDF transform params for DocMDP, and keystore/HSM evidence (redacted, no private keys).
13. DORA dataset: deployment IDs, commit SHAs, timestamps, incident/change-failure records, lead/recovery time sources.
14. Consolidated report file `BAO_CAO_TONG_HOP_MINH_CHUNG_DEVSECOPS_UPDATED.md` (or correct filename) if it exists elsewhere.
15. Postman collection/environment (redacted) and seeded test data IDs.
