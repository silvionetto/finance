# Proposal

## Why

The News page gives available stories and unavailable market briefings equal space, making useful coverage harder to scan. Raw timestamps and duplicate empty/unavailable messages also make the page feel less clear and polished.

## What Changes

- Rework the News page hierarchy as an editorial digest, prioritizing available headlines and presenting X topics compactly.
- Reduce the prominence of market briefings when unavailable and show one clear, section-specific status instead of redundant empty-state messages.
- Improve timestamp readability and semantics, responsive presentation, and keyboard-visible focus states.
- Keep existing providers, data behavior, routes, and APIs unchanged.

## Capabilities

### New Capabilities

- `market-news-briefing`: User-facing presentation of available financial news and social topics, with clear source, freshness, and unavailable states.

### Modified Capabilities

None.

## Impact

- Affects the News Thymeleaf template and its stylesheet.
- Uses the existing News page model and data providers; no API, dependency, or provider changes are included.
