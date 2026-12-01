package com.silvionetto.finance.news;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.PostMapping;

class NewsArticleVoteControllerTests {

	@Test
	void acceptsOnlyTheArticleUrlAndDesiredStateThenRedirectsToNews() throws Exception {
		NewsArticleVoteService voteService = mock(NewsArticleVoteService.class);
		NewsArticleVoteController controller = new NewsArticleVoteController(voteService);

		assertThat(controller.setVote("https://news.example.test/story", true)).isEqualTo("redirect:/news");
		verify(voteService).setLiked("https://news.example.test/story", true);

		PostMapping mapping = NewsArticleVoteController.class
			.getMethod("setVote", String.class, boolean.class)
			.getAnnotation(PostMapping.class);
		assertThat(mapping.value()).containsExactly("/news/vote");
	}
}
