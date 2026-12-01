# News Article Voting Specification

## Purpose

Lets signed-in users express preference for individual RSS articles and makes shared community interest visible in the News list.

## Requirements

### Requirement: Authenticated article likes
The system SHALL allow authenticated users to like individual RSS article entries and SHALL NOT offer likes on aggregated X topics.

#### Scenario: Like an RSS article
- **WHEN** an authenticated user views a news article
- **THEN** the page shows an action for liking that article and its current like count

#### Scenario: View an X topic
- **WHEN** a user views an aggregated X topic
- **THEN** the page does not offer an article-like action for that topic

### Requirement: Toggle one like per account and article
The system SHALL maintain at most one active like for each account and source URL, and a user SHALL be able to remove their own active like.

#### Scenario: Like and unlike an article
- **WHEN** a user activates the like action and then activates it again for the same source URL
- **THEN** the first action adds one like and the second removes that user's like

#### Scenario: Different accounts like the same article
- **WHEN** two different authenticated accounts like the same source URL
- **THEN** both active likes contribute to the article's count

### Requirement: Source URL identifies a voteable article
The system SHALL use an RSS article's source URL as its voting identity; entries with different source URLs SHALL have separate vote counts even when they cover the same event.

#### Scenario: Syndicated articles have different source URLs
- **WHEN** two publisher entries cover the same event but have different source URLs
- **THEN** each entry has its own like state and count

### Requirement: Shared lifetime vote ranking
The system SHALL display the aggregate lifetime like count shared across accounts and order visible RSS articles by that count descending, breaking ties by newest publication time.

#### Scenario: An article receives more likes
- **WHEN** an article has more active lifetime likes than another visible article
- **THEN** the more-liked article appears first in the News list

#### Scenario: Articles have equal like counts
- **WHEN** two visible articles have the same like count
- **THEN** the article with the newer publication time appears first

### Requirement: Authenticated vote changes
The system SHALL accept vote changes only from authenticated users and SHALL associate each change with the acting account.

#### Scenario: An unauthenticated user submits a vote
- **WHEN** a request to change an article's vote is made without an authenticated account
- **THEN** the system rejects the request and does not change the like count
