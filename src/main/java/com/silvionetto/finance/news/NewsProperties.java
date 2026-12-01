package com.silvionetto.finance.news;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "finance.news")
public record NewsProperties(
	List<String> rssFeedUrls,
	String xBaseUrl,
	String xBearerToken,
	String xSearchQuery
) {
	public NewsProperties {
		rssFeedUrls = rssFeedUrls == null ? List.of() : List.copyOf(rssFeedUrls);
	}
}
