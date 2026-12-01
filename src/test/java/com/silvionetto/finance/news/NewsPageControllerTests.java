package com.silvionetto.finance.news;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

class NewsPageControllerTests {

	@Test
	void servesNewsPageWithAllSections() throws Exception {
		NewsPageService service = mock(NewsPageService.class);
		NewsPageData pageData = new NewsPageData(
			new NewsSection<>(NewsSectionStatus.EMPTY, "No articles", Instant.EPOCH, List.of()),
			NewsSection.unavailable("X is not configured", Instant.EPOCH),
			NewsSection.unavailable("Market source unavailable", Instant.EPOCH),
			NewsSection.unavailable("Market source unavailable", Instant.EPOCH)
		);
		when(service.loadPageData()).thenReturn(pageData);
		NewsPageController controller = new NewsPageController(service);
		ExtendedModelMap model = new ExtendedModelMap();

		org.assertj.core.api.Assertions.assertThat(controller.newsPage(model)).isEqualTo("news");
		org.assertj.core.api.Assertions.assertThat(model.getAttribute("news")).isSameAs(pageData);
	}

	@Test
	void mapsNewsPageToNewsRoute() throws Exception {
		GetMapping mapping = NewsPageController.class
			.getMethod("newsPage", Model.class)
			.getAnnotation(GetMapping.class);

		org.assertj.core.api.Assertions.assertThat(mapping.value()).containsExactly("/news");
	}

	@Test
	void newsTemplateRendersSourcedSectionsAndUnavailableStates() throws Exception {
		String template = StreamUtils.copyToString(
			new ClassPathResource("templates/news.html").getInputStream(),
			StandardCharsets.UTF_8
		);

		assertThat(template, containsString("workspaceNav('news')"));
		assertThat(template, containsString("Worldwide major outlets"));
		assertThat(template, containsString("Finance topics on X"));
		assertThat(template, containsString("Before the opening bell"));
		assertThat(template, containsString("Market close recap"));
		assertThat(template, containsString("article.sourceUrl"));
		assertThat(template, containsString("topic.samplePostUrl"));
		assertThat(template, containsString("news.preMarket.message"));
		assertThat(template, containsString("news.closing.message"));
		assertThat(template, containsString("rel=\"noopener noreferrer\""));
		assertThat(template, containsString("action=\"/news/vote\" method=\"post\""));
		assertThat(template, containsString("article.likeCount"));
		assertThat(template, containsString("article.likedByCurrentUser"));
		assertThat(template, containsString("_csrf.parameterName"));
		org.assertj.core.api.Assertions.assertThat(StringUtils.countOccurrencesOf(template, "news-like-form")).isEqualTo(1);
		assertThat(template, containsString("news.css"));
	}

	@Test
	void newsTemplatePrioritizesStoriesAndTopicsBeforeMarketBriefings() throws Exception {
		String template = StreamUtils.copyToString(
			new ClassPathResource("templates/news.html").getInputStream(),
			StandardCharsets.UTF_8
		);
		String stylesheet = StreamUtils.copyToString(
			new ClassPathResource("static/css/news.css").getInputStream(),
			StandardCharsets.UTF_8
		);
		String workspaceStylesheet = StreamUtils.copyToString(
			new ClassPathResource("static/css/workspace.css").getInputStream(),
			StandardCharsets.UTF_8
		);

		org.assertj.core.api.Assertions.assertThat(template.indexOf("id=\"world-news-heading\""))
			.isLessThan(template.indexOf("id=\"x-topics-heading\""));
		org.assertj.core.api.Assertions.assertThat(template.indexOf("id=\"x-topics-heading\""))
			.isLessThan(template.indexOf("id=\"market-briefings-heading\""));
		assertThat(stylesheet, containsString(".news-digest-grid"));
		assertThat(stylesheet, containsString(".news-market-grid"));
		assertThat(stylesheet, containsString("@media (max-width: 760px)"));
		assertThat(stylesheet, containsString(".news-item a:focus-visible"));
		assertThat(workspaceStylesheet, containsString("a:focus-visible"));
	}

	@Test
	void newsTemplateShowsOneSectionSpecificMessageWithoutGenericEmptyCopy() throws Exception {
		String template = StreamUtils.copyToString(
			new ClassPathResource("templates/news.html").getInputStream(),
			StandardCharsets.UTF_8
		);

		assertThat(template, containsString("news-section-status"));
		org.assertj.core.api.Assertions.assertThat(StringUtils.countOccurrencesOf(template, "news.worldwideNews.message")).isEqualTo(1);
		org.assertj.core.api.Assertions.assertThat(StringUtils.countOccurrencesOf(template, "news.xTopics.message")).isEqualTo(1);
		org.assertj.core.api.Assertions.assertThat(StringUtils.countOccurrencesOf(template, "news.preMarket.message")).isEqualTo(1);
		org.assertj.core.api.Assertions.assertThat(StringUtils.countOccurrencesOf(template, "news.closing.message")).isEqualTo(1);
		org.assertj.core.api.Assertions.assertThat(template).doesNotContain(
			"news-empty",
			"No articles are available right now.",
			"No topics are available right now.",
			"No pre-market outlook is available.",
			"No closing recap is available."
		);
	}

	@Test
	void rendersReadableUtcTimestampsWithPreciseDatetimeAttributes() {
		Instant timestamp = Instant.parse("2026-12-01T11:00:00Z");
		NewsArticle article = new NewsArticle(
			"Market headline",
			"Short summary",
			"Publisher",
			URI.create("https://news.example.test/story"),
			timestamp,
			5,
			true
		);
		NewsArticle newArticle = new NewsArticle(
			"Another story",
			null,
			"Publisher",
			URI.create("https://news.example.test/another"),
			timestamp,
			0,
			false
		);
		FinanceTopic topic = new FinanceTopic(
			"Markets",
			4,
			URI.create("https://x.com/i/web/status/123"),
			timestamp
		);
		NewsPageData pageData = new NewsPageData(
			new NewsSection<>(NewsSectionStatus.AVAILABLE, "Fresh coverage", timestamp, List.of(article, newArticle)),
			new NewsSection<>(NewsSectionStatus.AVAILABLE, "Recent topics", timestamp, List.of(topic)),
			NewsSection.unavailable("Market data unavailable", timestamp),
			NewsSection.unavailable("Market data unavailable", timestamp)
		);
		ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
		resolver.setPrefix("templates/");
		resolver.setSuffix(".html");
		resolver.setTemplateMode(TemplateMode.HTML);
		resolver.setCharacterEncoding(StandardCharsets.UTF_8.name());
		resolver.setCacheable(false);
		SpringTemplateEngine engine = new SpringTemplateEngine();
		engine.setTemplateResolver(resolver);
		Context context = new Context(Locale.US);
		context.setVariable("news", pageData);
		context.setVariable("_csrf", Map.of("parameterName", "_csrf", "token", "test-token"));

		String html = engine.process("news", context);

		org.assertj.core.api.Assertions.assertThat(html).contains("Dec 1, 2026 11:00 AM UTC");
		org.assertj.core.api.Assertions.assertThat(html).contains("datetime=\"2026-12-01T11:00:00Z\"");
		org.assertj.core.api.Assertions.assertThat(html)
			.contains("action=\"/news/vote\"")
			.contains("name=\"articleUrl\" value=\"https://news.example.test/story\"")
			.contains("name=\"liked\" value=\"false\"")
			.contains("name=\"_csrf\" value=\"test-token\"")
			.contains("aria-pressed=\"true\"")
			.contains("aria-label=\"Unlike Market headline (5 likes)\"")
			.contains("aria-pressed=\"false\"")
			.contains("aria-label=\"Like Another story (0 likes)\"");
	}
}
