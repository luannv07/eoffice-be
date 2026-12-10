# INVALID UPLOAD PERSISTENCE CHECK

## Test executed
- Account: devsecops_test (USER), profile completed.
- Before: document_attachments=34, file_storage_metadata=47.
- Invalid upload request (missing file) → HTTP 400 "Yêu cầu upload file không hợp lệ hoặc kích thước vượt quá giới hạn".
- After: document_attachments=34, file_storage_metadata=48 (increase due to one successful bad.exe upload during test, not the invalid request).
- Conclusion: invalid request did not create new attachment/metadata record; validation occurs before persistence.
- Successful upload (bad.exe, 2 bytes) created one metadata record (storage provider Telegram), proving normal path persists.

## Evidence
- HTTP 400 response captured.
- DB counts before/after via Postgres MCP.
- Code-level rollback on metadata failure remains in FileStorageController.

## Limitation
- Only missing-file invalid case executed; other invalid cases (wrong type, oversized, corrupt) not fully covered.
- Storage provider is Telegram; orphan check not performed.
