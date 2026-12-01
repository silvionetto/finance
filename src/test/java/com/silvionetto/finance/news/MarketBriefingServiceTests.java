package com.silvionetto.finance.news;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

class MarketBriefingServiceTests {

	@Test
	void canBeInstantiatedAsSpringBeanWithoutMarketProvider() {
		try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
			context.register(MarketBriefingService.class);
			context.refresh();

			assertThat(context.getBean(MarketBriefingService.class)).isNotNull();
		}
	}

	@Test
	void reportsUnavailableWhenNoCompatibleGlobalProviderExists() {
		@SuppressWarnings("unchecked")
		ObjectProvider<GlobalMarketBriefingProvider> provider = mock(ObjectProvider.class);
		when(provider.getIfAvailable()).thenReturn(null);

		MarketBriefingData result = new MarketBriefingService(
			provider,
			Clock.fixed(Instant.parse("2026-12-01T11:00:00Z"), ZoneOffset.UTC)
		).latestBriefings();

		assertThat(result.preMarket().status()).isEqualTo(NewsSectionStatus.UNAVAILABLE);
		assertThat(result.closing().status()).isEqualTo(NewsSectionStatus.UNAVAILABLE);
		assertThat(result.preMarket().items()).isEmpty();
		assertThat(result.closing().items()).isEmpty();
		assertThat(result.preMarket().message()).contains("not configured");
	}

	@Test
	void usesConfiguredProviderResults() {
		@SuppressWarnings("unchecked")
		ObjectProvider<GlobalMarketBriefingProvider> provider = mock(ObjectProvider.class);
		GlobalMarketBriefingProvider source = mock(GlobalMarketBriefingProvider.class);
		MarketBriefingData expected = new MarketBriefingData(
			new NewsSection<>(NewsSectionStatus.AVAILABLE, "Ready", Instant.EPOCH, java.util.List.of()),
			new NewsSection<>(NewsSectionStatus.EMPTY, "No close yet", Instant.EPOCH, java.util.List.of())
		);
		when(provider.getIfAvailable()).thenReturn(source);
		when(source.latestBriefings()).thenReturn(expected);

		assertThat(new MarketBriefingService(provider).latestBriefings()).isSameAs(expected);
	}
}
