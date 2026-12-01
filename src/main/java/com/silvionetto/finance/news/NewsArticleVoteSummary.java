package com.silvionetto.finance.news;

import java.util.Map;
import java.util.Set;

public record NewsArticleVoteSummary(
	Map<String, Long> likeCountsByArticleUrl,
	Set<String> likedArticleUrls
) {
	public NewsArticleVoteSummary {
		likeCountsByArticleUrl = Map.copyOf(likeCountsByArticleUrl);
		likedArticleUrls = Set.copyOf(likedArticleUrls);
	}
}
