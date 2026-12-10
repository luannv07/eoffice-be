# TRUFFLEHOG ANALYSIS

- TruffleHog step in P1 with continue-on-error:true and extra_args --results=verified,unknown.
- Because continue-on-error is true, secret scan does not block PR gate.
- Local TruffleHog run (Docker 3.99.9, filesystem scan, 2026-11-13): 1 verified secret found (Telegram Bot API token) in `.env.staging`; 5 unverified JDBC connection strings (no password) in `.idea/*` and target jar.
- Secret value redacted; token should be rotated/removed from repository and git history.
- Recommendation: make secret scan blocking or at least fail on verified secrets; store artifact; remove `.env.staging` from repo.
