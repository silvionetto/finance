# Spec Delta

## Purpose

Provides a sourced workspace for global financial news, recent finance topics, and market-session briefings. It helps users prepare for market openings and compare directional outlooks with observed closing results.

## ADDED Requirements

### Requirement: News workspace navigation and page
The system SHALL provide a News navigation item in the desktop and mobile workspace menus and serve the News page at `/news`.

#### Scenario: Open the News page
- **WHEN** an authenticated user selects News from either workspace menu
- **THEN** the system displays the News page and marks News as the current navigation item

### Requirement: Worldwide major-outlet coverage
The News page SHALL present recent worldwide financial and economic coverage from multiple major news outlets, with a headline, concise summary, publisher, publication time, and source link for each available item.

#### Scenario: Read sourced worldwide coverage
- **WHEN** current outlet content is available
- **THEN** each displayed item identifies its publisher and publication time and links to the original source

### Requirement: Recent finance topics on X
The News page SHALL present recent finance-related topics from publicly accessible X data, identifying the topic, source link, and retrieval or publication time.

#### Scenario: Read recent X topics
- **WHEN** publicly accessible X data contains recent finance topics
- **THEN** the page displays the topics with links and timestamps and does not imply they represent all X activity

### Requirement: Pre-market outlooks
When a compatible global market-ranking, exchange-session, quote, and forecast provider is configured, the system SHALL provide on-demand and scheduled pre-market outlooks for the ten largest listed companies in each of the three stock exchanges with the greatest total market capitalization, based on the latest available ranking data. Otherwise, the system SHALL identify the pre-market section as unavailable and SHALL NOT present unsupported forecasts.

#### Scenario: Generate a pre-market outlook
- **WHEN** a user requests an outlook or the scheduled pre-open time arrives on a trading day
- **THEN** the system identifies the exchange and its ten selected companies, gives each company an up, down, or flat directional outlook with rationale and a confidence rating, and displays the data freshness

#### Scenario: Schedule around exchange sessions
- **WHEN** a scheduled outlook is due
- **THEN** the system uses that exchange’s local trading calendar and timezone and does not issue a pre-market outlook on a non-trading day

### Requirement: Closing market recap
When a compatible global market-ranking, exchange-session, and quote provider is configured, the system SHALL provide on-demand and scheduled closing recaps for the same selected exchanges and companies, including major market-moving events and each company’s observed session result. Otherwise, the system SHALL identify the closing section as unavailable and SHALL NOT present unsupported results.

#### Scenario: Generate a closing recap
- **WHEN** a user requests a recap or the scheduled post-close time arrives
- **THEN** the system reports the exchange session’s major sourced events and each selected company’s observed result with source and timestamp

### Requirement: Compare outlooks with closing results
When both a pre-market outlook and official closing data are available, the closing recap SHALL compare each company’s directional outlook with its observed session direction, calculated from the previous official close to the current official close. A move of 0.5% or less in either direction SHALL be classified as flat. The recap SHALL report per-company outcomes and aggregate directional accuracy for the exchange.

#### Scenario: Evaluate a directional outlook
- **WHEN** a pre-market outlook and official closing result are both available
- **THEN** the recap labels the outlook as correct or incorrect against the observed up, down, or flat direction, shows the actual percentage change and the outlook’s confidence rating, and includes the percentage of scored outlooks that were correct for the exchange

#### Scenario: No comparable outlook exists
- **WHEN** no pre-market outlook is available for a company or exchange
- **THEN** the recap reports that no comparison can be made and excludes that item from the accuracy calculation

#### Scenario: No compatible market provider is configured
- **WHEN** the system has no provider for global rankings, exchange sessions, and official quotes
- **THEN** the News page identifies the pre-market and closing sections as unavailable and does not generate forecasts or results

### Requirement: Source provenance and unavailable data
The system SHALL identify the source and relevant timestamp for externally sourced content and forecasts, and SHALL clearly distinguish unavailable or stale data from current data without fabricating content.

#### Scenario: A source is unavailable or stale
- **WHEN** a news, X, ranking, forecast, or market-result source is unavailable or exceeds its freshness limit
- **THEN** the page identifies the affected section or data as unavailable or stale, preserves any valid source links, and does not present it as current
