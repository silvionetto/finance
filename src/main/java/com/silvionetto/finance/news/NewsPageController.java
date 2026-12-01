package com.silvionetto.finance.news;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class NewsPageController {

	private final NewsPageService newsPageService;

	public NewsPageController(NewsPageService newsPageService) {
		this.newsPageService = newsPageService;
	}

	@GetMapping("/news")
	public String newsPage(Model model) {
		model.addAttribute("news", this.newsPageService.loadPageData());
		return "news";
	}
}
