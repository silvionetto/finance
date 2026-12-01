package com.silvionetto.finance.news;

public record MarketBriefingData(
	NewsSection<MarketBriefingEntry> preMarket,
	NewsSection<MarketBriefingEntry> closing
) {
}
