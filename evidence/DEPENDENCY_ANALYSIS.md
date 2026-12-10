# DEPENDENCY ANALYSIS

- OWASP Dependency-Check executed 2026-11-08 (mvn plugin 13.0.0, NVD API key used, autoUpdate disabled due CISA KEV 403).
- Scope: 94 dependencies analyzed; 13 dependencies with vulnerabilities; 53 total vulnerability findings.
- Severity distribution: HIGH 24, MEDIUM 24, LOW 5. Max CVSS 8.1. CVSS>=9: 0.
- Historical reference (17 CVEs CVSS>=9) NOT reproduced in current run; do not merge.
- Suppression file owasp-suppression.xml applied (Spring CVEs risk-accepted).
- Report: evidence/depcheck/dependency-check-report.json; run log evidence/depcheck-run.log.
- FailBuildOnCVSS=9: build succeeded (no CVSS>=9).
