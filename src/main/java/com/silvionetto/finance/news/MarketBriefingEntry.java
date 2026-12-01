package com.silvionetto.finance.news;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Instant;

public record MarketBriefingEntry(
	String exchange,
	String companyName,
	String ticker,
	String direction,
	String rationale,
	String confidence,
	BigDecimal actualChangePercent,
	String outcome,
	String sourceName,
	URI sourceUrl,
	Instant sourceTimestamp
) {
}
