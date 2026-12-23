// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki.service;

import com.bit235.wiki.model.Admin;
import com.bit235.wiki.repository.AdminRepository;
import com.bit235.wiki.util.PasswordHasher;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Business logic for user accounts: checking a login and creating accounts
 * with hashed passwords.
 * AdminService handles both administrator (developer) accounts and reader accounts;
 * the role stored on the Admin object decides what the account is allowed to do.
 */
@Service
public class AdminService {

    private final AdminRepository adminRepository;

    // Constructor injection: Spring supplies the repository implementation
    public AdminService(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    /**
     * Checks the submitted username and password against the stored account records.
     *
     * @return the matching Admin if the username exists AND the hashed password matches,
     *         otherwise an empty Optional (the caller does not know which part was wrong)
     */
    public Optional<Admin> authenticate(String username, String password) {
        if (username == null || password == null || username.isBlank() || password.isEmpty()) {
            return Optional.empty();
        }
        return adminRepository.findByUsername(username.trim())
                .filter(admin -> PasswordHasher.matches(password, admin.getPasswordHash()));
    }

    /**
     * Creates a new administrator (developer) account that can manage content.
     * Only the hash of the password is saved.
     */
    public Admin createAdmin(String username, String plainPassword) {
        return createAccount(username, plainPassword, Admin.ROLE_ADMIN);
    }

    /**
     * Creates a new reader account (used by the Register page).
     * Reader accounts can log in and read articles, but they cannot use the Admin Console.
     * Only the hash of the password is saved.
     */
    public Admin registerReader(String username, String plainPassword) {
        return createAccount(username, plainPassword, Admin.ROLE_READER);
    }

    /**
     * Shared validation and saving for both kinds of accounts.
     */
    private Admin createAccount(String username, String plainPassword, String role) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        String cleanUsername = username.trim();
        if (adminRepository.findByUsername(cleanUsername).isPresent()) {
            throw new IllegalArgumentException("Username already exists.");
        }
        Admin admin = new Admin(null, cleanUsername, PasswordHasher.hash(plainPassword), role);
        return adminRepository.save(admin);
    }

    public List<Admin> getAllAdmins() {
        return adminRepository.findAll();
    }
}
