# Tasks

## 1. Public News and Social Sources

- [x] 1.1 Add configuration and provider adapters for public RSS news feeds and the official X recent-search API with optional environment-based credentials; verify source links/timestamps, authentication, and unavailable or stale responses with focused tests.
- [x] 1.2 Add a market-data capability boundary for the existing providers and explicitly report global rankings, exchange sessions, or quotes as unavailable when no compatible source exists; verify the unsupported-source state and ensure no forecast is produced.

## 2. News Data Service

- [x] 2.1 Assemble worldwide news, X finance topics, and market-section availability independently; verify partial failures do not hide available content and unavailable sections do not contain fabricated data.

## 3. News Workspace

- [x] 3.1 Add the authenticated `/news` page controller and template with worldwide coverage, X topics, market-briefing availability, provenance, and stale/unavailable states; verify route/model behavior and page rendering with controller and template tests.
- [x] 3.2 Add News to both desktop and mobile shared navigation with active-page semantics; verify links and accessibility/navigation behavior in focused template tests.

## 4. Integration Verification

- [x] 4.1 Run the focused news-source, market-availability, and navigation tests together and verify the existing chat, wallet, and stock routes remain unchanged.
- [x] 4.2 Run `gradlew.bat test` and verify the complete application test suite passes.

## Workflow follow-up

- Add a compatible global market-data and exchange-calendar provider before implementing market-cap rankings, scheduled pre-market forecasts, persisted session snapshots, closing comparisons, and exchange accuracy.
