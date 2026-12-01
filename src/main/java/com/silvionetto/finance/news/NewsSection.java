package com.silvionetto.finance.news;

import java.time.Instant;
import java.util.List;

public record NewsSection<T>(
	NewsSectionStatus status,
	String message,
	Instant retrievedAt,
	List<T> items
) {
	public NewsSection {
		items = items == null ? List.of() : List.copyOf(items);
	}

	public static <T> NewsSection<T> unavailable(String message, Instant retrievedAt) {
		return new NewsSection<>(NewsSectionStatus.UNAVAILABLE, message, retrievedAt, List.of());
	}
}
