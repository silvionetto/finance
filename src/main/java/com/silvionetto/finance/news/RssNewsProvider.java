package com.silvionetto.finance.news;

import java.io.StringReader;
import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.HtmlUtils;

@Service
public class RssNewsProvider {

	private static final Duration FRESHNESS_WINDOW = Duration.ofHours(24);

	private final RestClient restClient;
	private final NewsProperties properties;
	private final Clock clock;

	@Autowired
	public RssNewsProvider(RestClient.Builder restClientBuilder, NewsProperties properties) {
		this(restClientBuilder, properties, Clock.systemUTC());
	}

	RssNewsProvider(RestClient.Builder restClientBuilder, NewsProperties properties, Clock clock) {
		this.restClient = restClientBuilder.build();
		this.properties = properties;
		this.clock = clock;
	}

	public NewsSection<NewsArticle> latestArticles() {
		Instant retrievedAt = this.clock.instant();
		List<NewsArticle> articles = new ArrayList<>();
		int successfulFeeds = 0;
		int failedFeeds = 0;

		for (String feedUrl : this.properties.rssFeedUrls()) {
			try {
				URI feedUri = requireHttps(feedUrl);
				String xml = this.restClient.get()
					.uri(feedUri)
					.retrieve()
					.body(String.class);
				if (xml == null || xml.isBlank()) {
					continue;
				}
				articles.addAll(parseFeed(xml, feedUri.getHost()));
				successfulFeeds++;
			} catch (RestClientException | XMLStreamException | IllegalArgumentException ex) {
				failedFeeds++;
			}
		}

		articles.sort(Comparator.comparing(NewsArticle::publishedAt, Comparator.nullsLast(Comparator.reverseOrder())));
		if (articles.isEmpty()) {
			String message = successfulFeeds == 0
				? "Worldwide news sources are unavailable."
				: "No recent articles are available.";
			NewsSectionStatus status = successfulFeeds == 0 ? NewsSectionStatus.UNAVAILABLE : NewsSectionStatus.EMPTY;
			return new NewsSection<>(status, message, retrievedAt, List.of());
		}

		boolean hasRecentArticle = articles.stream()
			.anyMatch(article -> article.publishedAt() != null
				&& !article.publishedAt().isBefore(retrievedAt.minus(FRESHNESS_WINDOW)));
		NewsSectionStatus status = hasRecentArticle ? NewsSectionStatus.AVAILABLE : NewsSectionStatus.STALE;
		String message = status == NewsSectionStatus.STALE
			? "The available news articles are older than 24 hours."
			: failedFeeds > 0
				? "Some configured news sources are unavailable."
				: "Latest articles from configured public news feeds.";
		return new NewsSection<>(status, message, retrievedAt, articles);
	}

	private static List<NewsArticle> parseFeed(String xml, String fallbackPublisher) throws XMLStreamException {
		XMLInputFactory factory = XMLInputFactory.newFactory();
		factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
		factory.setProperty("javax.xml.stream.isSupportingExternalEntities", false);
		XMLStreamReader reader = factory.createXMLStreamReader(new StringReader(xml));
		List<NewsArticle> articles = new ArrayList<>();
		String publisher = null;
		String headline = null;
		String summary = null;
		String link = null;
		Instant publishedAt = null;
		boolean inItem = false;

		try {
			while (reader.hasNext()) {
				int event = reader.next();
				if (event == XMLStreamReader.START_ELEMENT) {
					String name = reader.getLocalName();
					if ("item".equalsIgnoreCase(name) || "entry".equalsIgnoreCase(name)) {
						inItem = true;
						headline = null;
						summary = null;
						link = null;
						publishedAt = null;
					} else if (inItem && "title".equalsIgnoreCase(name)) {
						headline = sanitize(reader.getElementText(), 240);
					} else if (inItem && ("description".equalsIgnoreCase(name) || "summary".equalsIgnoreCase(name)
						|| "content".equalsIgnoreCase(name) || "encoded".equalsIgnoreCase(name))) {
						summary = sanitize(reader.getElementText(), 320);
					} else if (inItem && ("link".equalsIgnoreCase(name))) {
						String href = reader.getAttributeValue(null, "href");
						link = href == null ? reader.getElementText() : href;
					} else if (inItem && ("pubDate".equalsIgnoreCase(name) || "published".equalsIgnoreCase(name)
						|| "updated".equalsIgnoreCase(name))) {
						publishedAt = parseDate(reader.getElementText());
					} else if (!inItem && "title".equalsIgnoreCase(name)) {
						publisher = sanitize(reader.getElementText(), 120);
					}
				} else if (event == XMLStreamReader.END_ELEMENT
					&& ("item".equalsIgnoreCase(reader.getLocalName()) || "entry".equalsIgnoreCase(reader.getLocalName()))) {
					if (headline != null && link != null && publishedAt != null) {
						URI sourceUrl = requireHttps(link);
						String sourceName = publisher == null ? fallbackPublisher : publisher;
						articles.add(new NewsArticle(headline, summary, sourceName, sourceUrl, publishedAt));
					}
					inItem = false;
				}
			}
		} finally {
			reader.close();
		}
		return articles;
	}

	private static Instant parseDate(String value) {
		try {
			return ZonedDateTime.parse(value.trim(), DateTimeFormatter.RFC_1123_DATE_TIME).toInstant();
		} catch (DateTimeParseException ex) {
			return null;
		}
	}

	private static String sanitize(String value, int maxLength) {
		if (value == null) {
			return null;
		}
		String text = HtmlUtils.htmlUnescape(value.replaceAll("<[^>]*>", " ")).replaceAll("\\s+", " ").trim();
		if (text.isEmpty()) {
			return null;
		}
		return text.length() <= maxLength ? text : text.substring(0, maxLength - 1) + "…";
	}

	private static URI requireHttps(String value) {
		URI uri = URI.create(value.trim());
		if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null) {
			throw new IllegalArgumentException("Only HTTPS news source URLs are supported");
		}
		return uri;
	}
}
