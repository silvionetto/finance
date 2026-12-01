package com.silvionetto.finance.news;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.hamcrest.Matchers;

class XFinanceTopicsProviderTests {

	private static final Instant NOW = Instant.parse("2026-12-01T11:00:00Z");
	private static final String QUERY = "(#finance OR #stocks OR #markets) -is:retweet lang:en";

	@Test
	void reportsUnavailableWhenBearerTokenIsNotConfigured() {
		NewsSection<FinanceTopic> section = new XFinanceTopicsProvider(
			RestClient.builder(),
			properties(""),
			Clock.fixed(NOW, ZoneOffset.UTC)
		).recentTopics();

		assertThat(section.status()).isEqualTo(NewsSectionStatus.UNAVAILABLE);
		assertThat(section.message()).contains("X_BEARER_TOKEN");
		assertThat(section.items()).isEmpty();
	}

	@Test
	void groupsRecentFinanceHashtagsAndLinksToSupportingPosts() {
		RestClient.Builder builder = RestClient.builder();
		MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
		server.expect(requestTo(Matchers.containsString(
				"https://api.x.com/2/tweets/search/recent?query=(%23finance%20OR%20%23stocks"
			)))
			.andExpect(header("Authorization", "Bearer test-token"))
			.andRespond(withSuccess("""
				{
				  "data": [
				    {
				      "id": "12345",
				      "created_at": "2026-12-01T10:20:00Z",
				      "entities": {"hashtags": [{"tag": "stocks"}, {"tag": "finance"}]},
				      "context_annotations": [{"entity": {"name": "Markets"}}]
				    },
				    {
				      "id": "67890",
				      "created_at": "2026-12-01T10:45:00Z",
				      "entities": {"hashtags": [{"tag": "Stocks"}]}
				    }
				  ]
				}
				""", MediaType.APPLICATION_JSON));

		NewsSection<FinanceTopic> section = new XFinanceTopicsProvider(
			builder,
			properties("test-token"),
			Clock.fixed(NOW, ZoneOffset.UTC)
		).recentTopics();

		assertThat(section.status()).isEqualTo(NewsSectionStatus.AVAILABLE);
		assertThat(section.items()).extracting(FinanceTopic::topic).containsExactly("stocks", "finance", "Markets");
		assertThat(section.items().getFirst().postCount()).isEqualTo(2);
		assertThat(section.items().getFirst().samplePostUrl().toString()).endsWith("/67890");
		server.verify();
	}

	@Test
	void reportsEmptyWhenSearchReturnsNoTopics() {
		RestClient.Builder builder = RestClient.builder();
		MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
		server.expect(requestTo(Matchers.containsString("/2/tweets/search/recent")))
			.andExpect(org.springframework.test.web.client.match.MockRestRequestMatchers.method(HttpMethod.GET))
			.andRespond(withSuccess("{\"data\":[]}", MediaType.APPLICATION_JSON));

		NewsSection<FinanceTopic> section = new XFinanceTopicsProvider(
			builder,
			properties("test-token"),
			Clock.fixed(NOW, ZoneOffset.UTC)
		).recentTopics();

		assertThat(section.status()).isEqualTo(NewsSectionStatus.EMPTY);
		assertThat(section.items()).isEmpty();
		server.verify();
	}

	private static NewsProperties properties(String token) {
		return new NewsProperties(List.of(), "https://api.x.com", token, QUERY);
	}
}
