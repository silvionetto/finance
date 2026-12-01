package com.silvionetto.finance.news;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcNewsArticleVoteRepository implements NewsArticleVoteRepository {

	private final JdbcTemplate jdbcTemplate;

	public JdbcNewsArticleVoteRepository(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	@Override
	public void like(long userId, String articleUrl) {
		this.jdbcTemplate.update(
			"""
				INSERT INTO news_article_votes (user_id, article_url)
				VALUES (?, ?)
				ON CONFLICT (user_id, article_url) DO NOTHING
				""",
			userId,
			articleUrl
		);
	}

	@Override
	public void unlike(long userId, String articleUrl) {
		this.jdbcTemplate.update(
			"DELETE FROM news_article_votes WHERE user_id = ? AND article_url = ?",
			userId,
			articleUrl
		);
	}

	@Override
	public Map<String, Long> countLikes(List<String> articleUrls) {
		if (articleUrls.isEmpty()) {
			return Map.of();
		}

		String placeholders = placeholders(articleUrls.size());
		return this.jdbcTemplate.query(
			"""
				SELECT article_url, COUNT(*) AS like_count
				FROM news_article_votes
				WHERE article_url IN (%s)
				GROUP BY article_url
				""".formatted(placeholders),
			(ResultSetExtractor<Map<String, Long>>) rs -> {
				Map<String, Long> counts = new HashMap<>();
				while (rs.next()) {
					counts.put(rs.getString("article_url"), rs.getLong("like_count"));
				}
				return counts;
			},
			articleUrls.toArray()
		);
	}

	@Override
	public Set<String> likedArticleUrls(long userId, List<String> articleUrls) {
		if (articleUrls.isEmpty()) {
			return Set.of();
		}

		return Set.copyOf(this.jdbcTemplate.query(
			"""
				SELECT article_url
				FROM news_article_votes
				WHERE user_id = ? AND article_url IN (%s)
				""".formatted(placeholders(articleUrls.size())),
			(rs, rowNum) -> rs.getString("article_url"),
			combinedArguments(userId, articleUrls)
		));
	}

	private static String placeholders(int count) {
		return String.join(", ", java.util.Collections.nCopies(count, "?"));
	}

	private static Object[] combinedArguments(long userId, List<String> articleUrls) {
		Object[] arguments = new Object[articleUrls.size() + 1];
		arguments[0] = userId;
		for (int index = 0; index < articleUrls.size(); index++) {
			arguments[index + 1] = articleUrls.get(index);
		}
		return arguments;
	}
}
