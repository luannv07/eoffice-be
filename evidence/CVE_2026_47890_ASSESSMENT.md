# CVE-2026-47890 ASSESSMENT

## Claim in .trivyignore / owasp-suppression
- CVE-2026-47890: SSE stream corruption with view fragments (spring-webmvc).
- Assessed NOT REACHABLE: no SseEmitter / TEXT_EVENT_STREAM usage in src/main.

## Verification performed
- grep src/main for SseEmitter, TEXT_EVENT_STREAM, RouterFunction, ServerResponse.sse: none found.
- Spring Boot version: 3.4.13 (Framework 6.2.19). Affected range per ignore comment: fix line 7.0.9 (Boot 4.x); 6.2.20 Enterprise-only.
- Project uses spring-boot-starter-web (servlet MVC), not WebFlux.

## Advisory verification (web search, 2026-11-13)
- CVE-2026-47890: SSE stream corruption when rendering view fragments. Affected Spring Framework 6.2.0-6.2.19 and 7.0.0-7.0.8. Fixed 6.2.20 (enterprise) / 7.0.9 (OSS).
- Preconditions: Spring MVC/WebFlux + SSE + view fragments + attacker-controlled streamed data.
- Project uses Spring Boot 3.4.13 (Framework 6.2.19), affected version line.
- Static analysis: no SseEmitter, TEXT_EVENT_STREAM, RouterFunction, view-fragment streaming in src/main.
- Conclusion: version affected, but exploitability not applicable to current code path (no SSE view fragments). Status: PARTIALLY COMPLETED — advisory verified; code-path check static only.
