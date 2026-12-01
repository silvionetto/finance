package com.silvionetto.finance.news;

import java.net.URI;
import java.time.Instant;

public record NewsArticle(
	String headline,
	String summary,
	String publisher,
	URI sourceUrl,
	Instant publishedAt,
	long likeCount,
	boolean likedByCurrentUser
) {
	public NewsArticle(String headline, String summary, String publisher, URI sourceUrl, Instant publishedAt) {
		this(headline, summary, publisher, sourceUrl, publishedAt, 0, false);
	}

	public NewsArticle withVotes(long likeCount, boolean likedByCurrentUser) {
		return new NewsArticle(
			this.headline,
			this.summary,
			this.publisher,
			this.sourceUrl,
			this.publishedAt,
			likeCount,
			likedByCurrentUser
		);
	}
}
