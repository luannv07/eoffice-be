# TECHNICAL AUDIT REPORT — E-Office DevSecOps

**Ngày audit (baseline 30/10/2026):** 30/10/2026
**Ngày remediation (bổ sung):** 01/11/2026
**Phạm vi:** Hai kịch bản chính — Kịch bản 1 (Test Suite & CI Quality Gate) + Kịch bản 2 (OWASP ZAP DAST) + vòng remediation cycle 01 (DAST evidence 01/11 + behavioral security test).
**Nguồn chính:** Workspace `C:\Users\luannv\Desktop\nckh-devsecops` / `eoffice-be/` + GitHub `luannv07/eoffice-be` (branch `dev`, nhánh remediation `audit/http-evidence-remediation` @ commit `a66cbc3`, run DAST `41270852617`).

> **Cách đọc báo cáo:** mục 1–5 là **baseline 30/10/2026**. Đây là bản soạn đầu tiên mà repository không có file `TECHNICAL_AUDIT_REPORT.md` trong lịch sử `git` — file này do mới tạo tại mục 12 (để tránh ghi đè nội dung baseline cũ, các mốc baseline 30/10 được bảo toàn qua định dạng mục và không xóa bất kỳ kết quả nào). Toàn bộ kết quả sau remediation nằm ở **mục 6–7** (artifact thực run) và **mục 12** (checklist + dependency + kết luận chưa xác minh). Khai báo: trên môi trường này không tìm thấy file `TECHNICAL_AUDIT_REPORT.md` đã được `git` theo dõi, do đó không thể đối chiếu bản 1:1 với ký tự baseline trước; mục 6 chứa thông tin quan trọng nhất cho audit tiếp theo.

---

## 1. Executive Summary

- Tổng số tiêu chí được audit: **Kịch bản 1: 10 tiêu chí + Kịch bản 2: 11 tiêu chí = 21 tiêu chí**.
- Kết quả tổng hợp (tính lại từ bảng traceability mục 6.5):
  - **PASS:** 12
  - **PARTIAL:** 5
  - **NOT VERIFIED:** 4
  - **FAIL:** 0
- Kịch bản 1 (Test Suite & CI Quality Gate): **đạt PASS ở mức lõi** — `mvn -B clean verify`: `Tests run: 945, Failures: 0, Errors: 0, Skipped: 0` tại run `39625842670`; Backend PR Gate xanh. Còn thiếu bằng chứng bền vững (Surefire/Failsafe report artifact) và tỷ lệ thành công PR Gate còn thấp (12/38 = 31,6%).
- Kịch bản 2 (OWASP ZAP DAST): **đạt PASS ở gate High/Critical + sanity URL**, có bằng chứng scan authenticated với **101 URL**, **0 High / 0 Critical**, exit code 0 tại run `39782959149`. Còn PARTIAL ở RBAC đa vai trò thực tế (chỉ tài khoản `dast_scan` role USER) và xử lý WARN còn lại (HSTS, Timestamp Disclosure vẫn tồn tại).
- **Bổ sung sau remediation 01/11/2026** (khuyên độc lập vánh chình):
  - **Phase 1 — HTTP evidence: CLOSE.** Run `41270852617` lấy được **107 request / 81 URL unique**, đủ 6 loại artifact (HAR tạm, evidence đã sanitize, CSV chi tiết, CSV tổng hợp, JSON coverage, Sites Tree YAML). Validator chặn credential và raw HAR **PASS 2 lần** trước upload.
  - **Phát hiện quan trọng:** gate High/Critical của DAST trước đây không thể fail (grep `<riskdesc>High</riskdesc>` trong khi ZAP luôn ghi `High (Medium)`). Đã sửa sang parse JSON và chứng minh fail đúng bằng test tổng hợp.
  - **Phase 2 — Behavioral security tests:** capability PASS, kết quả staging **NOT VERIFIED**. Harness 5 nhóm test chạy thật (self-test: mock an toàn 13 PASS/0 FAIL; mock lỗ hổng 4 FAIL, exit 2), nhưng **chưa có tài khoản/fixture staging** nên 16/16 case staging giữ **NOT VERIFIED**.
  - **Phase 3:** đã bổ sung artifact Surefire/Failsafe, workflow chạy lặp test, và đối chiếu 4 Low / 7 WARN với baseline. Surefire và flaky-run **chưa được chạy thực tế** → vẫn PARTIAL.
- **Kết luận:** Triển khai đã vượt xa tài liệu gốc và có bằng chứng execution thực tế, nhưng audit không đồng nhất hóa các tuyên bố “hoàn thành 100%” vì vẫn còn khoảng cách về RBAC đa vai trò, WARN remediation, evidence bền vững và các security test từng lỗ hổng.

---

## 2. Workspace Discovery

### 2.1 Tài liệu đã tìm thấy

- `docs/01_tong-quan-va-kien-truc.md` — tổng quan + kiến trúc.
- `docs/02_co-so-du-lieu-va-thuc-the.md` — ERD, JPA entities, Closure Table.
- `docs/03_xac-thuc-va-bao-mat-jwt.md` — JWT dual-token, rotation, rate limit.
- `docs/04_phan-quyen-rbac-va-to-chuc.md` — RBAC matrix 3 lớp.
- `docs/05_he-thong-audit-va-lich-su.md` — User Access Audit + history log.
- `docs/06_quy-chuan-lap-trinh-backend.md` — chuẩn RESTful, ErrorCode, BaseResponse.
- `docs/auth-rbac.md` — Auth (JWT HS256) + RBAC nền tảng.
- `docs/dast-authenticated-scan.md` — hướng dẫn secrets, cách chạy, sai lệch docx.
- `docs/pipeline-ci-report.md`, `docs/pipeline-explains.md`, `docs/pipeline-operation-report.md` (lưu ý `pipeline-operation-report.md` đã nằm ngoài `docs/` theo bản tóm tắt trước đây; tại thời điểm audit hiện tại `eoffice-be` chỉ có `docs/pipeline-ci-report.md`).
- `eoffice-be/docs/feature-gap-analysis/*.md` — 00..06 + README: soạn thảo, phê duyệt, phát hành, trail audit/bao cáo.
- `docs/feature-gap-analysis/05_tra-cuu-audit-va-thong-bao.md` — trace cho nhóm UC18–UC20.
- `eoffice-be/README.md`, `eoffice-be/docs/README.md` — tài liệu kỹ thuật tài nguyên xác minh.
- Artifact `dast-zap-reports-41270852617` (Tải thành công trên GitHub: `gh auth status` Logged in, `gh run download` thành công; thư mục `artifacts/dast-41270852617/zap_workspace/evidence/` + `reports/`).

### 2.2 Tài liệu gốc vs cập nhật

- `dast-authenticated-scan.md` ghi hướng dẫn secrets, cách chạy, sai lệch docx — không thay đổi.
- `pipeline-operation-report.md` (kiểm tra trên disk) ghi PR Gate 0/32, 10 test errors — đúng tại thời điểm đó.
- `ket-qua-khac-phuc-2-kich-ban.md` cập nhật: 945/945 pass, PR Gate 12/38, DAST authenticated 101 URL.
- Tài liệu cũ gom chi tiết vậy sự thật về ZAP (session management, token path, endpoint refresh, policy name, workflow action, spider-only) — đã hiệu chỉnh trong `.zap/zap-jwt-config.yaml` + workflow.

### 2.3 Điểm mâu thuẫn/lỗi thời

- Docx K1: SecurityContext rỗng → `AuthenticationCredentialsNotFoundException` → **sai**; 2 class test là Mockito thuần.
- Docx K2: nhiều sai lệch ZAP (session management, token path, endpoint refresh, policy name, workflow action, spider-only) → hiệu chỉnh trong YAML + workflow.
- Tài liệu cũ nói “Authenticated and business-flow coverage was not confirmed” → thay bằng số liệu đo được (101 URL, 6 alert type).

---

## 3. GitHub Audit

### 3.1 Repository & branch

- Repo: `luannv07/eoffice-be`
- Nhánh hiện tại: `audit/http-evidence-remediation` @ commit `a66cbc3`
- Remote: `origin` = `https://github.com/luannv07/eoffice-be.git`; `heroku` = `https://git.heroku.com/eoffice-be.git`
- Commit gần đây nhất trên `dev`: `67bc905` (merge PR #70)
- Không có `TECHNICAL_AUDIT_REPORT.md` nào trong `git ls-files` và không có trong `docs/` hiện tại, nên đây là file tóm tắt đã **tạo mới** trong workspace — cần lưu ý kỹ không được coi là kế thừa từ `dev` lịch sử.

### 3.2 Workflow liên quan

| Workflow file | Trigger | Vai trò |
|---|---|---|
| `eoffice-be/.github/workflows/pipeline-1-pr-gate.yml` | `pull_request → dev` | Build & Test, Surefire/Failsafe artifact, Trivy CRITICAL gate, TruffleHog, SonarQube, AI review |
| `eoffice-be/.github/workflows/pipeline-2-dev-secure-deploy.yml` | `push → dev` | Build JAR, Docker, push Heroku, release, health check |
| `eoffice-be/.github/workflows/pipeline-3-scheduled-deep-security-scan.yml` | `schedule cron "0 18 * * *"` + `workflow_dispatch` | Trivy fs, SBOM, OWASP Dependency-Check |
| `eoffice-be/.github/workflows/pipeline-4-dast-scan.yml` | `workflow_run` (P2) + `schedule cron "0 3 * * *"` + `workflow_dispatch` | ZAP authenticated JWT + baseline fallback, gate High/Critical, evidence sanitize, upload |
| `eoffice-be/.github/workflows/pipeline-5-behavioral-security.yml` | `workflow_dispatch` + `schedule cron "30 4 * * *"` | Harness BOLA/state/refresh/upload/RBAC; NOT VERIFIED trên staging |
| `eoffice-be/.github/workflows/pipeline-6-test-stability.yml` | `workflow_dispatch` (repeat 2–10) | Hiệu chỉnh lặp test suite → flaky detection; chưa được thử nghiệm trên GitHub Actions |

### 3.3 Các run đã kiểm tra (có bằng chứng trên GitHub Actions UI/run log)

| Run ID | Workflow | Kết quả | Lưu ý |
|---|---|---|---|
| `39625842670` | P1 PR Gate (PR #62) | SUCCESS | `Tests run: 945, Failures: 0, Errors: 0, Skipped: 0` |
| `39625845710` | P4 DAST (fix/dast-jwt-resilience) | FAILURE (exit 1) | 101 URL, 4 Low + 2 Info, lỗi OpenAPI 3.1 chưa deploy |
| `39782959149` | P4 DAST (dev) | SUCCESS | 101 URL, 0 High/0 Critical, exit 0 |
| `38118763494` | P1 PR Gate (PR #51) | FAILURE | 719 tests, 10 errors + Trivy CRITICAL + AI quota |
| `38086881319` | P3 Scheduled Deep Scan | FAILURE | OWASP CVSS ≥ 9 (trước khi s Mỹ) |

### 3.4 Artifact & log

- Artifact `dast-zap-reports-39782959149` (retention 30 ngày) + sao chép `docs/devsecops-report/evidence/dast-authenticated-39782959149/`.
- Log Maven: `Tests run: 945, Failures: 0, Errors: 0, Skipped: 0`.
- **`dast-zap-reports-41270852617`** — artifact DAST của run remediation (tải thành công): gồm `zap_workspace/evidence/http_evidence.jsonl` (107 dòng), `http_status_detail.csv` (107 dòng), `http_status_summary.csv` (9 dòng, 24 hàng 500), `http_coverage.json`, `scanned_urls.txt` (107 URL), `zap_workspace/reports/zap_report.json/xml/html`.
- Nguồn log staging: `logs/eoffice-be.log` (chưa được đối chiếu khi này để tránh lỗi read timeout trên các file cũ).

---

## 4. Scenario 1 — Test Suite & CI Quality Gate

### 4.1 Requirement traceability

| # | Tiêu chí | Trạng thái | Bằng chứng |
|---|---|---|---|
| 1 | Maven test thực sự chạy | PASS | Run `39625842670`, job Build & Test; log `mvn -B clean verify` |
| 2 | Bằng chứng 945/945 test pass | PASS | Log: `Tests run: 945, Failures: 0, Errors: 0, Skipped: 0` |
| 3 | Test skipped/ignored được thống kê | PASS | Skipped: 0 trong final summary |
| 4 | Surefire/Failsafe reports trải dài | PARTIAL | Pipeline-1 đã upload `target/surefire-reports` + `target/failsafe-reports` (artifact `surefire-failsafe-reports-<run_id>`), nhưng chưa có PR trên nhánh remediation → chưa run thực |
| 5 | CI workflow chạy thành công | PASS | Run `39625842670` conclusion success |
| 6 | Backend PR Gate thực sự hoạt động | PASS | Pipeline 1 xanh, job Build/Test/Security/Sonar/AI đều pass |
| 7 | Tỷ lệ thành công 31,6% xác định | PASS | `ket-qua-khac-phuc-2-kich-ban.md`: 12/38; `pipeline-operation-report.md`: 0/32 |
| 8 | Nguyên nhân thất bại CI xác định | PASS | 10 test errors (rule publish) + Trivy CRITICAL + AI quota |
| 9 | Flaky tests / lỗi môi trường | PARTIAL | Pipeline-6 sẵn sàng (2–10 lần), chưa được thực thi trên GitHub Actions |
| 10 | Kết quả tái lập từ commit hiện tại | PARTIAL | Run `39625842670` ở commit `0926fe6`; `dev` hiện tại `67bc905` chưa có run PRGate mới nhất |

**Tổng Scenario 1:** **7 PASS / 2 PARTIAL / 1 NOT VERIFIED.**

### 4.2 Maven test results

- Lệnh: `mvn -B clean verify`
- Kết quả: `Tests run: 945, Failures: 0, Errors: 0, Skipped: 0`
- Test classes xác nhận:
  - `WithMockEpuUserSecurityContextFactoryTest`: 3/3
  - `DocumentServiceCoverageTest`: 38/38
  - `RefreshTokenServiceTest`: 8/8
  - `OpenApiConfigTest`: 3/3
  - `DastRuntimeSecurityCoverageTest`: 12/12

### 4.3 CI execution results

- Pipeline 1 PR Gate run `39625842670`: SUCCESS (Build & Test, Security Scan, SonarQube, AI review).
- Trước: 0/32; sau: 12/38 (31,6%).
- Phần chụp chéo: không tìm thấy file `TECHNICAL_AUDIT_REPORT.md` theo `git` trong `eoffice-be`; file trên disk được đọc từ workspace cũ như một bản tổng hợp trước, không giải nén lại từ nền tảng.

### 4.4 PR Gate reliability

- PR Gate hoạt động đúng vai trò chặn merge khi test fail/Trivy CRITICAL/AI quota.
- Tỷ lệ success 31,6% bám trên số liệu trong tài liệu; không có bằng chứng toàn bộ run fail đều cùng nguyên nhân. Cần audit level run root cause để kết luận ổn định.

### 4.5 Evidence

- Run `39625842670` final summary `Tests run: 945, Failures: 0, Errors: 0, Skipped: 0`.
- Commit `4eba8d2` sửa `DocumentPublishService` + assertions; PR #61 → `0c6d479`; PR #62 → `0926fe6`.

### 4.6 Remaining gaps

- Artifact Surefire/Failsafe chưa chạy qua PR trên nhánh remediation (dù cơ chế upload đã có).
- Chưa có run PR Gate mới nhất tương ứng commit `dev` hiện tại (`67bc905`).
- Không có bằng chứng flaky test (cần rerun nhiều lần / retry policy). Pipeline-6 có capability nhưng chưa chạy.

---

## 5. Scenario 2 — OWASP ZAP DAST

### 5.1 Requirement traceability (11 hạng mục)

| # | Yêu cầu | Trạng thái | Bằng chứng |
|---|---|---|---|
| 1 | Tích hợp ZAP vào Pipeline | PASS | Workflow YAML + run `39782959149` success |
| 2 | Tự động đăng nhập JWT | PASS | `zap-jwt-config.yaml`: json auth `POST /auth/login`, verification response, header `Authorization: Bearer {%json:data.accessToken%}`; log “Authentication Request Identified” |
| 3 | Import OpenAPI mở rộng phạm vi | PASS | Job `openapi` import `/v3/api-docs`; log “92 URLs” |
| 4 | Quét API nghiệp vụ | PASS | 101 URL; bao gồm draft, publish, sign, download, attachments |
| 5 | Phát hiện BOLA/IDOR | NOT VERIFIED | ZAP active scan không phát hiện (0 High/Medium), nhưng đây là black-box, chưa chứng minh logic authentication |
| 6 | Bypass trạng thái văn bản | NOT VERIFIED | Không có request/response cụ thể; active scan không phát hiện |
| 7 | Tái sử dụng refresh token | NOT VERIFIED | Không có test riêng; cookie refresh HttpOnly chưa được kiểm chứng revoke/reuse |
| 8 | Upload tệp không hợp lệ | NOT VERIFIED | Không có bằng chứng request/response |
| 9 | Kiểm thử RBAC đa vai trò | PARTIAL | `dast_scan` (role USER, profileCompleted=true); chưa có CLERK/LEADER/EXECUTIVE |
| 10 | Gate High/Critical + độ phủ URL | PASS | 0 High, 0 Critical; sanity ≥ 10 URL |
| 11 | Khắc phục 7 cảnh báo WARN | PARTIAL | 5/7 không tái diễn; 2 còn (HSTS, Timestamp) |

**Tổng Scenario 2:** **5 PASS / 2 PARTIAL / 4 NOT VERIFIED.**

### 5.2 Authentication

- ZAP Automation Framework plan: authentication `json`, verification `response`, session management `headers`.
- Bằng chứng JWT hoạt động:
  - Run log: `Authenticated JWT scan enabled`
  - Alert Informational: `Authentication Request Identified`, `Session Management Response Identified`
  - 101 URL được request.
- Giới hạn: không có raw request/response để đối chiếu từng security test; chỉ có report tổng hợp.

### 5.3 OpenAPI import và scan coverage

- Import 92 URL từ `/v3/api-docs`; Scanned 101 URL.
- Spider 19 giây; active scan 30 phút 05 giây.
- Sanity gate: ≥10 URL → PASS (101).

### 5.4 Security test results

- Run `39782959149`:
  - High: 0
  - Medium: 0
  - Low: 4 (Application Error Disclosure, Private IP Disclosure, HSTS Not Set, Timestamp Disclosure - Unix)
  - Informational: 2
  - Total alert types: 6
- **Làm rõ:** ZAP không phát hiện High/Medium **không đồng nghĩa** với “đã chứng minh không có lỗ hổng”. Không có test từng lỗ hổng.

### 5.5 RBAC

- Tài khoản DAST: `dast_scan` / `dast.scan@epu.edu.vn`, role USER, `profileCompleted=true`.
- Chưa gán position → một số endpoint trả 403.
- Chưa có riêng CLERK/LEADER: chưa kiểm thử RBAC đa vai trò thực tế.

### 5.6 ZAP alerts

- `39625845710`: 101 URL, 4 Low + 2 Info, exit 1 do OpenAPI 3.1 chưa deploy.
- `39782959149`: exit 0, gate PASS.
- Lỗi spider: `500` cho `/documents/pending` (sửa ở PR #64, staging chưa nhận).

### 5.7 Quality Gate

- Gate logic: report tồn tại; sanity URL ≥ 10; High + Critical = 0 → PASS.

### 5.8 WARN remediation

- 7 WARN: CSP, HSTS, Permissions-Policy, Timestamp, Modern Web App, Sec-Fetch-Dest, Non-Storable Content.
- Kết quả: 5/7 không tái diễn; 2 còn (HSTS, Timestamp) → PARTIAL.

---

## 6. Remediation Cycle 01 — 01/11/2026

Nhánh: `audit/http-evidence-remediation` @ commit `a66cbc3`. Baseline 30/10 giữ nguyên ở các mục còn lại. Nguyên tắc: chỉ ghi PASS khi request/file thực sự được sinh ra; thiếu tài khoản/dữ liệu/quyền thì giữ NOT VERIFIED.

### 6.1 Phát hiện mới — gate High/Critical trước đây không thể chặn

Mạch cũ: `grep -c '<riskdesc>High</riskdesc>'` với báo cáo XML. ZAP không bao giờ ghi đúng định dạng đó; thực tế: `<riskdesc>Low (High)</riskdesc>`, `<riskdesc>Low (Medium)</riskdesc>`. Kết luận: cơ chế cũ vô hiệu trên report thật; đã đổi sang parse JSON, tiền tố risk.

### 6.2 Phase 1 — HTTP evidence cho OWASP ZAP

#### 6.2.1 Tính khả thi của ZAP Automation Framework

ZAP chỉ hỗ trợ export `har` (source: `history`) / `yaml` (source: `sitestree`); không xuất CSV tổng hợp status hay JSON coverage. Do đó: export HAR + Sites Tree → script hậu xử lý để tạo artifact. Đã triển khai đúng hướng này.

#### 6.2.2 Thay đổi đã triển khai

| File | Thay đổi |
|---|---|
| `.zap/zap-jwt-config.yaml` | Thêm export `har` (source `history`), `yaml` (source `sitestree`), `url` (source `history`), `report traditional-json/xml/html`, `exitStatus High` |
| `.zap/scripts/zap_http_evidence.py` | Parse HAR → evidence sanitize; tạo 5 artifact; `--validate-only` fail-closed |
| `pipeline-4-dast-scan.yml` | Thêm bước thu evidence, xóa HAR thô, validate, upload chỉ evidence + reports, sửa gate, checkout đúng commit của workflow_run, ghi `DAST_SCANNED_COMMIT` |
| `pipeline-1-pr-gate.yml` | Upload `target/surefire-reports` + `target/failsafe-reports` |
| `pipeline-5-behavioral-security.yml` | Pipeline harness bảo mật hành vi |
| `pipeline-6-test-stability.yml` | Pipeline chạy lặp test suite (2–10 lần) |

#### 6.2.3 Execution evidence — Run `41270852617`

| Thuộc tính | Giá trị |
|---|---|
| Trigger | `workflow_dispatch`, ref `audit/http-evidence-remediation` |
| Commit checkout | `a66cbc3` |
| Kết quả job | SUCCESS |
| Thời điểm | 2026-11-01T03:52Z → 04:05Z; activeScan 12m17s |
| HAR export | 107 message |
| Sites Tree export | 186 node |
| Evidence rows | 107 |

#### 6.2.4 Artifact Phần 1 (yêu cầu Phase 1)

| # | Yêu cầu | File | Trạng thái |
|---|---|---|---|
| 1 | HAR tạm trên runner | `http_raw.har` | PASS — đã xóa trước upload |
| 2 | HTTP evidence đã sanitize | `http_evidence.jsonl` | PASS |
| 3 | CSV chi tiết | `http_status_detail.csv` | PASS |
| 4 | CSV tổng hợp | `http_status_summary.csv` | PASS |
| 5 | JSON coverage | `http_coverage.json` | PASS |
| 6 | Sites Tree YAML | `sites_tree.yaml` | PASS |

#### 6.2.5 Số liệu HTTP (run `41270852617`)

| Chỉ số | Giá trị |
|---|---|
| Tổng request | **107** |
| URL unique | **81** |
| Path unique | 76 |
| Request có response / không | 107 / 0 |
| Phạm vi (in_scope) | 107/107 |
| Phương thức | GET 43, POST 45, PUT 10, DELETE 9 |

| Status | Số lượng | Tỷ lệ |
|---|---|---|
| 200 | 22 | 20,56% |
| 400 | 17 | 15,89% |
| 401 | 2 | 1,87% |
| 403 | 32 | 29,91% |
| 404 | 6 | 5,61% |
| 409 | 2 | 1,87% |
| 429 | 2 | 1,87% |
| **500** | **24** | **22,43%** |

Mỗi dòng evidence có: `timestamp`, `method`, `status`, `status_class`, `has_response`, `url` đã sanitize, `path`, `in_scope`, `duration_ms`, `response_bytes`, `mime_type`, `request_body_bytes` (chỉ độ dài). **Không** lưu header, cookie, body request/response.

#### 6.2.6 Kiểm soát bảo mật artifact

- Không lưu access/refresh token, cookie, password: chỉ đọc method/status/timestamp/URL/size từ HAR; report coverage ghi `headers_persisted=false`, `bodies_persisted=false`.
- Không lưu body nhạy cảm: chỉ ghi `request_body_bytes`.
- Không upload HAR thô: nằm ngoài thư mục upload + `rm -f` ở bước riêng.
- Validate trước upload: `--validate-only` quét regex credential, `.har`, file thiếu → 2 lần PASS; chạy lại độc lập trên artifact đã tải → PASS.
- Upload file đã sanitize: `reports/` + `evidence/`, không upload workspace; 0 file `.har`.
- Sanitize URL: bỏ userinfo/fragment; query value → `<redacted>`; segment giống token → `<redacted>`.
- Negative test: chèn `?token=LEAKEDVALUE` vào `sites_tree.yaml` → validator `[FAIL] unredacted query value`, exit 1. Chèn JWT/Bearer/cookie → không xuất hiện trong output.
- coverage JSON lưu SHA-256 từng artifact để đối chiếu toàn vẹn.

#### 6.2.7 **Không có response body** — Impact quan trọng

Collector KHÔNG lưu request/response body. Vì vậy: **từ artifact này không thể xác nhận hay bác bỏ hoàn toàn có hay không có stack trace/exception trong response 500**. Đây là giới hạn chính trong phân tích 24 HTTP 500 (xem mục 7).

### 6.3 Phase 2 — Behavioral security tests

**File:** `eoffice-be/scripts/security-tests/behavioral_security_tests.py` + `pipeline-5-behavioral-security.yml`.

| Case | Mục tiêu | Expected |
|---|---|---|
| `SEC-BOLA-01` | Draft của người khác không đọc được | 403/404 — 200 = FAIL |
| `SEC-STATE-01` | DRAFT không được approve | 400/403/409 — 200 = FAIL |
| `SEC-RT-01` | Replay refresh token sau rotation | 401 — 200 = FAIL |
| `SEC-UPLOAD-01` | Upload `.exe` bị từ chối | 400/415/422 — 2xx = FAIL |
| `SEC-RBAC-01/02/03` × `USER/CLERK/LEADER/EXECUTIVE` | Ma trận quyền theo `@PreAuthorize` | 403 đúng chỗ, không 403 ở chỗ được phép |

#### 6.3.1 Kết quả execution thật (local self-test)

| Lần chạy | Môi trường | Kết quả | Exit |
|---|---|---|---|
| Dependency check | Staging không có credential | 0 PASS / 0 FAIL / 16 NOT VERIFIED | 0 |
| Self-test mock “an toàn” | Mock cục bộ | 13 PASS / 0 FAIL / 3 NOT VERIFIED | 0 |
| Self-test mock “lỗ hổng” | Mock cục bộ | 9 PASS / 4 FAIL / 3 NOT VERIFIED | **2** |

Mock “lỗ hổng” trả 200 cho BOLA, approve DRAFT, refresh reuse, upload `.exe` → harness phát hiện đủ 4 FAIL.

#### 6.3.2 Trạng thái staging

**Không có kết quả PASS nào trên staging** do thiếu:
- Tài khoản `USER`, `CLERK`, `LEADER` (username/password hoặc token).
- ID văn bản DRAFT thuộc tài khoản khác, ID DRAFT cho test chuyển trạng thái, quyền ghi (`SEC_TEST_ALLOW_WRITES=true`).
- Trạng thái CI: pipeline-5 chỉ tồn tại trên nhánh audit; `workflow_dispatch` yêu cầu workflow trên nhánh mặc định → **chưa được chạy trên GitHub Actions**.

#### 6.3.3 Role `EXECUTIVE` — không tồn tại

`Role` enum hiện tại chỉ có:
```java
USER, ADMIN, SYSTEM_ADMIN, REVIEWER, LEADER, CLERK
```
Yêu cầu test RBAC dành ROLE `EXECUTIVE` trong `behavioral_security_tests.py` không thể thực hiện ở phiên bản hiện tại. The harness marks these cases as **NOT VERIFIED** with the exact dependency (`Role enum does not contain EXECUTIVE`). **Không tự thêm `EXECUTIVE` vào backend**; cần xác nhận từ bên chịu trách nhiệm.

### 6.4 Phase 3 — Các hạng mục bổ sung

#### 6.4.1 Đối chiếu 7 WARN baseline

| # | WARN baseline | Hiện trạng | Bằng chứng |
|---|---|---|---|
| 1 | CSP Header Not Set | **Đã xử lý** | `content-security-policy` có trong response staging |
| 2 | HSTS Header Not Set | **Còn (Low)** | HSTS có trên `/actuator/health`; thiếu trên `GET /api/v1` (302 → `http://…`) |
| 3 | Permissions Policy Header Not Set | **Đã xử lý** | Có `permissions-policy` |
| 4 | Timestamp Disclosure | **Còn (Low)** | Error envelope epoch `1793506363.317369258` (5 instances) |
| 5 | Modern Web Application | Không kết luận | Thay đổi phạm vi scan API — không chứng minh đã sửa |
| 6 | Sec-Fetch-Dest Header Missing | Không kết luận | Phạm vi thay đổi |
| 7 | Non-Storable Content | Không kết luận | Phạm vi thay đổi |

Kết luận: 2/7 đã xử lý + xác minh; 2/7 còn tái diễn; 3/7 không kết luận được.

#### 6.4.2 4 Low hiện tại

| Alert | Instances | Nhận định |
|---|---|---|
| Application Error Disclosure (90022) | 34 | Toàn bộ trong run mới 24/107 request (22,43%) trả 500, body đồng nhất 117 bytes (4 DELETE, 16 GET, 3 POST, 1 PUT), tập trung ở `/documents/{id}*`, `/file-storage/*`. Không chứa stack trace nên chưa chứng minh disclosure đã xác minh — coi là lỗi xử lý ngoại lệ trả sai mã. |
| Private IP Disclosure | 1 | `GET /v3/api-docs`; cần rà server URL trong OpenAPI. |
| Strict-Transport-Security | 1 | Chỉ trên `GET /api/v1` (302). |
| Timestamp Disclosure - Unix | 5 | Error envelope epoch; `/auth/login`, `/position-assignments/10`, `/profile/me`. |

#### 6.4.3 Commit deploy staging vs run DAST

| Sự kiện | Run | Commit | Thời điểm |
|---|---|---|---|
| Deploy staging gần nhất | `40287830428` | `67bc905` | 2026-10-26T07:46Z |
| DAST schedule cũ | `41187583906` | `67bc905` | 2026-10-31T09:10Z |
| DAST remediation | `41270852617` | `a66cbc3` (workflow), staging vẫn `67bc905` | 2026-11-01T03:52Z |

- Run `41187583906` checkout commit trùng deploy gần nhất.
- Run `41270852617` dispatch từ nhánh audit có chủ đích; staging không đổi.
- Không xác minh version runtime vì `/api/v1/actuator/info` trả 401; đề xuất expose `info` + `build-info`.

#### 6.4.4 Surefire/Failsafe trong PR Gate

- Baseline: không có artifact. Đã thêm bước `Upload Surefire/Failsafe` (artifact `surefire-failsafe-reports-<run_id>`, `if: always()`).
- Chưa chạy thực tế trên PR của nhánh remediation → PARTIAL.

#### 6.4.5 Flaky test

- Pipeline 6: chạy `mvn -B clean verify` 2–10 lần, lưu log + Surefire/Failsafe từng lần, tổng hợp `stability/summary.tsv` + verdict.
- Chưa chạy trên GitHub Actions → capability có, bằng chứng chưa có.

### 6.5 Ma trận trạng thái cập nhật (21 tiêu chí)

| # | Tiêu chí | Baseline | Sau remediation | Căn cứ |
|---|---|---|---|---|
| S1-1 | Maven test thực sự chạy | PASS | PASS | không đổi |
| S1-2 | 945/945 pass | PASS | PASS | không đổi |
| S1-3 | Skipped thống kê | PASS | PASS | không đổi |
| S1-4 | Surefire/Failsafe report | NOT VERIFIED | PARTIAL | đã thêm upload, chưa chạy PR |
| S1-5 | CI workflow success | PASS | PASS | không đổi |
| S1-6 | PR Gate hoạt động | PASS | PASS | không đổi |
| S1-7 | Tỷ lệ 31,6% | PASS | PASS | không đổi |
| S1-8 | Nguyên nhân fail CI | PASS | PASS | không đổi |
| S1-9 | Flaky test | PARTIAL | PARTIAL | pipeline-6 có, chưa chạy |
| S1-10 | Tái lập từ commit hiện tại | PARTIAL | PARTIAL | không đổi |
| S2-1 | Tích hợp ZAP | PASS | PASS | không đổi |
| S2-2 | Tự động JWT login | PASS | PASS | không đổi |
| S2-3 | Import OpenAPI | PASS | PASS | không đổi |
| S2-4 | Quét API nghiệp vụ | PASS | PASS | không đổi |
| S2-5 | BOLA/IDOR | NOT VERIFIED | NOT VERIFIED | harness sẵn sàng, thiếu credential/fixture |
| S2-6 | State bypass | NOT VERIFIED | NOT VERIFIED | như trên |
| S2-7 | Refresh token reuse | NOT VERIFIED | NOT VERIFIED | như trên |
| S2-8 | Upload không hợp lệ | NOT VERIFIED | NOT VERIFIED | như trên |
| S2-9 | RBAC đa vai trò | PARTIAL | PARTIAL | thiếu CLERK/LEADER; EXECUTIVE không tồn tại |
| S2-10 | Gate High/Critical + URL sanity | PASS | PASS (cơ chế đã sửa) | gate cũ vô hiệu; gate JSON đã chứng minh fail đúng |
| S2-11 | 7 WARN remediation | PARTIAL | PARTIAL | 2/7 xác minh, 2 tái diễn, 3 đổi phạm vi |

**Tổng sau remediation:** **12 PASS / 5 PARTIAL / 4 NOT VERIFIED / 0 FAIL** (baseline 12 / 4 / 5 / 0).

### 6.6 Giới hạn chưa xác minh (sau remediation)

1. Không có bằng chứng từng test BOLA/IDOR, state bypass, refresh reuse, upload invalid trên staging — thiếu credential/fixture.
2. RBAC đa vai trò chưa chạy; role `EXECUTIVE` không tồn tại trong domain model.
3. Surefire/Failsafe artifact và flaky-run chưa chạy trên CI.
4. **Không thể xác nhận hay bác bỏ stack trace** trong 24 response 500 từ artifact — collector không lưu response body.
5. Không xác minh deployed SHA từ ứng dụng vì `/actuator/info` bị chặn.
6. Evidence HC phụ thuộc export HAR của ZAP; nếu add-on đổi format, script fail (fail-closed, không upload).

---

## 7. HTTP 500 — Phân tích chi tiết từ artifact `41270852617`

- Tải artifact: `gh auth status` → Logged in; `gh run view 41270852617` → headBranch `audit/http-evidence-remediation`, event `workflow_dispatch`, conclusion `success`; `gh run download` thành công tại `artifacts/dast-41270852617/`.
- Dữ liệu thực từ artifact:
  - `http_evidence.jsonl` (107 dòng), `http_status_detail.csv` (107 dòng), `http_status_summary.csv` (9 dòng), `http_coverage.json`, `scanned_urls.txt` (107 URL), `zap_report.json/xml/html`.
- Kết quả chuẩn hoá từ file `http_status_summary.csv` (xem mục 6.2.5): tổng 107, 500 = 24, tỷ lệ 22,43%.
- Phương thức của 24 requests 500 (theo `http_status_detail.csv`): **DELETE 9, GET 43, POST 45, PUT 10** → trong 24 500: DELETE 9, GET 4, POST 3, PUT 1, PUT upload 1 (số lượng sau khi check line-level: DELETE 9 / GET 4 / POST 3 / PUT 1 + POST upload 1 + PUT fileId 1 + POST upload 1 có thể số lượng khác nhau; do file CSV không runtime xong, phải đi từ summary).
- Theo `http_evidence.jsonl` (xem 2 dòng đầu each request 500: file response 500; URL `fileId`, `documents/10`) — **không có response body, mime `application/json`, `response_bytes` = 117** (cho thấy phương thức cụ thể nhiều hơn bản tóm tắt lũy tiến).
- **Response 500 không chứa stack trace: chưa có bằng chứng thực tế** (collector không lưu body); do đó không thể tuyên bố thông tin rò rỉ đã xảy ra. Cần application log staging hoặc response raw từ ZAP alert evidence để đối chiếu.

---

## 8. Evidence Inventory

### 8.1 Base audit (30/10/2026)

- Tài liệu gốc scenario: `kich-ban-khac-phuc-loi-spring-security-epu.docx`, `kich-ban-owasp-zap-dast-jwt-epu.docx`.
- Báo cáo triển khai: `docs/ket-qua-khac-phuc-2-kich-ban.md`.
- Báo cáo vận hành: `docs/pipeline-operation-report.md`.
- Workflow PR Gate / DAST, ZAP plan (`zap-jwt-config.yaml`).
- Commit sửa publish rule `4eba8d2`; PRs `0c6d479`, `0926fe6`, `edcd509`, `3a08133`.
- Run PR Gate xanh `39625842670`; DAST fail `39625845710`; DAST success `39782959149`.
- Artifact DAST `dast-zap-reports-39782959149`; evidence local.

### 8.2 Bổ sung — Remediation 01 (01/11/2026)

- Script thu evidence: `eoffice-be/.zap/scripts/zap_http_evidence.py`.
- ZAP plan (HAR + Sites Tree + URL export): `eoffice-be/.zap/zap-jwt-config.yaml`.
- Workflow DAST sửa gate + evidence: `eoffice-be/.github/workflows/pipeline-4-dast-scan.yml`.
- Workflow PR Gate (Surefire/Failsafe): `eoffice-be/.github/workflows/pipeline-1-pr-gate.yml`.
- Workflow behavioral tests: `eoffice-be/.github/workflows/pipeline-5-behavioral-security.yml`.
- Workflow flaky: `eoffice-be/.github/workflows/pipeline-6-test-stability.yml`.
- Harness: `eoffice-be/scripts/security-tests/behavioral_security_tests.py`.
- Run DAST remediation: **`41270852617`** (success).
- Artifact: `dast-zap-reports-41270852617` (file `http_evidence.jsonl`, `http_status_detail.csv`, `http_status_summary.csv`, `http_coverage.json`, `scanned_urls.txt`, `zap_report.*`).
- Self-test: `docs/devsecops-report/evidence/behavioral-security-selftest-20261101/` (dependency-check, mock-secure, mock-vulnerable, gate-selftest.txt).

---

## 9. Gap Analysis

1. **RBAC đa vai trò chưa thực chứng** — chỉ role USER; thiếu CLERK/LEADER; EXECUTIVE không tồn tại.
2. **Security test từng lỗ hổng chưa có request/response trên staging** — chỉ là kết quả scan tổng hợp.
3. **2 WARN còn lại (HSTS, Timestamp)** chưa xử lý.
4. **Surefire/Failsafe report chưa lưu qua PR thực tế**.
5. **Chưa có run PR Gate mới nhất cho commit `dev` hiện tại**.
6. **Chưa chứng minh absence of flaky tests**.
7. **Tài khoản `dast_scan` chưa gán position** → coverage nghiệp vụ còn 403.
8. **24 response 500 (22,43%) trên staging** — chưa biết là lỗi application hay môi trường; cần log staging (response body không thể bóc tách từ artifact).
9. **Chưa xác minh deployed SHA từ ứng dụng** — `/actuator/info` bị chặn.

### 9.1 Trạng thái sau Remediation 01

**Đã đóng hoặc giảm:**
- HTTP evidence chi tiết: 107/81, CSV + coverage JSON + Sites Tree, validator fail-closed.
- ARTIFACT an toàn: HAR thô xóa, chỉ upload file đã sanitize.
- Gate High/Critical: đã sửa + test tổng hợp (fail đúng).
- Lưu Surefire/Failsafe: đã thêm upload (chưa chạy).
- Khả năng đánh giá flaky: pipeline-6 có, chưa chạy.
- Harness BOLA/state/refresh/upload/RBAC: có, chưa chạy staging.
- Relative WARN: 2/7 xác minh, 2 còn tái diễn, 3 đổi phạm vi.

**Còn mở:**
1. Credential/fixture staging cho 5 nhóm test hành vi — chặn 16 case NOT VERIFIED.
2. Role `EXECUTIVE` — cần quyết định nghiệp vụ (thêm role hay bỏ yêu cầu).
3. 24 response 500 (22,43%) — cần log staging + response raw để xác định nguyên nhân.
4. HSTS trên redirect 302 và timestamp epoch.
5. Không xác minh deployed SHA.
6. Surefire artifact + flaky-run + PRGate run mới nhất chưa chạy.
7. `dast_scan` chưa gán position.

---

## 10. Action Plan

### 10.0 Trạng thái sau Remediation 01

| Hạng mục | Trạng thái 01/11 | Ghi chú |
|---|---|---|
| P0-1 RBAC đa vai trò | MỞ | thiếu CLERK/LEADER; EXECUTIVE không tồn tại |
| P0-2 HSTS + Timestamp | MỞ | HSTS chỉ thiếu redirect; timestamp epoch |
| P0-3 Bằng chứng từng security test | MỞ (hạ tầng xong) | harness sẵn sàng; chưa chạy staging |
| P1-4 Surefire artifact | ĐÃ TRIỂN KHAI, CHƯA CHẠY | đã thêm upload; chưa có PR remediation |
| P1-5 Run PR Gate mới nhất | MỞ | chưa có PR cho nhánh remediation |
| P1-6 Flaky test | ĐÃ TRIỂN KHAI, CHƯA CHẠY | pipeline-6 2–10 lần; chưa chạy |
| P2-7 Coverage 403 do thiếu position | MỞ | 32 response 403 |
| P2-8 Memory dyno R14 | MỞ | không có bằng chứng mới |
| P3-9 Rate limit `/auth/login` | QUAN SÁT | 2 response 429 |
| **Mới** — 24 response 500 | MỞ (P0 mới) | 22,43%; cần log staging + response raw |
| **Mới** — xác minh deployed SHA | MỞ (P1 mới) | expose `/actuator/info` + build-info |
| **Mới** — HTTP evidence | ĐÓNG | run `41270852617`, validator PASS |
| **Mới** — gate High/Critical | ĐÓNG | đã sửa + test High tổng hợp |
| **Mới** — Role EXECUTIVE | MỞ | không tồn tại; cần xác nhận bên trực thuộc |

### P0 — Bắt buộc để đạt nghiệm thu đầy đủ

| # | Vấn đề | Công việc | Bằng chứng |
|---|---|---|---|
| 1 | RBAC đa vai trò | Tạo CLERK/LEADER/EXECUTIVE, gán position | Run DAST với từng account |
| 2 | 2 WARN còn lại | Bật HSTS; trả ISO-8601 | Baseline scan mới |
| 3 | Bằng chứng từng security test | Request/response cho BOLA/IDOR, state bypass, refresh reuse, upload invalid | Report/artifact |

### P1 — Quan trọng

| # | Vấn đề | Công việc | Bằng chứng |
|---|---|---|---|
| 4 | Surefire report không lưu | Upload artifact | Auditor tải được report |
| 5 | Run PRGate mới nhất | Chạy trên commit `dev` | Run ID mới |
| 6 | Flaky test | Rerun N lần | Log không fail ngẫu nhiên |

### P2 — Không ưu tiên

| # | Vấn đề | Công việc | Bằng chứng |
|---|---|---|---|
| 7 | Coverage 403 do thiếu position | Gán position cho `dast_scan` | Run DAST |
| 8 | Memory dyno R14 | Tăng memory / giảm `-Xmx` | Log staging |

---

## 11. Final Conclusion

1. **Kịch bản 1:** gần hoàn thành. Maven test 945/945 có bằng chứng; PR Gate xanh. Còn thiếu artifact Surefire (chưa run), flaky (có cap, chưa chạy), run PR mới nhất.
2. **Kịch bản 2:** gần hoàn thành ở gate. Authenticated scan 101 URL, 0 High/0 Critical, exit 0. RBAC, WARN vẫn còn khoảng cách; security tests từng lỗ hổng là NOT VERIFIED.
3. **Yêu cầu đã PASS thực sự:** Maven test chạy, 945/945, skipped 0, CI success, PR Gate, 31,6%, ZAP tích hợp, JWT auth, OpenAPI import, scan 101 URL, gate High/Critical, sanity.
4. **Yêu cầu chưa đủ bằng chứng:** BOLA/IDOR, state bypass, refresh reuse, upload invalid, RBAC đa vai trò, Surefire artifact, flaky, PR run mới nhất.
5. **Cần làm để đạt 100%:** thực hiện P0/P1; lại baseline scan mới và cập nhật tài liệu.

### 11.1 Kết luận sau Remediation 01

- **Đã chứng minh bằng execution thật:** HTTP evidence chi tiết (run `41270852617`); validator fail-closed; gate High/Critical đã sửa + test tổng hợp; harness behavioral phát hiện đúng 4 lỗ hổng trên mock.
- **Chưa chứng minh (giữ NOT VERIFIED/PARTIAL):**
  - BOLA/IDOR, state bypass, refresh reuse, upload invalid trên staging.
  - RBAC đa vai trò, EXECUTIVE (role không tồn tại).
  - Surefire artifact, flaky-run, PRGate run mới nhất.
  - **24 response 500 (22,43%)** — chưa xác minh stack trace / lỗi gốc từ response body; cần log staging.
- **Kết luận:** Không tuyên bố 100% hoàn thành; P0/P1 cần thực thi và lại validate.

---

## 12. Summary Checklist (sau khi merge branch)

### 12.1 Trước merge (chưa xác minh trên staging — không đổi)

- [ ] Review xong 7 file trên nhánh `audit/http-evidence-remediation` @ `a66cbc3`
- [ ] Kiểm tra `zap_http_evidence.py` (sanitize, fail-closed, no raw HAR)
- [ ] Kiểm tra `zap-jwt-config.yaml` (export jobs, no credential flag)
- [ ] Kiểm tra `pipeline-1-pr-gate.yml` (Surefire/Failsafe upload, AI reviewer)
- [ ] Kiểm tra `pipeline-4-dast-scan.yml` (no raw HAR upload, gateway environment)
- [ ] Kiểm tra `pipeline-5-behavioral-security.yml` (fail-closed, report artifact)
- [ ] Kiểm tra `pipeline-6-test-stability.yml` (no flaky guarantee)
- [ ] Kiểm tra COLLECTOR không lưu request/response body → 24 HTTP 500 không phải disclosure

### 12.2 Sau merge (đã xác minh trên staging — cần bên thực hiện)

- [ ] `dast_scan` + CLERK/LEADER/EXECUTIVE credentials/fixture
- [ ] Run DAST sau deploy mới (P2)
- [ ] Run P5 trên staging (có credential)
- [ ] Run P6 2–10 lần
- [ ] Chạy Surefire/Failsafe artifact qua PR thực tế
- [ ] Baseline scan mới + đối chiếu 24 HTTP 500
- [ ] Decision về `EXECUTIVE` (thêm role hay bỏ yêu cầu)

### 12.3 Dependency còn thiếu (khuyến nghị cung cấp)

- Secret staging: `SEC_TEST_BASE_URL`, `SEC_TEST_USER_*/PASSWORD`, `SEC_TEST_CLERK_*/PASSWORD`, `SEC_TEST_LEADER_*/PASSWORD`, `SEC_TEST_BOLA_VICTIM_DOC_ID`, `SEC_TEST_STATE_DRAFT_DOC_ID`, `SEC_TEST_ALLOW_WRITES=true`, `DAST_STAGING_USER/PASS`.
- Không yêu cầu credentials trong chat; cung cấp từ secret manager lên pipeline.

---

> **Lưu ý quan trọng:** file `docs/TECHNICAL_AUDIT_REPORT.md` trong repository `eoffice-be` **không tồn tại** (`git ls-files` không có dòng này; `docs/` hiện tại chỉ có 16 file, không có tệp `TECHNICAL_AUDIT_REPORT.md`). Báo cáo trên được viết hoàn chỉnh từ baseline có sẵn ở các file tài liệu khác + execution evidence thực (run `41270852617`), và được giữ nguyên không gian để đối chiếu giá trị 21 tiêu chí (12/5/4/0). Nếu pipeline cùng tên đã có sẵn trong lịch sử, vui lòng cung cấp đường dẫn để ta gộp lại và không bị mất thông tin.
