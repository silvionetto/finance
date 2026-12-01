# Design

## Context

The app is a Spring MVC and Thymeleaf application with a shared responsive navigation fragment and authenticated workspace pages. Market data is already obtained through provider-specific services, while persistence uses JDBC repositories and Flyway migrations. There is no news or X integration, global exchange calendar, or persisted market-wide forecast history. See `proposal.md` and `specs/market-news-briefing/spec.md` for the user-facing contract.

## Goals / Non-Goals

**Goals:**
- Add the page through the existing authenticated server-rendered workspace pattern.
- Retrieve worldwide news from public RSS sources and finance topics through the official X recent-search API.
- Keep market briefings behind a provider boundary and explicitly unavailable until a compatible global source is configured.
- Make data provenance, freshness, and partial source failure visible to users.

**Non-Goals:**
- Change existing chat, wallet, watchlist, or stock-analysis behavior.
- Guarantee access to all X activity or all publishers; show only data available through permitted public sources.
- Present model-generated outlooks as financial advice or as guaranteed predictions.
- Implement exchange rankings, exchange-local scheduling, persisted forecasts, or closing accuracy before a compatible global market-data provider is available.

## Decisions

1. **Use a page controller and a dedicated news template.** Extend the shared navigation fragment in both desktop and mobile menus and follow the existing page-controller/model pattern for `/news`. Keep the page behind the current authenticated security chain. This is preferred over embedding the feature in chat or adding a separate client application because existing workspace pages already use this architecture.

2. **Normalize source data behind provider adapters.** Define separate retrieval boundaries for news articles, public X topics, exchange/company market-cap rankings, exchange sessions, and official price observations. Prefer documented public APIs or feeds and preserve the original source URL, publisher/provider, publication or observation time, retrieval time, and freshness status. Do not scrape undocumented endpoints or silently substitute another source. Reuse an existing market-data provider only where it supports the required exchange, fields, and session timing; the current providers do not establish global coverage.

   Per the user’s provider-scope decision, this change does not add a new global market-data vendor. The existing app integrations do not provide the complete global exchange ranking, trading calendar, and quote coverage required for the market briefings. Until a compatible provider is added, the market sections remain explicitly unavailable; they must not invent or infer a universe or forecast. Keep the provider boundary ready for a later compatible implementation.

3. **Defer unsupported global market workflows.** No current provider supplies global exchange rankings, exchange sessions, and quotes together. Do not infer the top exchanges or generate forecasts from incomplete market data. A later compatible provider can implement `GlobalMarketBriefingProvider`; until then, both market sections return explicit unavailable states and no market snapshots or schedules are created.

4. **Defer scheduling until exchange sessions are available.** Enable pre-open and post-close jobs only after a compatible provider supplies exchange-local sessions and the required market data. Until then, no scheduled market jobs run. A future implementation must make jobs idempotent by exchange and session date.

5. **Keep source failure isolated by section.** Assemble each page section independently so one unavailable provider does not erase valid content from other sources. Expose explicit loading, stale, unavailable, and empty states with source timestamps. Require source-backed evidence before generating an outlook; if evidence is missing, show the unavailable state rather than asking the language model to invent context.

6. **Reserve outcome scoring for the provider follow-up.** When market briefings are implemented, calculate the move from the previous official close to the current official close, apply the spec’s 0.5% flat threshold, and score only companies with both an outlook and an official close.

## Risks / Trade-offs

- **Public news or X access may be restricted, rate-limited, or incomplete** → Use only documented, permitted sources; display coverage limits, timestamps, and unavailable states, and avoid implying exhaustive coverage.
- **Global rankings, calendars, and prices may be inconsistent across providers** → Store provider and observation timestamps, normalize currency before comparing market capitalization, and do not silently combine mismatched or stale observations.
- **Market holidays, time-zone changes, and provider delays can affect scheduled runs** → Resolve schedules from exchange-local calendars, make jobs idempotent, and mark missed or delayed briefings explicitly.
- **Provider availability may leave market sections unavailable** → Do not fabricate rankings or results; add a compatible global market-data and exchange-calendar provider in the follow-up before enabling those sections.

## Migration Plan

1. Add RSS and optional X source configuration and adapters without adding a market-data vendor or new persistence schema.
2. Add the page route, template, and shared navigation entry; keep existing routes and APIs unchanged.
3. Keep market sections explicitly unavailable until the provider follow-up is implemented.
4. Roll back by removing the News navigation/route and source configuration.

## Provider Follow-up

Add a compatible global market-data and exchange-calendar provider before enabling exchange rankings, scheduled outlooks, forecasts, closing comparisons, or persisted market-session snapshots. The selected provider must support source timestamps and the coverage required by the spec.
