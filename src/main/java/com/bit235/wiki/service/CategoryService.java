// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki.service;

import com.bit235.wiki.model.Category;
import com.bit235.wiki.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Business logic for categories: listing, finding and creating them with validation.
 */
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Optional<Category> findById(Long id) {
        return categoryRepository.findById(id);
    }

    /**
     * Creates a new category after checking that the name is valid and not already used.
     */
    public Category createCategory(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be empty.");
        }
        String cleanName = name.trim();
        if (cleanName.length() < 2) {
            throw new IllegalArgumentException("Category name must be at least 2 characters long.");
        }
        if (cleanName.length() > 50) {
            throw new IllegalArgumentException("Category name must be 50 characters or fewer.");
        }
        if (categoryRepository.findByNameIgnoreCase(cleanName).isPresent()) {
            throw new IllegalArgumentException("A category with this name already exists.");
        }
        return categoryRepository.save(new Category(null, cleanName));
    }
}
