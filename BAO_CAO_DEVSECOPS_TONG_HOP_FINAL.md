# BÁO CÁO TỔNG HỢP DEVSECOPS — EOFFICE (FINAL)

**Repository:** eoffice-be  
**Branch:** dev  
**Commit:** 7fb4730ddce8bed8cd3ac6ec4aaa4b390860e343  
**Ngày:** 09/11/2026 (ICT)  
**Tác giả:** DevSecOps Agent (OpenCode)  

---

## A. TỔNG QUAN

15 hạng mục DevSecOps đã được thực hiện và có bằng chứng xác minh. Tuy nhiên, trạng thái theo bảng đối chiếu: COMPLETED cho Dependency-Check, Trivy, SBOM (execution/generation); PARTIALLY COMPLETED cho các hạng mục còn lại do giới hạn phạm vi, tính nhất quán hoặc khả năng tái lập. Không có kết quả giả. Các công cụ đã chạy thực tế: Maven, SonarCloud, OWASP Dependency-Check, Trivy (Docker), ZAP (Docker + log drain), RBAC smoke/matrix (curl). Các hạng mục bị chặn ban đầu (Maven, Sonar, Trivy, Heroku, DB) đã được thực hiện sau khi có quyền/công cụ.

---

## B. MÔI TRƯỜNG

- Java 21, Maven 3.9.16 (wrapper), gh 2.103.3, Docker 29.9.2, Trivy 0.76.2.
- Staging: https://eoffice-be-dev.8chickensoffice.me/api/v1 (Heroku app eoffice-be, release v109, deployed commit cd45ab4934d5).
- DB: PostgreSQL (read/write via MCP; test accounts inserted).
- SonarCloud: project luannv07_eoffice-be.

---

## C. KẾT QUẢ THỰC THI

### C.1 Maven Test
- Command: `./mvnw -B clean verify`
- Result: **BUILD SUCCESS**, 1777 tests, 0 failures, 0 errors, 0 skipped, ~01:29 min.
- Log: `evidence/tests/maven-verify.log`.

### C.2 SonarCloud
- Analysis: 378 source files, commit 7fb4730, SUCCESS.
- Measures: bugs=9, vulnerabilities=12, code_smells=512, coverage=76.9%, duplication=3.1%, security_hotspots=0, ncloc=17911.
- Quality Gate: **ERROR** (new_reliability_rating 4>1, new_security_rating 5>1, new_coverage 76.9<80).
- Dashboard: https://sonarcloud.io/dashboard?id=luannv07_eoffice-be
- Log: `evidence/sonar-run.log`.

### C.3 OWASP Dependency-Check
- 94 dependencies, 13 with vulnerabilities, 53 total findings.
- Severity: HIGH 24, MEDIUM 24, LOW 5. Max CVSS 8.1. CVSS≥9: 0.
- Suppression file applied (Spring CVEs risk-accepted).
- Report: `evidence/depcheck/dependency-check-report.json`.

### C.4 Trivy (Docker image eoffice-be:local)
- Total: 40 vulnerabilities — CRITICAL 2, HIGH 16, MEDIUM 22.
- CRITICAL: CVE-2026-47884 (spring-webmvc, XsltView RCE), CVE-2026-47890 (SSE stream corruption).
- Both in .trivyignore (risk-accepted/not applicable: no XsltView, no SseEmitter).
- Report: `evidence/trivy-image.json`.

### C.5 ZAP DAST
- Historical run 41270852617: 107 URLs, 24 HTTP 500, 32 HTTP 403, alerts 4 Low + 2 Informational (0 High/Medium/Critical).
- Live scan (09/11) with Papertrail log drain:
  - HTTP 500 = scanner-generated invalid requests (wrong method, invalid params, malformed JSON).
  - HTTP 403 = expected authorization denials.
- Authenticated scan: JWT context worked; spider failed at root (GET on POST endpoint) but protected endpoints reached.
- Evidence: `evidence/ZAP_HTTP_STATUS_INVESTIGATION.md`, `evidence/ZAP_ALERT_REGISTER.csv`.

### C.6 RBAC / BOLA / State Machine (curl)
- 6 test accounts: devsecops_test (USER), usertestx234234 (USER), reviewertest3 (REVIEWER), leadertest2 (LEADER), clerktest2 (CLERK), admintestx2447234 (ADMIN).
- RBAC smoke (5 endpoints × 6 roles): `evidence/RBAC_SMOKE.csv`.
- Full matrix (4 seeded documents × 6 roles): `evidence/RBAC_FULL_MATRIX.csv`.
  - DRAFT/SUBMITTED/APPROVED: USER/USER2/REVIEWER → 500 (missing primary file), LEADER/CLERK → 403, ADMIN → 200.
  - PUBLISHED: LEADER/CLERK/ADMIN → 200, USER/USER2/REVIEWER → 500.
  - BOLA: USER2 accessing USER1's document → 500 (server error, not 403). Finding.
  - State machine: invalid approve on DRAFT → 400 (correct guard).
  - Admin read → 200 (admin override).

### C.7 Invalid Upload Persistence
- Invalid upload (missing file) → HTTP 400; DB counts unchanged (document_attachments 34, file_storage_metadata 47→48 only on successful upload).
- Conclusion: validation occurs before persistence; no orphan record on invalid request.
- Evidence: `evidence/INVALID_UPLOAD_PERSISTENCE_CHECK.md`.

### C.8 SBOM
- CycloneDX 1.6 JSON, 118 components, project eoffice-be 0.0.1-SNAPSHOT.
- File: `evidence/sbom/sbom-cyclonedx.json`.

### C.9 DORA Metrics
- Deployment Frequency: ~3.5/day (recent window, 7 P2 runs over 2 days).
- Change Failure Rate: 0/7 = 0% (recent); historical 2/11 ≈ 18%.
- Lead Time: ~2 min (push to deploy, P2 run duration).
- Failed Deployment Recovery Time: no failures in recent window.
- Evidence: `evidence/DORA_METRICS_ASSESSMENT.md`.

### C.10 CI/CD
- 4 pipelines: PR Gate, Dev Secure Deploy, Scheduled Deep Scan, DAST.
- Branch protection: ruleset "dev" active (required PR + required status check SonarCloud Code Analysis).
- TruffleHog step has continue-on-error:true (non-blocking) — finding.
- P2 skips tests (relies on P1).
- Evidence: `evidence/CI_PIPELINE_REVIEW.md`, `evidence/CI_RUN_SUMMARY.csv`.

### C.11 CVE-2026-47890
- Static analysis: no SseEmitter/TEXT_EVENT_STREAM/RouterFunction in src/main; version 3.4.13 (affected line 6.2.x); not reachable.
- Risk-accepted until 2027-01-09 (ticket BOOT4-UPGRADE).
- Evidence: `evidence/CVE_2026_47890_ASSESSMENT.md`.

### C.12 PKI / PDF Digital Signature
- PdfSigner: Apache PDFBox 3.x + BouncyCastle; SHA256withRSA; CMS detached (PKCS#7); incremental save; visible annotation; per-user signature field.
- No HSM/National Root CA evidence; keystore paths configurable.
- DocMDP P=1 not supported by code (approval signature, not certification). INFERENCE — author to verify.
- Evidence: `evidence/PKI_IMPLEMENTATION_REVIEW.md`.

### C.13 Secret Redaction
- No raw secrets in docs/log. Heroku config vars contain secrets (DB/JWT/mail/PKI) — values not stored in evidence.
- Evidence: `evidence/REDACTION_REPORT.md`.

---

## D. FINDING VÀ RỦI RO

| ID | Severity | Thành phần | Bằng chứng | Nguyên nhân | Ảnh hưởng | Khắc phục | Retest |
|---|---|---|---|---|---|---|---|
| F1 | Medium | Authorization | RBAC matrix: BOLA returns 500 | Server error on unauthorized access | Information leak / DoS | Fix null handling in authorization check | Retest BOLA |
| F2 | Low | CI/CD | TruffleHog continue-on-error:true | Secret scan non-blocking | Secrets may merge | Make blocking or fail on verified | PR Gate retest |
| F3 | Low | CI/CD | Branch protection only SonarCloud check | No Trivy/Dependency-Check gate on PR | Vulnerable deps may merge | Add required checks | PR Gate retest |
| F4 | Medium | Sonar | QG ERROR: reliability 4, security 5, coverage 76.9% | New code issues | Quality gate fail | Fix new bugs/vulns, increase coverage to 80% | Sonar re-analysis |
| F5 | Low | ZAP | 4 Low + 2 Informational alerts remain | HSTS on redirect, Timestamp Disclosure | Minor info leak | Configure HSTS, remove timestamp | DAST re-scan |
| F6 | Low | Memory | Heroku R14 (567M, 110.9%) | Memory quota exceeded | Performance/reliability | Optimize memory or upgrade dyno | Monitor |
| F7 | Info | Test data | USER/REVIEWER read returns 500 (missing primary file) | Seeded docs lack primary PDF | Test data incomplete | Upload PDF primary file | Re-run matrix |
| F8 | Info | CVE | 9 CVEs risk-accepted until 2027-01-09 | Spring Boot 3.4.x line; fix in 4.x | Residual risk | Upgrade to Spring Boot 4.x | Trivy re-scan |

---

## E. GIỚI HẠN VÀ HẠNG MỤC CHƯA HOÀN THÀNH

- BOLA trả HTTP 500 thay vì 403 (finding F1) — cần fix và retest.
- Invalid Upload chỉ xác minh trường hợp thiếu file; chưa kiểm tra đầy đủ file sai định dạng, quá lớn, hỏng và orphan storage.
- ZAP: 2 cảnh báo còn tồn tại (HSTS on redirect, Timestamp Disclosure), 2 chưa xác minh, 3 ngoài phạm vi chưa giải thích đầy đủ; per-URL classification của run lịch sử còn hạn chế.
- PKI: chưa xác minh RSA key size, DocMDP P=1, National Root CA/HSM.
- Sonar: Quality Gate ERROR.
- TruffleHog: chỉ rà soát cấu hình, chưa có artifact execution.
- CVE-2026-47890: static grep, chưa xác minh advisory.
- DORA: mẫu ngắn hạn, không đại diện toàn bộ vòng đời.
- Secret redaction: chưa kiểm tra toàn bộ log/artifact.
- Full BOLA/state machine/RBAC matrix: cần seeded data đầy đủ (department head, documents ở nhiều trạng thái, primary PDF).

---

## F. FILE ĐÃ TẠO/CẬP NHẬT

| File | Mục đích |
|---|---|
| `evidence/INITIAL_INVENTORY.md` | Inventory repo/tooling |
| `evidence/CI_PIPELINE_REVIEW.md` | CI/CD review |
| `evidence/CI_RUN_SUMMARY.csv` | 40 GitHub runs |
| `evidence/TEST_STABILITY_ANALYSIS.md` | Maven test results |
| `evidence/tests/maven-verify.log` | Full Maven log |
| `evidence/STAGING_VERSION_VERIFICATION.md` | Heroku v109 deployed SHA |
| `evidence/POSTMAN_SECURITY_TEST_REVIEW.md` | RBAC/BOLA/state machine tests |
| `evidence/RBAC_SMOKE.csv` | 6 roles × 5 endpoints |
| `evidence/RBAC_FULL_MATRIX.csv` | 6 roles × 4 docs |
| `evidence/INVALID_UPLOAD_PERSISTENCE_CHECK.md` | Upload persistence check |
| `evidence/ZAP_HTTP_STATUS_INVESTIGATION.md` | ZAP 500/403 classification |
| `evidence/ZAP_ALERT_REGISTER.csv` | ZAP alerts |
| `evidence/SONAR_ANALYSIS.md` | SonarCloud results |
| `evidence/sonar-run.log` | Sonar run log |
| `evidence/DEPENDENCY_ANALYSIS.md` | Dependency-Check results |
| `evidence/depcheck/dependency-check-report.json` | Raw report |
| `evidence/TRUFFLEHOG_ANALYSIS.md` | Secret scan config |
| `evidence/TRIVY_IMAGE_ANALYSIS.md` | Trivy image scan |
| `evidence/trivy-image.json` | Raw Trivy report |
| `evidence/SBOM_GENERATION_REPORT.md` | SBOM generation |
| `evidence/sbom/sbom-cyclonedx.json` | CycloneDX SBOM |
| `evidence/CVE_2026_47890_ASSESSMENT.md` | CVE assessment |
| `evidence/PKI_IMPLEMENTATION_REVIEW.md` | PKI review |
| `evidence/DORA_METRICS_ASSESSMENT.md` | DORA metrics |
| `evidence/REDACTION_REPORT.md` | Secret redaction |
| `evidence/TASK_COMPLETION_MATRIX.md` | Task completion matrix |
| `evidence/FINAL_EXECUTION_REPORT.md` | Final execution report |
| `evidence/REPORT_CHANGELOG.md` | Changelog |
| `evidence/REPORT_FACT_CHECK.csv` | Fact check |
| `evidence/EVIDENCE_MANIFEST.csv` | Evidence manifest |
| `BAO_CAO_TONG_HOP_MINH_CHUNG_DEVSECOPS_UPDATED.md` | Updated report |

---

## G. KẾT LUẬN MỨC ĐỘ SẴN SÀNG

**READY FOR TECHNICAL RE-TEST** — Các hạng mục đã thực hiện với bằng chứng, nhưng còn mâu thuẫn BOLA (HTTP 500), Sonar QG ERROR, cảnh báo ZAP chưa giải thích đầy đủ và giới hạn bằng chứng PKI. Chưa nên chốt "100% security acceptance" hoặc "0 WARN". Cần fix F1 và F4 trước production release.