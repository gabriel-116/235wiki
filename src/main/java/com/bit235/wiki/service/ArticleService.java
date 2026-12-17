// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki.service;

import com.bit235.wiki.model.Article;
import com.bit235.wiki.model.Category;
import com.bit235.wiki.repository.ArticleRepository;
import com.bit235.wiki.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Business logic for articles: reading, creating, updating and deleting.
 * Validation lives here so it is applied no matter which controller calls the service.
 */
@Service
public class ArticleService {

    /** Number of articles shown on the home page. */
    public static final int HOME_PREVIEW_COUNT = 5;

    private final ArticleRepository articleRepository;
    private final CategoryRepository categoryRepository;

    public ArticleService(ArticleRepository articleRepository, CategoryRepository categoryRepository) {
        this.articleRepository = articleRepository;
        this.categoryRepository = categoryRepository;
    }

    /** All articles, newest first. */
    public List<Article> getAllArticles() {
        return articleRepository.findAll();
    }

    /** The most recent articles used for the home page previews. */
    public List<Article> getRecentArticles() {
        return articleRepository.findAll().stream()
                .limit(HOME_PREVIEW_COUNT)
                .toList();
    }

    public Optional<Article> findById(Long id) {
        return articleRepository.findById(id);
    }

    /** All articles in one category, newest first. */
    public List<Article> getArticlesByCategory(Long categoryId) {
        return articleRepository.findByCategoryId(categoryId);
    }

    /** Map of category id -> number of articles, used on the Categories page. */
    public Map<Long, Integer> countArticlesPerCategory() {
        Map<Long, Integer> counts = new HashMap<>();
        for (Category category : categoryRepository.findAll()) {
            counts.put(category.getId(), articleRepository.countByCategoryId(category.getId()));
        }
        return counts;
    }

    /**
     * Creates a new article and stores it through the repository.
     */
    public Article createArticle(String title, String content, Long categoryId) {
        validate(title, content);
        Category category = resolveCategory(categoryId);
        LocalDateTime now = LocalDateTime.now();
        Article article = new Article(null, title.trim(), content.trim(), category, now, now);
        return articleRepository.save(article);
    }

    /**
     * Updates the title, content and category of an existing article.
     */
    public Article updateArticle(Long id, String title, String content, Long categoryId) {
        Article existing = articleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Article not found."));
        validate(title, content);
        Category category = resolveCategory(categoryId);
        existing.setTitle(title.trim());
        existing.setContent(content.trim());
        existing.setCategory(category);
        existing.setUpdatedAt(LocalDateTime.now());
        return articleRepository.save(existing);
    }

    /** Deletes an article by id. Returns false when the article did not exist. */
    public boolean deleteArticle(Long id) {
        return articleRepository.deleteById(id);
    }

    /** Server-side validation of article input (never trust the browser alone). */
    private void validate(String title, String content) {
        if (title == null || title.trim().length() < 3) {
            throw new IllegalArgumentException("Title must be at least 3 characters long.");
        }
        if (title.trim().length() > 100) {
            throw new IllegalArgumentException("Title must be 100 characters or fewer.");
        }
        if (content == null || content.trim().length() < 10) {
            throw new IllegalArgumentException("Content must be at least 10 characters long.");
        }
    }

    private Category resolveCategory(Long categoryId) {
        if (categoryId == null) {
            throw new IllegalArgumentException("Please select a category.");
        }
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Selected category does not exist."));
    }
}
