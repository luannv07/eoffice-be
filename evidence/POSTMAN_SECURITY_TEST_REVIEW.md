# POSTMAN SECURITY TEST REVIEW (final)

## RBAC smoke (curl)
- 6 roles tested on 5 endpoints → evidence/RBAC_SMOKE.csv.

## Full matrix (seeded docs 34-37)
- DRAFT/SUBMITTED/APPROVED: USER/USER2/REVIEWER → 500 (missing primary file/version); LEADER/CLERK → 403; ADMIN → 200.
- PUBLISHED: LEADER/CLERK/ADMIN → 200; USER/USER2/REVIEWER → 500.
- BOLA: USER2 accessing USER1's document → HTTP 500 (server error, not 403). Finding.
- State machine: invalid approve on DRAFT → HTTP 400 (correct guard).
- Results: evidence/RBAC_FULL_MATRIX.csv.

## Status
- COMPLETED: RBAC matrix + BOLA + state machine executed with seeded documents.
- Findings: BOLA returns 500 instead of 403; USER/REVIEWER read returns 500 due to missing primary file/version (data issue).
