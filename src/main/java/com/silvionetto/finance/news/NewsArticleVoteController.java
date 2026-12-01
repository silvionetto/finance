package com.silvionetto.finance.news;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class NewsArticleVoteController {

	private final NewsArticleVoteService voteService;

	public NewsArticleVoteController(NewsArticleVoteService voteService) {
		this.voteService = voteService;
	}

	@PostMapping("/news/vote")
	public String setVote(
		@RequestParam String articleUrl,
		@RequestParam boolean liked
	) {
		this.voteService.setLiked(articleUrl, liked);
		return "redirect:/news";
	}
}
