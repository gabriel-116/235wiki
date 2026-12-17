// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki.model;

/**
 * Model class for an administrator account.
 * Only the hashed password is stored; the original plain-text password is never kept.
 */
public class Admin {

    private Long id;
    private String username;
    private String passwordHash;

    public Admin() {
    }

    public Admin(Long id, String username, String passwordHash) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
}
