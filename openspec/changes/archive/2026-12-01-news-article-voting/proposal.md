# Proposal

## Why

Readers can browse sourced financial stories but cannot signal which ones they find useful. Persistent, account-scoped likes would let the community surface the most appreciated articles in the News list.

## What Changes

- Add a toggleable like action and shared lifetime like count to each RSS article.
- Allow one active like per signed-in account and article; clicking again removes that account's like.
- Rank visible articles by aggregate likes descending, breaking ties by newest publication time.
- Identify a likeable article by its source URL; syndicated copies at different URLs remain separate. X topic aggregates are not vote targets.

## Capabilities

### New Capabilities

- `news-article-voting`: Authenticated article likes, aggregate lifetime counts, and vote-based News ordering.

### Modified Capabilities

None.

## Impact

- Affects the News page and its server-side controller/service flow.
- Adds JDBC persistence and a Flyway migration for per-account article votes.
- Uses the existing authentication and CSRF protection; no news-provider or external API changes are included.
