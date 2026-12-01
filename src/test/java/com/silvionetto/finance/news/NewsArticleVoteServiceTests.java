package com.silvionetto.finance.news;

import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.silvionetto.finance.AppUser;
import com.silvionetto.finance.AppUserRepository;
import com.silvionetto.finance.AuthenticatedUserContext;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class NewsArticleVoteServiceTests {

	private static final String USERNAME = "alice";
	private static final String ARTICLE_URL = "https://news.example.test/story?edition=finance";

	@Test
	void resolvesTheAuthenticatedAccountAndSetsTheDesiredVoteState() {
		AuthenticatedUserContext userContext = mock(AuthenticatedUserContext.class);
		AppUserRepository users = mock(AppUserRepository.class);
		NewsArticleVoteRepository votes = mock(NewsArticleVoteRepository.class);
		when(userContext.requireCurrentUsername()).thenReturn(USERNAME);
		when(users.findByUsername(USERNAME)).thenReturn(Optional.of(user(42L)));
		NewsArticleVoteService service = new NewsArticleVoteService(userContext, users, votes);

		service.setLiked(ARTICLE_URL, true);
		service.setLiked(ARTICLE_URL, false);

		verify(votes).like(42L, ARTICLE_URL);
		verify(votes).unlike(42L, ARTICLE_URL);
	}

	@Test
	void rejectsNonHttpsAndMalformedUrlsWithoutChangingVotes() {
		NewsArticleVoteRepository votes = mock(NewsArticleVoteRepository.class);
		NewsArticleVoteService service = serviceFor(votes);

		assertThatIllegalArgumentException().isThrownBy(() -> service.setLiked("http://news.example.test/story", true));
		assertThatIllegalArgumentException().isThrownBy(() -> service.setLiked("javascript:alert(1)", true));
		assertThatIllegalArgumentException().isThrownBy(() -> service.setLiked("https://user:pass@news.example.test/story", true));
		assertThatIllegalArgumentException().isThrownBy(() -> service.setLiked("https://news.example.test/a b", true));
		assertThatIllegalArgumentException().isThrownBy(() -> service.setLiked(" ", true));
		assertThatIllegalArgumentException().isThrownBy(() -> service.setLiked("https://news.example.test/" + "a".repeat(2000), true));

		verifyNoInteractions(votes);
	}

	@Test
	void failsExplicitlyWhenTheAuthenticatedAccountCannotBeResolved() {
		AuthenticatedUserContext userContext = mock(AuthenticatedUserContext.class);
		AppUserRepository users = mock(AppUserRepository.class);
		NewsArticleVoteRepository votes = mock(NewsArticleVoteRepository.class);
		when(userContext.requireCurrentUsername()).thenReturn(USERNAME);
		when(users.findByUsername(USERNAME)).thenReturn(Optional.empty());
		NewsArticleVoteService service = new NewsArticleVoteService(userContext, users, votes);

		assertThatIllegalStateException().isThrownBy(() -> service.setLiked(ARTICLE_URL, true))
			.withMessage("Authenticated account could not be found");
		verifyNoInteractions(votes);
	}

	private static NewsArticleVoteService serviceFor(NewsArticleVoteRepository votes) {
		AuthenticatedUserContext userContext = mock(AuthenticatedUserContext.class);
		AppUserRepository users = mock(AppUserRepository.class);
		when(userContext.requireCurrentUsername()).thenReturn(USERNAME);
		when(users.findByUsername(USERNAME)).thenReturn(Optional.of(user(42L)));
		return new NewsArticleVoteService(userContext, users, votes);
	}

	private static AppUser user(long id) {
		return new AppUser(id, USERNAME, "", "USER", false, Instant.EPOCH, Instant.EPOCH);
	}
}
