package com.silvionetto.finance.news;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.net.URI;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class RssNewsProviderTests {

	private static final String FEED_URL = "https://news.example.test/business.xml";
	private static final Instant NOW = Instant.parse("2026-12-01T11:00:00Z");

	@Test
	void springCanInstantiateNewsProvidersWithoutCallingTestConstructors() {
		try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
			context.registerBean("restClientBuilder", RestClient.Builder.class, () -> RestClient.builder());
			context.registerBean(NewsProperties.class, RssNewsProviderTests::properties);
			context.register(RssNewsProvider.class, XFinanceTopicsProvider.class);
			context.refresh();

			assertThat(context.getBean(RssNewsProvider.class)).isNotNull();
			assertThat(context.getBean(XFinanceTopicsProvider.class)).isNotNull();
		}
	}

	@Test
	void readsRecentArticlesWithPublisherAndSourceMetadata() {
		RestClient.Builder builder = RestClient.builder();
		MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
		server.expect(requestTo(URI.create(FEED_URL)))
			.andRespond(withSuccess("""
				<rss version="2.0"><channel><title>Global Business</title>
				  <item>
				    <title>Markets open higher</title>
				    <description><![CDATA[<p>Investors react to new data.</p>]]></description>
				    <link>https://news.example.test/story/1</link>
				    <pubDate>Tue, 01 Dec 2026 10:30:00 GMT</pubDate>
				  </item>
				</channel></rss>
				""", MediaType.APPLICATION_XML));

		RssNewsProvider provider = new RssNewsProvider(
			builder,
			properties(),
			Clock.fixed(NOW, ZoneOffset.UTC)
		);

		NewsSection<NewsArticle> section = provider.latestArticles();

		assertThat(section.status()).isEqualTo(NewsSectionStatus.AVAILABLE);
		assertThat(section.items()).containsExactly(new NewsArticle(
			"Markets open higher",
			"Investors react to new data.",
			"Global Business",
			URI.create("https://news.example.test/story/1"),
			Instant.parse("2026-12-01T10:30:00Z")
		));
		server.verify();
	}

	@Test
	void marksOldArticlesStaleInsteadOfPresentingThemAsCurrent() {
		RestClient.Builder builder = RestClient.builder();
		MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
		server.expect(requestTo(URI.create(FEED_URL)))
			.andRespond(withSuccess("""
				<rss version="2.0"><channel><title>Global Business</title>
				  <item><title>Old story</title><link>https://news.example.test/story/old</link>
				    <pubDate>Mon, 30 Nov 2026 08:00:00 GMT</pubDate></item>
				</channel></rss>
				""", MediaType.APPLICATION_XML));

		NewsSection<NewsArticle> section = new RssNewsProvider(
			builder,
			properties(),
			Clock.fixed(NOW, ZoneOffset.UTC)
		).latestArticles();

		assertThat(section.status()).isEqualTo(NewsSectionStatus.STALE);
		assertThat(section.items()).hasSize(1);
		server.verify();
	}

	@Test
	void reportsUnavailableWhenEveryFeedFails() {
		RestClient.Builder builder = RestClient.builder();
		MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
		server.expect(requestTo(URI.create(FEED_URL))).andRespond(withServerError());

		NewsSection<NewsArticle> section = new RssNewsProvider(
			builder,
			properties(),
			Clock.fixed(NOW, ZoneOffset.UTC)
		).latestArticles();

		assertThat(section.status()).isEqualTo(NewsSectionStatus.UNAVAILABLE);
		assertThat(section.items()).isEmpty();
		server.verify();
	}

	private static NewsProperties properties() {
		return new NewsProperties(List.of(FEED_URL), "https://api.x.com", "", "finance");
	}
}
