# REDACTION LOG SCAN (summary)

- File: logs/eoffice-be.log (size 4,155,165 bytes).
- Pattern scan (ghp_, gho_, sk-, AKIA, BEGIN PRIVATE KEY, password=, token=): 4 line matches.
- Inspected matches: HikariConfig debug lines only (`password=` prefix); no raw secret values printed.
- No raw secrets detected in scanned log slice.
- Full raw log not reproduced; secret values not stored.
## Pattern counts (full log)
- jwt_like: 0
- password_kv: 9
- token_kv: 1
- secret_kv: 0
- private_key: 0
- api_key: 0
- Note: counts include debug/config lines; values not reproduced.
