package com.silvionetto.finance.news;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class NewsPageService {

	private final RssNewsProvider rssNewsProvider;
	private final XFinanceTopicsProvider xFinanceTopicsProvider;
	private final MarketBriefingService marketBriefingService;
	private final NewsArticleVoteService voteService;

	public NewsPageService(
		RssNewsProvider rssNewsProvider,
		XFinanceTopicsProvider xFinanceTopicsProvider,
		MarketBriefingService marketBriefingService,
		NewsArticleVoteService voteService
	) {
		this.rssNewsProvider = rssNewsProvider;
		this.xFinanceTopicsProvider = xFinanceTopicsProvider;
		this.marketBriefingService = marketBriefingService;
		this.voteService = voteService;
	}

	public NewsPageData loadPageData() {
		MarketBriefingData marketBriefings = this.marketBriefingService.latestBriefings();
		NewsSection<NewsArticle> worldwideNews = rankWorldwideNews(this.rssNewsProvider.latestArticles());
		return new NewsPageData(
			worldwideNews,
			this.xFinanceTopicsProvider.recentTopics(),
			marketBriefings.preMarket(),
			marketBriefings.closing()
		);
	}

	private NewsSection<NewsArticle> rankWorldwideNews(NewsSection<NewsArticle> section) {
		if (section.items().isEmpty()) {
			return section;
		}

		List<String> articleUrls = section.items().stream()
			.map(article -> article.sourceUrl().toString())
			.distinct()
			.toList();
		NewsArticleVoteSummary summary = this.voteService.summaryFor(articleUrls);
		Map<String, Long> counts = summary.likeCountsByArticleUrl();
		Set<String> likedUrls = summary.likedArticleUrls();

		List<NewsArticle> rankedArticles = section.items().stream()
			.map(article -> {
				String articleUrl = article.sourceUrl().toString();
				return article.withVotes(counts.getOrDefault(articleUrl, 0L), likedUrls.contains(articleUrl));
			})
			.sorted(Comparator.comparingLong(NewsArticle::likeCount).reversed()
				.thenComparing(NewsArticle::publishedAt, Comparator.nullsLast(Comparator.reverseOrder())))
			.toList();
		return new NewsSection<>(section.status(), section.message(), section.retrievedAt(), rankedArticles);
	}
}
