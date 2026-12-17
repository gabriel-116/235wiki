// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki.controller;

import com.bit235.wiki.form.ArticleForm;
import com.bit235.wiki.model.Article;
import com.bit235.wiki.model.Category;
import com.bit235.wiki.service.ArticleService;
import com.bit235.wiki.service.CategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Admin-only controller.
 * Every method here is protected by AdminAuthInterceptor (see WebConfig):
 * a visitor who is not logged in is redirected to /login before reaching this class.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ArticleService articleService;
    private final CategoryService categoryService;

    public AdminController(ArticleService articleService, CategoryService categoryService) {
        this.articleService = articleService;
        this.categoryService = categoryService;
    }

    // GET /admin - admin dashboard showing all articles and categories
    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("articles", articleService.getAllArticles());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("articleCounts", articleService.countArticlesPerCategory());
        return "admin/dashboard";
    }

    // GET /admin/articles/new - blank form for creating an article
    @GetMapping("/articles/new")
    public String showCreateArticleForm(Model model) {
        model.addAttribute("articleForm", new ArticleForm());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("editing", false);
        return "admin/article-form";
    }

    // GET /admin/articles/edit/{id} - the same form, pre-filled for updating
    @GetMapping("/articles/edit/{id}")
    public String showEditArticleForm(@PathVariable Long id, Model model) {
        Article article = requireArticle(id);
        ArticleForm form = new ArticleForm();
        form.setId(article.getId());
        form.setTitle(article.getTitle());
        form.setContent(article.getContent());
        form.setCategoryId(article.getCategory() == null ? null : article.getCategory().getId());
        model.addAttribute("articleForm", form);
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("editing", true);
        return "admin/article-form";
    }

    // POST /admin/articles/save - handles both Create and Update
    @PostMapping("/articles/save")
    public String saveArticle(@ModelAttribute("articleForm") ArticleForm form,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        boolean editing = form.getId() != null;
        try {
            if (editing) {
                articleService.updateArticle(form.getId(), form.getTitle(), form.getContent(), form.getCategoryId());
                redirectAttributes.addFlashAttribute("message", "Article updated successfully.");
            } else {
                articleService.createArticle(form.getTitle(), form.getContent(), form.getCategoryId());
                redirectAttributes.addFlashAttribute("message", "Article created successfully.");
            }
            return "redirect:/admin";
        } catch (IllegalArgumentException e) {
            // Validation failed: show the form again with the error and the typed values
            model.addAttribute("error", e.getMessage());
            model.addAttribute("categories", categoryService.getAllCategories());
            model.addAttribute("editing", editing);
            return "admin/article-form";
        }
    }

    // GET /admin/articles/delete/{id} - confirmation page before deleting
    @GetMapping("/articles/delete/{id}")
    public String showDeleteConfirmation(@PathVariable Long id, Model model) {
        model.addAttribute("article", requireArticle(id));
        return "admin/article-delete";
    }

    // POST /admin/articles/delete/{id} - actually delete after confirmation
    @PostMapping("/articles/delete/{id}")
    public String deleteArticle(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        boolean deleted = articleService.deleteArticle(id);
        redirectAttributes.addFlashAttribute("message",
                deleted ? "Article deleted successfully." : "Article was not found.");
        return "redirect:/admin";
    }

    // GET /admin/categories/new - form for creating a category
    @GetMapping("/categories/new")
    public String showCreateCategoryForm() {
        return "admin/category-form";
    }

    // POST /admin/categories/save - create a category after validation
    @PostMapping("/categories/save")
    public String saveCategory(@RequestParam String name,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        try {
            Category category = categoryService.createCategory(name);
            redirectAttributes.addFlashAttribute("message",
                    "Category \"" + category.getName() + "\" created successfully.");
            return "redirect:/admin";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("name", name);
            return "admin/category-form";
        }
    }

    private Article requireArticle(Long id) {
        return articleService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Article not found"));
    }
}
