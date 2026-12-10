# CI PIPELINE REVIEW

Source: .github/workflows/*.yml (commit 7fb4730).

## Summary
| Pipeline | Trigger | Runner | Tests | Security | Deploy | Gate |
|---|---|---|---|---|---|---|
| P1 PR Gate | pull_request to dev | ubuntu-latest | mvn clean verify | Trivy CRITICAL, TruffleHog, Sonar | no | Trivy CRITICAL fail; Sonar QG; AI review |
| P2 Dev Secure Deploy | push dev | ubuntu-24.04 | skip tests | Docker build | Heroku | health check |
| P3 Scheduled Deep Scan | schedule + dispatch | ubuntu-latest | no | Trivy fs all, SBOM, Dependency-Check (fail CVSS>=9) | no | CVSS>=9/CRITICAL fail |
| P4 DAST | workflow_run/schedule/dispatch | ubuntu-latest | no | ZAP authenticated/unauth | no | HIGH/CRITICAL fail; URLs>=10 |

## Findings
- Least privilege: P1 contents:read, pull-requests:write; P2/P3/P4 contents:read. OK.
- Concurrency configured in all.
- Java 21 + maven cache configured.
- Artifact upload with if:always in P1 (test reports), P3, P4. P2 only failure logs.
- TruffleHog step has continue-on-error:true (does not block). Finding: secret scan non-blocking.
- P2 skips tests (relies on P1). Acceptable if branch protection enforces P1.
- DAST authenticated mode depends on secrets DAST_STAGING_USER/PASS; fallback unauthenticated baseline if missing.
- Dependency-Check uses NVD_API_KEY secret and suppression file owasp-suppression.xml.
- .trivyignore contains 9 CVE exceptions with expiry 2027-01-09.

## Limitations
- No local run of workflows; evidence from source + gh run list only.
- Branch protection: `dev` branch is NOT protected (gh api returned 404 "Branch not protected"). Finding: no required status checks/PR reviews enforced at branch level.
