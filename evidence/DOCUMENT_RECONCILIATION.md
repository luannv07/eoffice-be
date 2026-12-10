# DOCUMENT RECONCILIATION

## Confirmed facts
- No pre-existing `BAO_CAO_TONG_HOP_MINH_CHUNG_DEVSECOPS*.md` in repository; report baseline is docs/devsecops-report/* plus docs/pipeline-ci-report.md.
- Historical numbers referenced in prompt are unverified against current commit; treated as reference only.

## Mismatches / notes
- Prompt mentions 7 test accounts / 6 roles; cannot verify without Postman collection (not present in repo). Status: NOT EXECUTED / evidence missing.
- ZAP run 41270852617 artifact present locally (docs/... and artifacts/...). Summary: 107 URLs, 24 HTTP 500, 32 HTTP 403, alerts: 4 Low + 2 Informational (no High/Medium/Critical).
- Maven 945 tests historical: not reproducible locally (mvn unavailable); treat as historical only.
- Staging deployed SHA: not verifiable locally (no deployment metadata in repo). Mark UNVERIFIED.

## Secret redaction
- Report/log/Postman exports not present locally except application log; checked log tail — no obvious secret in tail. Full scan not performed (size 2.8MB). See REDACTION_REPORT.md.
