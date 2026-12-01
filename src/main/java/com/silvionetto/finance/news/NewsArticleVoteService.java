package com.silvionetto.finance.news;

import com.silvionetto.finance.AppUser;
import com.silvionetto.finance.AppUserRepository;
import com.silvionetto.finance.AuthenticatedUserContext;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class NewsArticleVoteService {

	private static final int MAX_ARTICLE_URL_BYTES = 2000;

	private final AuthenticatedUserContext authenticatedUserContext;
	private final AppUserRepository appUserRepository;
	private final NewsArticleVoteRepository voteRepository;

	public NewsArticleVoteService(
		AuthenticatedUserContext authenticatedUserContext,
		AppUserRepository appUserRepository,
		NewsArticleVoteRepository voteRepository
	) {
		this.authenticatedUserContext = authenticatedUserContext;
		this.appUserRepository = appUserRepository;
		this.voteRepository = voteRepository;
	}

	public void setLiked(String articleUrl, boolean liked) {
		long userId = currentUserId();
		String validatedArticleUrl = requireHttpsArticleUrl(articleUrl);
		if (liked) {
			this.voteRepository.like(userId, validatedArticleUrl);
		} else {
			this.voteRepository.unlike(userId, validatedArticleUrl);
		}
	}

	public NewsArticleVoteSummary summaryFor(List<String> articleUrls) {
		if (articleUrls.isEmpty()) {
			return new NewsArticleVoteSummary(Map.of(), Set.of());
		}

		long userId = currentUserId();
		return new NewsArticleVoteSummary(
			this.voteRepository.countLikes(articleUrls),
			this.voteRepository.likedArticleUrls(userId, articleUrls)
		);
	}

	private long currentUserId() {
		String username = this.authenticatedUserContext.requireCurrentUsername();
		AppUser user = this.appUserRepository.findByUsername(username)
			.orElseThrow(() -> new IllegalStateException("Authenticated account could not be found"));
		return user.id();
	}

	private static String requireHttpsArticleUrl(String articleUrl) {
		if (articleUrl == null || articleUrl.isBlank()) {
			throw new IllegalArgumentException("articleUrl must not be blank");
		}
		if (articleUrl.getBytes(StandardCharsets.UTF_8).length > MAX_ARTICLE_URL_BYTES) {
			throw new IllegalArgumentException("articleUrl exceeds the maximum supported length");
		}
		if (!articleUrl.equals(articleUrl.trim())) {
			throw new IllegalArgumentException("articleUrl must not contain surrounding whitespace");
		}

		URI uri;
		try {
			uri = URI.create(articleUrl);
		} catch (IllegalArgumentException ex) {
			throw new IllegalArgumentException("articleUrl must be a valid HTTPS source URL", ex);
		}
		if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null || uri.getUserInfo() != null) {
			throw new IllegalArgumentException("articleUrl must be a valid HTTPS source URL");
		}
		return articleUrl;
	}
}
