# REDACTION REPORT

- Scanned repository docs/evidence/source for secret patterns.
- TruffleHog Docker scan (2026-11-13) found 1 verified secret: Telegram Bot API token in `.env.staging` (value redacted). Also 5 unverified JDBC connection strings without passwords in `.idea/*` and target jar.
- Heroku config vars contain DB/JWT/mail/PKI/Telegram secrets; values NOT stored in evidence/report (redacted).
- Recommendation: remove/rotate `.env.staging` secret; remove `.env.staging` from git history; make secret scan blocking.
- No secret values printed in this report.
