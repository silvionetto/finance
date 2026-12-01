package com.silvionetto.finance.news;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class NewsPageServiceTests {

	@Test
	void keepsAvailableSectionsWhenOtherSectionsAreUnavailable() {
		RssNewsProvider rss = mock(RssNewsProvider.class);
		XFinanceTopicsProvider xTopics = mock(XFinanceTopicsProvider.class);
		MarketBriefingService market = mock(MarketBriefingService.class);
		NewsArticleVoteService votes = mock(NewsArticleVoteService.class);
		NewsArticle article = new NewsArticle(
			"Market headline",
			"Short summary",
			"Publisher",
			URI.create("https://news.example.test/story"),
			Instant.EPOCH
		);
		when(rss.latestArticles()).thenReturn(
			new NewsSection<>(NewsSectionStatus.AVAILABLE, "Fresh", Instant.EPOCH, List.of(article))
		);
		when(votes.summaryFor(List.of(article.sourceUrl().toString())))
			.thenReturn(new NewsArticleVoteSummary(Map.of(), Set.of()));
		when(xTopics.recentTopics()).thenReturn(
			NewsSection.unavailable("X is not configured", Instant.EPOCH)
		);
		when(market.latestBriefings()).thenReturn(new MarketBriefingData(
			NewsSection.unavailable("Market rankings unavailable", Instant.EPOCH),
			NewsSection.unavailable("Market quotes unavailable", Instant.EPOCH)
		));

		NewsPageData page = new NewsPageService(rss, xTopics, market, votes).loadPageData();

		assertThat(page.worldwideNews().items()).containsExactly(article);
		assertThat(page.worldwideNews().status()).isEqualTo(NewsSectionStatus.AVAILABLE);
		assertThat(page.xTopics().status()).isEqualTo(NewsSectionStatus.UNAVAILABLE);
		assertThat(page.preMarket().items()).isEmpty();
		assertThat(page.closing().items()).isEmpty();
	}

	@Test
	void ranksArticlesByLikesThenPublicationTimeAndIncludesCurrentUserState() {
		RssNewsProvider rss = mock(RssNewsProvider.class);
		XFinanceTopicsProvider xTopics = mock(XFinanceTopicsProvider.class);
		MarketBriefingService market = mock(MarketBriefingService.class);
		NewsArticleVoteService votes = mock(NewsArticleVoteService.class);
		NewsArticle mostLiked = article("Most liked", "https://news.example.test/most-liked", Instant.parse("2026-01-01T10:00:00Z"));
		NewsArticle newerTie = article("Newer tie", "https://news.example.test/newer-tie", Instant.parse("2026-01-03T10:00:00Z"));
		NewsArticle olderTie = article("Older tie", "https://news.example.test/older-tie", Instant.parse("2026-01-02T10:00:00Z"));
		NewsArticle noVotes = article("No votes", "https://news.example.test/no-votes", Instant.parse("2026-01-04T10:00:00Z"));
		when(rss.latestArticles()).thenReturn(new NewsSection<>(
			NewsSectionStatus.AVAILABLE,
			"Fresh",
			Instant.EPOCH,
			List.of(noVotes, olderTie, newerTie, mostLiked)
		));
		when(votes.summaryFor(List.of(
			noVotes.sourceUrl().toString(),
			olderTie.sourceUrl().toString(),
			newerTie.sourceUrl().toString(),
			mostLiked.sourceUrl().toString()
		))).thenReturn(new NewsArticleVoteSummary(
			Map.of(
				mostLiked.sourceUrl().toString(), 3L,
				newerTie.sourceUrl().toString(), 2L,
				olderTie.sourceUrl().toString(), 2L
			),
			Set.of(newerTie.sourceUrl().toString())
		));
		when(xTopics.recentTopics()).thenReturn(
			NewsSection.unavailable("X is not configured", Instant.EPOCH)
		);
		when(market.latestBriefings()).thenReturn(new MarketBriefingData(
			NewsSection.unavailable("Market rankings unavailable", Instant.EPOCH),
			NewsSection.unavailable("Market quotes unavailable", Instant.EPOCH)
		));

		NewsPageData page = new NewsPageService(rss, xTopics, market, votes).loadPageData();

		assertThat(page.worldwideNews().items())
			.extracting(NewsArticle::headline)
			.containsExactly("Most liked", "Newer tie", "Older tie", "No votes");
		assertThat(page.worldwideNews().items().get(1).likeCount()).isEqualTo(2L);
		assertThat(page.worldwideNews().items().get(1).likedByCurrentUser()).isTrue();
		assertThat(page.worldwideNews().items().get(3).likeCount()).isZero();
		assertThat(page.xTopics().status()).isEqualTo(NewsSectionStatus.UNAVAILABLE);
	}

	private static NewsArticle article(String headline, String url, Instant publishedAt) {
		return new NewsArticle(headline, "", "Publisher", URI.create(url), publishedAt);
	}
}
