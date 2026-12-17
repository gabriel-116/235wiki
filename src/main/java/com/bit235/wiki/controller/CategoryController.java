// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki.controller;

import com.bit235.wiki.model.Category;
import com.bit235.wiki.service.ArticleService;
import com.bit235.wiki.service.CategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

/**
 * Public controller for browsing categories and the articles inside a category.
 */
@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;
    private final ArticleService articleService;

    public CategoryController(CategoryService categoryService, ArticleService articleService) {
        this.categoryService = categoryService;
        this.articleService = articleService;
    }

    // GET /categories - list all categories with their article counts
    @GetMapping
    public String listCategories(Model model) {
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("articleCounts", articleService.countArticlesPerCategory());
        return "categories";
    }

    // GET /categories/{id} - show one category and all articles that belong to it
    @GetMapping("/{id}")
    public String viewCategory(@PathVariable Long id, Model model) {
        Category category = categoryService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
        model.addAttribute("category", category);
        model.addAttribute("articles", articleService.getArticlesByCategory(id));
        return "category";
    }
}
