# INITIAL INVENTORY — DevSecOps EOffice

Generated: 2026-11-08 (ICT). Repository: eoffice-be (primary). Workspace root: C:/Users/luan/Documents/nckh-devsecops.

## Repository / Git
- Branch: dev
- HEAD: 7fb4730ddce8bed8cd3ac6ec4aaa4b390860e343
- Last commit: 2026-11-06 13:41:01 +0700 — "fix: suppress swagger-ui DOMPurify CVSS 10 CVEs in OWASP scan"
- Working tree: 1 untracked file docs/TECHNICAL_AUDIT_REPORT.md (pre-existing, not deleted).
- No .git at workspace root; eoffice-be is the git repo.

## Key directories
- .github/workflows: 4 BE pipelines (PR Gate, Dev Secure Deploy, Scheduled Deep Scan, DAST).
- docs/: reports, feature-gap-analysis, sql, reports/.
- docs/devsecops-report/: design/operation/evaluation + evidence (DAST runs, behavioral self-test).
- artifacts/dast-41270852617/: zap workspace evidence (duplicate of docs copy).
- logs/eoffice-be.log: 2.8MB application log.
- src/main, src/test.
- uploads/keystores.

## Workflows
- pipeline-1-pr-gate.yml
- pipeline-2-dev-secure-deploy.yml
- pipeline-3-scheduled-deep-security-scan.yml
- pipeline-4-dast-scan.yml

## Existing evidence/report locations
- docs/devsecops-report/evidence/dast-authenticated-39625845710/
- docs/devsecops-report/evidence/dast-authenticated-39782959149/
- docs/devsecops-report/evidence/dast-authenticated-41270852617/
- docs/devsecops-report/evidence/behavioral-security-selftest-20261101/
- artifacts/dast-41270852617/zap_workspace/
- docs/pipeline-ci-report.md, docs/pipeline-operation-report.md (referenced)

## Tooling availability (local)
- gh: installed & authenticated (luannv07).
- java 21 available.
- mvn: NOT installed; mvnw wrapper distributionType=only-script (needs download). Local mvn verify NOT EXECUTED.
- trivy: NOT installed locally.
- zap: not installed locally (Docker-based in CI).
- python: not available (use node).

## Consolidated report
- No BAO_CAO_TONG_HOP_MINH_CHUNG_DEVSECOPS*.md found in repo. Will create BAO_CAO_TONG_HOP_MINH_CHUNG_DEVSECOPS_UPDATED.md (new) at eoffice-be root/docs.

## Secrets
- gh token present; values NOT printed. Other secrets only in GitHub Secrets; not accessible locally.
