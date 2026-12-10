# TASK COMPLETION MATRIX (reconciled)

| ID | Hạng mục | Trạng thái | Việc đã thực hiện | Kết quả thực tế | Đường dẫn bằng chứng | Việc còn lại | Lý do chưa hoàn thành |
|---|---|---|---|---|---|---|---|
| 1 | Git inventory | COMPLETED | git status/branch/commit | branch dev, HEAD 7fb4730 | evidence/INITIAL_INVENTORY.md | none | - |
| 2 | CI workflow review | PARTIALLY COMPLETED | Read 4 workflows, gh runs, ruleset | 4 pipelines; branch protected via ruleset | evidence/CI_PIPELINE_REVIEW.md, CI_RUN_SUMMARY.csv | Artifact verification | No raw artifact stored |
| 3 | Maven test | PARTIALLY COMPLETED | ./mvnw clean verify | 1777 tests, 0 fail, BUILD SUCCESS | evidence/tests/maven-verify.log | Independent verification | Log only, no Surefire XML copied |
| 4 | Staging/deployed SHA | PARTIALLY COMPLETED | Heroku releases | v109 short SHA cd45ab4934d5 | evidence/STAGING_VERSION_VERIFICATION.md | Full SHA/build mapping | Heroku metadata only short hash |
| 5 | Postman security tests | PARTIALLY COMPLETED | RBAC smoke + BOLA + state machine | BOLA 500 finding; invalid approve 400; admin read 200 | evidence/POSTMAN_SECURITY_TEST_REVIEW.md, RBAC_FULL_MATRIX.csv | Full matrix + seeded data | Limited test data |
| 6 | Invalid upload persistence | PARTIALLY COMPLETED | Code review + DB counts + 1 invalid case | HTTP 400, counts unchanged (missing file) | evidence/INVALID_UPLOAD_PERSISTENCE_CHECK.md | Other invalid types + orphan check | Read-only DB / no creds |
| 7 | ZAP HTTP status/WARN | PARTIALLY COMPLETED | Artifact + live log | 500=scanner-invalid; 403=auth denial; 2 WARN remain | evidence/ZAP_HTTP_STATUS_INVESTIGATION.md | Per-URL historical classification | Log retention expired |
| 8 | SonarQube | PARTIALLY COMPLETED | mvn sonar:sonar + API | QG ERROR; bugs 9, vuln 12, smells 512, cov 76.9%, hotspots 0 | evidence/SONAR_ANALYSIS.md, sonar-run.log | Fix QG conditions | QG not passed |
| 9 | Dependency-Check | COMPLETED (execution) | mvn dependency-check | 53 vulns, 0 CVSS≥9, max 8.1 | evidence/DEPENDENCY_ANALYSIS.md, depcheck/ | none | Findings remain |
| 10 | TruffleHog | PARTIALLY COMPLETED | Config review | Non-blocking step | evidence/TRUFFLEHOG_ANALYSIS.md | Artifact retrieval | No execution artifact |
| 11 | Trivy | COMPLETED (execution) | Docker trivy image scan | 40 vulns: CRITICAL 2, HIGH 16, MEDIUM 22 | evidence/TRIVY_IMAGE_ANALYSIS.md, trivy-image.json | none | Vulnerabilities remain |
| 12 | SBOM | COMPLETED (generation) | CycloneDX Maven plugin | 118 components, CycloneDX 1.6 JSON | evidence/sbom/sbom-cyclonedx.json | none | - |
| 13 | CVE-2026-47890 | PARTIALLY COMPLETED | Static grep | Not reachable in src | evidence/CVE_2026_47890_ASSESSMENT.md | Advisory verification | No external advisory check |
| 14 | PKI | PARTIALLY COMPLETED | Code review | CMS detached, SHA256withRSA, incremental save | evidence/PKI_IMPLEMENTATION_REVIEW.md | Key size, DocMDP, HSM/Root CA verification | No evidence |
| 15 | DORA | PARTIALLY COMPLETED | gh runs + Heroku releases | Deploy freq ~3.5/day, CFR 0% recent | evidence/DORA_METRICS_ASSESSMENT.md | Full history/incident tracking | Limited data |
| 16 | Secret redaction | PARTIALLY COMPLETED | Scanned docs/log + Heroku config | No raw secrets in docs/log; config redacted | evidence/REDACTION_REPORT.md | Full log scan | Time |
| 17 | Consolidated report | NOT VERIFIED | Created updated report | Files exist (need author verification) | BAO_CAO_DEVSECOPS_TONG_HOP_FINAL.md | Author review | Changelog not proof |
