// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki.controller;

import com.bit235.wiki.service.ArticleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller for the public home page.
 * It shows previews of the most recent articles.
 */
@Controller
public class HomeController {

    private final ArticleService articleService;

    public HomeController(ArticleService articleService) {
        this.articleService = articleService;
    }

    // Both "/" and "/home" show the home page
    @GetMapping({"/", "/home"})
    public String home(Model model) {
        model.addAttribute("recentArticles", articleService.getRecentArticles());
        return "home"; // templates/home.html
    }
}
