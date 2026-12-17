// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki.service;

import com.bit235.wiki.model.Admin;
import com.bit235.wiki.repository.AdminRepository;
import com.bit235.wiki.util.PasswordHasher;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Business logic for admin accounts: checking a login and creating accounts
 * with hashed passwords.
 */
@Service
public class AdminService {

    private final AdminRepository adminRepository;

    // Constructor injection: Spring supplies the repository implementation
    public AdminService(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    /**
     * Checks the submitted username and password against the stored admin records.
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
     * Creates a new admin account. Only the hash of the password is saved.
     */
    public Admin createAdmin(String username, String plainPassword) {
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
        Admin admin = new Admin(null, cleanUsername, PasswordHasher.hash(plainPassword));
        return adminRepository.save(admin);
    }

    public List<Admin> getAllAdmins() {
        return adminRepository.findAll();
    }
}
