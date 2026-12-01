package com.silvionetto.finance.news;

import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriBuilder;

@Service
public class XFinanceTopicsProvider {

	private static final Duration FRESHNESS_WINDOW = Duration.ofHours(24);
	private static final ParameterizedTypeReference<Map<String, Object>> RESPONSE_TYPE =
		new ParameterizedTypeReference<>() {};

	private final RestClient restClient;
	private final NewsProperties properties;
	private final Clock clock;

	@Autowired
	public XFinanceTopicsProvider(RestClient.Builder restClientBuilder, NewsProperties properties) {
		this(restClientBuilder, properties, Clock.systemUTC());
	}

	XFinanceTopicsProvider(RestClient.Builder restClientBuilder, NewsProperties properties, Clock clock) {
		this.restClient = restClientBuilder.baseUrl(properties.xBaseUrl()).build();
		this.properties = properties;
		this.clock = clock;
	}

	public NewsSection<FinanceTopic> recentTopics() {
		Instant retrievedAt = this.clock.instant();
		if (this.properties.xBearerToken() == null || this.properties.xBearerToken().isBlank()) {
			return NewsSection.unavailable("X topics are unavailable because X_BEARER_TOKEN is not configured.", retrievedAt);
		}
		if (this.properties.xBaseUrl() == null || this.properties.xBaseUrl().isBlank()
			|| this.properties.xSearchQuery() == null || this.properties.xSearchQuery().isBlank()) {
			return NewsSection.unavailable("X topics are unavailable because the X API is not configured.", retrievedAt);
		}

		try {
			Map<String, Object> response = this.restClient.get()
				.uri(uriBuilder -> searchUri(uriBuilder, retrievedAt))
				.headers(headers -> headers.setBearerAuth(this.properties.xBearerToken()))
				.retrieve()
				.body(RESPONSE_TYPE);
			List<FinanceTopic> topics = extractTopics(response);
			if (topics.isEmpty()) {
				return new NewsSection<>(NewsSectionStatus.EMPTY, "No recent finance topics were returned by X.",
					retrievedAt, List.of());
			}
			boolean hasRecentTopic = topics.stream()
				.anyMatch(topic -> !topic.latestActivityAt().isBefore(retrievedAt.minus(FRESHNESS_WINDOW)));
			NewsSectionStatus status = hasRecentTopic ? NewsSectionStatus.AVAILABLE : NewsSectionStatus.STALE;
			String message = status == NewsSectionStatus.STALE
				? "The available X topics are older than 24 hours."
				: "Topics are based on publicly accessible recent-search results, not all X activity.";
			return new NewsSection<>(status, message, retrievedAt, topics);
		} catch (RestClientException | IllegalArgumentException ex) {
			return NewsSection.unavailable("X topics are currently unavailable.", retrievedAt);
		}
	}

	private URI searchUri(UriBuilder uriBuilder, Instant retrievedAt) {
		return uriBuilder
			.path("/2/tweets/search/recent")
			.queryParam("query", this.properties.xSearchQuery())
			.queryParam("max_results", 100)
			.queryParam("start_time", retrievedAt.minus(FRESHNESS_WINDOW).toString())
			.queryParam("tweet.fields", "created_at,entities,context_annotations")
			.build();
	}

	private static List<FinanceTopic> extractTopics(Map<String, Object> response) {
		if (response == null || !(response.get("data") instanceof List<?> posts)) {
			return List.of();
		}
		Map<String, TopicAccumulator> topics = new LinkedHashMap<>();
		for (Object item : posts) {
			Map<String, Object> post = map(item);
			String id = text(post.get("id"));
			Instant createdAt = parseInstant(text(post.get("created_at")));
			if (id == null || !id.matches("[0-9]{1,19}") || createdAt == null) {
				continue;
			}
			URI postUrl = URI.create("https://x.com/i/web/status/" + id);
			Map<String, Object> entities = map(post.get("entities"));
			if (entities.get("hashtags") instanceof List<?> hashtags) {
				for (Object hashtagValue : hashtags) {
					String label = text(map(hashtagValue).get("tag"));
					addTopic(topics, label, postUrl, createdAt);
				}
			}
			if (post.get("context_annotations") instanceof List<?> annotations) {
				for (Object annotationValue : annotations) {
					Map<String, Object> annotation = map(annotationValue);
					String label = text(map(annotation.get("entity")).get("name"));
					addTopic(topics, label, postUrl, createdAt);
				}
			}
		}

		return topics.values().stream()
			.map(TopicAccumulator::toTopic)
			.sorted(Comparator.comparingInt(FinanceTopic::postCount).reversed()
				.thenComparing(FinanceTopic::latestActivityAt, Comparator.reverseOrder())
				.thenComparing(FinanceTopic::topic, String.CASE_INSENSITIVE_ORDER))
			.limit(10)
			.toList();
	}

	private static void addTopic(
		Map<String, TopicAccumulator> topics,
		String label,
		URI postUrl,
		Instant createdAt
	) {
		if (label == null || label.isBlank()) {
			return;
		}
		String key = label.toLowerCase(Locale.ROOT);
		topics.computeIfAbsent(key, ignored -> new TopicAccumulator(label, postUrl))
			.add(postUrl, createdAt);
	}

	private static Instant parseInstant(String value) {
		try {
			return OffsetDateTime.parse(value).toInstant();
		} catch (DateTimeParseException ex) {
			return null;
		}
	}

	private static Map<String, Object> map(Object value) {
		if (!(value instanceof Map<?, ?> source)) {
			return Map.of();
		}
		Map<String, Object> result = new LinkedHashMap<>();
		source.forEach((key, nestedValue) -> {
			if (key != null) {
				result.put(key.toString(), nestedValue);
			}
		});
		return result;
	}

	private static String text(Object value) {
		if (value == null) {
			return null;
		}
		String text = value.toString().trim();
		return text.isEmpty() ? null : text;
	}

	private static final class TopicAccumulator {
		private final String label;
		private URI samplePostUrl;
		private Instant latestActivityAt;
		private int postCount;

		private TopicAccumulator(String label, URI samplePostUrl) {
			this.label = label;
			this.samplePostUrl = samplePostUrl;
		}

		private void add(URI postUrl, Instant activityAt) {
			this.postCount++;
			if (this.latestActivityAt == null || activityAt.isAfter(this.latestActivityAt)) {
				this.latestActivityAt = activityAt;
				this.samplePostUrl = postUrl;
			}
		}

		private FinanceTopic toTopic() {
			return new FinanceTopic(this.label, this.postCount, this.samplePostUrl, this.latestActivityAt);
		}
	}
}
