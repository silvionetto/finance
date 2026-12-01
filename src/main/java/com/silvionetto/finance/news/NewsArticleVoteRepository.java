package com.silvionetto.finance.news;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface NewsArticleVoteRepository {
	void like(long userId, String articleUrl);
	void unlike(long userId, String articleUrl);
	Map<String, Long> countLikes(List<String> articleUrls);
	Set<String> likedArticleUrls(long userId, List<String> articleUrls);
}
