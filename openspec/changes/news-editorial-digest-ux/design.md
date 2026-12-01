# Design

## Context

See `proposal.md` for the motivation and `specs/market-news-briefing/spec.md` for the user-facing requirements. The existing page is a server-rendered Thymeleaf view with four equally weighted sections. Its model already distinguishes available, stale, empty, and unavailable data; no new provider or data model is required.

## Goals / Non-Goals

**Goals:**
- Make available news the primary visual content without implying an unsupported editorial ranking.
- Keep X topics scannable and market-briefing availability understandable.
- Improve timestamp comprehension, keyboard navigation, and narrow-screen layout using existing page data.

**Non-Goals:**
- Change feed retrieval, X integration, market-data availability, or ordering semantics.
- Add client-side frameworks, API endpoints, refresh controls, or new external dependencies.

## Decisions

1. **Keep the page server-rendered.** Refine the existing template and stylesheet rather than adding client-side state. The page already receives complete section data on each request, so this preserves the current route and avoids a new loading or error lifecycle.

2. **Use hierarchy, not invented ranking.** Give the latest available headlines the most space, based on the provider's existing publication-time order. Present X topics as compact rows. Do not label items as "top" or "most important" because the current providers do not supply an editorial ranking.

3. **Make unavailable market coverage compact but explicit.** Keep pre-market and closing availability visible below the live coverage. When either section has no entries, display its specific status once instead of repeating it with a generic empty message. If a compatible provider later supplies entries, retain the current detailed briefing presentation.

4. **Render timestamps for people and assistive technology.** Format timestamps as readable date/time text with UTC stated for `Instant` values, and retain an exact machine-readable timestamp on the time element. Preserve source time-zone context when provided.

5. **Use semantic layout and focus styling.** Preserve heading order and article/source links, keep the desktop content hierarchy when stacking on narrow screens, and provide visible keyboard focus for links.

## Risks / Trade-offs

- **Recent does not mean editorially important** → Use a clear "Latest" framing and keep existing chronological ordering; do not claim importance ranking.
- **UTC may not match the user's local time** → State UTC explicitly and retain the precise timestamp so the time remains unambiguous.
- **Less prominent unavailable panels could be overlooked** → Keep a concise market-status area visible after the news and topic sections.

## Migration Plan

No data migration or API rollout is required. Deploy the template and stylesheet together. Roll back by restoring the previous News template and stylesheet.
