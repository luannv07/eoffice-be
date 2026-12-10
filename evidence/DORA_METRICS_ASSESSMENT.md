# DORA METRICS ASSESSMENT

## Data sources
- GitHub Actions runs (P2 Dev Secure Deploy): evidence/CI_RUN_SUMMARY.csv (7 recent runs, all success).
- Heroku releases: v95-v109 (15 releases).

## Computed (recent window)
- Deployment Frequency: ~7 deployments over ~2 days (2026-11-04 to 2026-11-06) ≈ 3.5/day (recent window only).
- Change Failure Rate: 0/7 = 0% in recent 7 P2 runs (historical README reports 2/11 ≈ 18%).
- Lead Time for Changes: not precisely computed (commit SHA in Heroku release short hash; commit timestamps not mapped). Approx: push to deploy ~2 min (P2 run duration).
- Failed Deployment Recovery Time: no failures in recent window; historical recovery not tracked.

## Limitations
- Only last 40 runs captured; older data not included.
- Heroku release short hash not mapped to full commit SHA.
- No standardized change/incident records.

## Conclusion
- Partial DORA metrics available from CI/Heroku. Full lead time/recovery requires commit-to-deploy mapping and incident tracking.
- Status: PARTIALLY COMPLETED.
