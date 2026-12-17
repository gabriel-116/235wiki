// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Model class for a wiki article.
 * Each article belongs to exactly one Category, and a Category can contain many Articles.
 */
public class Article {

    /** Number of characters shown in the preview on the home page. */
    public static final int PREVIEW_LENGTH = 130;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.ENGLISH);

    private Long id;
    private String title;
    private String content;
    private Category category;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Article() {
    }

    public Article(Long id, String title, String content, Category category,
                   LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.category = category;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Builds the short preview used on the home page: the first 130 characters
     * of the content with line breaks collapsed into single spaces.
     */
    public String getPreview() {
        String flat = content == null ? "" : content.replaceAll("\\s+", " ").trim();
        if (flat.length() <= PREVIEW_LENGTH) {
            return flat;
        }
        return flat.substring(0, PREVIEW_LENGTH) + "...";
    }

    public String getFormattedCreatedAt() {
        return createdAt == null ? "" : createdAt.format(DATE_FORMAT);
    }

    public String getFormattedUpdatedAt() {
        return updatedAt == null ? "" : updatedAt.format(DATE_FORMAT);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
