# DAST SCOPE AND AUTHENTICATION

- Authenticated scan uses JWT context (.zap/zap-jwt-config.yaml).
- Run 41270852617 reached 107 URLs (>=10 gate passed), so JWT context worked.
- Account/role: dedicated staging DAST account; exact role not verified.
- Excluded endpoints: not documented in repo; rely on ZAP config.
- API/SPA coverage: OpenAPI import likely; not verified in detail.
- Do not call scan authenticated solely because token configured; evidence shows 107 protected URLs reached.
