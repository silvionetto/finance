# Tasks

## 1. Vote Persistence

- [x] 1.1 Add a Flyway vote table keyed by application user ID and RSS source URL, with a unique account/article constraint and account-delete cleanup; verify the migration against PostgreSQL.
- [x] 1.2 Implement vote persistence operations for idempotent like/unlike, per-URL aggregate counts, and the current user's liked URLs; verify duplicate and multi-account behavior with focused repository tests.

## 2. News Voting Flow

- [x] 2.1 Resolve the authenticated account to its stable application user ID and implement validated, CSRF-protected desired-state vote actions; verify account scoping, HTTPS URL validation, and idempotent updates with service tests.
- [x] 2.2 Enrich current RSS articles with lifetime counts and the current user's vote state using batched queries, then sort by count descending and publication time descending; verify state, tie-breaking, and zero-vote ordering with page-service tests.
- [x] 2.3 Add accessible Like/Unlike controls and visible counts to RSS article entries while leaving X topics unchanged; verify rendered controls and authenticated POST behavior with controller/template tests.

## 3. Integration Verification

- [x] 3.1 Run focused voting tests and the full Gradle test suite; verify existing News sources and unrelated routes remain unchanged.
