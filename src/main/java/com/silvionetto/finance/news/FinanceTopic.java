package com.silvionetto.finance.news;

import java.net.URI;
import java.time.Instant;

public record FinanceTopic(
	String topic,
	int postCount,
	URI samplePostUrl,
	Instant latestActivityAt
) {
}
