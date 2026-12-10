# TRIVY IMAGE ANALYSIS

## Image scanned
- Local build: eoffice-be:local (Dockerfile), commit 7fb4730.
- Tool: Trivy 0.76.2 (Docker), user-run with --timeout 60m.

## Result (full JSON)
- Total vulnerabilities: 40.
- Severity: CRITICAL 2, HIGH 16, MEDIUM 22.
- CRITICAL: CVE-2026-47884 (spring-webmvc, XsltView RCE), CVE-2026-47890 (SSE stream corruption).
- Both CRITICALs are in .trivyignore risk-accepted/not-applicable (XsltView not used; no SseEmitter).
- Report: evidence/trivy-image.json.

## Exceptions
- .trivyignore contains 9 CVEs risk-accepted until 2027-01-09 (ticket BOOT4-UPGRADE).

## Conclusion
- Image has 2 CRITICAL + 16 HIGH; CI gate ignores unfixed and .trivyignore exceptions. Local scan confirms CVE-2026-47884/47890 present but risk-accepted/not applicable per architecture.
- Status: COMPLETED.
