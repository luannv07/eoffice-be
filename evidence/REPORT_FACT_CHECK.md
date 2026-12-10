# REPORT FACT CHECK

## Claim -> Action

1. "BOLA returns 5/5 HTTP 403" -> **SPLIT / KEEP CONTRADICTORY**: repo evidence shows HTTP 500 for BOLA case; do not merge without run metadata.
2. "RBAC 13/13 correct" -> **PARTIALLY VERIFIED**: matrix shows mixed 500/403/200; keep as partially verified.
3. "State machine invalid approve HTTP 400" -> **KEEP**: supported by RBAC_FULL_MATRIX.csv.
4. "Invalid uploads are not persisted" -> **NARROW**: only missing-file case verified; do not generalize.
5. "ZAP 24 HTTP 500 are scanner-invalid" -> **PARTIALLY VERIFIED**: live log supports examples; historical per-URL not fully classified.
6. "ZAP 4 Low + 2 Info" -> **KEEP**: supported by ZAP_ALERT_REGISTER.csv.
7. "0 WARN" / "all WARN fixed" -> **REMOVE/REPLACE**: 2 alerts remain, 2 not reproduced, 3 out of scope.
8. "Maven 1777 tests 0 failures" -> **KEEP with caveat**: log supports; independent verification lacking.
9. "Staging SHA cd45ab4934d5" -> **KEEP as short SHA only**; full SHA unavailable.
10. "SonarQube QG ERROR + measures" -> **KEEP**: supported by sonar-run.log.
11. "Dependency-Check 53 findings, 0 CVSS>=9" -> **KEEP**: supported by depcheck report/log.
12. "Trivy 2 CRITICAL/16 HIGH/22 MEDIUM" -> **KEEP for local image**; do not equate with deployed image.
13. "SBOM 118 components" -> **KEEP for this artifact**; provenance not verified.
14. "TruffleHog executed" -> **DOWNGRADE**: config reviewed only; no execution artifact.
15. "CVE-2026-47890 not affected" -> **PARTIALLY VERIFIED**: static analysis only; advisory not verified.
16. "DocMDP P=1 certification" -> **REMOVE or mark INFERENCE**: code supports approval signature only.
17. "DORA stable performance" -> **REMOVE/REPLACE**: only short recent window; not representative.
18. "Consolidated report created" -> **NOT VERIFIED**: file not found in inspected scope.
19. "COMPLETED execution = system secure" -> **REMOVE wording**: execution status is not security assurance.
