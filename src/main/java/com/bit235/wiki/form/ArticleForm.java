// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki.form;

/**
 * Form-backing object for the create/edit article page.
 * It carries the values typed by the admin between the HTML form and the controller.
 */
public class ArticleForm {

    private Long id;
    private String title;
    private String content;
    private Long categoryId;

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

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }
}
