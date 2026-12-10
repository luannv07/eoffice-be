# EVIDENCE INVENTORY — DevSecOps E-Office (audit scope)

Scope inspected: `eoffice-be/evidence/` (root of evidence directory) plus referenced source/config under `eoffice-be/`. Generated during evidence audit. No raw evidence modified.

## 1. Evidence files present (relative to `eoffice-be/evidence/`)

| File | Size (bytes) | Type | Source/notes |
|---|---:|---|---|
| EVIDENCE_MANIFEST.csv | 1017 | manifest | Lists evidence files; not proof of existence by itself |
| INITIAL_INVENTORY.md | 2138 | summary | Git/env inventory |
| CI_PIPELINE_REVIEW.md | 1673 | summary | Workflow review |
| CI_RUN_SUMMARY.csv | 5857 | data | GitHub runs |
| TEST_STABILITY_ANALYSIS.md | 859 | summary | Maven result |
| tests/maven-verify.log | 5591903 | raw log | Maven verify output |
| STAGING_VERSION_VERIFICATION.md | 718 | summary | Heroku release |
| POSTMAN_SECURITY_TEST_REVIEW.md | 772 | summary | Postman/curl review |
| POSTMAN_COVERAGE_MATRIX.csv | 162 | data | Coverage |
| RBAC_SMOKE.csv | 1489 | data | RBAC smoke |
| RBAC_FULL_MATRIX.csv | 1265 | data | RBAC full |
| RBAC_BOLA_WORKFLOW_MATRIX.csv | 86 | data | BOLA/workflow |
| INVALID_UPLOAD_PERSISTENCE_CHECK.md | 1050 | summary | Upload persistence |
| ZAP_HTTP_STATUS_INVESTIGATION.md | 1278 | summary | ZAP 500/403 |
| ZAP_BASELINE_REVIEW.md | 334 | summary | Baseline |
| ZAP_REMEDIATION_REVIEW.md | 383 | summary | Remediation |
| ZAP_WARN_REMEDIATION.md | 354 | summary | WARN |
| ZAP_ALERT_REGISTER.csv | 180 | data | Alerts |
| ZAP_HTTP_STATUS_CLASSIFICATION.csv | 299 | data | Classification |
| SONAR_ANALYSIS.md | 574 | summary | Sonar |
| sonar-run.log | 19833 | raw log | Sonar run |
| DEPENDENCY_ANALYSIS.md | 637 | summary | Dependency-Check |
| depcheck-run.log | 5930 | raw log | Dep-Check run |
| depcheck/dependency-check-report.json | 1400033 | raw report | Dep-Check JSON |
| TRUFFLEHOG_ANALYSIS.md | 430 | summary | TruffleHog config |
| TRIVY_IMAGE_ANALYSIS.md | 820 | summary | Trivy |
| trivy-image.json | 919860 | raw report | Trivy image |
| trivy-jar.json | 266 | raw report | Trivy jar |
| SBOM_GENERATION_REPORT.md | 350 | summary | SBOM |
| sbom/sbom-cyclonedx.json | 320313 | raw SBOM | CycloneDX |
| CVE_2026_47890_ASSESSMENT.md | 1133 | summary | CVE assessment |
| PKI_IMPLEMENTATION_REVIEW.md | 940 | summary | PKI review |
| DORA_METRICS_ASSESSMENT.md | 1043 | summary | DORA |
| REDACTION_REPORT.md | 627 | summary | Redaction |
| DOCUMENT_RECONCILIATION.md | 1064 | summary | Reconciliation |
| TASK_COMPLETION_MATRIX.md | 3556 | summary | Task status |
| FINAL_EXECUTION_REPORT.md | 1371 | summary | Final exec |
| REPORT_CHANGELOG.md | 396 | summary | Changelog |
| REPORT_FACT_CHECK.csv | 391 | data | Fact check |

## 2. Referenced consolidated report files
- `BAO_CAO_TONG_HOP_MINH_CHUNG_DEVSECOPS_UPDATED.md`: referenced in changelog; **not found in inspected scope** (`eoffice-be/` root and `docs/`).
- `BAO_CAO_TONG_HOP_MINH_CHUNG_DEVSECOPS.md` / `..._FINAL.md`: not found in `eoffice-be/` scope (one exists at workspace root: `C:/Users/luan/Documents/nckh-devsecops/BAO_CAO_DOI_CHIEU_BANG_CHUNG_DEVSECOPS.md`, outside repo scope).

## 3. Source/config inspected
- `.github/workflows/*.yml` (4 pipelines) — reviewed via CI_PIPELINE_REVIEW.md.
- `src/main/java/.../security/pki/PdfSigner.java` — reviewed PKI.
- `pom.xml` — dependency/scan config (not fully reproduced here).
- `application.yml` — PKI/storage config.
- `owasp-suppression.xml`, `.trivyignore` — referenced by analyses.

## 4. Not found in inspected scope
- Raw Postman/Newman execution report (only matrices + review summary).
- Raw TruffleHog execution report (config only).
- Raw ZAP HTML/JSON/XML reports (only CSV summaries; dast folders may exist under docs/ but not re-inspected here).
- Full commit SHA mapping for Heroku release.
- External advisory for CVE-2026-47890.

## 5. Scope note
Inventory covers `eoffice-be/evidence/` and referenced docs/config. It does not claim global absence of files elsewhere; files not found are reported as "not found in inspected scope".
