// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki.model;

/**
 * Model class for an article category (for example "Java Basics").
 * One category can contain many articles; each article points to its category.
 */
public class Category {

    private Long id;
    private String name;

    public Category() {
    }

    public Category(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
