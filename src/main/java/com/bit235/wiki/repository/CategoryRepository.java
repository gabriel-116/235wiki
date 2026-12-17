// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki.repository;

import com.bit235.wiki.model.Category;

import java.util.List;
import java.util.Optional;

/**
 * Repository contract for storing article categories.
 */
public interface CategoryRepository {

    List<Category> findAll();

    Optional<Category> findById(Long id);

    Optional<Category> findByNameIgnoreCase(String name);

    Category save(Category category);
}
