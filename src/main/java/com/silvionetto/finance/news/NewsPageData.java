package com.silvionetto.finance.news;

public record NewsPageData(
	NewsSection<NewsArticle> worldwideNews,
	NewsSection<FinanceTopic> xTopics,
	NewsSection<MarketBriefingEntry> preMarket,
	NewsSection<MarketBriefingEntry> closing
) {
}
