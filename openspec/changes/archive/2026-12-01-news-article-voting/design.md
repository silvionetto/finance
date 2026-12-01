# Design

## Context

See `proposal.md` for motivation and `specs/news-article-voting/spec.md` for behavior. The News page retrieves RSS articles on request and does not persist article records. The app uses JDBC and Flyway with PostgreSQL, has stable `app_users.id` values, and requires authentication for workspace routes. Spring Security CSRF protection is enabled.

## Goals / Non-Goals

**Goals:**
- Persist one reversible vote per account and source URL.
- Show shared lifetime counts and the current account's vote state.
- Rank only articles returned by the existing RSS providers.

**Non-Goals:**
- Vote on X topic aggregates, add dislikes/comments, merge syndicated stories, or add time-decayed ranking.
- Change RSS retrieval or introduce client-side frameworks or external services.

## Decisions

1. **Use the source URL as the vote key.** Store the exact RSS source URL with each vote and treat different URLs as separate articles. This matches the user-selected identity rule and avoids unreliable fuzzy deduplication. Use bound SQL parameters and validate the URL as an HTTPS source URL; never accept a count or account identifier from the client.

2. **Associate votes with the stable application account.** Resolve the authenticated username to `app_users.id`, then persist that ID rather than the username. Add a `news_article_votes` table with a foreign key to `app_users`, a unique constraint on `(user_id, article_url)`, and a creation timestamp. Account deletion can cascade-delete its votes.

3. **Implement toggling as explicit desired state.** Render a POST form as "Like" or "Unlike" based on the current account's state. The like operation inserts with conflict-safe semantics; unlike deletes that account's row. Keep the existing CSRF protection and use Post/Redirect/Get so a successful action reloads the updated order. Repeated requests for the same desired state remain idempotent.

4. **Batch vote data for the current feed.** Fetch aggregate counts and the current account's liked URLs for the visible RSS URL set, rather than issuing a query per article. Enrich the page data, then sort by count descending and publication time descending. Do not persist or rank X topics or articles that are not in the current feed response.

5. **Keep the News flow server-rendered.** Add vote state to the existing page model and a form action; this fits the current Thymeleaf page and avoids a separate client-side loading and synchronization path.

## Risks / Trade-offs

- **A high lifetime count can keep a stale article near the top while it remains in the feed** → Sort only the provider's current feed response and preserve its stale indication.
- **Different URLs for syndicated copies receive separate counts** → This is the chosen behavior; do not infer cross-publisher story identity.
- **Votes for articles no longer present in the feed are not shown in the ranking** → Retain vote rows so lifetime counts are available if the same source URL reappears.
- **Authenticated accounts can still coordinate votes** → Enforce one vote per account/article at the database boundary; the feature is not intended as fraud-proof editorial ranking.

## Migration Plan

Add the vote table with a Flyway migration before deploying code that reads or writes votes. Roll back by disabling the News vote action and retaining the table until a deliberate data-retention decision is made; dropping the table would permanently delete users' votes.
