# Spec Delta

## Purpose

Provides an editorially organized financial news page with clear source provenance, freshness, and market-briefing availability so users can scan current coverage quickly.

## ADDED Requirements

### Requirement: News workspace page
The system SHALL provide the News page at `/news`, reachable from desktop and mobile workspace navigation, and identify News as the current page.

#### Scenario: Open News from workspace navigation
- **WHEN** an authenticated user selects News from either workspace menu
- **THEN** the system displays the News page and marks News as the current navigation item

### Requirement: Editorial digest hierarchy
The News page SHALL prioritize available financial stories, present X topics in a compact secondary list, and give unavailable market briefings less visual prominence than available coverage.

#### Scenario: Scan the digest when market data is unavailable
- **WHEN** news or X content is available but market briefings are unavailable
- **THEN** available stories and topics appear before a concise, visually secondary market-availability status

### Requirement: Sourced news and topic entries
The News page SHALL identify each available news item by headline, publisher, publication time, and source link, and each X topic by topic label, supporting-post link, and latest activity time.

#### Scenario: Read a news item and an X topic
- **WHEN** the page contains news items and X topics
- **THEN** each entry exposes its source and relevant publication or activity time

### Requirement: Clear section availability states
The News page SHALL distinguish available, stale, empty, and unavailable section data with a clear section-specific message and SHALL NOT show a second generic empty message that duplicates that state.

#### Scenario: A section has no current data
- **WHEN** a section is empty, stale, or unavailable
- **THEN** the page explains that section's state once and does not imply that missing data is current

### Requirement: Market briefing limitations
The system SHALL show pre-market and closing market briefings only when a compatible provider supplies the required global rankings, exchange sessions, and quote data; otherwise, it SHALL clearly identify both sections as unavailable and SHALL NOT fabricate forecasts or results.

#### Scenario: No compatible market provider is configured
- **WHEN** the system has no compatible global market-data provider
- **THEN** the page shows concise unavailable states for pre-market and closing briefings without forecast or result entries

### Requirement: Readable and accessible timestamps
The News page SHALL present timestamps in a human-readable format while retaining the precise time for assistive technologies and showing time-zone context when it is available from the source.

#### Scenario: Read a source timestamp
- **WHEN** a news item or section displays a timestamp
- **THEN** a user can understand its date and time, and assistive technology can access the precise timestamp

### Requirement: Responsive and keyboard-accessible layout
The News page SHALL adapt its content hierarchy to narrow screens and provide visible keyboard focus for interactive links and controls.

#### Scenario: Navigate the page on a narrow screen
- **WHEN** a user views the News page on a narrow viewport and navigates by keyboard
- **THEN** the content remains readable in a responsive layout and the focused interactive element is visibly indicated
