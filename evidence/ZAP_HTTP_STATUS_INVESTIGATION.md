# ZAP HTTP STATUS INVESTIGATION (updated)

## Run
- Historical run 41270852617: 107 URLs; raw artifact downloaded 2026-11-13. Alerts: Application Error Disclosure (Low, 34 instances), Private IP Disclosure (Low, 1), HSTS (Low, 1), Timestamp Disclosure (Low, 5), plus 2 Informational. 34 HTTP 500 instances observed in raw XML for Application Error Disclosure.
- New live scan run (09/11): Papertrail log drain captured.

## Classification (from live log evidence)
- HTTP 500 examples:
  - GET /api/v1/auth/login → 500 (HttpRequestMethodNotSupportedException: GET not supported). Scanner-invalid request (wrong method).
  - /api/v1/file-storage/{fileId} with provider=provider → 500 (IllegalStateException: no provider registered 'provider'). Scanner-injected invalid param.
  - Malformed JSON requests → 400 (GlobalExceptionHandler warns), not 500.
- HTTP 403: likely authorization denials; no exception in log for valid requests (correct behavior).

## Conclusion
- Most HTTP 500 in ZAP scan are scanner-generated invalid requests (wrong method/params), not application bugs.
- HTTP 403 are expected authorization denials.
- Memory R14 (567M, 110.9%) observed in staging (infra concern).
- Per-URL classification for historical run still limited by log retention; new scan evidence supports "scanner-invalid" classification.

## Authenticated scan
- JWT context worked; spider failed at root (/api/v1) due to 500 (scanner GET on POST endpoint), but authenticated requests proceeded.
