package com.silvionetto.finance.news;

import java.time.Clock;
import java.time.Instant;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

@Service
public class MarketBriefingService {

	private final ObjectProvider<GlobalMarketBriefingProvider> provider;
	private final Clock clock;

	@Autowired
	public MarketBriefingService(ObjectProvider<GlobalMarketBriefingProvider> provider) {
		this(provider, Clock.systemUTC());
	}

	MarketBriefingService(ObjectProvider<GlobalMarketBriefingProvider> provider, Clock clock) {
		this.provider = provider;
		this.clock = clock;
	}

	public MarketBriefingData latestBriefings() {
		GlobalMarketBriefingProvider configuredProvider = this.provider.getIfAvailable();
		if (configuredProvider != null) {
			try {
				MarketBriefingData briefings = configuredProvider.latestBriefings();
				if (briefings == null) {
					throw new IllegalStateException("Global market briefing provider returned no result");
				}
				return briefings;
			} catch (RestClientException | IllegalStateException ex) {
				return unavailableData("Global market briefings are currently unavailable.");
			}
		}

		return unavailableData("Global market rankings, exchange sessions, and quote coverage are not configured.");
	}

	private MarketBriefingData unavailableData(String message) {
		Instant checkedAt = this.clock.instant();
		return new MarketBriefingData(
			NewsSection.unavailable(message, checkedAt),
			NewsSection.unavailable(message, checkedAt)
		);
	}
}
