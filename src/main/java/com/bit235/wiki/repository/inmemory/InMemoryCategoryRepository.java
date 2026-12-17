// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki.repository.inmemory;

import com.bit235.wiki.model.Category;
import com.bit235.wiki.repository.CategoryRepository;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory implementation of CategoryRepository.
 * Categories are stored in a HashMap (key = category id).
 */
@Repository
public class InMemoryCategoryRepository implements CategoryRepository {

    private final Map<Long, Category> categories = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(0);

    @Override
    public List<Category> findAll() {
        return categories.values().stream()
                .sorted(Comparator.comparing(Category::getId))
                .toList();
    }

    @Override
    public Optional<Category> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(categories.get(id));
    }

    @Override
    public Optional<Category> findByNameIgnoreCase(String name) {
        if (name == null) {
            return Optional.empty();
        }
        return categories.values().stream()
                .filter(category -> category.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    @Override
    public Category save(Category category) {
        if (category.getId() == null) {
            category.setId(idSequence.incrementAndGet());
        }
        categories.put(category.getId(), category);
        return category;
    }
}
