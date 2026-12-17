// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki;

import com.bit235.wiki.model.Article;
import com.bit235.wiki.model.Category;
import com.bit235.wiki.repository.inmemory.InMemoryArticleRepository;
import com.bit235.wiki.repository.inmemory.InMemoryCategoryRepository;
import com.bit235.wiki.service.ArticleService;
import com.bit235.wiki.service.CategoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for article creation, validation, updating, deleting and category linking.
 */
class ArticleServiceTest {

    private ArticleService articleService;
    private Category javaCategory;
    private Category webCategory;

    @BeforeEach
    void setUp() {
        InMemoryArticleRepository articleRepository = new InMemoryArticleRepository();
        InMemoryCategoryRepository categoryRepository = new InMemoryCategoryRepository();
        articleService = new ArticleService(articleRepository, categoryRepository);
        CategoryService categoryService = new CategoryService(categoryRepository);

        javaCategory = categoryService.createCategory("Java Basics");
        webCategory = categoryService.createCategory("Web Development");
    }

    @Test
    void createArticleSavesArticleWithCategory() {
        Article article = articleService.createArticle(
                "Java Methods", "A method is a block of code that performs a task.", javaCategory.getId());

        assertNotNull(article.getId());
        assertEquals("Java Methods", article.getTitle());
        assertEquals(javaCategory.getId(), article.getCategory().getId());
        assertNotNull(article.getCreatedAt());
        assertEquals(1, articleService.getAllArticles().size());
    }

    @Test
    void articlesAreReturnedNewestFirst() {
        articleService.createArticle("First Article", "Content of the first article.", javaCategory.getId());
        articleService.createArticle("Second Article", "Content of the second article.", javaCategory.getId());

        List<Article> articles = articleService.getAllArticles();

        assertEquals("Second Article", articles.get(0).getTitle());
        assertEquals("First Article", articles.get(1).getTitle());
    }

    @Test
    void articlesCanBeFilteredByCategory() {
        articleService.createArticle("Java Article", "Content about Java basics.", javaCategory.getId());
        articleService.createArticle("Web Article", "Content about web development.", webCategory.getId());

        List<Article> javaArticles = articleService.getArticlesByCategory(javaCategory.getId());

        assertEquals(1, javaArticles.size());
        assertEquals("Java Article", javaArticles.get(0).getTitle());
        assertEquals(1, articleService.countArticlesPerCategory().get(webCategory.getId()));
    }

    @Test
    void createArticleRejectsEmptyOrTooShortInput() {
        assertThrows(IllegalArgumentException.class,
                () -> articleService.createArticle("", "Long enough content here.", javaCategory.getId()));
        assertThrows(IllegalArgumentException.class,
                () -> articleService.createArticle("AB", "Long enough content here.", javaCategory.getId()));
        assertThrows(IllegalArgumentException.class,
                () -> articleService.createArticle("Valid Title", "short", javaCategory.getId()));
        assertThrows(IllegalArgumentException.class,
                () -> articleService.createArticle("Valid Title", "", javaCategory.getId()));
    }

    @Test
    void createArticleRejectsMissingOrUnknownCategory() {
        assertThrows(IllegalArgumentException.class,
                () -> articleService.createArticle("Valid Title", "Long enough content here.", null));
        assertThrows(IllegalArgumentException.class,
                () -> articleService.createArticle("Valid Title", "Long enough content here.", 999L));
    }

    @Test
    void updateArticleChangesItsFields() {
        Article article = articleService.createArticle(
                "Old Title", "Old content that is long enough.", javaCategory.getId());

        Article updated = articleService.updateArticle(
                article.getId(), "New Title", "New content that is long enough.", webCategory.getId());

        assertEquals("New Title", updated.getTitle());
        assertEquals("New content that is long enough.", updated.getContent());
        assertEquals(webCategory.getId(), updated.getCategory().getId());
        assertEquals(1, articleService.getAllArticles().size(), "update must not create a second article");
    }

    @Test
    void deleteArticleRemovesItFromTheRepository() {
        Article article = articleService.createArticle(
                "Delete Me", "This article will be deleted soon.", javaCategory.getId());

        assertTrue(articleService.deleteArticle(article.getId()));
        assertTrue(articleService.findById(article.getId()).isEmpty());
        assertFalse(articleService.deleteArticle(article.getId()), "deleting twice returns false");
    }

    @Test
    void previewIsShortenedToAbout130Characters() {
        String longContent = "A".repeat(200);
        Article article = articleService.createArticle("Long Article", longContent, javaCategory.getId());

        assertEquals(133, article.getPreview().length(), "130 characters plus three dots");
        assertTrue(article.getPreview().endsWith("..."));
    }
}
