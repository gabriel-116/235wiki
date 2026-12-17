// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki;

import com.bit235.wiki.model.Category;
import com.bit235.wiki.repository.inmemory.InMemoryCategoryRepository;
import com.bit235.wiki.service.CategoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for category creation and validation.
 */
class CategoryServiceTest {

    private CategoryService categoryService;

    @BeforeEach
    void setUp() {
        categoryService = new CategoryService(new InMemoryCategoryRepository());
    }

    @Test
    void createCategorySavesTrimmedName() {
        Category category = categoryService.createCategory("  Spring Boot  ");

        assertNotNull(category.getId());
        assertEquals("Spring Boot", category.getName());
        assertEquals(1, categoryService.getAllCategories().size());
    }

    @Test
    void createCategoryRejectsBlankOrTooShortName() {
        assertThrows(IllegalArgumentException.class, () -> categoryService.createCategory(null));
        assertThrows(IllegalArgumentException.class, () -> categoryService.createCategory("   "));
        assertThrows(IllegalArgumentException.class, () -> categoryService.createCategory("A"));
    }

    @Test
    void duplicateCategoryNameIsRejectedIgnoringCase() {
        categoryService.createCategory("Java Basics");

        assertThrows(IllegalArgumentException.class, () -> categoryService.createCategory("java basics"));
    }

    @Test
    void unknownCategoryIdReturnsEmptyOptional() {
        assertTrue(categoryService.findById(123L).isEmpty());
    }
}
