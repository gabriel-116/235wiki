// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki.repository;

import com.bit235.wiki.model.Article;

import java.util.List;
import java.util.Optional;

/**
 * Repository contract for storing wiki articles.
 */
public interface ArticleRepository {

    /** Returns all articles, newest first. */
    List<Article> findAll();

    Optional<Article> findById(Long id);

    /** Returns all articles that belong to the given category, newest first. */
    List<Article> findByCategoryId(Long categoryId);

    /** Inserts a new article (id is null) or updates an existing one. */
    Article save(Article article);

    /** Removes an article and returns true if it existed. */
    boolean deleteById(Long id);

    int countByCategoryId(Long categoryId);
}
