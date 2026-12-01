# Proposal

## Why

Finance has no consolidated news experience for users preparing for market sessions or reviewing the close. A dedicated News page will bring sourced global coverage, current finance topics, market outlooks, and prediction-versus-result reporting into the existing workspace.

## What Changes

- Add a News item to the shared responsive workspace navigation and serve a new `/news` page.
- Present worldwide major-outlet coverage and recent finance topics on X with source links and publication timestamps.
- Define pre-open outlooks and closing recaps for the three largest stock exchanges by market capitalization, covering each venue’s ten largest listed companies; these sections remain visibly unavailable until a compatible global market-data and exchange-calendar provider is configured.
- Compare each directional pre-open outlook with the company’s actual session move when supported data is available, including market-moving events and prediction precision.
- Show clear stale or unavailable states when public sources cannot be accessed; do not fabricate news, social topics, forecasts, or results.

## Capabilities

### New Capabilities
- `market-news-briefing`: Sourced news, finance topics, market-session outlooks, close summaries, and forecast outcome comparisons.

### Modified Capabilities

## Impact

- Extends the existing Spring MVC and Thymeleaf workspace navigation/page pattern.
- Adds public RSS and X retrieval. No new market-data vendor is introduced; existing providers do not supply the global ranking and exchange-calendar coverage required to enable the market briefings.
- No existing API contract is changed by this proposal.
