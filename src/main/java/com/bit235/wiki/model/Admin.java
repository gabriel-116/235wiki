// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki.model;

/**
 * Model class for a user account.
 * There are two kinds of accounts:
 *   - ADMIN  : an administrator (developer) account that can use the Admin Console
 *              to create, edit and delete articles and to create categories.
 *   - READER : a normal reader account created on the Register page. It can log in
 *              and read articles and categories, but it cannot change any content.
 * Only the hashed password is stored; the original plain-text password is never kept.
 */
public class Admin {

    /** Role name for administrator (developer) accounts. */
    public static final String ROLE_ADMIN = "ADMIN";

    /** Role name for normal reader accounts created through the Register page. */
    public static final String ROLE_READER = "READER";

    private Long id;
    private String username;
    private String passwordHash;
    private String role;

    public Admin() {
    }

    public Admin(Long id, String username, String passwordHash, String role) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    /**
     * @return true if this account is an administrator (developer) account
     */
    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }
}
