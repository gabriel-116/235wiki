// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki.repository.inmemory;

import com.bit235.wiki.model.Article;
import com.bit235.wiki.repository.ArticleRepository;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory implementation of ArticleRepository.
 * Articles are stored in a HashMap (key = article id) and a counter generates new ids.
 */
@Repository
public class InMemoryArticleRepository implements ArticleRepository {

    private final Map<Long, Article> articles = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(0);

    @Override
    public List<Article> findAll() {
        // Newest article first: sort by creation time, then by id as a tie-breaker
        return articles.values().stream()
                .sorted(Comparator
                        .comparing(Article::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(Article::getId, Comparator.reverseOrder()))
                .toList();
    }

    @Override
    public Optional<Article> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(articles.get(id));
    }

    @Override
    public List<Article> findByCategoryId(Long categoryId) {
        if (categoryId == null) {
            return List.of();
        }
        return findAll().stream()
                .filter(article -> article.getCategory() != null
                        && categoryId.equals(article.getCategory().getId()))
                .toList();
    }

    @Override
    public Article save(Article article) {
        if (article.getId() == null) {
            article.setId(idSequence.incrementAndGet());
        }
        articles.put(article.getId(), article);
        return article;
    }

    @Override
    public boolean deleteById(Long id) {
        if (id == null || !articles.containsKey(id)) {
            return false;
        }
        articles.remove(id);
        return true;
    }

    @Override
    public int countByCategoryId(Long categoryId) {
        return findByCategoryId(categoryId).size();
    }
}
