// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki;

import com.bit235.wiki.model.Admin;
import com.bit235.wiki.repository.inmemory.InMemoryAdminRepository;
import com.bit235.wiki.service.AdminService;
import com.bit235.wiki.util.PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the login validation logic in AdminService.
 */
class AdminServiceTest {

    private AdminService adminService;

    @BeforeEach
    void setUp() {
        // Build the service by hand with a fresh in-memory repository (no Spring needed)
        adminService = new AdminService(new InMemoryAdminRepository());
        adminService.createAdmin("1", "1");
    }

    @Test
    void loginSucceedsWithCorrectUsernameAndPassword() {
        Optional<Admin> result = adminService.authenticate("1", "1");

        assertTrue(result.isPresent(), "correct credentials should return the admin");
        assertEquals("1", result.get().getUsername());
    }

    @Test
    void loginFailsWithWrongPassword() {
        assertTrue(adminService.authenticate("1", "wrong").isEmpty());
    }

    @Test
    void loginFailsWithUnknownUsername() {
        assertTrue(adminService.authenticate("nobody", "1").isEmpty());
    }

    @Test
    void loginFailsWithBlankInput() {
        assertTrue(adminService.authenticate("", "1").isEmpty());
        assertTrue(adminService.authenticate("1", "").isEmpty());
        assertTrue(adminService.authenticate(null, null).isEmpty());
    }

    @Test
    void createdAdminStoresOnlyThePasswordHash() {
        Admin admin = adminService.createAdmin("yilu", "secret123");

        assertFalse(admin.getPasswordHash().equals("secret123"));
        assertEquals(PasswordHasher.hash("secret123"), admin.getPasswordHash());
    }

    @Test
    void duplicateUsernameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> adminService.createAdmin("1", "another"));
    }

    @Test
    void accountsCarryTheirRole() {
        Admin developer = adminService.createAdmin("developer", "secret123");
        Admin reader = adminService.registerReader("reader1", "secret123");

        assertTrue(developer.isAdmin());
        assertEquals(Admin.ROLE_ADMIN, developer.getRole());
        assertFalse(reader.isAdmin(), "a registered reader must not be an administrator");
        assertEquals(Admin.ROLE_READER, reader.getRole());
        assertTrue(adminService.authenticate("reader1", "secret123").isPresent());
    }
}
