package com.silvionetto.finance.news;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowMapper;

class JdbcNewsArticleVoteRepositoryTests {

	private static final String ARTICLE_URL = "https://news.example.test/story";

	@Test
	void insertsLikesIdempotentlyForEachAccount() {
		JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
		NewsArticleVoteRepository repository = new JdbcNewsArticleVoteRepository(jdbcTemplate);

		repository.like(10L, ARTICLE_URL);
		repository.like(10L, ARTICLE_URL);
		repository.like(20L, ARTICLE_URL);

		ArgumentCaptor<String> sql = ArgumentCaptor.forClass(String.class);
		verify(jdbcTemplate, org.mockito.Mockito.times(2)).update(sql.capture(), eq(10L), eq(ARTICLE_URL));
		verify(jdbcTemplate).update(sql.getValue(), 20L, ARTICLE_URL);
		assertThat(sql.getAllValues()).allSatisfy(statement -> {
			assertThat(statement).contains("ON CONFLICT (user_id, article_url) DO NOTHING");
		});
	}

	@Test
	void removesOnlyTheRequestingAccountsLike() {
		JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
		NewsArticleVoteRepository repository = new JdbcNewsArticleVoteRepository(jdbcTemplate);

		repository.unlike(10L, ARTICLE_URL);

		verify(jdbcTemplate).update(
			"DELETE FROM news_article_votes WHERE user_id = ? AND article_url = ?",
			10L,
			ARTICLE_URL
		);
	}

	@Test
	void countsAndFindsLikesInBatchForTheRequestedArticleUrls() {
		JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
		NewsArticleVoteRepository repository = new JdbcNewsArticleVoteRepository(jdbcTemplate);
		List<String> urls = List.of(ARTICLE_URL, "https://news.example.test/other");
		when(jdbcTemplate.query(
			anyString(),
			ArgumentMatchers.<ResultSetExtractor<Map<String, Long>>>any(),
			any(Object[].class)
		)).thenReturn(Map.of(ARTICLE_URL, 2L));
		when(jdbcTemplate.query(
			anyString(),
			ArgumentMatchers.<RowMapper<String>>any(),
			any(Object[].class)
		)).thenReturn(List.of(ARTICLE_URL));

		Map<String, Long> counts = repository.countLikes(urls);
		Set<String> likedUrls = repository.likedArticleUrls(10L, urls);

		assertThat(counts).containsEntry(ARTICLE_URL, 2L);
		assertThat(likedUrls).containsExactly(ARTICLE_URL);

		ArgumentCaptor<String> sql = ArgumentCaptor.forClass(String.class);
		ArgumentCaptor<Object[]> args = ArgumentCaptor.forClass(Object[].class);
		verify(jdbcTemplate).query(
			sql.capture(),
			ArgumentMatchers.<ResultSetExtractor<Map<String, Long>>>any(),
			args.capture()
		);
		assertThat(sql.getValue()).contains("WHERE article_url IN (?, ?)");
		assertThat(args.getValue()).containsExactly(ARTICLE_URL, urls.get(1));

		verify(jdbcTemplate).query(sql.capture(), ArgumentMatchers.<RowMapper<String>>any(), args.capture());
		assertThat(sql.getAllValues().get(1)).contains("WHERE user_id = ? AND article_url IN (?, ?)");
		assertThat(args.getAllValues().get(1)).containsExactly(10L, ARTICLE_URL, urls.get(1));
	}

	@Test
	void skipsDatabaseQueriesForAnEmptyFeed() {
		JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
		NewsArticleVoteRepository repository = new JdbcNewsArticleVoteRepository(jdbcTemplate);

		assertThat(repository.countLikes(List.of())).isEmpty();
		assertThat(repository.likedArticleUrls(10L, List.of())).isEmpty();

		verifyNoInteractions(jdbcTemplate);
	}
}
