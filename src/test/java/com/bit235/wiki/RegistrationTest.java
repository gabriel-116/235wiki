// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki;

import com.bit235.wiki.controller.AuthController;
import com.bit235.wiki.repository.inmemory.InMemoryAdminRepository;
import com.bit235.wiki.service.AdminService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.ui.ExtendedModelMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the registration workflow in AuthController.
 * The controller is created directly with an in-memory repository, so no web server is needed.
 */
class RegistrationTest {

    private AdminService adminService;
    private AuthController authController;
    private MockHttpSession session;
    private ExtendedModelMap model;

    @BeforeEach
    void setUp() {
        adminService = new AdminService(new InMemoryAdminRepository());
        authController = new AuthController(adminService);
        session = new MockHttpSession();
        model = new ExtendedModelMap();
    }

    @Test
    void validRegistrationCreatesHashedAccountAndRedirectsToLogin() {
        String view = authController.register("newadmin", "pass1234", "pass1234", session, model);

        assertEquals("redirect:/login?registered=true", view);
        assertTrue(adminService.authenticate("newadmin", "pass1234").isPresent());
        assertNotEquals("pass1234", adminService.getAllAdmins().get(0).getPasswordHash(),
                "the plain password must never be stored");
    }

    @Test
    void mismatchedPasswordsShowError() {
        String view = authController.register("newadmin", "pass1234", "different", session, model);

        assertEquals("register", view);
        assertNotNull(model.get("error"));
        assertTrue(adminService.authenticate("newadmin", "pass1234").isEmpty());
    }

    @Test
    void duplicateUsernameShowsError() {
        adminService.createAdmin("existing", "secret");

        String view = authController.register("existing", "another1", "another1", session, model);

        assertEquals("register", view);
        assertEquals("That username is already taken. Please choose another one.", model.get("error"));
        assertTrue(adminService.authenticate("existing", "another1").isEmpty());
    }

    @Test
    void shortPasswordIsRejected() {
        String view = authController.register("newadmin", "123", "123", session, model);

        assertEquals("register", view);
        assertEquals("Password must be at least 4 characters long.", model.get("error"));
    }

    @Test
    void blankOrTooShortUsernameIsRejected() {
        String view = authController.register("  ", "pass1234", "pass1234", session, model);

        assertEquals("register", view);
        assertNotNull(model.get("error"));
    }
}
